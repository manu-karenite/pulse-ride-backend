package org.example.pulseridedriver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PulseRideDriverApplication {

    public static void main(String[] args) {
        SpringApplication.run(PulseRideDriverApplication.class, args);
    }
}
