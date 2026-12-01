
package io.github.hyfsy.frame.message.transaction.table.process;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;

public class TaskProcessDispatcher<Task> {

    private static final Logger LOG = LoggerFactory.getLogger(TaskProcessDispatcher.class);

    private static final long DESTROY_AWAIT_SECONDS = 30;

    private final AtomicInteger idx = new AtomicInteger(0);
    private final List<TaskProcessor<?>> workers = new CopyOnWriteArrayList<>();
    private final AtomicBoolean initialized = new AtomicBoolean(false);
    private final Processor<Task> processor;
    private final TaskProcessConfig config;

    private ScheduledExecutorService signalProcessMessageExecutor;
    private ExecutorService processMessageExecutor;

    public TaskProcessDispatcher(Processor<Task> processor, TaskProcessConfig config) {
        this.processor = processor;
        this.config = config;
    }

    public void init() {
        this.processor.init();
        this.signalProcessMessageExecutor = Executors
            .newSingleThreadScheduledExecutor(new NamedThreadFactory(processor.getClass().getName() + "-signal-", 1));
        this.processMessageExecutor = new ThreadPoolExecutor(config.getThreadPoolSize(), config.getThreadPoolSize(),
            1000, TimeUnit.MICROSECONDS, new SynchronousQueue<>(),
            new NamedThreadFactory(processor.getClass().getName() + "-", config.getThreadPoolSize()),
            new ThreadPoolExecutor.DiscardPolicy()) {

            @Override
            public void setMaximumPoolSize(int maximumPoolSize) {
                int maxSize = getMaximumPoolSize();
                super.setMaximumPoolSize(maximumPoolSize);
                int delta = maximumPoolSize - maxSize;
                if (delta > 0) {
                    addWorkers(delta);
                }
                // else removal triggered by threadPool
            }
        };
        addWorkers(config.getThreadPoolSize());
        this.signalProcessMessageExecutor.scheduleWithFixedDelay(this::notifyWork, config.getNotifyInitialInterval(),
            config.getNotifyInterval(), TimeUnit.MILLISECONDS);
        this.initialized.set(true);
    }

    public void destroy() {
        if (!initialized.getAndSet(false)) {
            return;
        }
        // worker 只响应中断退出，必须用 shutdownNow 中断，普通 shutdown 无法停止 worker
        this.signalProcessMessageExecutor.shutdownNow();
        this.processMessageExecutor.shutdownNow();
        try {
            if (!this.processMessageExecutor.awaitTermination(DESTROY_AWAIT_SECONDS, TimeUnit.SECONDS)) {
                LOG.error("Task process workers not terminated within {} seconds, in-flight tasks may still be running",
                    DESTROY_AWAIT_SECONDS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // 在途 worker 停止后再销毁 processor，避免其使用已销毁的资源
        this.processor.destroy();
    }

    public void addTask(Task task) {
        chooseWorker().addTask(task);
    }

    private void notifyWork() {
        try {
            chooseWorker().notifyWork();
        } catch (Throwable t) {
            // 定时任务一旦抛出异常，后续调度会被永久取消，必须捕获
            LOG.error("notify task process worker error", t);
        }
    }

    private void addWorkers(int size) {
        for (int i = 0; i < size; i++) {
            TaskProcessor<Task> taskProcessor = new WorkerAwareTaskProcessor<>(processor);
            this.processMessageExecutor.execute(taskProcessor);
        }
    }

    private TaskProcessor<?> chooseWorker() {
        // floorMod 防止 idx 回绕为负；workers 正常运行期间只增不减（仅 destroy 时移除），
        // size 与 get 之间的收缩窗口仅在 destroy 期间可达
        List<TaskProcessor<?>> currentWorkers = workers;
        if (CollectionUtils.isEmpty(currentWorkers)) {
            throw new IllegalStateException("Workers hasn't been prepared");
        }
        return currentWorkers.get(Math.floorMod(idx.incrementAndGet(), currentWorkers.size()));
    }

    private class WorkerAwareTaskProcessor<Task> extends TaskProcessor<Task> {

        public WorkerAwareTaskProcessor(Processor<Task> realProcessor) {
            super(realProcessor);
        }

        @Override
        public void run() {
            workers.add(this);
            try {
                super.run();
            } finally {
                workers.remove(this);
            }
        }
    }

    private static class TaskProcessor<Task> implements Runnable {

        private static final Logger LOG = LoggerFactory.getLogger(TaskProcessor.class);

        private final Object monitor = new Object();
        // TODO limit capacity to avoid memory overflow
        private final AtomicReference<Set<Task>> tasks =
            new AtomicReference<>(Collections.newSetFromMap(new ConcurrentHashMap<>()));
        private final AtomicBoolean force = new AtomicBoolean(false);
        private final Processor<Task> realProcessor;
        private volatile boolean processing;

        public TaskProcessor(Processor<Task> realProcessor) {
            this.realProcessor = realProcessor;
        }

        @SuppressWarnings("unchecked")
        public void addTask(Object task) {
            // 与 run() 中的 getAndSet 交换共用 monitor，防止 add 落入已被取走的旧集合
            synchronized (monitor) {
                tasks.get().add((Task)task);
            }
            wakeup(false);
        }

        public void notifyWork() {
            wakeup(true);
        }

        @Override
        public void run() {

            // worker 仅在中断（即 destroy）时退出；循环内任何异常都不得导致 worker 死亡，
            // 否则线程池不会补充新 worker，任务将无人处理
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    if (waitForTask()) {
                        continue; // interrupted
                    }

                    // 与 addTask 共用 monitor，保证 add 与 getAndSet 交换不会交叉导致任务丢失
                    Set<Task> tasks;
                    synchronized (monitor) {
                        tasks = this.tasks.getAndSet(Collections.newSetFromMap(new ConcurrentHashMap<>()));
                    }

                    if (force.get() && force.compareAndSet(true, false)) {
                        try {
                            realProcessor.processFullTasks();
                        } catch (Throwable t) {
                            LOG.error("process full task error", t);
                        }
                    } else if (!CollectionUtils.isEmpty(tasks)) {
                        try {
                            realProcessor.processDeltaTasks(tasks);
                        } catch (Throwable t) {
                            LOG.error("process delta task error", t);
                        }
                    } else {
                        // ignored signal
                    }
                } catch (Throwable t) {
                    LOG.error("process task unexpected error", t);
                }
            }
        }

        private void wakeup(boolean force) {
            if (force) {
                this.force.set(true);
            }
            // processing 为 true 时 worker 必然还没进入等待判定，会在下一轮 waitForTask 重新检查任务，可安全跳过 notify
            if (!processing) {
                synchronized (monitor) {
                    if (!processing) {
                        monitor.notify();
                    }
                }
            }
        }

        private boolean waitForTask() {
            boolean interrupted = false;
            synchronized (monitor) {
                // 必须先置 false 再检查条件：若在判定后才置 false，wakeup 的快速校验
                // 可能因 processing 仍为 true 而跳过 notify，导致任务延迟到下个定时周期
                processing = false;
                while (tasks.get().isEmpty() && !force.get()) {
                    try {
                        monitor.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        interrupted = true;
                        break;
                    }
                }
                processing = true;
            }
            return interrupted;
        }
    }
}
