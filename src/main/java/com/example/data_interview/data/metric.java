package com.example.data_interview.data;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@Builder
public class metric {
    //    timestamp,metric_name,statistic,value,unit,dimensions
    private Instant timestamp;
    private String metricName;
}
