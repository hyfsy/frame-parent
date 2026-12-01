## 消息



[TOC]





> 该模块兼容rocketMQ原生使用方式外，还额外支持一些扩展的自定义实现

## 1. RocketMQ

### 1.1. 配置

引入依赖：
```xml
<dependency>
    <groupId>org.apache.rocketmq</groupId>
    <artifactId>rocketmq-spring-boot-starter</artifactId>
    <version>2.2.3</version>
</dependency>
<dependency>
    <groupId>io.github.hyfsy</groupId>
    <artifactId>frame-message</artifactId>
</dependency>
```

application.yaml
```yaml
rocketmq:
  name-server: "localhost:9876"
  producer:
    group: ${spring.application.name}
    namespace: frame
  consumer:
    group: ${spring.application.name}
    namespace: frame
```



### 1.2. 生产者端

```java
@RestController
@RequestMapping("/send")
public class Api {

    @Autowired
    private MQClient mqClient;

    @GetMapping("/1")
    public void s1() {

        Mess obj = new Mess(1, "zs1");

        // common
        mqClient.send("t1", obj);
        // async
        Future<?> future = mqClient.sendAsync("t3", obj);
        // relply
        Mess message = mqClient.invoke("t4", obj, Mess.class);
        // order
        mqClient.sendOrder("t3", obj, "1");
        // delay
        mqClient.sendDelay("t3", obj, Duration.ofSeconds(5));
        // batch
        mqClient.sendBatch("t3", Arrays.asList(obj, obj));
        // batchAsync
        Future<?> future1 = mqClient.sendBatchAsync("t3", Arrays.asList(obj, obj));

        // sendTransaction 事务方法RocketMQ情况仅用于系统调用，不适用于用户

    }
}
```





### 1.3. 消费者端



1、原生方式：

```java
@Component
@RocketMQMessageListener(consumerGroup = "customConsumerGroup", topic = "${spring.application.name}",
    selectorExpression = "t0")
public class CustomMessageListener implements RocketMQListener<Mess> {
    @Override
    public void onMessage(Mess message) {
        System.out.println("receive message: " + message.getId() + " - " + message.getName());
    }
}
```



2、自定义注解+原生接口：

> 自定义注解主要简化了rocketmq的一些配置，consumerGroup自动生成，无需用户关心，额外提供了方法监听

```java
@Component
@MessageListener(topic = "${spring.application.name}", type = "t1||t11")
public class CustomMessageListener1 implements RocketMQListener<Mess> {
    @Override
    public void onMessage(Mess message) {
        System.out.println("receive message: " + message.getId() + " - " + message.getName());
    }
}
```



3、自定义注解+自定义接口：

```java
@Component
@MessageListener(topic = "${spring.application.name}", type = "t2||t22")
public class CustomMessageListener2 implements MQMessageListener<Mess> {
    @Override
    public void onMessage(Msg2 message) {
        System.out.println("receive message: " + message.getId() + " - " + message.getName());
    }
}
```

```java
@Component
@MessageListener(topic = "${spring.application.name}", type = "t20||t220")
public class CustomMessageListener2 implements MQReplyMessageListener<Mess> {
    @Override
    public Mess onMessage(Mess message) {
        System.out.println("receive message: " + message.getId() + " - " + message.getName());
        return new Mess(1, "zs");
    }
}
```



4、自定义方法监听器：

```java
@Component
public class CustomMessageListener3 {

    // 普通模式
    @MessageListener(topic = "${spring.application.name}", type = "t3")
    public void onMessage1(Msg3 message) {
        System.out.println("receive message: " + message.getId() + " - " + message.getName());
    }

    // reply模式
    @MessageListener(topic = "${spring.application.name}", type = "t4")
    public Mess onMessage2(Msg4 message) {
        System.out.println("receive message: " + message.getId() + " - " + message.getName());
        return new Mess(8236, "reply1");
    }

    // 批处理模式
    @MessageListener(topic = "${spring.application.name}", type = "t5")
    public void onMessage3(List<Msg3> messages) {
        for (Msg3 message : messages) {
            System.out.println("receive message: " + message.getId() + " - " + message.getName());
        }
    }

    // 其他消息类型模式
    @MessageListener(topic = "${spring.application.name}", type = "t6")
    public void onMessage4(String message) {
        System.out.println("receive message: " + message);
    }
}
```





