package org.example.pulseridestatusservice.kafka;

import org.example.event.RideRequestEvent;
import org.example.pulseridestatusservice.dao.IRideLifecycleDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import static org.example.util.Constants.KAFKA_TOPIC_RIDE_STATUS;

@Component
public class RideStatusTopicListener {
    @Autowired
    IRideLifecycleDAO rideStatusDAO;

    @KafkaListener(topics = KAFKA_TOPIC_RIDE_STATUS)
    public void onRideStatusTopic(final RideRequestEvent rideRequestEvent) {
        rideStatusDAO.storeRideStatus(rideRequestEvent);
    }
}
