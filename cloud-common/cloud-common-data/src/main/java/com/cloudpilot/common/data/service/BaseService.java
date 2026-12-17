package com.cloudpilot.common.data.service;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.commons.collections4.CollectionUtils;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 基础 Service，提供常用单表查询/删除方法
 *
 * @param <T> 实体类型
 */
public interface BaseService<T> extends IService<T> {

    /**
     * 根据主键集合查询，空集合直接返回空列表
     */
    @Override
    default List<T> listByIds(Collection<? extends Serializable> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return Collections.emptyList();
        }
        return IService.super.listByIds(idList);
    }

    /**
     * 根据单个字段等值查询一条记录
     */
    default T getBy(SFunction<T, ?> column, Object value) {
        return lambdaQuery().eq(column, value).one();
    }

    /**
     * 根据两个字段等值查询一条记录
     */
    default T getBy(SFunction<T, ?> columnOne, Object valueOne, SFunction<T, ?> columnTwo, Object valueTwo) {
        return lambdaQuery().eq(columnOne, valueOne).eq(columnTwo, valueTwo).one();
    }

    /**
     * 根据单个字段等值查询列表
     */
    default List<T> listBy(SFunction<T, ?> column, Object value) {
        return lambdaQuery().eq(column, value).list();
    }

    /**
     * 根据两个字段等值查询列表
     */
    default List<T> listBy(SFunction<T, ?> columnOne, Object valueOne, SFunction<T, ?> columnTwo, Object valueTwo) {
        return lambdaQuery().eq(columnOne, valueOne).eq(columnTwo, valueTwo).list();
    }

    /**
     * 根据字段 IN 查询列表，空集合直接返回空列表
     */
    default List<T> listIn(SFunction<T, ?> column, Collection<?> values) {
        if (CollectionUtils.isEmpty(values)) {
            return Collections.emptyList();
        }
        return lambdaQuery().in(column, values).list();
    }

    /**
     * 根据单个字段等值删除
     */
    default boolean removeBy(SFunction<T, ?> column, Object value) {
        return lambdaUpdate().eq(column, value).remove();
    }

    /**
     * 根据两个字段等值删除
     */
    default boolean removeBy(SFunction<T, ?> columnOne, Object valueOne, SFunction<T, ?> columnTwo, Object valueTwo) {
        return lambdaUpdate().eq(columnOne, valueOne).eq(columnTwo, valueTwo).remove();
    }

    /**
     * 根据字段 IN 删除，空集合直接返回成功
     */
    default boolean removeIn(SFunction<T, ?> column, Collection<?> value) {
        if (CollectionUtils.isEmpty(value)) {
            return true;
        }
        return lambdaUpdate().in(column, value).remove();
    }
}
