package org.example.pulseridestatusservice.service;

import static org.example.util.Constants.KAFKA_TOPIC_RIDE_STATUS;

import java.time.Instant;
import java.util.Objects;
import org.example.dto.outgoing.RideRequestOutgoingDTO;
import org.example.event.RideRequestEvent;
import org.example.model.RideStatus;
import org.example.pulseridestatusservice.dao.IRideLifecycleDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class RideLifecycleService implements IRideLifecycleService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Autowired
    IRideLifecycleDAO rideStatusDAO;

    public RideLifecycleService(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public RideRequestOutgoingDTO getRideStatus(String rideId) {
        return this.rideStatusDAO.getRideStatus(rideId);
    }

    @Override
    public void startRide(String rideId) {
        RideRequestEvent ride = rideStatusDAO.getRideEvent(rideId);
        if (Objects.isNull(ride)) return;
        ride.setStatus(RideStatus.STARTED);
        ride.setStartedAt(Instant.now().toString());
        rideStatusDAO.storeRideStatus(ride);
        kafkaTemplate.send(KAFKA_TOPIC_RIDE_STATUS, rideId, ride);
        System.out.println("🚀 Ride STARTED: " + rideId);
    }

    @Override
    public void completeRide(String rideId) {
        RideRequestEvent ride = rideStatusDAO.getRideEvent(rideId);
        if (Objects.isNull(ride)) return;
        ride.setStatus(RideStatus.COMPLETED);
        ride.setCompletedAt(Instant.now().toString());
        rideStatusDAO.storeRideStatus(ride);
        kafkaTemplate.send(KAFKA_TOPIC_RIDE_STATUS, rideId, ride);
        System.out.println("✅ Ride COMPLETED: " + rideId);
    }
}
