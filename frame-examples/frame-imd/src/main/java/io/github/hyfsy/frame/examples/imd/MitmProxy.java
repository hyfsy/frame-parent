
package io.github.hyfsy.frame.examples.imd;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.hyf.hotrefresh.common.util.IOUtils;
import com.hyf.proxyserver.MitmServer;
import com.hyf.proxyserver.MitmServerConfig;
import com.hyf.proxyserver.extensions.http.HttpTrafficListener;
import com.hyf.proxyserver.server.relay.RelayContext;
import com.hyf.proxyserver.server.util.ProxyUtils;
import com.hyf.proxyserver.server.util.ServerUtils;

import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;

public class MitmProxy {

    //https://res.ds.qq.com/Table/Release/version.json
    // {"version":1203,"hash":"7I1XtRzRh3zf54WJ","checksum":"11d5d320682163a06e2e36eca300dd09"}

    // https://res.ds.qq.com/Config/2.9.11.29128_Release_iOS/Config.json
    // config.json

    // https://res.ds.qq.com/SongRes/song/_/3e729bef1307e50.rmp
    public static void main(String[] args) throws Exception {
        File rmpFile = new File("C:\\Users\\user\\Desktop\\test\\project\\frame-parent\\frame-examples\\frame-imd\\src\\main\\resources\\3e729bef1307e50.rmp");
        File imdJsonFile = new File("C:\\Users\\user\\Desktop\\test\\project\\frame-parent\\frame-examples\\frame-imd\\src\\main\\resources\\3e729bef1307e50.imd.json");
        String url = "https://res.ds.qq.com/SongRes/song/_/3e729bef1307e50.rmp";
        // InputStream is = HttpClient.getInputStream(url);
        // FileUtils.safeWrite(file, is);
        // is.close();


        // Pattern re = Pattern.compile("/SongRes/song/(\\w+)/");
        // Matcher re_match = re.matcher(url);
        // String src_path = re_match.group(1);

        RmpUtil.decryptAndSave(rmpFile.getAbsolutePath(), imdJsonFile.getAbsolutePath(), "3e729bef1307e50");
        System.out.println();
    }

    public static void main2(String[] args) {
        MitmServerConfig mitmServerConfig = new MitmServerConfig();
        mitmServerConfig.setPort(8083);
        MitmServer mitmServer = new MitmServer(mitmServerConfig);
        // ServerUtils.initFileDumpCapability(mitmServer);
        ServerUtils.initSimpleHttpCapability(mitmServer, new ImdHttpTrafficCapturer2());
        // mitmServer.addCapturers(new ByteBufTrafficCapturer() {
        // @Override
        // protected ByteBuf captureByteBuf(Channel channel, Channel channel1, ByteBuf byteBuf, boolean b) {
        // System.out.println(ProxyUtils.getContentString(byteBuf));
        // return byteBuf;
        // }
        // });
        mitmServer.start();
    }

    public static class ImdHttpTrafficCapturer2 implements HttpTrafficListener {
        @Override
        public void listenClientRequest(RelayContext<FullHttpRequest> context, FullHttpRequest request) {
            System.out.println(context);
            HttpTrafficListener.super.listenClientRequest(context, request);
        }

        @Override
        public void listenRemoteResponse(RelayContext<FullHttpResponse> context, FullHttpRequest request, FullHttpResponse response) {
            System.out.println(response);
            HttpTrafficListener.super.listenRemoteResponse(context, request, response);
        }
    }

    public static class ImdHttpTrafficCapturer implements HttpTrafficListener {

        private static final Map<String, String> SONG_COVER_LIST = new HashMap<String, String>() {
            {
                put("old_path", "new_path");
            }
        };

        public static final boolean HD_2_EZ = true;

        @Override
        public void listenRemoteResponse(RelayContext<FullHttpResponse> context, FullHttpRequest request, FullHttpResponse response) {

            String uri = request.uri();
            if (!(uri.contains("/SongRes/song/"))) {
                System.out.println("Skip URL: " + uri);
                return;
            }

            Pattern re = Pattern.compile("/SongRes/song/(\\w+)/");
            Matcher re_match = re.matcher(uri);

            String src_path = re_match.group(1);
            String cover_path = SONG_COVER_LIST.get(src_path);

            if (cover_path == null) {
                System.out.println("Found available path: " + src_path);
                return;
            }

            String request_url = uri;
            if (request_url.contains("?")) {
                request_url = request_url.split("\\?")[0];
            }

            // MP3
            if (request_url.endsWith(".mp3")) {
                File file = new File(cover_path + "/" + cover_path + ".mp3");
                if (!file.exists()) {
                    return;
                }
                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] bytes = IOUtils.readAsByteArray(fis);
                    response.replace(ProxyUtils.toByteBuf(bytes));
                    System.out.println(String.format("MP3 Replace: %s -> %s", src_path, cover_path));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            else if (request_url.endsWith(".rmp")) {
                re = Pattern.compile("/SongRes/song/" + src_path + "/" + src_path + "_(\\d)k_(\\w{2}).rmp");
                Matcher key_match = re.matcher(request_url);
                int key_num = Integer.parseInt(key_match.group(1));
                String difficult = key_match.group(2);

                String imd_path;
                if (HD_2_EZ && "ez".equals(difficult)) {
                    imd_path = cover_path + "/" + cover_path + "_" + key_num + "k_hd";
                } else {
                    imd_path = cover_path + "/" + cover_path + "_" + key_num + "k_" + difficult;
                }
                String dst_rmp_path = imd_path + "_" + src_path + "_" + difficult + ".rmp";

                File file = new File(dst_rmp_path);
                if (!file.exists()) {
                    File imdFile = new File(imd_path + ".imd");
                    File imdJsonFile = new File(imd_path + ".imd.json");
                    if (imdFile.exists() && !imdJsonFile.exists()) {
                        ImdUtil.imdToJson(imd_path + ".imd", imd_path + ".imd.json", key_num);
                        System.out.println(String.format("IMD Replace to JSON: %s -> %s", src_path, cover_path));
                    }

                    if (imdJsonFile.exists()) {
                        RmpUtil.encryptAndSave(imd_path + ".imd.json", dst_rmp_path, src_path);
                        System.out.println(String.format("IMD.JSON Replace to RMP: %s -> %s", src_path, cover_path));
                    }
                }

                if (file.exists()) {
                    try (FileInputStream fis = new FileInputStream(file)) {
                        byte[] bytes = IOUtils.readAsByteArray(fis);
                        response.replace(ProxyUtils.toByteBuf(bytes));
                        System.out.println(String.format("RMP Replace: %s -> %s", src_path, cover_path));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

        }
    }

}
