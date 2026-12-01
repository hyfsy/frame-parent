
package io.github.hyfsy.frame.examples.imd;

import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.hyf.hotrefresh.common.util.FileUtils;

public class DownloadUtil {

    private static final String baseURL = "https://res.ds.qq.com";
    private static final String WORKSPACE = "C:\\Users\\user\\Desktop\\test\\imd\\download";

    public static void main(String[] args) {
        download();
    }

    public static void download() {
        download(false);
    }

    public static void download(boolean update) {
        if (update) {
            initWorkspace();
        }

        String hash = getDecryptHash();
        List<Config> configs = getConfigs(hash);
        for (Config config : configs) {
            resolveMap(config);
        }
    }

    private static void initWorkspace() {
        System.out.println("正在初始化工作目录...");
        FileUtils.delete(new File(WORKSPACE));
        new File(WORKSPACE, "imd").mkdirs();
    }

    private static String getDecryptHash() {
        System.out.println("正在获取解码 hash 值...");
        File hashFilePath = new File(WORKSPACE, "version.json");

        boolean isFileExist = hashFilePath.exists();
        if (!isFileExist) {
            downloadFile(baseURL + "/Table/BetaTest_V2/version.json", hashFilePath);
        }

        String content = FileUtils.safeRead(hashFilePath);
        JSONObject json = JSON.parseObject(content);
        return json.getString("hash");
    }

