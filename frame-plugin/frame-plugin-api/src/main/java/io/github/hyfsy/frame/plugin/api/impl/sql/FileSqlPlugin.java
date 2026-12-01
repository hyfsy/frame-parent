package io.github.hyfsy.frame.plugin.api.impl.sql;

import io.github.hyfsy.frame.plugin.api.SqlPlugin;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class FileSqlPlugin implements SqlPlugin {

    private final String baseDir;
    private final String[] sqlFilePaths;

    public FileSqlPlugin(String baseDir, String... sqlFilePaths) {
        this.baseDir = baseDir;
        this.sqlFilePaths = sqlFilePaths;
    }

    @Override
    public List<SqlRunner> sqlRunners() {
        List<SqlRunner> sqlRunners = new ArrayList<>();
        for (String sqlFilePath : sqlFilePaths) {
            String resourcePath = getResourcePath(sqlFilePath);
            checkDuplicated(resourcePath);
            sqlRunners.add(createSqlRunner(resourcePath));
        }
        return sqlRunners;
    }

    private String getResourcePath(String sqlFilePath) {
        String slash = "";
        if (baseDir != null && !baseDir.isEmpty() && !baseDir.endsWith("/") && !sqlFilePath.startsWith("/")) {
            slash = "/";
        }
        String finalResourcesPath = baseDir + slash + sqlFilePath;
        if (finalResourcesPath.startsWith("/")) {
            finalResourcesPath = finalResourcesPath.substring(1);
        }
        return finalResourcesPath;
    }

    private void checkDuplicated(String resourcePath) {
        try {
            List<URL> urls = Collections.list(getClass().getClassLoader().getResources(resourcePath));
            if (urls.isEmpty()) {
                throw new IllegalArgumentException("Sql file resource not found: " + resourcePath);
            }
            if (urls.size() > 1) {
                String urlsString = urls.stream().map(URL::getPath).collect(Collectors.joining(", "));
                throw new IllegalStateException("Duplicate sql file resource in " + resourcePath + ": " + urlsString);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected SqlRunner createSqlRunner(String resourcePath) {
        return new FileSqlRunner(getClass().getClassLoader().getResourceAsStream(resourcePath));
    }
}
