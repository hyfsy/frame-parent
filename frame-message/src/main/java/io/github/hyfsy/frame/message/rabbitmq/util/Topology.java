
package io.github.hyfsy.frame.message.rabbitmq.util;

import java.util.List;

import org.springframework.amqp.core.Declarable;
import org.springframework.amqp.core.Exchange;

public class Topology extends TopologySpec<Topology> {

    private Topology(Exchange rootExchange) {
        super(rootExchange.getName(), true);
    }

    public static Topology create(Exchange rootExchange) {
        return new Topology(rootExchange);
    }

    @Override
    public List<Declarable> link() {
        return super.link();
    }

    @Override
    public List<Declarable> link(LinkListener linkListener) {
        return super.link(linkListener);
    }
}
