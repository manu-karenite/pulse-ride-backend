package org.example.pulseridestatusservice.service;

import org.example.dto.outgoing.RideRequestOutgoingDTO;

public interface IRideLifecycleService {
    RideRequestOutgoingDTO getRideStatus(String rideId);
    void startRide(String rideId);
    void completeRide(String rideId);
}
