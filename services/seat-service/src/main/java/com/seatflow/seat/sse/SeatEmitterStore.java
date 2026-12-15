package com.seatflow.seat.sse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class SeatEmitterStore {

    private final Map<String, List<SseEmitter>> store = new ConcurrentHashMap<>();
    private static final long TIMEOUT = 30 * 60 * 1000L;

    public SseEmitter create(String showId) {
        SseEmitter emitter = new SseEmitter(TIMEOUT);
        emitter.onCompletion(() -> remove(showId, emitter));
        emitter.onTimeout(() -> remove(showId, emitter));
        emitter.onError(e -> remove(showId, emitter));

        // 마지막 연결 정리와 새 연결 등록이 엇갈리지 않도록 같은 공연 키 안에서 처리한다.
        store.compute(showId, (key, emitters) -> {
            if (emitters == null) {
                emitters = new CopyOnWriteArrayList<>();
            }
            emitters.add(emitter);
            return emitters;
        });
        return emitter;
    }

    public List<SseEmitter> findByShowId(String showId) {
        return store.getOrDefault(showId, List.of());
    }

    public void remove(String showId, SseEmitter emitter) {
        store.computeIfPresent(showId, (key, emitters) -> {
            emitters.remove(emitter);
            return emitters.isEmpty() ? null : emitters;
        });
    }
}