### 1.4. 其他场景

#### 1.4.1. 事务消息



在需要事务的方法上添加注解 `@MessageTransactional` 即可，无侵入业务

> 注意：该消息事务功能不支持嵌套情况，因为RocketMQ类型的消息事务仅支持一个消息



业务逻辑：

```java
@Component
public class MessageService {

    @Autowired
    private UserMapper userMapper;

    @Transactional(rollbackFor = Exception.class)
    @MessageTransactional(processor = MessMessageTransactionProcessor.class)
    public void addUser(Integer id, String name) {

        userMapper.insert(new User(id, name));

        if (true) {
            throw new RuntimeException("add user failed");
        }
        System.out.println("add user success");

    }
}
```

事务消息处理器

```java
@Component
public class MessMessageTransactionProcessor implements MessageTransactionProcessor<Mess> {

    @Autowired
    private UserMapper userMapper;

    // 指定消息类型
    @Override
    public String type() {
        return "test"; // 消息类型
    }

    // 构建消息
    @Override
    public Mess createMessagePayload(Object[] args) { // 注解注释的方法参数
        return new Mess((int)args[0], (String)args[1]);
    }

    // 事务回查
    @Override
    public TransactionResolution checkLocalTransaction(Message<Mess> message) {
        int id = message.getPayload().getId();
        boolean exist = userMapper.find(id) != null;
        if (exist) {
            System.out.println("check add user success");
            return TransactionResolution.COMMIT;
        }
        System.out.println("check add user failed");
        return TransactionResolution.ROLLBACK;
    }
}
```



如果有需求需在业务代码中使用到事务消息的内容：

```java
Message<?> message = MessageTransaction.getTransaction().getMessage();
```



消息事务默认对业务的所有异常都进行回滚，如需针对特定异常不回滚：

```java
try {
    userMapper.insert(new User(id, name));
} catch (IOException ignored) {
	// 某些异常不回滚
}
```



事务模板使用

```java
@Component
public class MessageService {

    @Autowired
    MessageTransactionTemplate template;

    public void addUser(Integer id, String name) {

        // 消息事务环境下执行业务
        boolean success = template.execute("txName(methodName or businessName)", () -> {
            return userMapper.insert(new User(id, name));
        }, new MessMessageTransactionProcessor(), new Object[] {id, name});

        // check会后台自动执行，一般无需手动执行
        TransactionResolution resolution = template.check("txName(methodName or businessName)", new MessageBuilder()
            .setTopic("topic").setType("test").setPayload(new Mess(id, name)).setHeader("k", "v").build());

    }
}
```





#### 1.4.2. 最佳实践

> 参考了RocketMQ后自行总结的最佳实践

topic：服务名

type：即tag，消息的业务类型

consumerGroup：使用内置功能自动生成，无需业务一个个指定

producerGroup：服务名

broker端：配置 `enablePropertyFilter=true`









## 2. RabbitMQ

### 2.1. 配置

```yaml
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
    virtual-host: TEST
    # addresses: "amqp://guest:guest@localhost:5672/TEST"
    # 启用发布确认和返回功能，确保消息成功消费
    # 低版本confirm配置
    publisher-confirms: true
    # 高版本confirm配置
    # publisher-confirm-type: correlated
    publisher-returns: true
    # 启用模板的重试功能
    template:
      # exchange: ${spring.application.name}
      # mandatory: true
      retry:
        enabled: true
        initial-interval: 2000
        multiplier: 2
    # 启用监听器的重试功能
    listener:
      simple:
        retry:
          enabled: true
          initial-interval: 2000
          multiplier: 2
```



