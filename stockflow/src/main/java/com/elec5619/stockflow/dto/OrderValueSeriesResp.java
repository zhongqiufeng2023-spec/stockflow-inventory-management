package com.elec5619.stockflow.dto;

import java.util.List;
import java.util.Map;

public record OrderValueSeriesResp(
        List<String> months,
        Map<String, List<Double>> seriesByCategory
) {}
