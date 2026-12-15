package com.seatflow.seat.sse;

import com.seatflow.common.event.seat.SeatStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class SeatSseNotifier {

    private final SeatEmitterStore seatEmitterStore;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSeatStatusChanged(SeatStatusChangedEvent event) {
        SeatUpdateMessage message = SeatUpdateMessage.from(event);
        for (SseEmitter emitter : seatEmitterStore.findByShowId(event.showId())) {
            try {
                emitter.send(SseEmitter.event().name("seat-update").data(message));
            } catch (IOException | IllegalStateException e) {
                // 목록을 순회하는 동안에도 개별 연결은 종료될 수 있다.
                seatEmitterStore.remove(event.showId(), emitter);
            }
        }
    }
}
