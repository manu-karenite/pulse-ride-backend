package org.example.pulseridestatusservice.controller;

import org.example.dto.outgoing.RideRequestOutgoingDTO;
import org.example.pulseridestatusservice.service.IRideLifecycleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
public class RideLifecycleController {

    @Autowired
    IRideLifecycleService rideStatusService;

    @GetMapping("/status/{rideId}")
    public ResponseEntity<RideRequestOutgoingDTO> getRideStatus(@PathVariable final String rideId) {
        RideRequestOutgoingDTO dto = this.rideStatusService.getRideStatus(rideId);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/start/{rideId}")
    public ResponseEntity<Void> startRide(@PathVariable final String rideId) {
        this.rideStatusService.startRide(rideId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/complete/{rideId}")
    public ResponseEntity<Void> completeRide(@PathVariable final String rideId) {
        this.rideStatusService.completeRide(rideId);
        return ResponseEntity.ok().build();
    }
}
