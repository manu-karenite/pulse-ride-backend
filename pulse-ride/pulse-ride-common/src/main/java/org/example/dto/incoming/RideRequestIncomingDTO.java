package org.example.dto.incoming;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;

@Data
public class RideRequestIncomingDTO {

    @JsonAlias({"customerId", "userId"})
    private String customerId;

    @JsonAlias({"pickupLatitude", "pickupLat"})
    private Double pickupLatitude;

    @JsonAlias({"pickupLongitude", "pickupLng"})
    private Double pickupLongitude;

    @JsonAlias({"dropLatitude", "dropLat"})
    private Double dropLatitude;

    @JsonAlias({"dropLongitude", "dropLng"})
    private Double dropLongitude;
}
