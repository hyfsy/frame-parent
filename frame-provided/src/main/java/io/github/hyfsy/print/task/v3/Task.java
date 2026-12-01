
package io.github.hyfsy.print.task.v3;

import java.util.Map;

/**
 * 任务接口
 */
public interface Task {

    public static class TaskInfo {

        public String getAppName() {
            return null;
        }

        public Map<String, String> getMetadata() {
            return null;
        }
    }

    public static class Executor {

        public String getHost() {
            return null;
        }

        public int getPort() {
            return 0;
        }

        public Map<String, String> getMetadata() {
            return null;
        }
    }
}
