package com.example.data_interview.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVReader;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStreamReader;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InterviewService {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    public static final String STATE = "state";
    public static final String INSTANCE_ID = "instance_id";
    public static final String RUNNING = "running";
    public static final String RESOURCES_CSV = "static/resources.csv";
    public static final String METRICS_CSV = "static/metrics.csv";
    public static final String CPUUTILIZATION = "CPUUtilization";
    public static final String AVERAGE = "Average";
    public static final String INSTANCE_ID_RES = "InstanceId";

    @Cacheable(value = "instancesCache", key = "#arn + '-' + #start + '-' + #end")
    public Double averageCpu(String arn,
                           Instant start,
                           Instant end) {
        return getAvg(start, end, getInstances(arn, end));
    }

    public List<String> getInstances(String arn,
                                     Instant end) {
        List<String> instanceIds = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            ClassPathResource resource = new ClassPathResource(RESOURCES_CSV);

            try (CSVReader reader = new CSVReader(new InputStreamReader(resource.getInputStream()))) {
                String[] line;
                reader.readNext(); // skip header
                while ((line = reader.readNext()) != null) {
                    String resourceId = line[1];
                    if (arn != null && !resourceId.equalsIgnoreCase(arn)) {
                        continue;
                    }

                    String attributesJson = line[4];
                    Map<String, Object> attributes = objectMapper.readValue(attributesJson, Map.class);
                    String state = (String) attributes.get(STATE);

                    // filter by state
                    if (RUNNING.equalsIgnoreCase(state) && isCreatedWithinTimeFrame(end, line[5])) {
                        String instanceId = (String) attributes.get(INSTANCE_ID);
                        if (instanceId != null) {
                            instanceIds.add(instanceId);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return instanceIds;
    }

    private Double getAvg(Instant start, Instant end, List<String> instances) {
        if (instances.isEmpty()) {
            return 0.0;
        }
        List<Double> avgs = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            ClassPathResource resource = new ClassPathResource(METRICS_CSV);

            try (CSVReader reader = new CSVReader(new InputStreamReader(resource.getInputStream()))) {
                String[] line;
                reader.readNext(); // skip header
                while ((line = reader.readNext()) != null) {
                    if (CPUUTILIZATION.equalsIgnoreCase(line[1]) &&
                            AVERAGE.equalsIgnoreCase(line[2]) &&
                            isWithinTimeFrame(start, end, line[0])) {
                        try {
                            Map<String, String> dims = objectMapper.readValue(line[5], Map.class);
                            String instanceId = dims.get(INSTANCE_ID_RES);
                            if (instances.contains(instanceId)) {
                                avgs.add(Double.valueOf(line[3]));
                            }
                        } catch (Exception e) {
                            // Handle JSON parse errors per line
                            e.printStackTrace();
                        }
                    }
                }
            }
        } catch (Exception e) {
            // Handle file read errors
            e.printStackTrace();
        }

        return avgs.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(Double.NaN);
    }

    private boolean isWithinTimeFrame(Instant start, Instant end, String timestamp) {
        if (start == null && end == null)
            return true;

        LocalDateTime ldt = LocalDateTime.parse(timestamp, FORMATTER);
        Instant instant = ldt.toInstant(ZoneOffset.UTC);

        return (start == null || !instant.isBefore(start)) &&
                (end == null || !instant.isAfter(end));
    }

    private boolean isCreatedWithinTimeFrame(Instant end, String timestamp) {
        if (end == null)
            return true;

        LocalDateTime ldt = LocalDateTime.parse(timestamp, FORMATTER);
        Instant instant = ldt.toInstant(ZoneOffset.UTC);
        return !instant.isAfter(end);
    }
}
