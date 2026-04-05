package org.example.pulseridematchservice.configuration;

import static org.example.util.Constants.*;

import java.time.Instant;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.example.event.DriverStatusEvent;
import org.example.event.RideRequestEvent;
import org.example.model.DriverRideStatus;
import org.example.model.RideStatus;
import org.example.util.FareCalculator;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class RideMatch {

    private final Map<String, DriverStatusEvent> availableDrivers = new ConcurrentHashMap<>();
    private final Set<String> onTripDrivers = ConcurrentHashMap.newKeySet();
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public RideMatch(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = KAFKA_TOPIC_RIDE_REQUESTS)
    public void onRideRequest(final RideRequestEvent rideRequestEvent) {
        final DriverStatusEvent nearestDriver = availableDrivers.values().stream()
                .min(Comparator.comparingDouble(driver -> FareCalculator.haversine(
                        rideRequestEvent.getPickupLatitude(),
                        rideRequestEvent.getPickupLongitude(),
                        driver.getLatitude(),
                        driver.getLongitude())))
                .orElse(null);

        if (Objects.isNull(nearestDriver)) {
            System.out.println("⚠️ No drivers available for ride: " + rideRequestEvent.getRideId());
            return;
        }

        // atomic remove — prevents double assignment
        DriverStatusEvent assigned = availableDrivers.remove(nearestDriver.getDriverId());
        if (assigned == null) {
            onRideRequest(rideRequestEvent); // retry
            return;
        }

        onTripDrivers.add(assigned.getDriverId());

        // publish ASSIGNED (not STARTED — lifecycle service handles STARTED)
        rideRequestEvent.setStatus(RideStatus.STARTED);
        rideRequestEvent.setDriverId(assigned.getDriverId());
        rideRequestEvent.setAcceptedAt(Instant.now().toString());

        kafkaTemplate.send(KAFKA_TOPIC_RIDE_STATUS, rideRequestEvent.getRideId(), rideRequestEvent);
        System.out.println("✅ Matched ride " + rideRequestEvent.getRideId() + " → driver " + assigned.getDriverId());
    }

    @KafkaListener(topics = KAFKA_TOPIC_DRIVER_STATUS)
    public void onDriverStatus(final DriverStatusEvent driverStatusEvent) {
        // only add if not currently on a trip
        if (DriverRideStatus.AVAILABLE.equals(driverStatusEvent.getDriverRideStatus())
                && !onTripDrivers.contains(driverStatusEvent.getDriverId())) {
            availableDrivers.put(driverStatusEvent.getDriverId(), driverStatusEvent);
        }
    }

    @KafkaListener(topics = KAFKA_TOPIC_RIDE_STATUS)
    public void onRideStatus(final RideRequestEvent event) {
        if (event.getStatus() == RideStatus.COMPLETED || event.getStatus() == RideStatus.CANCELLED) {
            onTripDrivers.remove(event.getDriverId());
            System.out.println("🔓 Driver freed: " + event.getDriverId());
        }
    }
}
