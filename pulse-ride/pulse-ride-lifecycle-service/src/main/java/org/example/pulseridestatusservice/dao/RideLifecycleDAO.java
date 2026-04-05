package org.example.pulseridestatusservice.dao;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.example.dto.outgoing.RideRequestOutgoingDTO;
import org.example.event.RideRequestEvent;
import org.example.model.Currency;
import org.springframework.stereotype.Repository;

@Repository
public class RideLifecycleDAO implements IRideLifecycleDAO {

    final Map<String, RideRequestEvent> rideStatus = new ConcurrentHashMap<>();

    @Override
    public RideRequestOutgoingDTO getRideStatus(String rideId) {
        RideRequestEvent e = rideStatus.get(rideId);
        if (Objects.isNull(e)) return null;
        return RideRequestOutgoingDTO.builder()
                .rideId(e.getRideId())
                .customerId(e.getCustomerId())
                .driverId(e.getDriverId())          // ← now populated
                .requestedAt(e.getRequestedAt())
                .acceptedAt(e.getAcceptedAt())
                .startedAt(e.getStartedAt())
                .completedAt(e.getCompletedAt())
                .fare(e.getFare())
                .currency(Currency.INR)
                .rideStatus(e.getStatus())
                .build();
    }

    @Override
    public RideRequestEvent getRideEvent(String rideId) {
        return rideStatus.get(rideId);
    }

    @Override
    public void storeRideStatus(RideRequestEvent rideRequestEvent) {
        rideStatus.put(rideRequestEvent.getRideId(), rideRequestEvent);
    }
}
