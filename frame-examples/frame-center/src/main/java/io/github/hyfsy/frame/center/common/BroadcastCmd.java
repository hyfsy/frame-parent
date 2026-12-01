
package io.github.hyfsy.frame.center.common;

import io.github.hyfsy.frame.api.model.Command;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author hyf
 * @since 1.0.0
 */
@Data
public class BroadcastCmd extends Command {

    /**
     * 广播客户端所在集群的唯一标识，如nacos服务器标识
     */
    @NotNull
    private String clusterIdentifier;
    /**
     * 广播客户端集群内服务的唯一标识
     */
    @NotNull
    private String serviceIdentifier;
    /**
     * 广播客户端集群内服务实例的唯一标识
     */
    @NotNull
    private String instanceIdentifier;
    /**
     * 广播路由 {@link CallTopology}
     */
    @NotNull
    private Integer callTopology;
    /**
     * 没有指定，默认所有服务
     */
    private String serviceId;
    @NotNull
    private String uri;
    @NotNull
    private String method;
    private Map<String, List<String>> headers;
    private String body;

    public Map<String, List<String>> getHeaders() {
        if (this.headers == null) {
            this.headers = new HashMap<>();
        }
        return headers;
    }

}
