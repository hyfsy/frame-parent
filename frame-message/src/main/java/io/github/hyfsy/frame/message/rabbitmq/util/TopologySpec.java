
package io.github.hyfsy.frame.message.rabbitmq.util;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import org.springframework.amqp.core.*;
import org.springframework.util.StringUtils;

public abstract class TopologySpec<T> {

    protected final String name;
    protected final boolean root;
    protected final List<ExchangeSpec> exchangeSpecs = new ArrayList<>();
    protected final List<QueueSpec> queueSpecs = new ArrayList<>();

    public TopologySpec(String name, boolean root) {
        this.name = name;
        this.root = root;
    }

    public T linkDirectExchange(String name) {
        return linkCustomExchange(name, ExchangeTypes.DIRECT, s -> {
        });
    }

    public T linkDirectExchange(String name, Consumer<ExchangeSpec> exchangeSpecConsumer) {
        return linkCustomExchange(name, ExchangeTypes.DIRECT, exchangeSpecConsumer);
    }

    public T linkFanoutExchange(String name) {
        return linkCustomExchange(name, ExchangeTypes.FANOUT, s -> {
        });
    }

    public T linkFanoutExchange(String name, Consumer<ExchangeSpec> exchangeSpecConsumer) {
        return linkCustomExchange(name, ExchangeTypes.FANOUT, exchangeSpecConsumer);
    }

    public T linkHeadersExchange(String name) {
        return linkCustomExchange(name, ExchangeTypes.HEADERS, s -> {
        });
    }

    public T linkHeadersExchange(String name, Consumer<ExchangeSpec> exchangeSpecConsumer) {
        return linkCustomExchange(name, ExchangeTypes.HEADERS, exchangeSpecConsumer);
    }

    public T linkTopicExchange(String name) {
        return linkCustomExchange(name, ExchangeTypes.TOPIC, s -> {
        });
    }

    public T linkTopicExchange(String name, Consumer<ExchangeSpec> exchangeSpecConsumer) {
        return linkCustomExchange(name, ExchangeTypes.TOPIC, exchangeSpecConsumer);
    }

    public T linkCustomExchange(String name, String type) {
        return linkCustomExchange(name, type, s -> {
        });
    }

    public T linkCustomExchange(String name, String type, Consumer<ExchangeSpec> exchangeSpecConsumer) {
        ExchangeSpec exchangeSpec = new ExchangeSpec(name, type);
        exchangeSpecConsumer.accept(exchangeSpec);
        exchangeSpecs.add(exchangeSpec);
        return (T)this;
    }

    public T linkQueue(String name) {
        return linkQueue(name, true, s -> {
        });
    }

    public T linkQueue(String name, boolean durable) {
        return linkQueue(name, durable, s -> {
        });
    }

    public T linkQueue(String name, Consumer<QueueSpec> queueSpecConsumer) {
        return linkQueue(name, true, queueSpecConsumer);
    }

    public T linkQueue(String name, boolean durable, Consumer<QueueSpec> queueSpecConsumer) {
        QueueSpec queueSpec = new QueueSpec(name, durable);
        queueSpecConsumer.accept(queueSpec);
        queueSpecs.add(queueSpec);
        return (T)this;
    }

    /* default */ List<Declarable> link() {
        return link(new DefaultLinkListener());
    }

    /* default */ List<Declarable> link(LinkListener linkListener) {
        linkListener.onLinkStart(name, root);
        List<Declarable> linkEndpoints = new ArrayList<>();
        Exchange currentExchange = new TopicExchange(name); // 仅用于获取名称，此处可直接固定Topic
        for (ExchangeSpec exchangeSpec : exchangeSpecs) {
            Exchange childExchange = exchangeSpec.builder().build();
            Binding binding = exchangeSpec.bindBuild(childExchange, currentExchange);
            linkEndpoints.add(childExchange);
            linkEndpoints.add(binding);
            linkListener.onExchangeLink(childExchange, currentExchange, binding);
            linkEndpoints.addAll(exchangeSpec.link(linkListener));
        }
        for (QueueSpec queueSpec : queueSpecs) {
            Queue queue = queueSpec.builder().build();
            Binding binding = queueSpec.bindBuild(queue, currentExchange);
            linkEndpoints.add(queue);
            linkEndpoints.add(binding);
            linkListener.onQueueLink(queue, currentExchange, binding);
        }
        linkListener.onLinkEnd(name, root);
        return linkEndpoints;
    }