### 2.2. 拓扑结构



规范要求：

1. 服务内所有交换机或队列都需要关联到根交换机（可间接关联），根交换机可通过 `rootExchange` 名称注入

   > 根交换机默认名称为服务名，可通过 `frame.message.rabbitmq.root-exchange-name` 更改

2. 所有交换机或队列都通过 routingKey 的方式进行路由发送，客户端只会将消息发送至根交换机，具体发往那个交换机或队列，通过 routingKey 即 type 指定



```
            routingKey
rootExchange -(type)-> xxxQueue
			 -(type)-> xxxExchange
			 -(type)-> xxxExchange -(type.type2)-> xxxQueue
			 -(type)-> xxxExchange -(type.type2)-> xxxExchange
			 -(type)-> xxxExchange -(type.type2)-> xxxExchange -(type.type2.type3)-> xxxQueue
```



代码配置：

```java
@Configuration
public class TopologyConfiguration {

    // 低版本用 List<Declarable>
    @Bean
    public Declarables declarables(Exchange rootExchange) {

        Queue q1 = new Queue("q1");
        Binding b1 = BindingBuilder.bind(q1).to(rootExchange).with(q1.getName()).noargs();

        Exchange e2 = new TopicExchange("e2.#");
        Binding b2 = BindingBuilder.bind(e2).to(rootExchange).with(e2.getName()).noargs();

        Exchange e3 = new TopicExchange("e3.#");
        Queue q3 = new Queue("e3.q3");
        Binding b3_1 = BindingBuilder.bind(e3).to(rootExchange).with(e3.getName()).noargs();
        Binding b3_2 = BindingBuilder.bind(q3).to(e3).with(q3.getName()).noargs();

        Exchange e4_1 = new TopicExchange("e4_1.#");
        Exchange e4_2 = new TopicExchange("e4_1.e4_2.#");
        Binding b4_1 = BindingBuilder.bind(e4_1).to(rootExchange).with(e4_1.getName()).noargs();
        Binding b4_2 = BindingBuilder.bind(e4_2).to(e4_1).with(e4_2.getName()).noargs();

        Exchange e5_1 = new TopicExchange("e5_1.#");
        Exchange e5_2 = new TopicExchange("e5_1.e5_2.#");
        Queue q5 = new Queue("e5_1.e5_2.q5");
        Binding b5_1 = BindingBuilder.bind(e5_1).to(rootExchange).with(e5_1.getName()).noargs();
        Binding b5_2 = BindingBuilder.bind(e5_2).to(e5_1).with(e5_2.getName()).noargs();
        Binding b5_3 = BindingBuilder.bind(q5).to(e5_2).with(q5.getName()).noargs();

        return new Declarables(q1, b1, e2, b2, e3, q3, b3_1, b3_2, e4_1, e4_2, b4_1, b4_2, e5_1, e5_2, q5, b5_1, b5_2,
            b5_3);
    }
}
```



发送：

```java
mqClient.send("e5_1.e5_2.q5", message);
```

接收：

```java
@MessageListener(type = "e5_1.e5_2.q5")
```



