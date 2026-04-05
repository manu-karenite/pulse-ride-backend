package org.example.pulseriderequestservice.rest;

import org.example.dto.incoming.RideRequestIncomingDTO;
import org.example.dto.outgoing.RideRequestOutgoingDTO;
import org.example.pulseriderequestservice.service.RideRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
public class RideRequestController {

    @Autowired
    RideRequestService rideRequestService;

    @PostMapping("/request")
    public RideRequestOutgoingDTO requestRide(@RequestBody final RideRequestIncomingDTO rideRequestIncomingDTO) {
        return this.rideRequestService.requestRide(rideRequestIncomingDTO);
    }
}
