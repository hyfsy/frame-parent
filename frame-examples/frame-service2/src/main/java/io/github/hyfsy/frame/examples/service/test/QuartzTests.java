// package io.github.hyfsy.frame.examples.service.test;
//
// import org.quartz.*;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.context.annotation.Scope;
// import org.springframework.stereotype.Component;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// import javax.annotation.Resource;
//
// // @Configuration
// public class QuartzTests {
//
//     @Bean
//     public Trigger trigger(JobDetail jobDetail) {
//         return TriggerBuilder.newTrigger()
//                 .withIdentity("T", "G")
//                 .forJob(jobDetail)
//                 .startNow()
//                 .withSchedule(SimpleScheduleBuilder.simpleSchedule()
//                         .repeatForever()
//                         .withIntervalInSeconds(5))
//                 .build();
//     }
//
//     @Bean
//     public JobDetail jobDetail() {
//         return JobBuilder.newJob(TestJob.class)
//                 .withIdentity("T", "G")
//                 .storeDurably()
//                 .build();
//     }
//
//     @Component
//     @Scope("prototype")
//     public static class TestJob implements Job {
//
//         @Resource
//         private Scheduler scheduler;
//
//         @Override
//         public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
//             // String name = jobExecutionContext.getJobDetail().getJobClass().getSimpleName();
//             // System.out.println(scheduler + " " + name + " " + System.currentTimeMillis());
//         }
//     }
//
//     @Component
//     public static class TestInterruptableJob implements InterruptableJob {
//
//         @Resource
//         private Scheduler scheduler;
//
//         @Override
//         public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
//             String name = jobExecutionContext.getJobDetail().getJobClass().getSimpleName();
//             System.out.println(scheduler + " " + name + " " + System.currentTimeMillis());
//         }
//
//         @Override
//         public void interrupt() throws UnableToInterruptJobException {
//
//         }
//     }
//
//     @RestController
//     @RequestMapping("/quartz")
//     public static class AA {
//
//         @Resource
//         private Scheduler scheduler;
//
//         @GetMapping
//         public void aaa() throws Exception {
//             JobDetail jobDetail = JobBuilder.newJob(TestInterruptableJob.class)
//                     .withIdentity("TI", "G")
//                     .build();
//             Trigger trigger = TriggerBuilder.newTrigger()
//                     .withIdentity("TI", "G")
//                     // .forJob(jobDetail)
//                     .startNow()
//                     .withSchedule(SimpleScheduleBuilder.simpleSchedule()
//                             .repeatForever().withIntervalInSeconds(1))
//                     .build();
//             // scheduler.scheduleJob(jobDetail, trigger);
//             scheduler.deleteJob(new JobKey("TI", "G"));
//         }
//     }
//
// }
