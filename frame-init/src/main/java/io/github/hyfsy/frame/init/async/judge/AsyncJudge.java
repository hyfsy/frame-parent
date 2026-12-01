
package io.github.hyfsy.frame.init.async.judge;

import java.util.ArrayList;
import java.util.List;

public class AsyncJudge {

    private final List<AsyncJudgeItem> items = new ArrayList<>();
    private boolean defaultValue = false;

    public static AsyncJudge create() {
        return new AsyncJudge();
    }

    public AsyncJudge with(AsyncPredicate predicate, Boolean matchValue) {
        AsyncJudgeItem item = new AsyncJudgeItem();
        item.predicate = predicate;
        item.matchValue =
            predicate.matchValue() != null ? predicate.matchValue() : matchValue != null ? matchValue : false;
        items.add(item);
        return this;
    }

    public AsyncJudge defaultValue(boolean defaultValue) {
        this.defaultValue = defaultValue;
        return this;
    }

    public boolean judge(String beanName, Object bean) {
        for (AsyncJudgeItem item : items) {
            boolean success = item.predicate.test(beanName, bean);
            if (success) {
                return item.matchValue;
            }
        }
        return this.defaultValue;
    }

    private static class AsyncJudgeItem {
        private AsyncPredicate predicate;
        private boolean matchValue;
    }
}
