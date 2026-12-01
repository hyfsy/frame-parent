
package io.github.hyfsy.frame.init.async;

import io.github.hyfsy.frame.init.RhinoBootTurboProperties;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanInitializationException;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.support.GenericApplicationContext;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class InitTaskManager implements ApplicationListener<ContextRefreshedEvent> {

    private final RhinoBootTurboProperties properties;
    private final GenericApplicationContext source;
    private final ExecutorService executorService;
    private final Map<String, FutureTask<Void>> tasks = new ConcurrentHashMap<>();
    private final AtomicBoolean refreshed = new AtomicBoolean(false);

    public InitTaskManager(RhinoBootTurboProperties properties, GenericApplicationContext source) {
        this.properties = properties;
        this.source = source;
        this.executorService = new ThreadPoolExecutor(properties.getPoolSize(), properties.getPoolSize(), 10,
            TimeUnit.SECONDS, new LinkedBlockingQueue<>(properties.getQueueSize()), new ThreadFactory() {
                private final AtomicInteger count = new AtomicInteger(0);

                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r);
                    t.setName("spring-boot-async-init-task-" + count.getAndIncrement());
                    return t;
                }
            }, new ThreadPoolExecutor.CallerRunsPolicy()); // 队列满了由当前线程处理init
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (this.source.equals(event.getSource())) { // 仅当前容器处理该事件，避免事件父子传播影响，尤其是 NamedContextFactory
            if (refreshed.compareAndSet(false, true)) {
                // wait
                tasks.forEach((k, v) -> waitInitDone(k));
                executorService.shutdown();
            }
        }
    }

    public boolean isStarted() {
        return refreshed.get();
    }

    public void init(BaseBeanInitTask task) throws BeansException {
        FutureTask<Void> futureTask = new FutureTask<>(task);
        if (task.isCanAsyncInit() && !isStarted()) {
            tasks.put(task.getBeanName(), futureTask);
            executorService.execute(futureTask);
        } else {
            futureTask.run(); // sync
            waitInitDone(futureTask);
        }
    }

    /**
     * 外部使用，异步情况等待完成
     * 
     * @param beanName bean名称
     */
    public void waitInitDone(String beanName) {
        FutureTask<Void> task = tasks.remove(beanName); // 移除缓存

        List<String> skipWait = properties.getSkipWait();
        if (skipWait.contains(beanName)) {
            return;
        }

        waitInitDone(task);
    }

    /**
     * TODO waitTime 一次栈内的总时间，非每次循环等待的时间
     * <p>
     * 同步使用，防止异步循环依赖情况产生问题
     */
    private void waitInitDone(FutureTask<Void> task) {

        if (task == null) {
            return;
        }

        try {
            task.get(properties.getWaitTimeoutMillis(), TimeUnit.MILLISECONDS);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof BeansException) {
                throw (BeansException)cause;
            }
            throw new BeanInitializationException("bean init failed", cause);
        } catch (TimeoutException e) {
            throw new BeanInitializationException("wait bean initialize timeout", e);
        } catch (InterruptedException ignored) {
            // 中断不出错
        }
    }
}
