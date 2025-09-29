package com.example.data_interview.data;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Response {
    private Double averageCpuUtilization;
}
