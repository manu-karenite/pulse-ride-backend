package org.example.dto.outgoing;

import lombok.Builder;
import lombok.Data;
import org.example.model.Currency;
import org.example.model.RideStatus;

@Builder
@Data
public class RideRequestOutgoingDTO {
    public String rideId;
    public String customerId;
    public String driverId; // ← added
    public String requestedAt;
    private String acceptedAt;
    private String startedAt;
    private String completedAt;
    public Double fare;
    public Currency currency;
    public RideStatus rideStatus;
}
