
package io.github.hyfsy.frame.database.mbp.config;

import io.github.hyfsy.frame.database.mbp.compatible.MybatisEnumTypeHandler;
import org.apache.ibatis.session.Configuration;

import com.baomidou.mybatisplus.autoconfigure.ConfigurationCustomizer;
import com.baomidou.mybatisplus.core.MybatisConfiguration;

public class TypeHandlerMybatisConfigurationCustomizer implements ConfigurationCustomizer {

    @Override
    public void customize(Configuration configuration) {
        if (!(configuration instanceof MybatisConfiguration)) {
            return;
        }

        MybatisConfiguration config = (MybatisConfiguration)configuration;
        config.setDefaultEnumTypeHandler(MybatisEnumTypeHandler.class); // 自定义枚举，额外支持默认int值
        // config.getTypeHandlerRegistry().register(String.class, JdbcType.BINARY, new ByteArrayToStringTypeHandler()); // uuid处理
    }
}
