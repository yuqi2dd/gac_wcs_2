package com.worldline.wcs.base.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WcsIdsTest {

    @Test
    void newUuidHexHasExpectedShape() {
        String id = WcsIds.newUuidHex();
        assertThat(id).hasSize(32);
        assertThat(id).doesNotContain("-");
    }
}
