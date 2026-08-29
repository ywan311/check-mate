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

    /** 이벤트를 JSON으로 직렬화하고 broker 전송 완료까지 기다린다. */
    @Override
    public Mono<Void> publish(DomainEvent event) {
        return Mono.defer(() -> {
                    try {
                    String payload = toPayload(event);
                    return Mono.fromFuture(kafkaTemplate.send(topic, event.getType(), payload));
                    } catch (JsonProcessingException exception) {
                        return Mono.error(exception);
                    }
                })
                .doOnSuccess(result -> log.debug("Published event type={} to topic={}", event.getType(), topic))
                .doOnError(error -> log.warn("Failed to publish event type={} to topic={}", event.getType(), topic, error))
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
