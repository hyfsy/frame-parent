
package io.github.hyfsy.frame.center.common;

/**
 * @author hyf
 * @since 1.0.0
 */
public class CallTopology {

    public static final int INSTANCE = 0;
    public static final int CLUSTER = 1;
    public static final int EXCLUDE_SELF = 2;
    public static final int EXCLUDE_SELF_CLUSTER = 3;

    private int topology;

    public static CallTopology builder() {
        return new CallTopology();
    }

    public static CallTopology builder(int topology) {
        return new CallTopology(topology);
    }

    private CallTopology() {
    }

    private CallTopology(int topology) {
        this.topology = topology;
    }

    public CallTopology instanceOne() {
        return updateX(INSTANCE, 1);
    }

    public CallTopology instanceAll() {
        return updateX(INSTANCE, 0);
    }

    public boolean isInstanceOne() {
        return isX(INSTANCE, 1);
    }

    public boolean isInstanceAll() {
        return isX(INSTANCE, 0);
    }

    public CallTopology clusterOne() {
        return updateX(CLUSTER, 1);
    }

    public CallTopology clusterAll() {
        return updateX(CLUSTER, 0);
    }

    public boolean isClusterOne() {
        return isX(CLUSTER, 1);
    }

    public boolean isClusterAll() {
        return isX(CLUSTER, 0);
    }

    public CallTopology excludeSelfInstance() {
        return updateX(EXCLUDE_SELF, 1);
    }

    public CallTopology includeSelfInstance() {
        return updateX(EXCLUDE_SELF, 0);
    }

    public boolean isExcludeSelfInstance() {
        return isX(EXCLUDE_SELF, 1);
    }

    public boolean isIncludeSelfInstance() {
        return isX(EXCLUDE_SELF, 0);
    }

    public CallTopology excludeSelfCluster() {
        return updateX(EXCLUDE_SELF_CLUSTER, 1);
    }

    public CallTopology includeSelfCluster() {
        return updateX(EXCLUDE_SELF_CLUSTER, 0);
    }

    public boolean isExcludeSelfCluster() {
        return isX(EXCLUDE_SELF_CLUSTER, 1);
    }

    public boolean isIncludeSelfCluster() {
        return isX(EXCLUDE_SELF_CLUSTER, 0);
    }

    private boolean isX(int x, int one) {
        if (one == 1) {
            return (topology & (1 << x)) == (1 << x);
        } else if (one == 0) {
            return (topology & (1 << x)) == 0;
        }
        throw new IllegalArgumentException("must be 0 or 1");
    }

    private CallTopology updateX(int x, int one) {
        if (one == 1) {
            topology |= 1 << x;
        } else if (one == 0) {
            topology &= ~(1 << x);
        } else {
            throw new IllegalArgumentException("must be 0 or 1");
        }
        return this;
    }

    public int build() {
        return topology;
    }

}
