package com.yoowkim.checkmate.adapter.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** 도메인 이벤트 토픽 구독. 수신 메시지 로깅(필요 시 타입별 핸들러 확장). */
@Slf4j
@Component
@RequiredArgsConstructor
public class DomainEventConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${check-mate.kafka.topic.domain-events:check-mate-domain-events}",
            groupId = "${spring.application.name:check-mate-consumer}")
    public void consume(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String type = node.has("type") ? node.get("type").asText() : "unknown";
            log.info("Consumed domain event: type={}, message={}", type, message);
            // 확장: type별 핸들러 호출 (알림 발송, 통계 갱신 등)
        } catch (Exception e) {
            log.error("Failed to process domain event: {}", e.getMessage());
        }
    }
}
