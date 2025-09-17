package com.elec5619.stockflow.dto;

import java.util.List;

public record SearchRequest(
        PaginationModel paginationModel,
        FilterModel filterModel,
        List<SortItem> sortModel
) {
    public record PaginationModel(Integer page, Integer pageSize) {}
    public record FilterModel(List<FilterItem> items, List<String> quickFilterValues) {}
    public record FilterItem(String field, String operator, Object value) {}
    public record SortItem(String field, String sort) {}
}
