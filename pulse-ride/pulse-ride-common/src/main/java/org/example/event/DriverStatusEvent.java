package org.example.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.model.DriverRideStatus;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DriverStatusEvent {
    private String driverId;
    private Double latitude;
    private Double longitude;
    private DriverRideStatus driverRideStatus;
    private String timestamp;
}
