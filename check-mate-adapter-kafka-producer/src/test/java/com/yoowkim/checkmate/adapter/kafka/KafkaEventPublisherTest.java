package com.yoowkim.checkmate.adapter.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yoowkim.checkmate.application.event.ScheduleEvent;
import com.yoowkim.checkmate.domain.event.DomainEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** KafkaEventPublisher 단위 테스트 */
@ExtendWith(MockitoExtension.class)
class KafkaEventPublisherTest {

    @Mock
    private org.springframework.kafka.core.KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private KafkaEventPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new KafkaEventPublisher(kafkaTemplate, objectMapper);
        ReflectionTestUtils.setField(publisher, "topic", "check-mate-domain-events");
    }

    @Test
    @DisplayName("publish: 이벤트를 JSON으로 직렬화해 토픽에 전송")
    void publish_sendsToKafka() {
        DomainEvent event = ScheduleEvent.builder()
                .type(ScheduleEvent.TYPE_CREATED)
                .scheduleId(1L)
                .payload("회의")
                .occurredAt(Instant.now())
                .build();
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.completedFuture(null));

        StepVerifier.create(publisher.publish(event))
                .verifyComplete();

        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        verify(kafkaTemplate).send(eq("check-mate-domain-events"), keyCaptor.capture(), valueCaptor.capture());
        assertThat(keyCaptor.getValue()).isEqualTo(ScheduleEvent.TYPE_CREATED);
        assertThat(valueCaptor.getValue()).contains("schedule.created");
        assertThat(valueCaptor.getValue()).contains("회의");
    }

    @Test
    @DisplayName("publish: broker 전송 실패를 호출자에게 전달")
    void publish_propagatesKafkaFailure() {
        DomainEvent event = ScheduleEvent.builder()
                .type(ScheduleEvent.TYPE_CREATED)
                .scheduleId(1L)
                .payload("회의")
                .occurredAt(Instant.now())
                .build();
        when(kafkaTemplate.send(anyString(), anyString(), anyString()))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker unavailable")));

        StepVerifier.create(publisher.publish(event))
                .expectErrorMatches(error -> error instanceof IllegalStateException
                        && error.getMessage().equals("broker unavailable"))
                .verify();
    }
}
