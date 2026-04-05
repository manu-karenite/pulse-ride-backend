package org.example.pulseriderequestservice.service;

import static org.example.util.Constants.KAFKA_TOPIC_RIDE_REQUESTS;

import java.time.Instant;
import org.example.dto.incoming.RideRequestIncomingDTO;
import org.example.dto.outgoing.RideRequestOutgoingDTO;
import org.example.event.RideRequestEvent;
import org.example.model.Currency;
import org.example.model.RideStatus;
import org.example.util.FareCalculator;
import org.example.util.IdGenerator;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class RideRequestService implements IRideRequestService {
    private final KafkaTemplate<String, RideRequestEvent> kafkaTemplate;

    public RideRequestService(KafkaTemplate<String, RideRequestEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public RideRequestOutgoingDTO requestRide(final RideRequestIncomingDTO rideRequestIncomingDTO) {
        final String rideId = IdGenerator.generateUniqueId();
        final Double fare = FareCalculator.basePrice(
                rideRequestIncomingDTO.getPickupLatitude(), rideRequestIncomingDTO.getPickupLongitude(),
                rideRequestIncomingDTO.getDropLatitude(), rideRequestIncomingDTO.getDropLongitude());
        final String requestedAt = Instant.now().toString();
        // Create RideRequestEvent
        RideRequestEvent.RideRequestEventBuilder rideRequestEvent = RideRequestEvent.builder();
        rideRequestEvent.rideId(rideId);
        rideRequestEvent.customerId(rideRequestIncomingDTO.getCustomerId());
        rideRequestEvent.pickupLatitude(rideRequestIncomingDTO.getPickupLatitude());
        rideRequestEvent.pickupLongitude(rideRequestIncomingDTO.getPickupLongitude());
        rideRequestEvent.dropLatitude(rideRequestIncomingDTO.getDropLatitude());
        rideRequestEvent.dropLongitude(rideRequestIncomingDTO.getDropLongitude());
        rideRequestEvent.status(RideStatus.REQUESTED);
        rideRequestEvent.fare(fare);
        rideRequestEvent.requestedAt(requestedAt);
        System.out.println(rideRequestEvent);
        // Send to KAFKA_TOPIC_RIDE_REQUESTS, KAFKA_TOPIC_RIDE_STATUS
        kafkaTemplate.send(KAFKA_TOPIC_RIDE_REQUESTS, rideId, rideRequestEvent.build());
        // Create DTO
        RideRequestOutgoingDTO.RideRequestOutgoingDTOBuilder builder = RideRequestOutgoingDTO.builder();
        builder.rideId(rideId);
        builder.fare(fare);
        builder.requestedAt(requestedAt);
        builder.customerId(rideRequestIncomingDTO.getCustomerId());
        builder.rideStatus(RideStatus.REQUESTED);
        builder.currency(Currency.INR);
        return builder.build();
    }
}
