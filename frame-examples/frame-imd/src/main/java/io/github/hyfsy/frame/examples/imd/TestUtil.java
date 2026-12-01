
package io.github.hyfsy.frame.examples.imd;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.hyf.hotrefresh.common.util.FileUtils;
import com.hyf.hotrefresh.common.util.IOUtils;

import sun.misc.BASE64Decoder;

public class TestUtil {

    private static final String HOME =
        "C:\\Users\\user\\Desktop\\test\\project\\frame-parent\\frame-examples\\frame-imd\\src\\main\\resources\\song";
    private static final String CONFIG_DOMAIN = "https://bxdyf.xnhdgame.com/zzp/tmp2/zzp_get.php?id=";
    private static final String RESOURCE_DOMAIN = "https://musicscore.xnhdgame.com";

    // test parse
    public static void testParse() {
        String s1 =
            "OFRkc0dyWkVfNHhfMjMxMTg4OTNfY292ZXIuanBnkZWm5aSn5biIpk1hc3RlctEDRQrZOkxhdXJfLV9WaXllbGxhJ3NfU2NyZWFtXyhkZXRhNTg1OSlfNGtfODc5NDIzOTlfbXMuaW1kLmpzb27A2SRhNGUzOWU2Mi1mNTM3LTQ5NmMtODBlNC1lOWQxMTdkNWRkZTKyYXVkaW9fNjQ4Mzk2NzIubXAzpExhdXKwVml5ZWxsYSdzIFNjcmVhbahkZXRhNTg1OQ==";
        String s2 =
            "maMxODWobWFkYS5qcGeRlablpKfluIimTWFzdGVy0QTvCtk6TWluYXRvX0FxdWFfLV9NYWRhLF9Bb2lfKENhc3RlbGxhKV80a18xOTA0NjMwOF9tcy5pbWQuanNvbsDZJDIzNDdkYzI2LWFjMTAtNGI1NC1hYTU0LThhODE5NzViNWUzMbJhdWRpb181MTY4OTc4Ny5tcDOrTWluYXRvIEFxdWGpTWFkYSwgQW9pqENhc3RlbGxh";
        String s3 =
            "maI4NtmwS29uYWNoYW4uY29tIC0gNzc4OTggYW5pbWFsX2VhcnMgYXlha3VyYV9qdXUgYnJvd25fZXllcyBicm93bl9oYWlyIGNyYWZ0X2xhd3JlbmNlIGdyYXlfaGFpciBob3JvIGxvbmdfaGFpciBvb2thbWlfdG9fa291c2hpbnJ5b3UgcmVkX2V5ZXMgc2hvcnRfaGFpciB3b2xmZ2lybF8wNTE2MzcxNl9jb3Zlci5wbmeRlablpKfluIimTWFzdGVy0QVICtlAS2l5b3VyYSBOYXRzdW1pIC0gVGFiaSBubyBUb2NodXUgKGVabW1SKV80a18xMzcyODA5Nl9tcy5pbWQuanNvbsDZJDU4MzljNjA2LTUzNjQtNDcxYS05ZjZhLTdmNDgzNDk5NWM5OLJhdWRpb185NjE4Nzg2MC5tcDOvS2l5b3VyYSBOYXRzdW1prlRhYmkgbm8gVG9jaHV1pWVabW1S";
        String s4 =
            "maMxNzjZql9faWNoaWtpc2hpbWFfbWl6dWhhX3NoaWtpbWl5YV9tYW5hX3RzdWtpc2FrYV9zYXl1X2hvbmpvdV9rYXN1bWlfaGFzZWdhd2FfbWlpX2FuZF9ldGNfcmVfc3RhZ2VfZHJhd25fYnlfaXp1bWlfdHN1YmFzdV9fNGFjOGIwNjEzODk4NTlmYmQ0ODg5ZGE5ZDFiMTYxODZfODkwMDg2ODNfY292ZXIuanBnkZWm5aSn5biIpk1hc3RlctEFLArZMktpUmFSZSAtIE92ZXJ0dVJlLSAoZVptbVIpXzRrXzIwMTU1MzAwX21zLmltZC5qc29uwNkkZTdiNGMxZTMtZTM5MC00YzU4LWEzNzktOTZhMzA2YWNkNDc0smF1ZGlvXzMyNzgwOTYwLm1wM6ZLaVJhUmWpT3ZlcnR1UmUtpWVabW1S";

        byte[] b1 = Base64.getDecoder().decode(s1);
        byte[] b2 = Base64.getDecoder().decode(s2);
        byte[] b3 = Base64.getDecoder().decode(s3);
        byte[] b4 = Base64.getDecoder().decode(s4);

        String ss1 = new String(b1); // 8TdsGrZE_4x_23118893_cover.jpg
        String ss2 = new String(b2);
        String ss3 = new String(b3);
        String ss4 = new String(b4);

        ParseData parseData = parse(b1);

        System.out.println();
    }

