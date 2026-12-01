

package io.github.hyfsy.common.progress;

import org.springframework.web.bind.annotation.*;

import io.github.hyfsy.common.constants.CommonApiConstants;
import io.github.hyfsy.frame.api.ApiExceptionHandler;
import io.github.hyfsy.frame.api.model.Response;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@Slf4j
@AllArgsConstructor
@RestController
@RequestMapping(CommonApiConstants.API_V4 + "/progress")
public class ProgressApi {

    @PostMapping("/create")
    @ApiExceptionHandler(apiId = 22071)
    public Response<String> createProgress() {
        return Response.success(Progress.generateProgressId());
    }

    @PostMapping("/stop")
    @ApiExceptionHandler(apiId = 22072)
    public Response<Void> stopProgress(@RequestParam("progressId") String progressId) {
        Progress.create(progressId).stop();
        return Response.success();
    }

    @GetMapping("/get")
    @ApiExceptionHandler(apiId = 22073)
    public Response<ProgressResponse> getProgress(@RequestParam("progressId") String progressId) {
        Progress progress = Progress.create(progressId);
        long pro = progress.get();
        if (pro == Progress.STOPPED_P) {
            pro = Progress.FINISHED_P;
        }
        boolean stopped = progress.isStopped();
        Object data = progress.getData();
        ProgressResponse response = new ProgressResponse();
        response.setProgress(pro);
        response.setStopped(stopped);
        response.setData(data);
        return Response.success(response);
    }

}
