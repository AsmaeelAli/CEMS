package com.cems.server.usecase.account;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Holds the open browser connections of each user, in the memory of this server.
 */
@Component
public class AccountStreamRegistry {

    private static final Logger log = LoggerFactory.getLogger(AccountStreamRegistry.class);

    // Short on purpose: the browser reconnects, and the JWT filter checks the token and the user again
    private static final long LIFETIME_MS = Duration.ofMinutes(5).toMillis();

    // One user can have several connections, for example a phone and a laptop
    private final Map<UUID, Set<SseEmitter>> streamsByUser = new ConcurrentHashMap<>();

    public SseEmitter open(UUID userId) {
        SseEmitter stream = new SseEmitter(LIFETIME_MS);
        stream.onTimeout(stream::complete);
        // Runs however the connection ends: timeout, closed page or network error
        stream.onCompletion(() -> remove(userId, stream));

        streamsByUser.compute(userId, (id, streams) -> {
            Set<SseEmitter> open = streams == null ? ConcurrentHashMap.newKeySet() : streams;
            open.add(stream);
            return open;
        });

        // The browser reads the account now, so a change made while it was disconnected is not missed
        signal(stream);
        return stream;
    }

    public void notifyChanged(UUID userId) {
        streamsByUser.getOrDefault(userId, Set.of()).forEach(this::signal);
    }

    // Without this, open connections delay the server's graceful shutdown
    @EventListener(ContextClosedEvent.class)
    public void closeAll() {
        streamsByUser.values().forEach(streams -> streams.forEach(SseEmitter::complete));
    }

    // Says only that something changed. The browser then reads GET /api/accounts/me,
    // so the order in which signals arrive can never leave an old balance on the screen.
    private void signal(SseEmitter stream) {
        try {
            stream.send(SseEmitter.event().name("account-changed").data("changed"));
        } catch (IOException | IllegalStateException e) {
            // The page was closed. onCompletion removes the connection.
            log.debug("Could not signal an account stream: {}", e.getMessage());
        }
    }

    private void remove(UUID userId, SseEmitter stream) {
        streamsByUser.computeIfPresent(userId, (id, streams) -> {
            streams.remove(stream);
            return streams.isEmpty() ? null : streams;
        });
    }
}
