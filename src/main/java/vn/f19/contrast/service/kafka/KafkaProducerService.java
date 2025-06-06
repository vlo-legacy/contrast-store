package vn.f19.contrast.service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import vn.f19.contrast.dto.NotifyDto;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    @Value("${kafka.topic.notify-create:Notify-Create}")
    private String notifyTopic;
    @Value("${kafka.topic.order-cancel:Order-Cancel}")
    private String cancelTopic;

    public void sendMessage(String topic, String message) {
        kafkaTemplate.send(topic, message);
    }

    public void sendNotify(NotifyDto dto) {
        String message = null;
        try {
            System.out.println("Send notify to topic : " + notifyTopic);
            message = objectMapper.writeValueAsString(dto);
            kafkaTemplate.send(notifyTopic, message);
        } catch (JsonProcessingException e) {
            log.error(e.getMessage(), e);
        }

    }
    public void sendCancelOrder(NotifyDto dto) {
        String message = null;
        try {
            System.out.println("Send notify to topic : " + cancelTopic);
            message = objectMapper.writeValueAsString(dto);
            kafkaTemplate.send(cancelTopic, message);
        } catch (JsonProcessingException e) {
            log.error(e.getMessage(), e);
        }

    }
}