各种模式拓扑配置见：[各种模式拓扑配置](#143-各种模式拓扑配置)





### 2.3. 生产者端

```java
@RestController
@RequestMapping("/send")
public class Api {

    @Autowired
    private MQClient mqClient;

    @GetMapping("/1")
    public void s1() {

        Mess obj = new Mess(1, "zs1");

        // common
        mqClient.send("t1", obj);
        // async
        Future<?> future = mqClient.sendAsync("t3", obj);
        // relply
        Mess message = mqClient.invoke("t4", obj, Mess.class);
        // delay
        mqClient.sendDelay("t3", obj, Duration.ofSeconds(5));
        // order不支持
        mqClient.sendOrder("t3", obj, "1");
        // batch不支持
        mqClient.sendBatch("t3", Arrays.asList(obj, obj));
        // batchAsync不支持
        Future<?> future1 = mqClient.sendBatchAsync("t3", Arrays.asList(obj, obj));

        // sendTransaction 事务添加@Transactional注解自动生效，无需调用

    }
}
```





### 2.4. 消费者端

1、原生方式：

```java
@Component
public static class Listeners {

    @RabbitListener(queues = "t1")
    public void t1(Message message) {
        System.out.println("receive message: " + message);
    }

}
```



2、自定义注解：

```java
@Component
public static class Listeners {

    @MessageListener(type = "t1")
    public void t1(Message message) {
        System.out.println("receive message: " + message);
    }

}
```



3、自定义接口：

```java
@Component
@MessageListener(type = "t1")
public class CustomMessageListener2 implements MQMessageListener<Mess> {
    @Override
    public void onMessage(Msg2 message) {
        System.out.println("receive message: " + message);
    }
}
```

```java
@Component
@MessageListener(type = "t1")
public class CustomMessageListener2 implements MQReplyMessageListener<Mess> {
    @Override
    public Mess onMessage(Mess message) {
        System.out.println("receive message: " + message);
        return new Mess(1, "zs");
    }
}
```



4、自定义方法监听器：

```java
@Component
public class CustomMessageListener3 {

    // 普通模式
    @MessageListener(type = "t1")
    public void onMessage1(Msg3 message) {
        System.out.println("receive message: " + message);
    }

    // reply模式
    @MessageListener(type = "t2")
    public Mess onMessage2(Msg4 message) {
        System.out.println("receive message: " + message);
        return new Mess(8236, "reply1");
    }

    // 批处理模式-不支持
    @MessageListener(type = "t3")
    public void onMessage3(List<Msg3> messages) {
        for (Msg3 message : messages) {
        	System.out.println("receive message: " + message);
        }
    }

    // 其他消息类型模式
    @MessageListener(type = "t4")
    public void onMessage4(String message) {
        System.out.println("receive message: " + message);
    }
}
```



5、消费端支持的消息类型

- org.springframework.amqp.core.Message
- org.springframework.messaging.Message
- io.github.hyfsy.frame.message.Message
- xxx.POJO
- String
- byte[]
- ......





### 1.4. 其他场景

#### 1.4.1. 事务消息

在需要事务的方法添加 `@Transactional` 注解，目前仅支持数据库的事务消息

```java
@Component
public class MessageService {

    @Resource
    private MQClient mqClient;

    @Transactional(rollbackFor = Exception.class)
    public void addUser(Integer id, String name) {
        
        // do business

        mqClient.send("t1", new Payload.Msg1(id, name));

    }
}
```



#### 1.4.2. 延迟消息

延迟功能默认使用 RabbitMQ 内置的功能，此功能存在问题：后一个消息时间到了，而前一个消息还在处理，则后一个消息会等待，导致连锁延迟

社区提供了一款延迟插件 **rabbitmq_delayed_message_exchange** 解决这个问题，[插件下载点击此处](https://www.rabbitmq.com/community-plugins)

安装后，服务指定配置即可启用

```properties
frame.message.rabbitmq.delayed-plugin-enabled=true
```



#### 1.4.3. 各种模式拓扑配置

**工作模式**

```java
@Configuration
public static class TopologyConfiguration_work {
    // 工作模式
    @Bean
    public Declarables declarables_work(Exchange rootExchange) {
        Queue q1 = new Queue("q1"); // 不推荐此模式
        Binding b1 = BindingBuilder.bind(q1).to(rootExchange).with(q1.getName()).noargs();
        return new Declarables(q1, b1);
    }

    @MessageListener(type = "q1")
    public void handle(String message) {
        System.out.println("work receive message: " + message);
    }
}

mqClient.send("q1", message);
```



**发布订阅模式**

```java
@Configuration
public static class TopologyConfiguration_publish_subscribe {
    // 发布订阅模式
    @Bean
    public Declarables declarables_publish_subscribe(Exchange rootExchange) {
        Exchange e1 = new FanoutExchange("e1.#");
        Queue q1 = new Queue("e1.q1"); // 队列推荐消费者端自行指定，队列的routingKey无需指定
        Queue q2 = new Queue("e1.q2");
        Binding b1 = BindingBuilder.bind(e1).to(rootExchange).with(e1.getName()).noargs();
        Binding b2 = BindingBuilder.bind(q1).to(e1).with(e1.getName()).noargs();
        Binding b3 = BindingBuilder.bind(q2).to(e1).with(e1.getName()).noargs();
        return new Declarables(e1, q1, q2, b1, b2, b3);
    }

    @MessageListener(type = "e1.q1")
    public void handle1(String message) {
        System.out.println("publish_subscribe1 receive message: " + message);
    }

    @MessageListener(type = "e1.q2")
    public void handle2(String message) {
        System.out.println("publish_subscribe2 receive message: " + message);
    }
}

mqClient.send("e1.a", message);
mqClient.send("e1.a.b", message);
```



**路由模式**

```java
@Configuration
public static class TopologyConfiguration_routing {
    // 路由模式
    @Bean
    public Declarables declarables_routing(Exchange rootExchange) {
        Exchange e1 = new DirectExchange("e1.#");
        Queue q1 = new Queue("e1.q1"); // 队列推荐消费者端自行指定，队列的routingKey要有交换机前缀
        Queue q2 = new Queue("e1.q2");
        Binding b1 = BindingBuilder.bind(e1).to(rootExchange).with(e1.getName()).noargs();
        Binding b2 = BindingBuilder.bind(q1).to(e1).with(q1.getName()).noargs();
        Binding b3 = BindingBuilder.bind(q2).to(e1).with(q2.getName()).noargs();
        return new Declarables(e1, q1, q2, b1, b2, b3);
    }

    @MessageListener(type = "e1.q1")
    public void handle1(String message) {
        System.out.println("routing1 receive message: " + message);
    }

    @MessageListener(type = "e1.q2")
    public void handle2(String message) {
        System.out.println("routing2 receive message: " + message);
    }
}

mqClient.send("e1.q1", message);
mqClient.send("e1.q2", message);
```



**主题模式**

```java
@Configuration
public static class TopologyConfiguration_topic {
    // 主题模式
    @Bean
    public Declarables declarables_topic(Exchange rootExchange) {
        Exchange e1 = new TopicExchange("e1.#");
        Queue q1 = new Queue("e1.t1.q1"); // 队列推荐消费者端自行指定，队列的routingKey要有交换机前缀
        Queue q2 = new Queue("e1.q2.t1.t2.t3");
        Binding b1 = BindingBuilder.bind(e1).to(rootExchange).with(e1.getName()).noargs();
        Binding b2 = BindingBuilder.bind(q1).to(e1).with("e1.#.q1").noargs();
        Binding b3 = BindingBuilder.bind(q2).to(e1).with("e1.q2.#").noargs();
        return new Declarables(e1, q1, q2, b1, b2, b3);
    }

    @MessageListener(type = "e1.t1.q1")
    public void handle1(String message) {
        System.out.println("topic1 receive message: " + message);
    }

    @MessageListener(type = "e1.q2.t1.t2.t3")
    public void handle2(String message) {
        System.out.println("topic2 receive message: " + message);
    }
}

mqClient.send("e1.t1.q1", message);
mqClient.send("e1.q2.q1", message);
```





## 3. 扩展

### 3.1. 消息拦截

可在 `MQClient` 消息发送的前中后进行自定义的逻辑

```java
public class CustomMessageInterceptor implements MessageInterceptor {

    @Override
    public void beforeIntercept(String type, Object payload) {
    }

    @Override
    public void intercept(MessageBuilder builder) {
    }

    @Override
    public void afterIntercept(Message<?> message) {
    }
}
```













