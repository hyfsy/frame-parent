
多注册中心情况（迁移）
1、添加所有注册中心的启用配置为禁用
2、获取服务列表时，额外添加其他注册中心的拉取的服务实例列表（如 DynamicServerListLoadBalancer#getServerListImpl#getFilter），额外需判断源注册中心是否有效
3、CompositeDiscoveryClient/ReactiveCompositeDiscoveryClient修改获取服务和服务实例？
4、添加多注册中心启用开关
5、添加关闭原生注册中心的开关（用于所有服务实例都迁移到新注册中心的情况）
6、关于注册中心的HealthIndicator根据开关决定状态
7、注册中心客户端的心跳需要对应处理下（也可在心跳处更具开关决定是否关闭）
8、优雅关闭处需关闭对应的多注册中心


异常自动移除实例
1、指定异常才判断
2、拦截点在服务调用处，重试操作里
3、记录请求失败数、请求数、最后一次请求事件，发送摘除相关事件
4、被移除且达到恢复时间或很久未调用（定时，如窗口大小1s），则恢复
5、计算摘除阈值内的可摘除数量，对达到错误阈值的进行摘除
6、配置：摘除阈值、最小实例数、错误阈值（指定窗口，如1s内，窗口数最大10等）等
7、按钮，内存快照生成能力，及时生成异常实例的线上环境内存快照
https://help.aliyun.com/zh/atp/getting-started/preparations
https://github.com/aliyun/aliyun-atp-sdk
8、支持手动上下线（nacos已经支持）
