package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule;

import io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate.rule.enums.Condition;

public class Conditioner {

    private final Condition condition;
    boolean allMatch = true;
    boolean anyMatch = false;

    public Conditioner(Condition condition) {
        this.condition = condition;
    }

    public boolean checkAndHasFastResult(boolean result) {
        if (result) {
            anyMatch = true;
            if (condition == Condition.ANY) {
                return true;
            }
        } else {
            allMatch = false;
            if (condition == Condition.AND) {
                return false;
            }
        }
        return false;
    }

    public boolean getResult() {
        return condition == Condition.AND ? allMatch : anyMatch;
    }
}
