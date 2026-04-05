package org.example.pulseridedriver.configuration;

import static org.example.util.Constants.*;

import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.example.event.DriverStatusEvent;
import org.example.event.RideRequestEvent;
import org.example.model.DriverRideStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class DriverSimulator {

    private final KafkaTemplate<String, DriverStatusEvent> kafkaTemplate;
    private final List<DriverStatusEvent> drivers = new CopyOnWriteArrayList<>();

    public DriverSimulator(KafkaTemplate<String, DriverStatusEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @PostConstruct
    public void init() {
        for (int i = 0; i < 20; i++) {
            DriverStatusEvent.DriverStatusEventBuilder driverStatusBuilder = DriverStatusEvent.builder();
            driverStatusBuilder.driverId("driver-" + (i + 1));
            driverStatusBuilder.latitude(randomInRange(MIN_LAT, MAX_LAT));
            driverStatusBuilder.longitude(randomInRange(MIN_LNG, MAX_LNG));
            driverStatusBuilder.driverRideStatus(DriverRideStatus.AVAILABLE);
            driverStatusBuilder.timestamp(Instant.now().toString());
            drivers.add(driverStatusBuilder.build());
        }
    }

    @Scheduled(fixedDelay = 2000)
    public void tick() {
        for (DriverStatusEvent driver : drivers) {
            if (DriverRideStatus.AVAILABLE.equals(driver.getDriverRideStatus())) {
                nudge(driver);
                publish(driver);
            }
        }
    }

    @KafkaListener(topics = KAFKA_TOPIC_RIDE_STATUS)
    public void onRideStatus(final RideRequestEvent rideRequestEvent) {
        switch (rideRequestEvent.getStatus()) {
            case STARTED -> {
                drivers.stream()
                        .filter(d -> d.getDriverId().equals(rideRequestEvent.getDriverId()))
                        .findFirst()
                        .ifPresent(d -> d.setDriverRideStatus(DriverRideStatus.ON_TRIP));
            }
            case COMPLETED, CANCELLED -> {
                drivers.stream()
                        .filter(d -> d.getDriverId().equals(rideRequestEvent.getDriverId()))
                        .findFirst()
                        .ifPresent(d -> d.setDriverRideStatus(DriverRideStatus.AVAILABLE));
            }
        }
    }

    private void nudge(DriverStatusEvent driver) {
        driver.setLatitude(driver.getLatitude() + (Math.random() - 0.5) * 0.001);
        driver.setLongitude(driver.getLongitude() + (Math.random() - 0.5) * 0.001);
    }

    private void publish(DriverStatusEvent driver) {
        kafkaTemplate.send(KAFKA_TOPIC_DRIVER_STATUS, driver.getDriverId(), driver);
    }

    private double randomInRange(double min, double max) {
        return min + Math.random() * (max - min);
    }
}