    public interface LinkListener {
        void onLinkStart(String name, boolean root);

        void onExchangeLink(Exchange destination, Exchange source, Binding binding);

        void onQueueLink(Queue destination, Exchange source, Binding binding);

        void onLinkEnd(String name, boolean root);
    }

    private static class DefaultLinkListener implements LinkListener {
        @Override
        public void onLinkStart(String name, boolean root) {

        }

        @Override
        public void onExchangeLink(Exchange destination, Exchange source, Binding binding) {

        }

        @Override
        public void onQueueLink(Queue destination, Exchange source, Binding binding) {

        }

        @Override
        public void onLinkEnd(String name, boolean root) {

        }
    }

    public static class PrettyPrintLinkListener implements LinkListener {

        private final StringBuilder sb = new StringBuilder();
        private int hierarchy = -1;

        @Override
        public void onLinkStart(String name, boolean root) {
            if (root) {
                appendIndent().append(name);
            }
            hierarchy += 1;
        }

        @Override
        public void onExchangeLink(Exchange destination, Exchange source, Binding binding) {
            appendNewRow().appendIndent().appendRouting(binding.getRoutingKey(), binding.getDestination());
        }

        @Override
        public void onQueueLink(Queue destination, Exchange source, Binding binding) {
            appendNewRow().appendIndent().appendRouting(binding.getRoutingKey(), binding.getDestination());
        }

        @Override
        public void onLinkEnd(String name, boolean root) {
            hierarchy -= 1;
        }

        private PrettyPrintLinkListener appendNewRow() {
            return append("\n");
        }

        private PrettyPrintLinkListener appendIndent() {
            for (int i = 0; i < hierarchy; i++) {
                append("    ");
            }
            return this;
        }

        private PrettyPrintLinkListener appendRouting(String routingKey, String destination) {
            return append(" -(").append(routingKey).append(")-> ").append(destination);
        }

        private PrettyPrintLinkListener append(String s) {
            sb.append(s);
            return this;
        }

        public void print() {
            print(System.out);
        }

        public void print(PrintStream ps) {
            ps.println(sb);
        }
    }

    public static class ExchangeSpec extends TopologySpec<ExchangeSpec> {

        private final ExchangeBuilder builder;
        private BindingSupplier<Exchange, Exchange> bindBuilder = new EmbeddedExchangeBindingSupplier();

        public ExchangeSpec(String name, String type) {
            super(name, false);
            this.builder = new ExchangeBuilder(name, type);
        }

        public ExchangeBuilder builder() {
            return builder;
        }

        public ExchangeSpec bindBuilder(BindingSupplier<Exchange, Exchange> bindBuilder) {
            this.bindBuilder = bindBuilder;
            return this;
        }

        /* default */ BindingSupplier<Exchange, Exchange> bindBuilder() {
            return bindBuilder;
        }

        /* default */ Binding bindBuild(Exchange destination, Exchange source) {
            return bindBuilder.apply(destination, source);
        }
    }

    public static class QueueSpec {

        private final QueueBuilder builder;
        private BindingSupplier<Queue, Exchange> bindBuilder = new EmbeddedQueueBindingSupplier();

        public QueueSpec(String name, boolean durable) {
            if (durable) {
                this.builder = QueueBuilder.durable(name);
            } else {
                this.builder = QueueBuilder.nonDurable(name);
            }
        }

        public QueueBuilder builder() {
            return builder;
        }

        public QueueSpec bindBuilder(BindingSupplier<Queue, Exchange> bindBuilder) {
            this.bindBuilder = bindBuilder;
            return this;
        }

        /* default */ BindingSupplier<Queue, Exchange> bindBuilder() {
            return bindBuilder;
        }

        /* default */ Binding bindBuild(Queue destination, Exchange source) {
            return bindBuilder.apply(destination, source);
        }

    }

    public interface BindingSupplier<D, S> {
        Binding apply(D destination, S source);
    }

    private static class EmbeddedExchangeBindingSupplier implements BindingSupplier<Exchange, Exchange> {

        @Override
        public Binding apply(Exchange destination, Exchange source) {
            return BindingBuilder.bind(destination).to(source).with(destination.getName() + ".#").noargs();
        }
    }

    private static class EmbeddedQueueBindingSupplier implements BindingSupplier<Queue, Exchange> {

        @Override
        public Binding apply(Queue destination, Exchange source) {
            return BindingBuilder.bind(destination).to(source).with(destination.getName()).noargs();
        }
    }

