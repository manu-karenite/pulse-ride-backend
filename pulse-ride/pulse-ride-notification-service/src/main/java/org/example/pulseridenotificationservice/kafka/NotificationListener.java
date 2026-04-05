package org.example.pulseridenotificationservice.kafka;

import static org.example.util.Constants.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.event.DriverStatusEvent;
import org.example.event.RideRequestEvent;
import org.example.pulseridenotificationservice.sse.SseController;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(
            topics = KAFKA_TOPIC_RIDE_STATUS,
            groupId = "notification-ride-${random.uuid}",
            properties = "auto.offset.reset=latest")
    public void onRideStatus(final RideRequestEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            SseController.broadcast(json);
            System.out.println("📡 SSE → ride: " + event.getRideId() + " status=" + event.getStatus() + " driver="
                    + event.getDriverId());
        } catch (Exception e) {
            System.err.println("SSE error: " + e.getMessage());
        }
    }

    @KafkaListener(
            topics = KAFKA_TOPIC_DRIVER_STATUS,
            groupId = "notification-driver-${random.uuid}",
            properties = "auto.offset.reset=latest")
    public void onDriverStatus(final DriverStatusEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            SseController.broadcast(json);
        } catch (Exception e) {
            System.err.println("SSE error: " + e.getMessage());
        }
    }
}
