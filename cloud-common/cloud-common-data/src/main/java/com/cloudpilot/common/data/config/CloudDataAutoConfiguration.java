package com.cloudpilot.common.data.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.DataPermissionInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.cloudpilot.common.data.aspect.DataScopeAspect;
import com.cloudpilot.common.data.handler.CustomDataPermissionHandler;
import com.cloudpilot.common.data.handler.MyMetaObjectHandler;
import com.cloudpilot.common.data.provider.DataScopeProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * 数据层公共模块自动装配
 */
@AutoConfiguration
@ConditionalOnClass(MybatisPlusInterceptor.class)
public class CloudDataAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CustomDataPermissionHandler customDataPermissionHandler(
            ObjectProvider<DataScopeProvider> providerProvider) {
        return new CustomDataPermissionHandler(providerProvider);
    }

    @Bean
    @ConditionalOnMissingBean
    public DataScopeAspect dataScopeAspect() {
        return new DataScopeAspect();
    }

    @Bean
    @ConditionalOnMissingBean
    public MybatisPlusInterceptor mybatisPlusInterceptor(CustomDataPermissionHandler customDataPermissionHandler) {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new DataPermissionInterceptor(customDataPermissionHandler));
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    @Bean
    @ConditionalOnMissingBean(MetaObjectHandler.class)
    public MyMetaObjectHandler myMetaObjectHandler() {
        return new MyMetaObjectHandler();
    }
}