    public static class ExchangeBindingSupplier implements BindingSupplier<Exchange, Exchange> {

        private final BiFunction<Exchange, Exchange, String> routingKeySupplier;
        private Map<String, Object> arguments;

        private ExchangeBindingSupplier(BiFunction<Exchange, Exchange, String> routingKeySupplier) {
            this.routingKeySupplier = routingKeySupplier;
        }

        public static ExchangeBindingSupplier create(BiFunction<Exchange, Exchange, String> routingKeySupplier) {
            return new ExchangeBindingSupplier(routingKeySupplier);
        }

        @Override
        public Binding apply(Exchange destination, Exchange source) {
            BindingBuilder.GenericArgumentsConfigurer configurer =
                BindingBuilder.bind(destination).to(source).with(routingKeySupplier.apply(destination, source));
            if (arguments == null) {
                return configurer.noargs();
            }
            return configurer.and(arguments);
        }

        public ExchangeBindingSupplier argument(String key, Object value) {
            if (arguments == null) {
                arguments = new HashMap<>();
            }
            arguments.put(key, value);
            return this;
        }
    }

    public static class QueueBindingSupplier implements BindingSupplier<Queue, Exchange> {

        private final BiFunction<Queue, Exchange, String> routingKeySupplier;
        private Map<String, Object> arguments;

        private QueueBindingSupplier(BiFunction<Queue, Exchange, String> routingKeySupplier) {
            this.routingKeySupplier = routingKeySupplier;
        }

        public static QueueBindingSupplier create(BiFunction<Queue, Exchange, String> routingKeySupplier) {
            return new QueueBindingSupplier(routingKeySupplier);
        }

        @Override
        public Binding apply(Queue destination, Exchange source) {
            BindingBuilder.GenericArgumentsConfigurer configurer =
                BindingBuilder.bind(destination).to(source).with(routingKeySupplier.apply(destination, source));
            if (arguments == null) {
                return configurer.noargs();
            }
            return configurer.and(arguments);
        }

        public QueueBindingSupplier argument(String key, Object value) {
            if (arguments == null) {
                arguments = new HashMap<>();
            }
            arguments.put(key, value);
            return this;
        }
    }

    /* default */ abstract static class PathTopologySpec<T> extends TopologySpec<T> {

        private final String path;

        public PathTopologySpec(String parent, String name, boolean root) {
            super(getName(parent, name), root);
            this.path = parent == null || parent.isEmpty() ? "" : this.name;
        }

        /* default */ static String getName(String parent, String name) {
            return !StringUtils.hasText(parent) ? name : !StringUtils.hasText(name) ? "" : parent + "." + name;
        }

        public T linkCustomExchange(String name, String type, Consumer<ExchangeSpec> exchangeSpecConsumer) {
            ExchangeSpec exchangeSpec = new PathExchangeSpec(this.path, name, type);
            exchangeSpecConsumer.accept(exchangeSpec);
            exchangeSpecs.add(exchangeSpec);
            return (T)this;
        }

        public T linkQueue(String name, boolean durable, Consumer<QueueSpec> queueSpecConsumer) {
            QueueSpec queueSpec = new PathQueueSpec(this.path, name, durable);
            queueSpecConsumer.accept(queueSpec);
            queueSpecs.add(queueSpec);
            return (T)this;
        }
    }

    public static class PathExchangeSpec extends ExchangeSpec {

        private final String path;

        public PathExchangeSpec(String parent, String name, String type) {
            super(PathTopologySpec.getName(parent, name), type);
            this.path = parent == null || parent.isEmpty() ? "" : this.name;
        }

        public ExchangeSpec linkCustomExchange(String name, String type, Consumer<ExchangeSpec> exchangeSpecConsumer) {
            ExchangeSpec exchangeSpec = new PathExchangeSpec(this.path, name, type);
            exchangeSpecConsumer.accept(exchangeSpec);
            exchangeSpecs.add(exchangeSpec);
            return this;
        }

        public ExchangeSpec linkQueue(String name, boolean durable, Consumer<QueueSpec> queueSpecConsumer) {
            QueueSpec queueSpec = new PathQueueSpec(this.path, name, durable);
            queueSpecConsumer.accept(queueSpec);
            queueSpecs.add(queueSpec);
            return this;
        }
    }

    public static class PathQueueSpec extends QueueSpec {
        public PathQueueSpec(String parent, String name, boolean durable) {
            super(PathTopologySpec.getName(parent, name), durable);
        }
    }
}
