
package io.github.hyfsy.frame.core.route.governance.lossless.notice.client;

import java.util.List;
import java.util.Map;

public interface LosslessNoticeClient {
    boolean goAway(String url, Map<String, List<String>> headers);
}
