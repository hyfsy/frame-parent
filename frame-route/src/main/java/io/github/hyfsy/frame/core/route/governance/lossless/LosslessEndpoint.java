
package io.github.hyfsy.frame.core.route.governance.lossless;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import io.github.hyfsy.frame.core.route.governance.lossless.grace.GraceShutdownService;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;
import io.github.hyfsy.frame.core.route.governance.lossless.readiness.LosslessReadinessService;

/**
 * TODO 通知+关闭两个功能，这边合成了一个对象，是否考虑拆分？
 * <p>
 * 推荐添加一个专门的内置服务器处理这些请求
 * <p>
 * 主动通知的接口实现
 */
@RestController
public class LosslessEndpoint implements ApplicationListener<ContextClosedEvent> {

    @Autowired
    private LosslessNoticeService losslessNoticeService;
    @Autowired
    private GraceShutdownService graceShutdownService;
    @Autowired
    private LosslessReadinessService losslessReadinessService;

    {
        Runtime.getRuntime().addShutdownHook(new Thread(this::offline, LosslessConstants.GRACE_SHUTDOWN_THREAD_NAME));
    }

    // @EventListener(value = ContextClosedEvent.class)
    // 注解方式会导致一个bug：微服务多容器情况，父容器关闭发布事件后，销毁bean实例，子容器被销毁关闭发布事件，
    // 同时调用父容器的事件发布，注解情况会动态查找bean后进行方法反射调用，此时因为容器处于关闭中状态，查找bean会报错，
    // 提示：Singleton bean creation not allowed while singletons of this factory are in destruction (Do not request a bean
    // from a BeanFactory in a destroy method implementation!)，改为实现接口，会在启动时将对象缓存，发布事件时不会查找bean对象
    /**
     * 会在服务器关闭前执行，所以此处需要确保方法执行完毕，所有请求也都处理完毕
     */
    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        offline();
    }

    /**
     * 在 Docker 中
     * 
     * <pre>
     * docker kill：发送 SIGKILL 信号
     * docker rm：发送 SIGKILL 信号
     * docker restart：发送 SIGKILL 信号
     * docker stop：发送 SIGTERM 信号，docker stop --time 120 xxx
     * </pre>
     */
    /**
     * 在 K8s 的 preStop 中配置接口，指定宽限期 terminationGracePeriodSeconds=120
     * <p>
     * 注意： 虚机关闭应用服务建议执行kill -15 PID ，给目标进程一个清理善后工作的机会。
     * <p>
     * kill -15，系统向应用发送SIGTERM（15）信号，该信号是可以被执行、阻塞和忽略的，应用程序接收到信号后，可以做很多事情，甚至可以决定不终止；
     * <p>
     * kill -9， 系统会发出SIGKILL（9）信号，由操作系统内核完成杀进程操作，该信号不允许忽略和阻塞，所以应用程序会立即终止；
     */
    @GetMapping(LosslessConstants.ENDPOINT_OFFLINE)
    public void offlineApi() {
        offline();
    }

    @PostMapping(LosslessConstants.ENDPOINT_GOAWAY)
    public void goAway(
        @RequestHeader(value = LosslessConstants.GOAWAY_SERVICE_NAME_HEADER, required = false) String serviceName,
        @RequestHeader(value = LosslessConstants.GOAWAY_ENDPOINT_HEADER, required = false) String serviceEndpoint) {
        Map<String, String> headers = new HashMap<>();
        headers.put(LosslessConstants.GOAWAY_SERVICE_NAME_HEADER, serviceName);
        headers.put(LosslessConstants.GOAWAY_ENDPOINT_HEADER, serviceEndpoint);
        losslessNoticeService.handleTerminatingNotice(headers::get);
    }

    @GetMapping(LosslessConstants.ENDPOINT_READINESS)
    public boolean ready() {
        return losslessReadinessService.isReady();
    }

    private void offline() {
        graceShutdownService.executeShutdown();
    }
}