    private static void downloadFile(String url, File savePath) {
        System.out.println("正在下载：" + url);
        savePath.getParentFile().mkdirs();
        try (InputStream res = HttpClient.getInputStream(url)) {
            FileUtils.safeWrite(savePath, res);
            System.out.println("下载完成：" + url);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static List<Config> getConfigs(String hash) {
        System.out.println("正在获取配置文件...");
        File configzipPath = new File(WORKSPACE, "TableEnc.zip");
        File configDir = new File(WORKSPACE, "configs");
        boolean isZipExist = configzipPath.exists();

        if (!isZipExist) {
            downloadFile(baseURL + "/Table/BetaTest_V2/554/TableEnc.zip", configzipPath);
        }

        unzip(configzipPath.getAbsolutePath(), configDir.getAbsolutePath());

        File songConfigPath = new File(configDir, "mrock_song_client.json");
        File decryptSongConfigPath = new File(configDir, "mrock_song_client.decrypt.json");

        boolean isDecryptConfigExist = decryptSongConfigPath.exists();
        if (!isDecryptConfigExist) {
            String s = FileUtils.safeRead(songConfigPath);
            String res = xxtea.decryptFromBase64(s, hash);
            res = unescape(res.replaceAll("\\\\u", "%u"));
            FileUtils.safeWrite(decryptSongConfigPath, new ByteArrayInputStream(res.getBytes(StandardCharsets.UTF_8)));
        }

        String content = FileUtils.safeRead(decryptSongConfigPath);
        return JSON.parseArray(content, Config.class);
    }

    private static String unescape(String encodedStr) {
        String decodedStr = null;
        try {
            decodedStr = URLDecoder.decode(encodedStr, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            decodedStr = encodedStr;
        }
        return decodedStr;
    }

    private static void unzip(String zipFilePath, String destDir) {
        File dir = new File(destDir);

        // 创建输出目录如果它不存在
        if (!dir.exists())
            dir.mkdirs();

        byte[] buffer = new byte[1024];
        try {
            FileInputStream fis = new FileInputStream(zipFilePath);
            ZipInputStream zis = new ZipInputStream(fis);
            ZipEntry ze = zis.getNextEntry();

            while (ze != null) {
                String fileName = ze.getName();
                File newFile = new File(destDir + File.separator + fileName);

                // 创建所有非存在的父目录
                new File(newFile.getParent()).mkdirs();

                FileOutputStream fos = new FileOutputStream(newFile);

                int len;
                while ((len = zis.read(buffer)) > 0) {
                    fos.write(buffer, 0, len);
                }

                fos.close();
                // 关闭当前ZipEntry并移至下一个
                zis.closeEntry();
                ze = zis.getNextEntry();
            }

            // 关闭最后一个ZipEntry
            zis.closeEntry();
            zis.close();
            fis.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static int addInt(Integer... ints) {
        Integer i = 0;
        for (Integer anInt : ints) {
            if (anInt == null) {
                continue;
            }
            i += anInt;
        }
        return i;
    }

    private static void resolveMap(Config config) {

        int level = addInt(config.m_ush4KeyHard, config.m_ush5KeyHard, config.m_ush6KeyHard, config.m_ush4KeyNormal,
            config.m_ush5KeyNormal, config.m_ush6KeyNormal, config.m_ush4KeyEasy, config.m_ush5KeyEasy,
            config.m_ush6KeyEasy);

        String name = "LV" + level + "." + config.m_szSongName.replaceAll("[?*\"\\/:|,\\\\<>]", "");
        System.out.println("正在处理谱面：" + name);

        downloadMp3(name, config.m_szPath);
        downloadThumb(name, config.m_szPath);
        resolveRmp(name, config.m_szPath, 4, "ez", config.m_ush4KeyEasy);
        resolveRmp(name, config.m_szPath, 4, "nm", config.m_ush4KeyNormal);
        resolveRmp(name, config.m_szPath, 4, "hd", config.m_ush4KeyHard);
        resolveRmp(name, config.m_szPath, 5, "ez", config.m_ush5KeyEasy);
        resolveRmp(name, config.m_szPath, 5, "nm", config.m_ush5KeyNormal);
        resolveRmp(name, config.m_szPath, 5, "hd", config.m_ush5KeyHard);
        resolveRmp(name, config.m_szPath, 6, "ez", config.m_ush6KeyEasy);
        resolveRmp(name, config.m_szPath, 6, "nm", config.m_ush6KeyNormal);
        resolveRmp(name, config.m_szPath, 6, "hd", config.m_ush6KeyHard);

    }

    private static void downloadMp3(String name, String path) {
        String fileUrl = baseURL + "/Test_SongRes_V2/song/" + path + "/" + path + ".mp3";
        File mp3Path = new File(WORKSPACE, "imd" + File.separator + name + File.separator + path + ".mp3");
        boolean isMp3Exist = mp3Path.exists();
        if (!isMp3Exist) {
            downloadFile(fileUrl, mp3Path);
        }
    }

    private static void downloadThumb(String name, String path) {
        String fileUrl = baseURL + "/Test_SongRes_V2/song/" + path + "/" + path + "_thumb.jpg";
        File thumbPath = new File(WORKSPACE, "imd" + File.separator + name + File.separator + path + "_thumb.jpg");
        boolean isThumbExist = thumbPath.exists();
        if (!isThumbExist) {
            downloadFile(fileUrl, thumbPath);
        }
    }

    private static void resolveRmp(String name, String path, int key, String difficuty, int level) {
        if (level <= 0) {
            return;
        }

        String mapKey = path + "_" + key + "k_" + difficuty;
        String fileUrl = baseURL + "/Test_SongRes_V2/song/" + path + "/" + mapKey + ".rmp";
        File rmpPath = new File(WORKSPACE, "imd" + File.separator + name + File.separator + mapKey + ".rmp");
        boolean isRmpExist = rmpPath.exists();
        if (!isRmpExist) {
            downloadFile(fileUrl, rmpPath);
        }

        File jsonPath = new File(WORKSPACE, "imd" + File.separator + name + File.separator + mapKey + ".json");
        boolean isJsonExist = jsonPath.exists();
        if (!isJsonExist) {
            RmpUtil.decryptAndSave(mapKey, rmpPath.getAbsolutePath(), jsonPath.getAbsolutePath());
        }

        File imdPath = new File(WORKSPACE, "imd" + File.separator + name + File.separator + mapKey + ".imd");
        boolean isImdExist = imdPath.exists();
        if (!isImdExist) {
            ImdUtil.jsonToImd(jsonPath.getAbsolutePath(), imdPath.getAbsolutePath());
        }
    }

    private static class Config {
        String m_szSongName;
        String m_szPath;
        Integer m_ush4KeyEasy;
        Integer m_ush4KeyNormal;
        Integer m_ush4KeyHard;
        Integer m_ush5KeyEasy;
        Integer m_ush5KeyNormal;
        Integer m_ush5KeyHard;
        Integer m_ush6KeyEasy;
        Integer m_ush6KeyNormal;
        Integer m_ush6KeyHard;

        public String getM_szSongName() {
            return m_szSongName;
        }

        public void setM_szSongName(String m_szSongName) {
            this.m_szSongName = m_szSongName;
        }

        public String getM_szPath() {
            return m_szPath;
        }

        public void setM_szPath(String m_szPath) {
            this.m_szPath = m_szPath;
        }

        public int getM_ush4KeyEasy() {
            return m_ush4KeyEasy;
        }

        public void setM_ush4KeyEasy(int m_ush4KeyEasy) {
            this.m_ush4KeyEasy = m_ush4KeyEasy;
        }

        public int getM_ush4KeyNormal() {
            return m_ush4KeyNormal;
        }

        public void setM_ush4KeyNormal(int m_ush4KeyNormal) {
            this.m_ush4KeyNormal = m_ush4KeyNormal;
        }

        public int getM_ush4KeyHard() {
            return m_ush4KeyHard;
        }

        public void setM_ush4KeyHard(int m_ush4KeyHard) {
            this.m_ush4KeyHard = m_ush4KeyHard;
        }

        public int getM_ush5KeyEasy() {
            return m_ush5KeyEasy;
        }

        public void setM_ush5KeyEasy(int m_ush5KeyEasy) {
            this.m_ush5KeyEasy = m_ush5KeyEasy;
        }

        public int getM_ush5KeyNormal() {
            return m_ush5KeyNormal;
        }

        public void setM_ush5KeyNormal(int m_ush5KeyNormal) {
            this.m_ush5KeyNormal = m_ush5KeyNormal;
        }

        public int getM_ush5KeyHard() {
            return m_ush5KeyHard;
        }

        public void setM_ush5KeyHard(int m_ush5KeyHard) {
            this.m_ush5KeyHard = m_ush5KeyHard;
        }

        public int getM_ush6KeyEasy() {
            return m_ush6KeyEasy;
        }

        public void setM_ush6KeyEasy(int m_ush6KeyEasy) {
            this.m_ush6KeyEasy = m_ush6KeyEasy;
        }

        public int getM_ush6KeyNormal() {
            return m_ush6KeyNormal;
        }

        public void setM_ush6KeyNormal(int m_ush6KeyNormal) {
            this.m_ush6KeyNormal = m_ush6KeyNormal;
        }

        public int getM_ush6KeyHard() {
            return m_ush6KeyHard;
        }

        public void setM_ush6KeyHard(int m_ush6KeyHard) {
            this.m_ush6KeyHard = m_ush6KeyHard;
        }
    }
}
