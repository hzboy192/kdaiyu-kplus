package cn.kdaiy.common.boot.config;

import cn.hutool.core.date.DatePattern;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.support.config.FastJsonConfig;
import com.alibaba.fastjson2.support.spring.http.converter.FastJsonHttpMessageConverter;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * fastjson2 配置
 *
 * @author: Francis
 * @date: 2025/1/4 16:41:19
 * @version: v1.0
 */
@Configuration
public class FastJson2Config {

    @Bean
    public HttpMessageConverters fastJsonConfigure() {
        
        FastJsonHttpMessageConverter converter = new FastJsonHttpMessageConverter();
        FastJsonConfig fastJsonConfig = new FastJsonConfig();
        fastJsonConfig.setDateFormat(DatePattern.NORM_DATETIME_PATTERN);
        fastJsonConfig.setCharset(StandardCharsets.UTF_8);
        fastJsonConfig.setReaderFeatures(
                //字段如 vBtn  会被转为 VBtn  处理这样的问题
                JSONReader.Feature.SupportSmartMatch,
                JSONReader.Feature.SupportArrayToBean,
                //对读取到的字符串值做trim处理
                JSONReader.Feature.TrimString);
        
        fastJsonConfig.setWriterFeatures(
                // /字段如 vBtn  会被转为 VBtn  处理这样的问题
                JSONWriter.Feature.FieldBased,
                //将List类型的null转成[]
                JSONWriter.Feature.WriteNullListAsEmpty
                //将String类型的null转成""
                // JSONWriter.Feature.WriteNullStringAsEmpty,
                //将Boolean类型的null转成false
                // JSONWriter.Feature.WriteNullBooleanAsFalse
        );
        
        List<MediaType> fastMediaTypes = new ArrayList<>();
        fastMediaTypes.add(MediaType.APPLICATION_JSON);

        converter.setSupportedMediaTypes(fastMediaTypes);
        converter.setFastJsonConfig(fastJsonConfig);
        return new HttpMessageConverters(converter);
    }
    
}
