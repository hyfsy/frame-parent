
package io.github.hyfsy.frame.message.transaction.table.process;

import java.util.Set;

public interface Processor<Task> {

    void processFullTasks();

    void processDeltaTasks(Set<Task> tasks);

    default void init() {}

    default void destroy() {}

}
