package com.example.backend_gathertogether;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class BackendGatherTogetherApplication {

    public static void main(String[] args) {
        SpringApplication.run(BackendGatherTogetherApplication.class, args);
    }

}
