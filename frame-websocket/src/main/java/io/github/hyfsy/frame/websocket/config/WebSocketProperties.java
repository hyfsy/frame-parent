
package io.github.hyfsy.frame.websocket.config;

import java.util.Collections;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.websocket.api.WebSocketConstants;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".websocket")
public class WebSocketProperties {

    private boolean enabled;
    private List<String> supportedSubProtocols = Collections.singletonList(WebSocketConstants.SUB_PROTOCOL_API_V1);
    private String[] allowOrigins = new String[] {"*"};
    private String apiPath = WebSocketConstants.WS_API;
    private final Gateway gateway = new Gateway();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<String> getSupportedSubProtocols() {
        return supportedSubProtocols;
    }

    public void setSupportedSubProtocols(List<String> supportedSubProtocols) {
        this.supportedSubProtocols = supportedSubProtocols;
    }

    public String[] getAllowOrigins() {
        return allowOrigins;
    }

    public void setAllowOrigins(String[] allowOrigins) {
        this.allowOrigins = allowOrigins;
    }

    public String getApiPath() {
        return apiPath;
    }

    public void setApiPath(String apiPath) {
        this.apiPath = apiPath;
    }

    public Gateway getGateway() {
        return gateway;
    }

    public static class Gateway {

        private boolean enabled;
        private String apiPath = WebSocketConstants.GATEWAY_WS_API;
        private String upstreamApiPath = WebSocketConstants.WS_API;
        /**
         * 收到优雅下线通知后网关层是否直接处理上游channel的重连，true表示直接处理，false交由c端处理
         */
        private boolean supportChannelReconnect = true;
        /**
         * TODO 当网关实例升级、重启等需要关闭连接的场景下，为 Websocket 连接维持的保活时间（单位：s）
         */
        private long termGracePeriod = 30;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getApiPath() {
            return apiPath;
        }

        public void setApiPath(String apiPath) {
            this.apiPath = apiPath;
        }

        public String getUpstreamApiPath() {
            return upstreamApiPath;
        }

        public void setUpstreamApiPath(String upstreamApiPath) {
            this.upstreamApiPath = upstreamApiPath;
        }

        public boolean isSupportChannelReconnect() {
            return supportChannelReconnect;
        }

        public void setSupportChannelReconnect(boolean supportChannelReconnect) {
            this.supportChannelReconnect = supportChannelReconnect;
        }

        public long getTermGracePeriod() {
            return termGracePeriod;
        }

        public void setTermGracePeriod(long termGracePeriod) {
            this.termGracePeriod = termGracePeriod;
        }
    }

}
