
package io.github.hyfsy.frame.message.rabbitmq.util;

import java.util.List;

import org.springframework.amqp.core.Declarable;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.TopicExchange;

public class TopologyTest {

    public static void main(String[] args) {
        main0(args);
        main1(args);
        main2(args);
        main3(args);
    }

    public static void main0(String[] args) {
        Exchange rootExchange = new TopicExchange("ROOT");
        Topology topology = Topology.create(rootExchange);
        List<Declarable> link = topology.linkTopicExchange("ROOT.trail.exchange", e -> {
            e.linkQueue("ROOT.trail.exchange.queue");
        }).link();

        System.out.println();
    }

    public static void main1(String[] args) {
        Exchange rootExchange = new TopicExchange("ROOT");
        Topology topology = Topology.create(rootExchange);
        TopologySpec.PrettyPrintLinkListener prettyPrintLinkListener = new TopologySpec.PrettyPrintLinkListener();
        List<Declarable> link = topology.linkCustomExchange("trail", "topic", e -> {
            e.linkCustomExchange("trail.a", "topic", e1 -> {
                e1.linkQueue("trial.a.q");
            }).linkCustomExchange("trail.b", "topic", e2 -> {
                e2.linkCustomExchange("trail.b.a", "topic").linkQueue("trail.b.q");
                // e2.bindBuilder(TopologySpec.ExchangeBindingSupplier.create((d, s) -> d.getName()).argument("aaa",
                // "bbb"));
            });
        }).linkQueue("q1", queueSpec -> {
        }).link(prettyPrintLinkListener);

        prettyPrintLinkListener.print();

        System.out.println();
    }

    public static void main2(String[] args) {
        Exchange rootExchange = new TopicExchange("ROOT");
        List<Declarable> link = PathTopology.create(rootExchange).linkTopicExchange("ROOT.trail.exchange", e -> {
            e.linkQueue("ROOT.trail.exchange.queue");
        }).link();

        System.out.println();
    }

    public static void main3(String[] args) {
        Exchange rootExchange = new TopicExchange("ROOT");
        PathTopology pathTopology = PathTopology.create(rootExchange);
        TopologySpec.PrettyPrintLinkListener prettyPrintLinkListener = new TopologySpec.PrettyPrintLinkListener();
        List<Declarable> link = pathTopology.linkCustomExchange("trail", "topic", e -> {
            e.linkCustomExchange("a", "topic", e1 -> {
                e1.linkQueue("q");
            }).linkCustomExchange("b", "topic", e2 -> {
                e2.linkCustomExchange("a", "topic").linkQueue("q");
            });
        }).linkQueue("q1", queueSpec -> {
        }).link(prettyPrintLinkListener);

        prettyPrintLinkListener.print();

        System.out.println();
    }

}
