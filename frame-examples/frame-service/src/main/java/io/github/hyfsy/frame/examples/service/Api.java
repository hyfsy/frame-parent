
package io.github.hyfsy.frame.examples.service;

import javax.annotation.Resource;

import io.github.hyfsy.frame.examples.service.feign.FeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import io.github.hyfsy.frame.api.RequestParamBody;
import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.core.route.RouteContext;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.util.ApplicationContextUtil;

/**
 * curl -H X-R-D:{\"tag\":\"hyf\"} http://localhost:8080/send/1
 */
@RestController
@RequestMapping("/send")
public class Api {

    // @Autowired
    // private RocketMQProperties properties;
    //
    // @Autowired
    // private RocketMQTemplate rocketMQTemplate;

    @Autowired
    private ApplicationContext context;

    @Autowired
    private MessageService messageService;

    @SpringApplicationName
    private String app;

    // @GetMapping("/0")
    // public void s0() {
    // String destination = app + ":t0"; // :tag
    // Mess obj = new Mess(0, "z0");
    // Message<Mess> message = MessageBuilder.withPayload(obj).setHeader("test", 1).build();
    // // rocketMQTemplate.sendMessageInTransaction(destination, message, 1);
    // rocketMQTemplate.syncSend(destination, message);
    // }

    @GetMapping("/tx")
    public void sTx() {
        try {
            messageService.addUser(3, "tx");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // @Autowired
    // private MQClient mqClient;

    // @GetMapping("/1")
    // public void s1() {
    // Mess obj = new Mess(1, "zs1");
    // mqClient.send("t1", obj);
    // }
    //
    // @GetMapping("/2")
    // public void s2() {
    // CustomMessageListener2.Msg2 obj = new CustomMessageListener2.Msg2(2, "zs2");
    // mqClient.send("t2", obj);
    // }
    //
    // @GetMapping("/3")
    // public void s3() {
    // CustomMessageListener3.Msg3 obj = new CustomMessageListener3.Msg3(3, "zs3");
    // mqClient.send("t3", obj);
    // }
    //
    // @GetMapping("/4")
    // public void s4() {
    // CustomMessageListener3.Msg4 obj = new CustomMessageListener3.Msg4(4, "zs4");
    // Mess message = mqClient.invoke("t4", obj, Mess.class);
    // System.out.println("return message: " + message.getId() + " - " + message.getName());
    // }
    //
    // @GetMapping("/5")
    // public void s5() {
    // CustomMessageListener3.Msg3 obj = new CustomMessageListener3.Msg3(5, "zs5");
    // mqClient.sendOrder("t3", obj, "1");
    // System.out.println("sendOrder");
    // Future<?> future = mqClient.sendAsync("t3", obj);
    // System.out.println("sendAsync");
    // try {
    // Object o = future.get();
    // } catch (InterruptedException e) {
    // e.printStackTrace();
    // } catch (ExecutionException e) {
    // e.printStackTrace();
    // }
    // mqClient.sendDelay("t3", obj, Duration.ofSeconds(5));
    // System.out.println("sendDelay");
    // mqClient.sendBatch("t3", Arrays.asList(obj, obj));
    // System.out.println("sendBatch");
    // Future<?> future1 = mqClient.sendBatchAsync("t3", Arrays.asList(obj, obj));
    // System.out.println("sendBatchAsync");
    // try {
    // Object o = future1.get();
    // } catch (InterruptedException e) {
    // e.printStackTrace();
    // } catch (ExecutionException e) {
    // e.printStackTrace();
    // }
    // }
    //
    // @GetMapping("/6")
    // public void s6() throws Exception {
    // CustomMessageListener3.Msg5 obj = new CustomMessageListener3.Msg5(5, "zs5");
    // String s = new ObjectMapper().writeValueAsString(obj);
    // mqClient.send("t6", s);
    // }

    @Autowired(required = false)
    private FeignClient feignClient;

    @Autowired
    private RestTemplate restTemplate;

    // entry
    // curl http://localhost:8081/send/feign
    // service
    // curl -H "X-R-D: {\"tag\":\"hyf1\"}" http://localhost:8080/send/feign
    @GetMapping("/feign")
    public void feign() throws Exception {
        ServiceMetadata serviceMetadata = ApplicationContextUtil.getBean(ServiceMetadata.class);
        serviceMetadata.getMetadataMap().forEach((k, v) -> System.out.println(k + " = " + v));
        // feignClient.send1();
        feignClient.feignSend();
        // ResponseEntity<String> response =
        // restTemplate.getForEntity("http://demo-service/send/feign/send", String.class);

    }

    @GetMapping("/feign/send")
    public void feignSend() {
        System.out.println("/feign/send1 -> target [" + RouteContext.get().getRouteData() + "]");
    }

    @Resource
    private DiscoveryClient discoveryClient;

    @GetMapping("/d")
    public void d() {
        System.out.println(discoveryClient.getInstances("demo-service"));
    }

    @GetMapping("/sleep")
    public void sleep() throws InterruptedException {
        // Thread.sleep(10000000L);
    }

    @RequestMapping("/feign/sendParam")
    public void testFeign(@RequestParamBody FeignClient.ChildClass childClass) {
        if (childClass.getI() == null) {
            System.out.println("go feign");
            childClass.setI(1);
            feignClient.feignSendParam(childClass);
        } else {
            System.out.println("success");
        }
    }

    // @Autowired(required = false)
    // private RocketMQGovernanceProperties rocketMQGovernanceProperties;
    //
    // @GetMapping("/refresh")
    // public void refresh() throws Exception {
    // System.out.println(rocketMQGovernanceProperties.isEnabled());
    // }
}
