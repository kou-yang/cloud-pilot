package com.cloudpilot.common.base.context;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import java.util.Map;

/**
 * Spring 上下文静态持有者，供非 Spring 管理的组件（如 logback appender）获取 Bean
 */
public class SpringContextHolder implements ApplicationContextAware {

    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        SpringContextHolder.applicationContext = applicationContext;
    }

    public static ApplicationContext getApplicationContext() {
        return applicationContext;
    }

    public static Object getBean(String name) {
        return requireContext().getBean(name);
    }

    public static <T> T getBean(String name, Class<T> requiredType) {
        return requireContext().getBean(name, requiredType);
    }

    public static <T> T getBean(Class<T> requiredType) {
        return requireContext().getBean(requiredType);
    }

    public static <T> ObjectProvider<T> getBeanProvider(Class<T> requiredType) {
        return requireContext().getBeanProvider(requiredType);
    }

    public static boolean containsBean(String name) {
        return requireContext().containsBean(name);
    }

    public static boolean isSingleton(String name) {
        return requireContext().isSingleton(name);
    }

    public static Class<?> getType(String name) {
        return requireContext().getType(name);
    }

    public static <T> Map<String, T> getBeansOfType(Class<T> type) {
        return requireContext().getBeansOfType(type);
    }

    public static String[] getAliases(String name) {
        return requireContext().getAliases(name);
    }

    private static ApplicationContext requireContext() {
        if (applicationContext == null) {
            throw new IllegalStateException("Spring 上下文尚未初始化");
        }
        return applicationContext;
    }
}
