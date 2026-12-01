

package io.github.hyfsy.common.progress;

import lombok.Data;
import lombok.Getter;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@Getter
@Data
public class ProgressResponse {
    private Long progress;
    private Boolean stopped;
    private Object data;
}