    public static void main(String[] args) {
        // testParse();
        List<String> ids = new ArrayList<>();
        ids.addAll(Arrays.asList( //
            "e7b4c1e3-e390-4c58-a379-96a306acd474", //
            "10f609c1-6e1b-4d6a-a05a-da9e1bcb57d6", //
            "a4e39e62-f537-496c-80e4-e9d117d5dde2", //
            "15c00c8d-2782-48e8-93cc-d00e1ff0cd49", //
            "5839c606-5364-471a-9f6a-7f4834995c98", //
            "6cea2f30-02c9-4692-b60c-f2526937871e", //
            "b09cf58a-f819-4e2f-b608-1dd0301319ca", //
            "63052a61-6782-4afc-9a34-54c9cd1b5f31", //
            "d42684d4-9f11-4a88-835e-252557674377", //
            "2347dc26-ac10-4b54-aa54-8a81975b5e31", //
            "2723a7fb-2b1c-4615-979a-09b0dfc99fe7" //
        ));
        download(ids);
        transferMcFile(HOME);
        transferDirName(HOME);
    }

    public static void transferMcFile(String dirString) {
        File dir = new File(dirString);
        if (!dir.exists()) {
            return;
        }
        List<File> files = listFiles(dir, f -> f.getName().endsWith(".mc"));
        if (files.isEmpty()) {
            return;
        }

        System.out.println("Start to transfer mc file content to standard");
        System.out.println("Scanned file size: " + files.size());

        for (File file : files) {
            System.out.println("Start to process mc file: " + file.getAbsolutePath());
            try {
                boolean changed = false;
                byte[] bytes = Files.readAllBytes(file.toPath());
                String content = new String(bytes);
                JSONObject mcJson = JSON.parseObject(content, Feature.OrderedField);
                JSONObject metaJson = mcJson.getJSONObject("meta");
                Object id = metaJson.get("id");
                if (id instanceof String) {
                    metaJson.put("id", 0);
                    changed = true;
                } else if (!(id instanceof Integer)) {
                    metaJson.put("id", 0);
                    changed = true;
                }
                JSONObject songJson = metaJson.getJSONObject("song");
                String title = songJson.getString("title");
                if (title == null || title.isEmpty()) {
                    String cover = metaJson.getString("cover");
                    songJson.put("title", cover.substring(0, cover.indexOf(".")));
                    changed = true;
                }
                Object id2 = songJson.get("id");
                if (id2 instanceof String) {
                    songJson.put("id", 0);
                    changed = true;
                } else if (!(id2 instanceof Integer)) {
                    songJson.put("id", 0);
                    changed = true;
                }
                if (changed) {
                    System.out.println("Mc file changed: " + file.getAbsolutePath());
                    String json = JSON.toJSONString(mcJson, SerializerFeature.PrettyFormat);
                    Files.write(file.toPath(), json.getBytes(StandardCharsets.UTF_8), StandardOpenOption.WRITE,
                        StandardOpenOption.TRUNCATE_EXISTING);
                }
            } catch (IOException e) {
                // throw new RuntimeException(e);
                System.err.println("Transfer file failed, file: " + file.getAbsolutePath());
            }
        }
        System.out.println("Transfer mc file content finished");
        System.out.println("==========================================");
    }

