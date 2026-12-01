
package io.github.hyfsy.frame.examples.imd;

import com.hyf.hotrefresh.common.util.FileUtils;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class RmpUtil {

    // FIXME
    // IMD.JSON <-> IMD 见Github。https://github.com/gkn1234/imd-parse
    // 可能存在的问题：当变量path在第一个_前的字符长度小于7时，运行结果将无法被正常读取。

    private static final String secret_salt = "RMP4TT3RN";

    public static void main(String[] args) {

    }

    /**
     *
     * @param imdJsonFilePath xxx.imd.json
     * @param rmpFilePath xxx.rmp
     * @param name hungarian_4k_hd
     */
    public static void encryptAndSave(String imdJsonFilePath, String rmpFilePath, String name) {
        String imd_json = FileUtils.safeRead(new File(imdJsonFilePath));
        String encryptData = encrypt(imd_json, name);
        FileUtils.safeWrite(new File(rmpFilePath),
            new ByteArrayInputStream(encryptData.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     *
     * @param rmpFilePath xxx.rmp
     * @param imdJsonFilePath xxx.imd.json
     * @param name hungarian_4k_hd
     */
    public static void decryptAndSave(String rmpFilePath, String imdJsonFilePath, String name) {
        String file_base64_data = FileUtils.safeRead(new File(rmpFilePath));
        String imd_json = decrypt(file_base64_data, name);
        FileUtils.safeWrite(new File(imdJsonFilePath),
            new ByteArrayInputStream(imd_json.getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * xxx.rmp -> xxx.imd.json
     * 
     * @param content xxx.rmp
     * @param name ie: hungarian_4k_hd
     */
    public static String decrypt(String content, String name) {
        String file_base64_data = content;
        String decrypt_data = xxtea.decryptFromBase64(file_base64_data, secret_salt + name);
        byte[] decrypt_arraybuffer_data = _base64ToArrayBuffer(decrypt_data);
        byte[] inflate_data = pako.inflate(decrypt_arraybuffer_data);
        String decode_data = _decodeData(inflate_data);
        return decode_data;
    }

    /**
     * xxx.imd.json -> xxx.rmp
     *
     * @param content xxx.rmp
     * @param name ie: hungarian_4k_hd
     */
    public static String encrypt(String content, String name) {
        byte[] encode_data = _encodeData(content);
        byte[] deflate_data = pako.deflate(encode_data, 9);
        String encrypt_data = xxtea.encryptToBase64(_arrayBufferToBase64(deflate_data), secret_salt + name);
        return encrypt_data;
    }

    private static byte[] _encodeData(String decode_data) {
        return decode_data.getBytes(StandardCharsets.UTF_8);
    }

    private static String _decodeData(byte[] inflate_data) {
        return new String(inflate_data);
    }

    private static byte[] _base64ToArrayBuffer(String e) {
        return Base64.getDecoder().decode(e.getBytes(StandardCharsets.UTF_8));
    }

    private static String _arrayBufferToBase64(byte[] buffer) {
        return new String(Base64.getEncoder().encode(buffer));
    }
}
