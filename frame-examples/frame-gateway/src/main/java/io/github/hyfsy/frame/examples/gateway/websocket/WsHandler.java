//
// package io.github.hyfsy.frame.examples.gateway.websocket;
//
// import java.util.HashMap;
// import java.util.Map;
//
// import io.github.hyfsy.frame.api.ApiExceptionHandler;
// import org.springframework.web.reactive.socket.WebSocketSession;
//
// import io.github.hyfsy.frame.websocket.api.WebSocketPacket;
// import io.github.hyfsy.frame.websocket.api.WebSocketResponse;
// import io.github.hyfsy.frame.websocket.api.annotation.WebSocketBody;
// import io.github.hyfsy.frame.websocket.api.annotation.WebSocketController;
// import io.github.hyfsy.frame.websocket.api.annotation.WebSocketHeader;
// import io.github.hyfsy.frame.websocket.api.annotation.WebSocketMapping;
// import io.github.hyfsy.frame.websocket.api.reactor.WebSocketChannel;
// import io.github.hyfsy.frame.websocket.api.reactor.WebSocketEventHandler;
// import io.github.hyfsy.frame.websocket.api.reactor.annotation.WebSocketEvent;
//
// import lombok.Data;
//
// @WebSocketController
// @WebSocketMapping("/demo")
// public class WsHandler {
//
//     @ApiExceptionHandler(apiId = 222)
//     @WebSocketEvent(handler = LogWebSocketEventHandler.class)
//     @WebSocketMapping("/1")
//     public WebSocketResponse<?> handle(WebSocketChannel channel, WebSocketSession session, WebSocketPacket packet, @WebSocketBody DemoCmd cmd,
//                                        @WebSocketHeader("h1") String h1) {
//
//         String id = session.getId();
//         // if (!id.equals("c2ddee55-4490-7196-8631-6a06d2716ad1")) {
//         //     return null;
//         // }
//
//         String messageId = packet.getMessageId();
//
//         channel.writeText("xxx").subscribe();
//
//         System.out.println("demo receive message: " + session.getId() + " -> " + channel.id() + " -> " + packet);
//         // System.out.println("demo receive message: " + cmd);
//
//         Map<String, String> headers = new HashMap<>();
//         headers.put("rh1", "rh1");
//         // return WebSocketResponse.success(cmd).addHeaders(headers);
//
//         // testCloseMessage(channel, session);
//
//         return WebSocketResponse.success(cmd);
//     }
//
//     @WebSocketEvent(handler = LogWebSocketEventHandler2.class)
//     @WebSocketMapping("/2")
//     public WebSocketResponse<?> handle2(WebSocketChannel channel, @WebSocketBody DemoCmd cmd,
//                                         @WebSocketHeader(value = "h1", required = false) String header1) {
//
//         System.out.println("demo receive message2: " + cmd);
//
//         return WebSocketResponse.success(cmd);
//         // return null;
//     }
//
//     @Data
//     public static class DemoCmd {
//         private String a;
//         private Integer b;
//         private Map<String, String> c;
//     }
//
//     public static class LogWebSocketEventHandler implements WebSocketEventHandler {
//
//         @Override
//         public void onOpen(OnOpenEvent event) {
//             System.out.println("onOpen");
//         }
//
//         @Override
//         public void onError(OnErrorEvent event) {
//             System.out.println("onError");
//             event.getThrowable().printStackTrace();
//         }
//
//         @Override
//         public void onClose(OnCloseEvent event) {
//             System.out.println(event.getSession().getId());
//             System.out.println("onClose");
//         }
//     }
//
//     public static class LogWebSocketEventHandler2 implements WebSocketEventHandler {
//
//         @Override
//         public void onOpen(OnOpenEvent event) {
//             System.out.println("onOpen2");
//         }
//
//         @Override
//         public void onError(OnErrorEvent event) {
//             System.out.println("onError2");
//             event.getThrowable().printStackTrace();
//         }
//
//         @Override
//         public void onClose(OnCloseEvent event) {
//             System.out.println("onClose2");
//         }
//     }
//
//     private void testCloseMessage(WebSocketChannel channel, WebSocketSession session) {
//         new Thread(() -> {
//             try {
//                 Thread.sleep(5000L);
//             } catch (InterruptedException e) {
//                 throw new RuntimeException(e);
//             }
//
//             channel.close().subscribe();
//         }).start();
//     }
// }
