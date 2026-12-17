package com.cloudpilot.common.data.model.response;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CommonPageTest {

    @Test
    void shouldBuildFromListAndTotal() {
        CommonPage<String> page = CommonPage.restPage(List.of("a", "b"), 2L);
        assertThat(page.getRecords()).containsExactly("a", "b");
        assertThat(page.getTotal()).isEqualTo(2L);
    }

    @Test
    void shouldBuildFromMyBatisPlusPage() {
        Page<String> mpPage = Page.of(1, 10);
        mpPage.setRecords(List.of("a"));
        mpPage.setTotal(1);
        CommonPage<String> page = CommonPage.restPage(mpPage);
        assertThat(page.getRecords()).containsExactly("a");
        assertThat(page.getTotal()).isEqualTo(1L);
    }

    @Test
    void shouldReturnEmptyPage() {
        CommonPage<String> page = CommonPage.emptyPage();
        assertThat(page.getRecords()).isEmpty();
        assertThat(page.getTotal()).isZero();
    }
}
