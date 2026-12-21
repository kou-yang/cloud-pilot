package com.cloudpilot.common.data.model.request;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.reflect.FieldUtils;

import java.lang.reflect.Field;
import java.util.List;

/**
 * 通用分页请求
 */
@Data
@Schema(description = "通用分页请求参数")
public class CommonPageDTO {

    @Schema(description = "页索引，从1开始", example = "1")
    @Min(value = 1, message = "页索引最小为1")
    private Integer pageIndex = 1;

    @Schema(description = "页大小，最大100", example = "10")
    @Min(value = 1, message = "页大小最小为1")
    @Max(value = 100, message = "页大小最大为100")
    private Integer pageSize = 10;

    @Schema(description = "排序条件")
    @Valid
    private List<Sort> sort;

    @Data
    @Schema(description = "排序条件")
    public static class Sort {

        @Schema(description = "排序字段（实体属性名）", example = "createTime",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "排序字段不能为空")
        private String field;

        @Schema(description = "排序方式：asc-升序，desc-降序", example = "desc",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "排序方式不能为空")
        private String order;
    }

    public <T> Page<T> startMpPage(Class<T> clazz) {
        Page<T> page = Page.of(this.pageIndex, this.pageSize);
        this.addOrder(page, clazz);
        return page;
    }

    private <T> void addOrder(Page<T> page, Class<T> clazz) {
        if (CollectionUtils.isEmpty(this.sort)) {
            return;
        }
        List<String> fieldNameList = FieldUtils.getAllFieldsList(clazz).stream()
                .map(Field::getName)
                .toList();
        for (Sort s : this.sort) {
            if (StringUtils.isAnyBlank(s.getField(), s.getOrder())) {
                continue;
            }
            // 跳过非法字段，防止 SQL 注入
            if (!fieldNameList.contains(s.getField())) {
                continue;
            }
            boolean isAsc = "asc".equalsIgnoreCase(s.getOrder());
            String column = s.getField().replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
            page.addOrder(isAsc ? OrderItem.asc(column) : OrderItem.desc(column));
        }
    }
}
