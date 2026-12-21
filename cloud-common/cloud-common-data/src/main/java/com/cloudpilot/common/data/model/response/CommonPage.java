package com.cloudpilot.common.data.model.response;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * 通用分页结果
 *
 * @param <T> 数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "通用分页结果")
public class CommonPage<T> {

    @Schema(description = "当前页数据")
    private List<T> records;

    @Schema(description = "总记录数")
    private Long total;

    public static <T> CommonPage<T> restPage(List<T> list, Long total) {
        return new CommonPage<>(list, total);
    }

    public static <T> CommonPage<T> restPage(IPage<T> page) {
        return new CommonPage<>(page.getRecords(), page.getTotal());
    }

    public static <T> CommonPage<T> emptyPage() {
        return new CommonPage<>(Collections.emptyList(), 0L);
    }
}
