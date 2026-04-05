package org.example.pulseridestatusservice.dao;

import org.example.dto.outgoing.RideRequestOutgoingDTO;
import org.example.event.RideRequestEvent;

public interface IRideLifecycleDAO {
    RideRequestOutgoingDTO getRideStatus(String rideId);
    RideRequestEvent getRideEvent(String rideId);
    void storeRideStatus(RideRequestEvent rideRequestEvent);
}