    public static void transferDirName(String dirString) {
        File rootDir = new File(dirString);
        if (!rootDir.exists()) {
            return;
        }
        File[] dirs = rootDir.listFiles(File::isDirectory);
        if (dirs == null) {
            return;
        }

        System.out.println("Start to transfer dir name to standard");

        int max = 0;
        List<File> needModifierDirs = new ArrayList<>();
        for (File dir : dirs) {
            try {
                int i = Integer.parseInt(dir.getName());
                max = Math.max(max, i);
            } catch (NumberFormatException e) {
                needModifierDirs.add(dir);
            }
        }

        System.out.println("Scanned need transfer dir size: " + needModifierDirs.size());

        for (File dir : needModifierDirs) {
            String newName = String.format("%04d", ++max);
            File newDir = new File(dir.getParent(), newName);
            System.out.println("Start to transfer dir: " + dir.getName() + " -> " + newName);
            try {
                Files.move(dir.toPath(), newDir.toPath(), StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException e) {
                System.err.println("Transfer dir failed, dir: " + dir.getAbsolutePath());
            }
        }

        System.out.println("Transfer dir name finished");
        System.out.println("==========================================");
    }

    private static List<File> listFiles(File f, FileFilter filter) {
        List<File> files = new ArrayList<>();
        if (f.isFile()) {
            if (filter.accept(f)) {
                files.add(f);
            }
        } else if (f.isDirectory()) {
            File[] filesArray = f.listFiles();
            if (filesArray != null) {
                for (File file : filesArray) {
                    files.addAll(listFiles(file, filter));
                }
            }
        }
        return files;
    }

    public static void download(List<String> ids) {
        for (String id : ids) {
            if (id == null || id.isEmpty()) {
                continue;
            }
            System.out.println("Start download, id: " + id);

            String storePath = HOME + File.separator + id;
            File storeDir = new File(storePath);
            if (!storeDir.exists()) {
                storeDir.mkdirs();
            }

            String songArrayJson =
                new String(downloadResource(CONFIG_DOMAIN + id, storePath + File.separator + id + ".json"));
            JSONArray jsonArray = JSONObject.parseArray(songArrayJson);
            if (jsonArray.isEmpty()) {
                System.err.println("song info is empty, id: " + id);
                continue;
            }
            String key = "4k";
            String level = "hd";
            JSONObject songInfo = jsonArray.getJSONObject(0); // always one info
            String songName = songInfo.getString("name");
            String songAuthor = songInfo.getString("artlist");
            String imdJsonAuthor = songInfo.getString("author");

            String fileName = songName;
            String imdJsonFileName = fileName + "_" + key + "_" + level;

            String dataBase64 = songInfo.getString("data");
            byte[] bytes;
            try {
                bytes = new BASE64Decoder().decodeBuffer(dataBase64);
            } catch (IOException e) {
                System.err.println("base64 decode failed, id: " + id);
                continue;
            }

            ParseData parseData = parse(bytes);
            if (parseData == null) {
                System.err.println("Download info parse error, id: " + id);
                continue;
            }

            String imageName = parseData.image;
            String imdJsonName = parseData.imdJson;
            String mp3Name = parseData.mp3;

            System.out.printf("Download info: |%s|%s|%s|%s|%s|%s|%s|%n", id, songName, songAuthor, imdJsonAuthor,
                imageName, imdJsonName, mp3Name);

            String saveImageName = fileName + imageName.substring(imageName.lastIndexOf("."));
            String saveImdJsonName =
                imdJsonFileName + imdJsonName.substring(imdJsonName.lastIndexOf(".", imdJsonName.lastIndexOf(".") - 1));
            String saveMp3Name = fileName + mp3Name.substring(mp3Name.lastIndexOf("."));

            downloadResource(RESOURCE_DOMAIN + "/" + imageName, storePath + File.separator + saveImageName);
            downloadResource(RESOURCE_DOMAIN + "/" + imdJsonName, storePath + File.separator + saveImdJsonName);
            downloadResource(RESOURCE_DOMAIN + "/" + mp3Name, storePath + File.separator + saveMp3Name);

            // mc使用png格式
            if (!saveImageName.endsWith(".png")) {
                String savePngImageName = saveImageName.substring(0, saveImageName.lastIndexOf(".")) + ".png";
                downloadResource(RESOURCE_DOMAIN + "/" + imageName, storePath + File.separator + savePngImageName);
            }

            System.out.println("Finish download, id: " + id);
            System.out.println("==========================================");
        }
    }

    private static ParseData parse(byte[] bytes) {

        // String dataInfo = new String(bytes);
        // String[] splitDataInfo = dataInfo.split(String.valueOf((char)65533));

        List<byte[]> list = new ArrayList<>();
        int start = -1;
        for (int i = 0; i < bytes.length; i++) {
            byte b = bytes[i];
            if (b < 0) {
                if (start != -1) {
                    list.add(Arrays.copyOfRange(bytes, start, i));
                    start = -1;
                }
                continue;
            }
            if (start == -1) {
                start = i;
            }
        }
        List<String> strList = list.stream().map(String::new).collect(Collectors.toList());

        String imageName = null;
        String imdJsonName = null;
        String mp3Name = null;
        for (String data : strList) {
            if (data.endsWith(".png") || data.endsWith(".jpg")) {
                imageName = data;
            } else if (data.endsWith(".imd.json")) {
                if (data.startsWith(":")) {
                    data = data.substring(1); // :xxx
                }
                imdJsonName = data;
            } else if (data.endsWith(".mp3")) {
                mp3Name = data;
            }
        }

        if (imageName == null || imdJsonName == null || mp3Name == null) {
            return null;
        }

        ParseData parseData = new ParseData();
        parseData.image = imageName;
        parseData.imdJson = imdJsonName;
        parseData.mp3 = mp3Name;
        return parseData;
    }

    private static class ParseData {
        String image;
        String imdJson;
        String mp3;
    }

    private static byte[] downloadResource(String url, String storePath) {
        File file = new File(storePath);
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            try {
                InputStream is = HttpClient.getInputStream(url);
                FileUtils.safeWrite(file, is);
                System.out.println("Download file success: " + storePath);
            } catch (Exception e) {
                // https://xxx/?xxx 需删除?
                int i = url.indexOf("/", url.indexOf("//") + 2);
                String host = url.substring(0, i);
                String path = url.substring(i);
                path = "/" + path.substring(2);
                String compatibleUrl = host + path;
                try {
                    InputStream is = HttpClient.getInputStream(compatibleUrl);
                    FileUtils.safeWrite(file, is);
                    System.out.println("Download file success: " + storePath);
                } catch (Exception e2) {
                    // throw new RuntimeException("Download file failed, url: " + url, e);
                    System.err.println("Download file failed, url: " + compatibleUrl);
                    return null;
                }
                // // throw new RuntimeException("Download file failed, url: " + url, e);
                // System.err.println("Download file failed, url: " + url);
                // return null;
            }
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            return IOUtils.readAsByteArray(fis);
        } catch (IOException e) {
            System.err.println("Read file failed, path: " + file.getAbsolutePath());
            return null;
        }
    }

}
