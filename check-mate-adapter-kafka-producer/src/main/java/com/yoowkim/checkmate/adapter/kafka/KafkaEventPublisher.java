package com.yoowkim.checkmate.adapter.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoowkim.checkmate.domain.event.DomainEvent;
import com.yoowkim.checkmate.domain.event.EventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Map;

/** EventPublisher Port의 Kafka 구현. 도메인 이벤트를 토픽으로 발행. */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventPublisher implements EventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${check-mate.kafka.topic.domain-events:check-mate-domain-events}")
    private String topic;

    /** 이벤트를 JSON으로 직렬화해 Kafka 토픽에 전송. 실패 시 로그 후 완료 처리 */
    @Override
    public Mono<Void> publish(DomainEvent event) {
        return Mono.fromCallable(() -> {
                    String payload = toPayload(event);
                    kafkaTemplate.send(topic, event.getType(), payload);
                    log.debug("Published event type={} to topic={}", event.getType(), topic);
                    return null;
                })
                .onErrorResume(e -> {
                    log.warn("Failed to publish event: {}", e.getMessage());
                    return Mono.empty();
                })
                .then();
    }

    private String toPayload(DomainEvent event) throws JsonProcessingException {
        return objectMapper.writeValueAsString(Map.of(
                "type", event.getType(),
                "occurredAt", event.getOccurredAt().toString(),
                "payload", event.getPayload() != null ? event.getPayload() : ""
        ));
    }
}
