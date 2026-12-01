
package io.github.hyfsy.frame.core.route.governance.lossless.grace.socket;

import java.util.ArrayList;
import java.util.List;

import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;

public class WebSocketGraceResponse {

    private Boolean grace;
    private List<WebSocketGraceResponse.Channel> channels;

    public Boolean getGrace() {
        return grace;
    }

    public void setGrace(Boolean grace) {
        this.grace = grace;
    }

    public List<WebSocketGraceResponse.Channel> getChannels() {
        if (this.channels == null) {
            this.channels = new ArrayList<>();
        }
        return channels;
    }

    public void setChannels(List<WebSocketGraceResponse.Channel> channels) {
        this.channels = channels;
    }

    public static class Channel {
        private String service;
        private String endpoint;
        private WebSocketMessageV1 lastMessage;

        public String getService() {
            return service;
        }

        public void setService(String service) {
            this.service = service;
        }

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public WebSocketMessageV1 getLastMessage() {
            return lastMessage;
        }

        public void setLastMessage(WebSocketMessageV1 lastMessage) {
            this.lastMessage = lastMessage;
        }
    }
}
