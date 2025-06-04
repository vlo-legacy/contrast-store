package vn.f19.contrast.service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import vn.f19.contrast.dto.NotifyDto;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    @Value("${kafka.topic.notify-create:Notify-Create-Test}")
    private String notifyTopic;

    public void sendMessage(String topic, String message) {
        try {
            if (topic == null || topic.trim().isEmpty()) {
                log.error("Cannot send message to null or empty topic");
                return;
            }
            
            if (message == null) {
                log.error("Cannot send null message to topic: {}", topic);
                return;
            }
            
            log.info("Sending message to topic: {}, message: {}", topic, message);
            
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, message);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Successfully sent message to topic: {} with offset: {}", 
                            topic, result.getRecordMetadata().offset());
                } else {
                    log.error("Failed to send message to topic: {}, error: {}", topic, ex.getMessage(), ex);
                }
            });
            
        } catch (Exception e) {
            log.error("Error sending message to topic: {}, error: {}", topic, e.getMessage(), e);
        }
    }

    public void sendNotify(NotifyDto dto) {
        if (dto == null) {
            log.error("Cannot send null NotifyDto");
            return;
        }
        
        try {
            String message = objectMapper.writeValueAsString(dto);
            log.info("Sending notification to topic: {}, message: {}", notifyTopic, message);
            
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(notifyTopic, message);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Successfully sent notification to topic: {} with offset: {}", 
                            notifyTopic, result.getRecordMetadata().offset());
                } else {
                    log.error("Failed to send notification to topic: {}, error: {}", notifyTopic, ex.getMessage(), ex);
                }
            });
            
        } catch (JsonProcessingException e) {
            log.error("Error serializing NotifyDto to JSON: {}", e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error sending notification: {}", e.getMessage(), e);
        }
    }
    
    /**
     * Send message with key for partitioning
     */
    public void sendMessageWithKey(String topic, String key, String message) {
        try {
            if (topic == null || topic.trim().isEmpty()) {
                log.error("Cannot send message to null or empty topic");
                return;
            }
            
            if (message == null) {
                log.error("Cannot send null message to topic: {}", topic);
                return;
            }
            
            log.info("Sending message with key to topic: {}, key: {}, message: {}", topic, key, message);
            
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, key, message);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Successfully sent message with key to topic: {} with offset: {}", 
                            topic, result.getRecordMetadata().offset());
                } else {
                    log.error("Failed to send message with key to topic: {}, error: {}", topic, ex.getMessage(), ex);
                }
            });
            
        } catch (Exception e) {
            log.error("Error sending message with key to topic: {}, error: {}", topic, e.getMessage(), e);
        }
    }
}

