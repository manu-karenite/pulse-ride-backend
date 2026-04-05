package org.example.event;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.model.RideStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideRequestEvent implements Serializable {

    private String rideId;

    private String customerId;
    private String driverId;

    private Double pickupLatitude;
    private Double pickupLongitude;
    private Double dropLatitude;
    private Double dropLongitude;

    private RideStatus status;

    private Double fare;

    private String requestedAt;
    private String acceptedAt;
    private String startedAt;
    private String completedAt;

    @Override
    public String toString() {
        return "RideRequestEvent{" + "rideId='"
                + rideId + '\'' + ", customerId='"
                + customerId + '\'' + ", pickupLatitude="
                + pickupLatitude + ", pickupLongitude="
                + pickupLongitude + ", dropLatitude="
                + dropLatitude + ", dropLongitude="
                + dropLongitude + ", status="
                + status + ", fare="
                + fare + ", requestedAt="
                + requestedAt + ", acceptedAt="
                + acceptedAt + ", startedAt="
                + startedAt + ", completedAt="
                + completedAt + '}';
    }
}
