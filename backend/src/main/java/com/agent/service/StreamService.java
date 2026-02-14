package com.agent.service;

import com.agent.model.StreamResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
public class StreamService {

    private final ExecutorService executorService = Executors.newCachedThreadPool();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SseEmitter createEmitter(ChatService.ChatRequest request, ChatService.StreamCallback callback) {
        SseEmitter emitter = new SseEmitter(5 * 60 * 1000L);

        emitter.onCompletion(() -> log.debug("SSE emitter completed"));
        emitter.onTimeout(() -> {
            log.warn("SSE emitter timeout");
            emitter.complete();
        });
        emitter.onError(ex -> log.error("SSE emitter error", ex));

        executorService.submit(() -> {
            try {
                callback.onEvent(new StreamResponse("start", null));

                emitter.send(SseEmitter.event()
                        .name("start")
                        .data("{\"type\":\"start\"}"));

                StreamCallback forwardCallback = response -> {
                    try {
                        String json = objectMapper.writeValueAsString(response);
                        emitter.send(SseEmitter.event()
                                .name("message")
                                .data(json));
                    } catch (Exception e) {
                        log.error("Error sending SSE event", e);
                        throw new RuntimeException("Error sending SSE event", e);
                    }
                };

                callback.onEvent(response -> {
                    try {
                        forwardCallback.onEvent(response);
                    } catch (Exception e) {
                        emitter.completeWithError(e);
                    }
                });

            } catch (Exception e) {
                log.error("Error in stream", e);
                emitter.completeWithError(e);
            } finally {
                emitter.complete();
            }
        });

        return emitter;
    }

    public SseEmitter createStreamEmitter(ChatService.ChatRequest request) {
        return createEmitter(request, null);
    }
}
