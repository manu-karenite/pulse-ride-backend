package org.example.pulseriderequestservice.service;

import org.example.dto.incoming.RideRequestIncomingDTO;
import org.example.dto.outgoing.RideRequestOutgoingDTO;

public interface IRideRequestService {
    RideRequestOutgoingDTO requestRide(RideRequestIncomingDTO rideRequestIncomingDTO);
}
