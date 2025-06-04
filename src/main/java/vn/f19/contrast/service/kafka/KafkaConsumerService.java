package vn.f19.contrast.service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;
import vn.f19.contrast.dto.PaymentDto;
import vn.f19.contrast.service.OrderService;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    @RetryableTopic(
        attempts = "${kafka.retry.attempts:3}",
        backoff = @Backoff(
            delayExpression = "${kafka.retry.backoff.initial-interval:1000}",
            multiplierExpression = "${kafka.retry.backoff.multiplier:2.0}",
            maxDelayExpression = "${kafka.retry.backoff.max-interval:30000}"
        ),
        topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
        include = {Exception.class}
    )
    @KafkaListener(
        topics = "${kafka.topic.payment-success:Payment-Success-Test}", 
        groupId = "${spring.kafka.consumer.group-id:contrast-store}",
        concurrency = "${kafka.consumer.concurrency:2}"
    )
    public void consumePaymentEvent(
            @Payload String message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) Integer partition,
            @Header(KafkaHeaders.OFFSET) Long offset,
            Acknowledgment acknowledgment) {
        
        log.info("Received payment event from topic: {}, partition: {}, offset: {}, message: {}", 
                topic, partition, offset, message);
        
        try {
            // Validate message is not null or empty
            if (message == null || message.trim().isEmpty()) {
                log.warn("Received null or empty message, skipping processing");
                return;
            }
            
            PaymentDto paymentDto;
            try {
                // First attempt with standard deserialization
                paymentDto = objectMapper.readValue(message, PaymentDto.class);
            } catch (MismatchedInputException e) {
                // If that fails, use our custom string constructor
                log.warn("Standard deserialization failed, using string constructor: {}", e.getMessage());
                paymentDto = new PaymentDto(message);
            }
            
            // Validate payment data
            if (paymentDto.getOrderId() == null) {
                log.warn("Payment event missing order ID: {}", message);
                return;
            }
            
            if ("SUCCESS".equals(paymentDto.getStatus())) {
                // Update order payment status to PAID
                orderService.updatePaymentStatus(paymentDto.getOrderId(), "PAID");
                
                // Update order status to PROCESSING
                //orderService.updateOrderStatus(paymentDto.getOrderId(), "PROCESSING");
                
                log.info("Successfully processed payment for order ID: {}", paymentDto.getOrderId());
            } else {
                log.warn("Payment event with non-success status: {}", message);
            }
            
            // Manual acknowledgment for better control
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
            
        } catch (JsonProcessingException e) {
            log.error("Error processing payment event JSON: {}, message: {}", e.getMessage(), message, e);
            throw new RuntimeException("Failed to parse payment event", e);
        } catch (Exception e) {
            log.error("Unexpected error processing payment event: {}, message: {}", e.getMessage(), message, e);
            throw new RuntimeException("Failed to process payment event", e);
        }
    }
} 