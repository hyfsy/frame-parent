package io.github.hyfsy.frame.backup;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;

/**
 * 收集 baseDir 下的 git 仓库, 将每个仓库的 remote origin url 与相对 baseDir 的路径
 * 以 JSON 数组写入目标文件: [{"url": "...", "path": "..."}, ...]
 *
 * 规则:
 * 1. 目录下存在 .git(文件或目录, 兼容 worktree/submodule) 视为 git 仓库, 不再深入其内部;
 * 2. 自 baseDir(第 0 层) 起最多向下搜索 5 层;
 * 3. url 取 .git/config 中 [remote "origin"] 的 url 值, 无 origin 时为 null。
 */
public class GitCollector {

    private static final int MAX_DEPTH = 5;

    public static void collect(File baseDir, List<File> gitRepos) {
        walk(baseDir, 0, gitRepos);
    }

    private static void walk(File dir, int depth, List<File> gitRepos) {
        if (depth > MAX_DEPTH) {
            return;
        }
        if (new File(dir, ".git").exists()) {
            gitRepos.add(dir);
            return;
        }
        File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                walk(child, depth + 1, gitRepos);
            }
        }
    }

    /** 读取仓库 remote origin 的 url, 无 origin 或读取失败返回 null。 */
    static String readOriginUrl(File repoDir) {
        File gitDir = new File(repoDir, ".git");
        if (gitDir.isFile()) {
            // worktree/submodule: .git 为指针文件 "gitdir: <path>"(相对仓库目录)
            String pointer = readFirstLine(gitDir);
            if (pointer == null || !pointer.startsWith("gitdir:")) {
                return null;
            }
            String gitdirPath = pointer.substring("gitdir:".length()).trim();
            File resolved = new File(gitdirPath);
            gitDir = resolved.isAbsolute() ? resolved : new File(repoDir, gitdirPath);
        }
        File config = new File(gitDir, "config");
        if (!config.isFile()) {
            return null;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(config), StandardCharsets.UTF_8))) {
            boolean inOrigin = false;
            String url = null;
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("[")) {
                    inOrigin = trimmed.equals("[remote \"origin\"]");
                } else if (inOrigin) {
                    int eq = trimmed.indexOf('=');
                    if (eq > 0 && trimmed.substring(0, eq).trim().equals("url")) {
                        url = trimmed.substring(eq + 1).trim();
                    }
                }
            }
            return url;
        } catch (IOException e) {
            System.err.println("WARN: cannot read " + config.getAbsolutePath() + ": " + e.getMessage());
        }
        return null;
    }

    private static String readFirstLine(File file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            return reader.readLine();
        } catch (IOException e) {
            System.err.println("WARN: cannot read " + file.getAbsolutePath() + ": " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        args = new String[]{"E:\\test\\source", "E:\\test\\source_git_repos.json"};
        if (args.length < 2) {
            System.err.println("Usage: java GitCollector <baseDir> <outputFile>");
            System.exit(1);
        }
        File baseDir = new File(args[0]);
        if (!baseDir.isDirectory()) {
            System.err.println("Not a directory: " + baseDir.getAbsolutePath());
            System.exit(1);
        }
        List<File> gitRepos = new ArrayList<File>();
        collect(baseDir, gitRepos);

        List<Map<String, Object>> entries = new ArrayList<Map<String, Object>>();
        for (File repo : gitRepos) {
            Map<String, Object> entry = new LinkedHashMap<String, Object>();
            entry.put("url", readOriginUrl(repo));
            String rel = baseDir.toPath().relativize(repo.toPath()).toString()
                    .replace(File.separatorChar, '/');
            entry.put("path", rel.isEmpty() ? "." : rel);
            entries.add(entry);
        }
        String json = JSON.toJSONString(entries, SerializerFeature.PrettyFormat,
                SerializerFeature.WriteMapNullValue);

        File outputFile = new File(args[1]);
        try {
            Files.write(outputFile.toPath(), (json + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("Cannot write " + outputFile.getAbsolutePath() + ": " + e.getMessage());
            System.exit(1);
        }
        System.out.println("Wrote " + entries.size() + " git repos to " + outputFile.getAbsolutePath());
    }
}
