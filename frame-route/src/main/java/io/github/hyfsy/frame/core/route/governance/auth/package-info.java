/**
 * 将运行时白屏化能力抽象为如下规则：WhiteScreenRule = Target + Action
 *
 * <p>
 * Target:（针对怎样的流量）
 *
 * ResourceTarget: 目标接口，支持Web、Rpc、SQL 以及任意的自定义方法
 *
 * WorkloadTarget: 目标实例，可以选择所有机器或指定机器 IP
 *
 * TrafficCondition: 是否仅针对异常、慢调用、全链路灰度标签
 *
 * Action:（针对匹配流量的行为）
 *
 * 相关上下文诊断信息的收集，参数、返回值、线程上下文、Target对象、类加载器信息等
 *
 * 后续链路是否日志打印
 *
 * 进行限流降级
 *
 * 指定流量进行打标染色（规划中）
 * 
 * 基于上述规则的模型结合动态 Enhance 能力的日志治理
 */

/**
 * 在我们设计灰度系统的过程中，我们需要考虑如何对我们的灰度流量进行打标，有些时候在入口应用、微服务接口处可能难以找到合适的流量特征（参数、headers 等携带的具备业务语义的标识），在这样的场景下我们如何快捷地对我们的流量进行打标。
 */

/**
 * 动态打标
 */
package io.github.hyfsy.frame.core.route.governance.auth;