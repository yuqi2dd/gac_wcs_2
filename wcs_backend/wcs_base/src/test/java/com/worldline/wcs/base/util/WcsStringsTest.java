package com.worldline.wcs.base.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WcsStringsTest {

    @Test
    void blankToNullTrimsOrReturnsNull() {
        assertThat(WcsStrings.blankToNull("  x  ")).isEqualTo("x");
        assertThat(WcsStrings.blankToNull(" ")).isNull();
        assertThat(WcsStrings.blankToNull(null)).isNull();
    }

    @Test
    void firstNonBlankReturnsFirstNonEmpty() {
        assertThat(WcsStrings.firstNonBlank(null, "  ", "b", "c")).isEqualTo("b");
        assertThat(WcsStrings.firstNonBlank()).isNull();
    }

    @Test
    void asStringHandlesFallback() {
        assertThat(WcsStrings.asString(null)).isNull();
        assertThat(WcsStrings.asString(1)).isEqualTo("1");
        assertThat(WcsStrings.asString(null, "fb")).isEqualTo("fb");
        assertThat(WcsStrings.asString("p", "fb")).isEqualTo("p");
    }
}
