package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate;

public class TagConstants {

    public static final String BASE = "_base";

    public static boolean isBaseTag(String tag) {
        return tag == null || tag.isEmpty() || BASE.equals(tag);
    }
}
