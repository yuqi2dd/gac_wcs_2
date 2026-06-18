package com.worldline.wcs.web.system.base.dto;

import java.util.List;

public record PageInfo<T>(int pageIndex, int pageSize, long total, List<T> list) {
    public static <T> PageInfo<T> of(int pageIndex, int pageSize, long total, List<T> list) {
        return new PageInfo<>(pageIndex, pageSize, total, list == null ? List.of() : list);
    }
}
