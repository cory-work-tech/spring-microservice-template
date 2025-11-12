package cory.sakti.common.batch.listener;

import cory.sakti.common.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.SkipListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class DeadLetterTopicSkipListener<T, S> implements SkipListener<T, S> {


    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${spring.batch.job.dead-letter-topic:dead-letter-topic}")
    private String deadLetterTopic;


    @Override
    public void onSkipInRead(Throwable t) {
        log.warn("Skipping item in read due to: {}", t.getMessage());
    }

    @Override
    public void onSkipInWrite(S item, Throwable t) {
        log.error("Skipping item in write due to: {}. Item: {}", t.getMessage(), item, t);
        sendToDeadLetterTopic("write", item, t);
    }

    @Override
    public void onSkipInProcess(T item, Throwable t) {
        log.error("Skipping item in process due to: {}. Item: {}", t.getMessage(), item, t);
        sendToDeadLetterTopic("process", item, t);
    }

    private void sendToDeadLetterTopic(String phase, Object item, Throwable t) {
        try {
            String itemAsJson = JsonUtils.toJson(item);
            kafkaTemplate.send(deadLetterTopic, itemAsJson);
            log.info("Sent skipped item from '{}' phase to Kafka topic: {}", phase, deadLetterTopic);
        } catch (Exception e) {
            log.error("FATAL: Could not send skipped item to Kafka topic '{}'. Reason: {}", deadLetterTopic, e.getMessage(), e);
        }
    }
}
