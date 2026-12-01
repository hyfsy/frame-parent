
package io.github.hyfsy.frame.core.route.job.print;

import io.github.hyfsy.print.task.v3.Task;
import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.governance.ServerPredicateManager;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

/**
 *
 *
 * @since 1.0.0
 * @author hyf
 */
@Configuration
@ConditionalOnClass(name = PrintTaskSchedulerRouteConfiguration.ENHANCE_POINT_CLASS)
public class PrintTaskSchedulerRouteConfiguration {

    public static final String ENHANCE_POINT_CLASS = "io.github.hyfsy.print.task.v3.TaskEnhancePoint";

    @Bean
    @ConditionalOnMissingBean
    public TaskSchedulerRouteAspect taskSchedulerRouteAspect() {
        return new TaskSchedulerRouteAspect();
    }

    @Aspect
    public static class TaskSchedulerRouteAspect {

        @Resource
        private ServerPredicateManager serverPredicateManager;

        @Resource
        private Environment environment;

        @Before(value = "execution(* " + ENHANCE_POINT_CLASS + ".beforeAddTask(..)))")
        public void exportTaskMetadata(JoinPoint joinPoint) {
            Task.TaskInfo taskInfo = (Task.TaskInfo) joinPoint.getArgs()[0];
            RouteDataBinder.rebind((k, v) -> taskInfo.getMetadata().put(k, v));
            // String requestContext = JSON.toJSONString(CommonRequestUtil._export());
            // taskInfo.getMetadata().put("requestContext", requestContext);
        }

        @Around(value = "execution(* " + ENHANCE_POINT_CLASS + ".filterExecutors(..)))")
        public List<Task.Executor> filterExecutors(ProceedingJoinPoint pjp) throws Throwable {
            Task.TaskInfo taskInfo = (Task.TaskInfo) pjp.getArgs()[0];
            List<Task.Executor> executors = (List<Task.Executor>) pjp.proceed();
            List<ExecutorServer> executorServers = executors.stream().map(ExecutorServer::new).collect(Collectors.toList());
            List<ExecutorServer> filteredExecutorServers = serverPredicateManager.filter(taskInfo.getAppName(), (List) executorServers);
            List<Task.Executor> filteredExecutors = filteredExecutorServers.stream().map(ExecutorServer::getExecutor).collect(Collectors.toList());

            // TODO
            boolean scheduleNonBaselineTask = Boolean.parseBoolean(environment.getProperty(FrameConstants.PROPERTY_PREFIX + ".route.job.print.scheduler.scheduleNonBaselineTask", "false"));
            if (filteredExecutors.isEmpty() && scheduleNonBaselineTask) {
                filteredExecutors = executors;
            }

            return filteredExecutors;
        }

        @Around(value = "execution(* " + ENHANCE_POINT_CLASS + ".wrapTask(..)))")
        public Callable<Void> importTaskMetadata(ProceedingJoinPoint pjp) throws Throwable {
            Task.TaskInfo taskInfo = (Task.TaskInfo) pjp.getArgs()[0];
            Callable<Void> result = (Callable<Void>) pjp.proceed();
            Callable<Void> newResult = new Callable<Void>() {
                @Override
                public Void call() throws Exception {
                    RouteDataBinder.bind(k -> taskInfo.getMetadata().get(k));
                    // JSONObject requestContext = JSON.parseObject(taskInfo.getMetadata().get("requestContext"));
                    // CommonRequestUtil._import(requestContext);
                    try {
                        return result.call();
                    } finally {
                        RouteDataBinder.unbind();
                    }
                }
            };
            return newResult;
        }

        private static class ExecutorServer implements Server {

            private final Task.Executor executor;

            public ExecutorServer(Task.Executor executor) {
                this.executor = executor;
            }

            public Task.Executor getExecutor() {
                return executor;
            }

            @Override
            public Map<String, String> getMetadata() {
                return executor.getMetadata();
            }

            @Override
            public String getHost() {
                return executor.getHost();
            }

            @Override
            public int getPort() {
                return executor.getPort();
            }
        }
    }

}

