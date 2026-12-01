
package io.github.hyfsy.frame.common.logger;

public class LoggerUtil {

    /**
     * TODO 有bug，日志等级刷新后，log对象会通过默认的配置文件重新刷新，导致此log的配置丢失
     * <p>
     * 自己方便用，避免配置文件
     * <p>
     * 同一日志对象多次操作会有问题，注意！！！
     * 
     * @param loggerName 日志名称
     * @param category 日志大类目
     * @param module 日志类目内模块
     * @return 日志对象，根据项目使用的实现
     */
    public static <T> T createLogger(String loggerName, String category, String module) {
        com.taobao.middleware.logger.Logger logger = com.taobao.middleware.logger.LoggerFactory.getLogger(loggerName);
        logger.activateAppenderWithTimeAndSizeRolling(category, module + ".log", "UTF-8", "10MB", "yyyy-MM-dd", 7);
        logger.activateAsync(4096, 0);
        // logger.setAdditivity(false);
        // LoggerHelper.setResourceBundle(productName, fileName);
        return (T)logger.getDelegate();
    }
}
