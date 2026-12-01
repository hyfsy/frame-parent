package io.github.hyfsy.frame.core.route.job.experimental;

public class JobExecutionContext {

    private String type;
    private Object target;
    private String parameters;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Object getTarget() {
        return target;
    }

    public void setTarget(Object target) {
        this.target = target;
    }

    public String getParameters() {
        return parameters;
    }

    public void setParameters(String parameters) {
        this.parameters = parameters;
    }

    public static JobContextBuilder newBuilder() {
        return new JobContextBuilder();
    }

    public static JobContextBuilder newBuilder(JobExecutionContext context) {
        return new JobContextBuilder(context);
    }

    public static final class JobContextBuilder {
        private JobExecutionContext context = new JobExecutionContext();

        private JobContextBuilder() {
        }

        private JobContextBuilder(JobExecutionContext context) {
            this.context = context;
        }

        public JobContextBuilder setType(String type) {
            this.context.type = type;
            return this;
        }

        public JobContextBuilder setTarget(Object target) {
            this.context.target = target;
            return this;
        }

        public JobContextBuilder setParameters(String parameters) {
            this.context.parameters = parameters;
            return this;
        }

        public JobExecutionContext build() {
            return context;
        }
    }
}
