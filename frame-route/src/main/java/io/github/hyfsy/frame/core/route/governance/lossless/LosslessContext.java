
package io.github.hyfsy.frame.core.route.governance.lossless;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;
import io.github.hyfsy.frame.core.route.governance.lossless.readiness.LosslessReadinessService;
import io.github.hyfsy.frame.core.route.governance.lossless.warmup.LosslessWarmupService;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;

import io.github.hyfsy.frame.core.route.governance.lossless.delay.LosslessAsyncDelayService;
import io.github.hyfsy.frame.core.route.governance.lossless.delay.LosslessDelayService;
import io.github.hyfsy.frame.core.route.governance.lossless.grace.GraceShutdownService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

public class LosslessContext implements ApplicationContextAware {

    private static ApplicationContext context;

    @Autowired
    public LosslessConfig losslessConfig;
    @Autowired(required = false)
    public LosslessDelayService losslessDelayService;
    @Autowired(required = false)
    public LosslessAsyncDelayService losslessAsyncDelayService;
    @Autowired
    public LosslessWarmupService     losslessWarmupService;
    @Autowired
    public LosslessNoticeService     losslessNoticeService;
    @Autowired
    public GraceShutdownService      graceShutdownService;
    @Autowired
    public LosslessReadinessService  losslessReadinessService;

    public static LosslessContext getInstance() {
        if (context == null) {
            return null;
        }
        return context.getBean(LosslessContext.class);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }
}
