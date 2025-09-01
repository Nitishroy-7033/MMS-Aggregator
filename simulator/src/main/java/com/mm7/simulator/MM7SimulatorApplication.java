package com.mm7.simulator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MM7SimulatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(MM7SimulatorApplication.class, args);
    }
}
