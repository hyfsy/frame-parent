package io.github.hyfsy.frame.core.route.shadow.job.quartz;

import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import io.github.hyfsy.frame.core.route.shadow.job.ShadowJobConfig;
import io.github.hyfsy.frame.core.route.shadow.job.ShadowJobConfigs;
import io.github.hyfsy.frame.core.route.spring.AbstractScheduledRefresher;
import io.github.hyfsy.frame.core.route.spring.ProxyUtils;
import io.github.hyfsy.frame.common.reflect.Reflect;
import org.quartz.*;
import org.quartz.core.JobRunShell;
import org.quartz.core.QuartzScheduler;
import org.quartz.impl.StdScheduler;
import org.quartz.impl.matchers.GroupMatcher;
import org.quartz.impl.triggers.AbstractTrigger;
import org.quartz.impl.triggers.CalendarIntervalTriggerImpl;
import org.quartz.impl.triggers.DailyTimeIntervalTriggerImpl;
import org.quartz.impl.triggers.SimpleTriggerImpl;
import org.quartz.spi.OperableTrigger;
import org.quartz.spi.TriggerFiredBundle;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.util.MethodInvoker;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class QuartzShadowJobRefresher extends AbstractScheduledRefresher {

    public static final String TYPE = "quartz-job";

    private static final String SHADOW_JOB_GROUP = "SHADOW_JOB";

    private Scheduler        scheduler;
    private ShadowJobConfigs shadowJobConfigs;

    private Map<String, JobKey> registeredJob = new ConcurrentHashMap<>();

    public QuartzShadowJobRefresher(Scheduler scheduler, ShadowJobConfigs shadowJobConfigs) {
        this.scheduler = scheduler;
        this.shadowJobConfigs = shadowJobConfigs;
    }

    @Override
    protected String getThreadNamePrefix() {
        return "Shadow-Config-Quartz-Job-Refresher-";
    }

    @Override
    protected void doRefresh() throws Throwable {

        boolean isDisabled = !shadowJobConfigs.isEnabled();

        List<ShadowJobConfig> shadowJobConfigs = this.shadowJobConfigs.getShadowJobConfigs().stream()
                .filter(c -> TYPE.equals(c.getType())).collect(Collectors.toList());

        for (ShadowJobConfig shadowJobConfig : shadowJobConfigs) {
            String name = shadowJobConfig.getName();
            if (isDisabled || !shadowJobConfig.isEnabled()) {
                String shadowJobName = ShadowConstants.addShadowPrefix(name);
                JobKey jobKey = registeredJob.remove(shadowJobName);
                if (jobKey != null) {
                    scheduler.deleteJob(jobKey);
                }
            }
            else {
                Set<JobKey> jobKeys = scheduler.getJobKeys(GroupMatcher.groupEquals(SHADOW_JOB_GROUP));
                for (JobKey shadowJobKey : jobKeys) {
                    JobDetail jobDetail = scheduler.getJobDetail(shadowJobKey);
                    String description = jobDetail.getDescription();
                    description = ShadowConstants.removeShadowPrefix(description);
                    String[] split = description.split("\\|");
                    String jobKeyGroup = split[0];
                    String jobKeyName = split[1];
                    JobKey jobKey = new JobKey(jobKeyName, jobKeyGroup);
                    if (!scheduler.checkExists(jobKey)) {
                        scheduler.deleteJob(shadowJobKey);
                    }
                }
            }
        }

        if (isDisabled) {
            return;
        }

        Set<JobKey> jobKeys = scheduler.getJobKeys(GroupMatcher.anyGroup());
        for (JobKey jobKey : jobKeys) {
            if (SHADOW_JOB_GROUP.equals(jobKey.getGroup())) {
                continue;
            }
            JobDetail jobDetail = scheduler.getJobDetail(jobKey);

            if (jobDetail.getJobClass().isAssignableFrom(ShadowJobMarker.class)) {
                continue;
            }

            String key;
            if (jobDetail.getJobClass().isAssignableFrom(QuartzJobBean.class)) {
                MethodInvoker methodInvoker = (MethodInvoker) jobDetail.getJobDataMap().get("methodInvoker");
                Class<?> targetClass = ProxyUtils.getTargetClass(methodInvoker.getTargetClass());
                String targetMethod = methodInvoker.getTargetMethod();
                key = targetClass.getName() + "#" + targetMethod;
            }
            else {
                key = jobDetail.getJobClass().getName();
            }

            for (ShadowJobConfig shadowJobConfig : shadowJobConfigs) {
                String name = shadowJobConfig.getName();
                if (!shadowJobConfig.isEnabled() || !key.equals(name)) {
                    continue;
                }
                String shadowJobName = ShadowConstants.addShadowPrefix(name);
                JobKey shadowJobKey = new JobKey(shadowJobName, SHADOW_JOB_GROUP);
                if (scheduler.checkExists(shadowJobKey)) {
                    break;
                }

                Class<? extends Job> jobClass = InterruptableJob.class.isAssignableFrom(jobDetail.getJobClass())
                        ? ShadowInterruptableJob.class : ShadowJob.class;

                JobDetail shadowJobDetail = JobBuilder
                        .newJob(jobClass)
                        .withIdentity(shadowJobKey)
                        .withDescription(ShadowConstants.addShadowPrefix(jobKey.getGroup() + "|" + jobKey.getName()))
                        .setJobData(new JobDataMap(jobDetail.getJobDataMap())) // TODO 是否需要？
                        .build();

                List<? extends Trigger> triggersOfJob = scheduler.getTriggersOfJob(jobKey);
                for (org.quartz.Trigger trigger : triggersOfJob) {
                    TriggerKey triggerKey = trigger.getKey();
                    TriggerKey shadowTriggerKey = new TriggerKey(triggerKey.getName(), SHADOW_JOB_GROUP);
                    if (scheduler.checkExists(shadowTriggerKey)) {
                        continue;
                    }

                    TriggerBuilder<Trigger> triggerBuilder = TriggerBuilder.newTrigger()
                            .withIdentity(shadowTriggerKey)
                            .withPriority(trigger.getPriority())
                            .forJob(shadowJobKey)
                            .modifiedByCalendar(trigger.getCalendarName())
                            .startAt(trigger.getStartTime().getTime() > System.currentTimeMillis() ? trigger.getStartTime() : new Date())
                            .endAt(trigger.getEndTime())
                            .usingJobData(new JobDataMap(trigger.getJobDataMap())) // TODO 是否需要？
                            ;

                    if (shadowJobConfig.getDataType() == null || shadowJobConfig.getDataType().isEmpty()
                            || shadowJobConfig.getCron() == null || shadowJobConfig.getCron().isEmpty()) {
                        throw new IllegalArgumentException(shadowJobConfig.getName());
                    }
                    String type = shadowJobConfig.getDataType();
                    String cron = shadowJobConfig.getCron();

                    if ("cron".equals(type)) {
                        triggerBuilder.withSchedule(CronScheduleBuilder.cronSchedule(cron));
                    }
                    else if ("simple".equals(type)) {

                        TimeAndInterval timeAndInterval = parseTimesAndInterval(type, trigger, cron);

                        SimpleScheduleBuilder simpleScheduleBuilder = SimpleScheduleBuilder.simpleSchedule()
                                .withIntervalInMilliseconds(timeAndInterval.getInterval());

                        if (timeAndInterval.getTimes() == -1) {
                            simpleScheduleBuilder.repeatForever();
                        }
                        else {
                            simpleScheduleBuilder.withRepeatCount(timeAndInterval.getTimes());
                        }

                        triggerBuilder.withSchedule(simpleScheduleBuilder);
                    }
                    // TODO 考虑是否支持？
                    else if ("calendar".equals(type)) {
                        TimeAndInterval timeAndInterval = parseTimesAndInterval(type, trigger, cron);
                        triggerBuilder.withSchedule(CalendarIntervalScheduleBuilder.calendarIntervalSchedule()
                                .withInterval((int)timeAndInterval.getInterval(), DateBuilder.IntervalUnit.MILLISECOND));
                    }
                    // TODO 考虑是否支持？
                    else if ("daily".equals(type)) {
                        TimeAndInterval timeAndInterval = parseTimesAndInterval(type, trigger, cron);

                        DailyTimeIntervalScheduleBuilder dailyTimeIntervalScheduleBuilder = DailyTimeIntervalScheduleBuilder.dailyTimeIntervalSchedule()
                                .withInterval((int)timeAndInterval.getInterval(), DateBuilder.IntervalUnit.MILLISECOND);

                        if (timeAndInterval.getTimes() != -1) {
                            dailyTimeIntervalScheduleBuilder.withRepeatCount(timeAndInterval.getTimes());
                        }

                        triggerBuilder.withSchedule(dailyTimeIntervalScheduleBuilder);
                    }
                    else {
                        throw new IllegalArgumentException(shadowJobConfig.getName());
                    }

                    Trigger shadowTrigger = triggerBuilder.build();

                    if (trigger instanceof AbstractTrigger) {
                        Reflect.on(trigger).copyTo(shadowTrigger, "misfireInstruction");
                    }
                    scheduler.scheduleJob(shadowJobDetail, shadowTrigger);

                    registeredJob.put(shadowJobName, shadowJobKey);
                }
            }
        }
    }

    private TimeAndInterval parseTimesAndInterval(String type, Trigger trigger, String cron) {

        int repeatCount = -1;
        long repeatInterval = -1;

        if ("simple".equals(type) && trigger instanceof SimpleTriggerImpl) {
            repeatCount = ((SimpleTriggerImpl) trigger).getRepeatCount();
            repeatInterval = ((SimpleTriggerImpl) trigger).getRepeatInterval();
        }
        else if ("calendar".equals(type) && trigger instanceof CalendarIntervalTriggerImpl) {
            repeatInterval = ((CalendarIntervalTriggerImpl) trigger).getRepeatInterval();
        }
        else if ("daily".equals(type) && trigger instanceof DailyTimeIntervalTriggerImpl) {
            repeatCount = ((DailyTimeIntervalTriggerImpl) trigger).getRepeatCount();
            repeatInterval = ((DailyTimeIntervalTriggerImpl) trigger).getRepeatInterval();
        }

        if (repeatInterval == -1) {
            repeatInterval = getRepeatIntervalFromCron(cron);
        }

        return new TimeAndInterval(repeatCount, repeatInterval);
    }

    private long getRepeatIntervalFromCron(String cron) {
        CronScheduleBuilder scheduleBuilder = CronScheduleBuilder.cronSchedule(cron);
        CronExpression cronExpression = Reflect.on(scheduleBuilder).get("cronExpression");
        Date nextFireTime = cronExpression.getNextValidTimeAfter(new Date());
        Date nextValidTimeAfter = cronExpression.getNextValidTimeAfter(nextFireTime);
        long repeatInterval = nextValidTimeAfter.getTime() - nextFireTime.getTime();
        return repeatInterval;
    }

    private static interface ShadowJobMarker {
    }

    private static class ShadowJob implements Job, ShadowJobMarker {

        protected Job delegate;

        public void setDelegate(Job delegate) {
            this.delegate = delegate;
        }

        @Override
        public void execute(JobExecutionContext context) throws JobExecutionException {
            initBusinessJob(context);
            if (delegate != null) {
                delegate.execute(context);
            }
        }

        private void initBusinessJob(JobExecutionContext context) throws JobExecutionException {
            try {
                Job businessJob = createBusinessJob(context);
                Job shadowJob = context.getJobInstance();
                if (shadowJob instanceof ShadowJob) {
                    ((ShadowJob) shadowJob).setDelegate(businessJob);
                }
            } catch (SchedulerException e) {
                throw new JobExecutionException(e);
            }
        }

        private Job createBusinessJob(JobExecutionContext context) throws SchedulerException {

            Scheduler scheduler = context.getScheduler();
            String description = context.getJobDetail().getDescription();
            description = ShadowConstants.removeShadowPrefix(description);
            String[] split = description.split("\\|");
            String jobGroup = split[0];
            String jobName = split[1];
            JobKey jobKey = new JobKey(jobName, jobGroup);
            if (!scheduler.checkExists(jobKey)) {
                return null;
            }
            JobDetail jobDetail = scheduler.getJobDetail(jobKey);

            TriggerFiredBundle businessTriggerFiredBundle = new TriggerFiredBundle(jobDetail,
                    (OperableTrigger) context.getTrigger(),
                    context.getCalendar(),
                    context.isRecovering(),
                    context.getFireTime(),
                    context.getScheduledFireTime(),
                    context.getPreviousFireTime(),
                    context.getNextFireTime());

            if (!(scheduler instanceof StdScheduler)) {
                return null;
            }

            QuartzScheduler sched = Reflect.on(scheduler).get("sched");

            JobRunShell jobRunShell = new JobRunShell(scheduler, businessTriggerFiredBundle);
            jobRunShell.initialize(sched);
            JobExecutionContext jec = Reflect.on(jobRunShell).get("jec");
            return jec.getJobInstance();
        }
    }

    private static class ShadowInterruptableJob extends ShadowJob implements InterruptableJob {

        @Override
        public void interrupt() throws UnableToInterruptJobException {
            if (delegate != null && delegate instanceof InterruptableJob) {
                ((InterruptableJob) delegate).interrupt();
            }
        }
    }

    private static class TimeAndInterval {
        private int times;
        private long interval;

        public TimeAndInterval(int times, long interval) {
            this.times = times;
            this.interval = interval;
        }

        public int getTimes() {
            return times;
        }

        public long getInterval() {
            return interval;
        }
    }

}
