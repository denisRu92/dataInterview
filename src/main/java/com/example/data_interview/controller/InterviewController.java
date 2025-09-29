package com.example.data_interview.controller;

import com.example.data_interview.data.Response;
import com.example.data_interview.service.InterviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequiredArgsConstructor
public class InterviewController {
    private final InterviewService interviewService;

    @GetMapping(path = "api/v1/cpu-usage")
    public Response cpuUsage(
            @RequestParam(name = "arn", required = false) String arn,
            @RequestParam(name = "start", required = false) Instant start,
            @RequestParam(name = "end", required = false) Instant end
    ) {
        return Response.builder()
                .averageCpuUtilization(interviewService.averageCpu(arn, start, end))
                .build();
    }
}
