package io.github.hyfsy.frame.plugin.api.impl.sql;

import io.github.hyfsy.frame.plugin.api.SqlPlugin;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public class FileSqlRunner implements SqlPlugin.SqlRunner {

    private static final String CHECK_SECTION = "----check----";
    private static final String SQL_SECTION = "----sql----";

    private static final String SECTION_SEPARATOR = "---";
    private static final String SECTION_CHECK = "check";
    private static final String SECTION_SQL = "sql";

    private static final String COMMENT_TOKEN = "--";

    private static final ExecuteMatcher COUNT_MATCHER = rs -> {
        return rs.next() && rs.getInt(1) > 0;
    };

    private final ExecuteMatcher matcher;

    private final ParseResult parseResult;

    private String separator = ";";

    public FileSqlRunner(InputStream inputStream) {
        this(inputStream, COUNT_MATCHER);
    }

    public FileSqlRunner(InputStream inputStream, ExecuteMatcher matcher) {
        if (inputStream == null) {
            throw new IllegalArgumentException("inputStream must not be null");
        }

        this.matcher = matcher;
        this.parseResult = parse(inputStream);
    }

    private ParseResult parse(InputStream inputStream) {
        ParseResult result = new ParseResult();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            StringBuilder currentSection = new StringBuilder();
            String currentSectionType = null; // "check" or "sql"
            String currentDbType = null; // null for default, "mysql", "oracle", etc.

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                // Check for section headers
                if (CHECK_SECTION.equals(line)) {
                    // Process previous section if exists
                    processSection(currentSection, currentSectionType, currentDbType, result);
                    currentSectionType = SECTION_CHECK;
                    currentDbType = null;
                    currentSection = new StringBuilder();
                    continue;
                } else if (SQL_SECTION.equals(line)) {
                    // Process previous section if exists
                    processSection(currentSection, currentSectionType, currentDbType, result);
                    currentSectionType = SECTION_SQL;
                    currentDbType = null;
                    currentSection = new StringBuilder();
                    continue;
                } else if (line.startsWith(SECTION_SEPARATOR) && line.endsWith(SECTION_SEPARATOR) && line.length() > 6) {
                    // Database-specific section (e.g., ---mysql---)
                    String dbType = line.substring(3, line.length() - 3).toLowerCase();
                    // Process previous section if exists
                    processSection(currentSection, currentSectionType, currentDbType, result);
                    currentDbType = dbType;
                    currentSection = new StringBuilder();
                    continue;
                }

                // Skip comments
                if (line.startsWith(COMMENT_TOKEN)) {
                    continue;
                }

                // Skip empty lines
                if (line.isEmpty()) {
                    continue;
                }

                // Add line to current section
                if (currentSection.length() > 0) {
                    currentSection.append(" ");
                }
                currentSection.append(line);
            }

            // Process the last section
            processSection(currentSection, currentSectionType, currentDbType, result);

        } catch (IOException e) {
            throw new RuntimeException("Failed to parse SQL input stream", e);
        }

        // Validate that we found at least one valid section
        if (result.getCheckSqlList().isEmpty() && result.getSqlList().isEmpty()
                && result.getDatabaseTypeCheckSqlMap().isEmpty()
                && result.getDatabaseTypeSqlMap().isEmpty()) {
            throw new IllegalStateException(
                "No valid SQL sections found in input stream."
                + " Expected ----check---- or ----sql---- section headers.");
        }

        return result;
    }

    private void processSection(StringBuilder section, String sectionType,
                                 String dbType, ParseResult result) {
        if (section.length() == 0 || sectionType == null) {
            return;
        }

        String[] statements = section.toString().split("\\s*" + Pattern.quote(separator) + "\\s*");
        for (String statement : statements) {
            String trimmedStatement = statement.trim();
            if (trimmedStatement.isEmpty()) {
                continue;
            }
            trimmedStatement += separator;

            if (SECTION_CHECK.equals(sectionType)) {
                if (dbType == null) {
                    result.addCheckSql(trimmedStatement);
                } else {
                    result.addCheckSqlByType(dbType, trimmedStatement);
                }
            } else if (SECTION_SQL.equals(sectionType)) {
                if (dbType == null) {
                    result.addSql(trimmedStatement);
                } else {
                    result.addSqlByType(dbType, trimmedStatement);
                }
            }
        }
    }

    @Override
    public List<String> sqlList(String dbType) {
        List<String> list = new ArrayList<>();
        list.addAll(parseResult.getSqlList());
        list.addAll(parseResult.getSqlListByType(dbType));
        return list;
    }

    @Override
    public boolean executed(Connection connection, String dbType) throws SQLException {
        if (connection == null) {
            throw new IllegalArgumentException("connection must not be null");
        }

        List<String> checkSqlList = new ArrayList<>();
        checkSqlList.addAll(parseResult.getCheckSqlList());
        checkSqlList.addAll(parseResult.getCheckSqlListByType(dbType));

        for (String checkSql : checkSqlList) {
            try (Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery(checkSql)) {
                boolean match = matcher.match(resultSet);
                if (!match) {
                    return false;
                }
            }
        }
        return true;
    }

    public String getSeparator() {
        return separator;
    }

    public void setSeparator(String separator) {
        this.separator = separator;
    }

    private static class ParseResult {

        private final List<String> checkSqlList = new ArrayList<>();
        private final Map<String, List<String>> databaseTypeCheckSqlMap = new LinkedHashMap<>();
        private final List<String> sqlList = new ArrayList<>();
        private final Map<String, List<String>> databaseTypeSqlMap = new LinkedHashMap<>();

        // Package-private methods for internal modification
        void addCheckSql(String sql) {
            checkSqlList.add(sql);
        }

        void addCheckSqlByType(String dbType, String sql) {
            databaseTypeCheckSqlMap
                    .computeIfAbsent(dbType, k -> new ArrayList<>())
                    .add(sql);
        }

        void addSql(String sql) {
            sqlList.add(sql);
        }

        void addSqlByType(String dbType, String sql) {
            databaseTypeSqlMap
                    .computeIfAbsent(dbType, k -> new ArrayList<>())
                    .add(sql);
        }

        public List<String> getCheckSqlList() {
            return Collections.unmodifiableList(checkSqlList);
        }

        public List<String> getCheckSqlListByType(String dbType) {
            List<String> sqlList = getDatabaseTypeCheckSqlMap().get(dbType);
            return sqlList == null ? Collections.emptyList() : Collections.unmodifiableList(sqlList);
        }

        public Map<String, List<String>> getDatabaseTypeCheckSqlMap() {
            return Collections.unmodifiableMap(databaseTypeCheckSqlMap);
        }

        public List<String> getSqlList() {
            return Collections.unmodifiableList(sqlList);
        }

        public List<String> getSqlListByType(String dbType) {
            List<String> sqlList = getDatabaseTypeSqlMap().get(dbType);
            return sqlList == null ? Collections.emptyList() : Collections.unmodifiableList(sqlList);
        }

        public Map<String, List<String>> getDatabaseTypeSqlMap() {
            return Collections.unmodifiableMap(databaseTypeSqlMap);
        }
    }

    public interface ExecuteMatcher {
        boolean match(ResultSet rs) throws SQLException;
    }
}
