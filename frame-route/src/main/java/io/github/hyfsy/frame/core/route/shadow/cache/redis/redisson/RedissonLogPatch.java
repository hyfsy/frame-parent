
package io.github.hyfsy.frame.core.route.shadow.cache.redis.redisson;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.common.reflect.Reflect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.boot.context.event.ApplicationStartingEvent;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.event.SmartApplicationListener;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * @deprecated 不在一个线程，设置了没有作用
 */
@Deprecated
public class RedissonLogPatch implements SmartApplicationListener {

    private static final boolean ENABLED = Boolean.parseBoolean(System.getProperty(FrameConstants.PROPERTY_PREFIX + ".route.shadow.cache.redisson.log-patch.enabled", "true"));

    private static final Logger log = LoggerFactory.getLogger("org.redisson.client.handler.CommandsQueue");

    private static final AtomicInteger counter = new AtomicInteger();
    private volatile Object prevLevel;

    @Override
    public boolean supportsEventType(Class<? extends ApplicationEvent> eventType) {
        return ApplicationStartingEvent.class.isAssignableFrom(eventType)
            || ApplicationStartedEvent.class.isAssignableFrom(eventType);
    }

    @Override
    public void onApplicationEvent(ApplicationEvent event) {
        if (!ENABLED) {
            return;
        }
        if (event instanceof ApplicationStartingEvent) {
            if (counter.getAndIncrement() == 0) {
                System.out.println("starting");
                if (log.getClass().isAssignableFrom(Reflect.on("ch.qos.logback.classic.Logger").type())) {
                    this.prevLevel = Reflect.on(log).call("getLevel").get();
                    Object offLevel = Reflect.on("ch.qos.logback.classic.Level").get("OFF");
                    Reflect.on(log).call("setLevel", offLevel);
                }
            }
        }
        else if (event instanceof ApplicationStartedEvent) {
            if (counter.decrementAndGet() == 0) {
                System.out.println("started");
                if (log.getClass().isAssignableFrom(Reflect.on("ch.qos.logback.classic.Logger").type())) {
                    Reflect.on(log).call("setLevel", this.prevLevel);
                }
            }
        }
    }
}
