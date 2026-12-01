
function createWebSocketClient(host, port) {
    return createWebSocketClient(host, port, false);
}
function createWebSocketClient(host, port, isSsl) {
    return createWebSocketClient((isSsl != null && isSsl ? "wss" : "ws") + "://" + host + ":" + port + "/api/gws");
}

function createWebSocketClient(url) {
    var socket = new WebSocket(url, 'api.v1');
    // socket = new WebSocket("ws://localhost:8088/api/gws", 'api.v1');
    // socket = new WebSocket("ws://localhost:8088/api/ws", 'api.v1');
    // socket = new WebSocket("ws://localhost:8088/api/v1/ws/test", 'api.v1');

    var webSocketClient = {
        socket: socket,
        handlers: new Map(),
        registerHandler: function (service, endpoint, handler) {
            registerHandler(this.handlers, service, endpoint, handler);
        },
        sendMessage: function (service, endpoint, headers, payload, handler) {
            sendMessage(this.socket, this.handlers, service, endpoint, headers, payload, "REQ", handler);
        },
        closeEndpointConnection: function (service, endpoint, headers, payload) {
            sendMessage(this.socket, this.handlers, service, endpoint, headers, payload, "CHANNEL_CLOSE", null);
        },
        closeServiceConnection: function (service, headers, payload) {
            sendMessage(this.socket, this.handlers, service, "/$$close$$", headers, payload, "CLOSE", null);
        },
        handleMessage: function (event) {
            handleMessage(this.handlers, event);
        },
        close: function (code, reason) {
            return socket.close(code, reason);
        }
    }

    socket.onopen = function (event) {
        console.info("websocket: onopen", event);
    }
    socket.onmessage = function (event) {
        webSocketClient.handleMessage(event);
        // console.info("onmessage", event.data, event);
    }
    socket.onerror = function (event) {
        console.error("websocket: onerror", event);
    }
    socket.onclose = function (event) {
        console.info("websocket: onclose", event);
    }
    return webSocketClient;
}

function registerHandler(map, service, endpoint, handler) {
    var endpointHandlers = map.get(service);
    if (endpointHandlers == null) {
        endpointHandlers = new Map();
        map.set(service, endpointHandlers);
    }
    if (handler != null) {
        endpointHandlers.set(endpoint, handler);
    }
}

function sendMessage(socket, map, service, endpoint, headers, payload, type, handler) {
    var messageId = guid();
    var message = {
        version: 1,
        messageId: messageId,
        type: type,
        service: service,
        endpoint: endpoint,
        headers: headers,
        // payloadType: payloadType,
        payload: payload
    }
    if (handler != null) {
        registerHandler(service, endpoint, handler);
    }
    socket.send(JSON.stringify(message));
}

function handleMessage(map, event) {
    // TODO event type 、 binary
    var message = JSON.parse(event.data);
    if (message.version !== 1) { // 非标准体
        console.warn("websocket: message body version not supported, message: ", message);
        return;
    }
    switch (message.type) {
        case "PING":
        case "PONG":
            return;
        case "REQ":
            return;
        case "CLOSE":
            var service = message.service;
            var endpointHandlers = map.get(service);
            if (endpointHandlers != null) {
                endpointHandlers.forEach((eh, service, ehs) => {
                    if (eh.onclose != null) {
                        eh.onclose(message);
                        // console.info("websocket: [CLOSE] channel closed: " + message.service + ":" + message.endpoint);
                    } else {
                        console.warn("websocket: [CLOSE] endpointHandler onclose function not found: " + message.service + ":" + message.endpoint + ", payload: " + message);
                    }
                })
                map.delete(service);
            } else {
                console.warn("websocket: [CLOSE] endpointHandlers not found: " + message.service + ", payload: " + message);
            }
            return;
        case "CHANNEL_CLOSE":
            var endpointHandlers = map.get(message.service);
            if (endpointHandlers != null) {
                var endpointHandler = endpointHandlers.get(message.endpoint);
                if (endpointHandler != null) {
                    if (endpointHandler.onclose != null) {
                        endpointHandler.onclose(message);
                        // console.info("websocket: [CHANNEL_CLOSE] channel closed: " + message.service + ":" + message.endpoint);
                    } else {
                        console.warn("websocket: [CHANNEL_CLOSE] endpointHandler onclose function not found: " + message.service + ":" + message.endpoint + ", payload: " + message);
                    }
                    endpointHandlers.delete(message.endpoint);
                } else {
                    console.warn("websocket: [CHANNEL_CLOSE] endpointHandler not found: " + message.service + ":" + message.endpoint + ", payload: " + message);
                }
            } else {
                console.warn("websocket: [CHANNEL_CLOSE] endpointHandlers not found: " + message.service + ":" + message.endpoint + ", payload: " + message);
            }
            return;
        case "RESP":
            var handler = null;
            var endpointHandlers = map.get(message.service);
            if (endpointHandlers != null) {
                handler = endpointHandlers.get(message.endpoint);
            } else {
                console.warn("websocket: [RESP] endpointHandlers not found: " + message.service + ":" + message.endpoint + ", payload: " + message);
            }
            if (message.endpoint === "/$$close$$") {
                console.info("websocket: [RESP] close response received", message);
                return;
            }
            if (handler == null) {
                console.warn("websocket: [RESP] endpointHandler not found: " + message.service + ":" + message.endpoint + ", payload: " + message);
                return;
            }

            var payload = null;
            try {
                payload = JSON.parse(message.payload);
            } catch (e) {
                if (handler.onmessage != null) {
                    handler.onmessage(message.payload, message);
                    // console.info("websocket: [RESP] channel received: " + message.service + ":" + message.endpoint + ", payload: ", payload);
                } else {
                    console.warn("websocket: [RESP] endpointHandler onmessage function not found: " + message.service + ":" + message.endpoint + ", payload: " + message);
                }
                return;
            }

            if (!payload.status) {

                if (handler.onmessage != null) {
                    handler.onmessage(payload, message);
                    // console.info("websocket: [RESP] channel received: " + message.service + ":" + message.endpoint + ", payload: ", payload);
                } else {
                    console.warn("websocket: [RESP] endpointHandler onmessage function not found: " + message.service + ":" + message.endpoint + ", payload: " + message);
                }
            } else {
                if (!payload.status.success) {

                    if (handler.onerror != null) {
                        handler.onerror(new Error("[" + payload.status.errorCode + "] " + payload.status.errorInfo), message);
                        // console.error("websocket: [RESP] channel error: " + message.service + ":" + message.endpoint + ", payload: ", payload);
                    } else {
                        console.warn("websocket: [RESP] endpointHandler onerror function not found: " + message.service + ":" + message.endpoint + ", payload: " + message);
                    }
                } else {

                    if (handler.onmessage != null) {
                        handler.onmessage(payload.data, message);
                        // console.info("websocket: [RESP] channel received: " + message.service + ":" + message.endpoint + ", payload: ", payload);
                    } else {
                        console.warn("websocket: [RESP] endpointHandler onmessage function not found: " + message.service + ":" + message.endpoint + ", payload: " + message);
                    }
                }

            }
            return;
    }
}

function guid() {
    return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function (c) {
        var r = Math.random() * 16 | 0,
            v = c == 'x' ? r : (r & 0x3 | 0x8);
        return v.toString(16);
    });
}