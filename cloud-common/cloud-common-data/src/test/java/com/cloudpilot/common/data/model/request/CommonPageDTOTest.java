package com.cloudpilot.common.data.model.request;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CommonPageDTOTest {

    @Test
    void shouldBuildPageWithDefaultValues() {
        CommonPageDTO dto = new CommonPageDTO();
        Page<TestEntity> page = dto.startMpPage(TestEntity.class);
        assertThat(page.getCurrent()).isEqualTo(1);
        assertThat(page.getSize()).isEqualTo(10);
        assertThat(page.orders()).isEmpty();
    }

    @Test
    void shouldConvertCamelCaseFieldToSnakeCaseOrder() {
        CommonPageDTO.Sort sort = new CommonPageDTO.Sort();
        sort.setField("userName");
        sort.setOrder("desc");
        CommonPageDTO dto = new CommonPageDTO();
        dto.setSort(List.of(sort));

        Page<TestEntity> page = dto.startMpPage(TestEntity.class);

        assertThat(page.orders()).hasSize(1);
        assertThat(page.orders().get(0).getColumn()).isEqualTo("user_name");
        assertThat(page.orders().get(0).isAsc()).isFalse();
    }

    @Test
    void shouldIgnoreUnknownSortField() {
        CommonPageDTO.Sort sort = new CommonPageDTO.Sort();
        sort.setField("notExists");
        sort.setOrder("asc");
        CommonPageDTO dto = new CommonPageDTO();
        dto.setSort(List.of(sort));

        Page<TestEntity> page = dto.startMpPage(TestEntity.class);

        assertThat(page.orders()).isEmpty();
    }

    @Test
    void shouldIgnoreBlankSort() {
        CommonPageDTO.Sort sort = new CommonPageDTO.Sort();
        sort.setField(" ");
        sort.setOrder("asc");
        CommonPageDTO dto = new CommonPageDTO();
        dto.setSort(List.of(sort));

        Page<TestEntity> page = dto.startMpPage(TestEntity.class);

        assertThat(page.orders()).isEmpty();
    }

    static class TestEntity {
        private String id;
        private String userName;
        private LocalDateTime createTime;
    }
}
