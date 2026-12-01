
package io.github.hyfsy.frame.message.rabbitmq.util;

import java.util.List;

import org.springframework.amqp.core.Declarable;
import org.springframework.amqp.core.Exchange;

public class PathTopology extends TopologySpec.PathTopologySpec<PathTopology> {

    private PathTopology(Exchange rootExchange) {
        super(null, rootExchange.getName(), true);
    }

    public static PathTopology create(Exchange rootExchange) {
        return new PathTopology(rootExchange);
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
