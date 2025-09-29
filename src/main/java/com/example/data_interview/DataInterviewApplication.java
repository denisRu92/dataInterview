package com.example.data_interview;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class DataInterviewApplication {

    public static void main(String[] args) {
        SpringApplication.run(DataInterviewApplication.class, args);
    }

}
