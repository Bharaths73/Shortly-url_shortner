package com.urlshortner.shortly.Url.service;

import com.urlshortner.shortly.Url.dtos.ShortUrlCacheDto;
import com.urlshortner.shortly.Url.events.ClickCaptureEvent;
import com.urlshortner.shortly.Url.producer.ClickEventProducer;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {
    private final ClickEventProducer clickEventProducer;

    public void sendClickEvent(ShortUrlCacheDto url, HttpServletRequest request) {
        try {

            String userAgent = request.getHeader("User-Agent");
            String referrer = extractReferrer(request.getHeader("Referer"));
            String clientIp = request.getRemoteAddr();
            ClickCaptureEvent event = ClickCaptureEvent
                    .builder()
                    .eventId(UUID.randomUUID())
                    .shortUrlId(url.id())
                    .userId(url.userId())
                    .shortCode(url.shortCode())
                    .clickedAt(Instant.now())
                    .userAgent(userAgent)
                    .referrer(referrer)
                    .ipAddress(clientIp)
                    .build();
            clickEventProducer.sendClickEvent(event);
        } catch (TaskRejectedException ex) {
            log.warn("Analytics queue is full");
        } catch (Exception exception) {
            log.error(
                    "Unable to track click for shortcode: {}",
                    url.shortCode(),
                    exception
            );
        }
    }

    private String extractReferrer(String referrer) {
        if (referrer == null || referrer.isBlank()) {
            return "DIRECT";
        }
        try {
            URI uri = URI.create(referrer);
            return uri.getHost() != null ? uri.getHost() : "UNKNOWN";
        } catch (IllegalArgumentException exception) {
            return "UNKNOWN";
        }
    }
}
