package cn.kdaiy.common.boot.beans;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * SpringContext 工具类
 *
 * @author: PengHao
 * @date: 2023/11/20 16:21:03
 * @version: v1.0
 */
@Component
public class SpringContextUtils  implements ApplicationContextAware {

    private static ApplicationContext ac;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ac = applicationContext;
    }

    public static <T> T getBean(Class<T> clazz){
        return ac.getBean(clazz);
    }

    public static Object getBean(String beanName){
        return ac.getBean(beanName);
    }

    public static <T> Map<String, T> getBeans(Class<T> clazz){
        return ac.getBeansOfType(clazz);
    }

}
