
package io.github.hyfsy.frame.center.common;

import lombok.Data;

/**
 * @author hyf
 * @since 1.0.0
 */
@Data
public class TopologyData {

    private int callTopology;
    private String clusterIdentifier;
    private String serviceIdentifier;
    private String instanceIdentifier;

    public TopologyData(int callTopology, String clusterIdentifier, String serviceIdentifier, String instanceIdentifier) {
        this.callTopology = callTopology;
        this.clusterIdentifier = clusterIdentifier;
        this.serviceIdentifier = serviceIdentifier;
        this.instanceIdentifier = instanceIdentifier;
    }
}
