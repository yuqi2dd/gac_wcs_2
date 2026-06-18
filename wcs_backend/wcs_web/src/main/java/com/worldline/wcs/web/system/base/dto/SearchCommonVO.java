package com.worldline.wcs.web.system.base.dto;

import java.util.List;

public class SearchCommonVO<T> {
    private int pageIndex = 1;
    private int pageSize = 10;
    private T filters;
    private List<Object> sort;
    private List<Object> filter;

    public int getPageIndex() { return pageIndex; }
    public void setPageIndex(int pageIndex) { this.pageIndex = pageIndex; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public T getFilters() { return filters; }
    public void setFilters(T filters) { this.filters = filters; }
    public List<Object> getSort() { return sort; }
    public void setSort(List<Object> sort) { this.sort = sort; }
    public List<Object> getFilter() { return filter; }
    public void setFilter(List<Object> filter) { this.filter = filter; }
}
