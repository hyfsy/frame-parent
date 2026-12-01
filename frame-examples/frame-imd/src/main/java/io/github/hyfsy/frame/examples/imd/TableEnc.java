
package io.github.hyfsy.frame.examples.imd;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import com.alibaba.fastjson.JSONObject;
import com.hyf.hotrefresh.common.util.FileUtils;

public class TableEnc {

    static String secret = "XXXXXXXXXXXXXXXX"; // from Table/Release/version.json
    static String dir_path = "TableEnc/"; // from Table/Release/[version]/TableEnc.zip

    public static void decrypt() {
        File[] files = new File(dir_path).listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            String file_base64_data = FileUtils.safeRead(dir_path + file);
            String decrypt_data = xxtea.decryptFromBase64(file_base64_data, secret);
            decrypt_data = _decompresssData(decrypt_data);
            decrypt_data = JSONObject.toJSONString(JSONObject.parseObject(decrypt_data), true);
            FileUtils.safeWrite(new File(dir_path + file),
                new ByteArrayInputStream(decrypt_data.getBytes(StandardCharsets.UTF_8)));
        }
    }

    private static String _decompresssData(String e) {
        return new String(pako.inflate(_base64ToArrayBuffer(e)));
    }

    private static byte[] _base64ToArrayBuffer(String e) {
        return Base64.getDecoder().decode(e.getBytes(StandardCharsets.UTF_8));
    }
}
