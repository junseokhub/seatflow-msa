package com.seatflow.seat.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.seatflow.common.event.seat.SeatStatusChangedEvent;
import com.seatflow.seat.sse.SeatSseNotifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SeatUpdateSubscriber implements MessageListener {

    private final SeatSseNotifier seatSseNotifier;
    private final ObjectMapper objectMapper;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            SeatStatusChangedEvent event =
                    objectMapper.readValue(message.getBody(), SeatStatusChangedEvent.class);
            seatSseNotifier.onSeatStatusChanged(event);
        } catch (Exception e) {
            log.error("Failed to handle seat update from Redis", e);
        }
    }
}
