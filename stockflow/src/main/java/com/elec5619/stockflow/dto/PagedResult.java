package com.elec5619.stockflow.dto;

import java.util.List;

public record PagedResult<T>(List<T> items, long itemCount) {}
