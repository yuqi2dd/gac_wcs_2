package com.worldline.wcs.base.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldline.wcs.base.model.WcsException;
import org.junit.jupiter.api.Test;

class WcsValidationTest {

    @Test
    void requireTextTrimsValue() {
        assertThat(WcsValidation.requireText("  abc  ", "ERR", "msg")).isEqualTo("abc");
    }

    @Test
    void requireTextThrowsWithErrorCode() {
        assertThatThrownBy(() -> WcsValidation.requireText("  ", "MY_CODE", "不能为空"))
                .isInstanceOf(WcsException.class)
                .satisfies(ex -> {
                    WcsException wcs = (WcsException) ex;
                    assertThat(wcs.getCode()).isEqualTo("MY_CODE");
                    assertThat(wcs.getMessage()).isEqualTo("不能为空");
                });
    }
}
