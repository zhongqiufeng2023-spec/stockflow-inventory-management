package com.elec5619.stockflow.dto;

import java.util.List;
import java.util.Map;

public record OrderSeriesResp(
        List<String> days,
        Map<String, List<Integer>> seriesByCategory
) {}


