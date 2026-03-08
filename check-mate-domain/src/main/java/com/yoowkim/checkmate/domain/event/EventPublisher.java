package com.yoowkim.checkmate.domain.event;

import reactor.core.publisher.Mono;

/** 도메인 이벤트 발행 Port (hexagonal). Kafka 등으로 구현. */
public interface EventPublisher {

    Mono<Void> publish(DomainEvent event);
}
