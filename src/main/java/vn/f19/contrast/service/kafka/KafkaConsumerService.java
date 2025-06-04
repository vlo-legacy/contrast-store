package vn.f19.contrast.service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import vn.f19.contrast.dto.PaymentDto;
import vn.f19.contrast.service.OrderService;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${kafka.topic.payment-success:Payment-Success-Test}", 
                  groupId = "${spring.kafka.consumer.group-id:contrast-store}")
    public void consumePaymentEvent(@Payload String message,
                                  @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                                  @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                                  @Header(KafkaHeaders.OFFSET) long offset,
                                  Acknowledgment acknowledgment) {
        try {
            // Memory-safe logging: limit message length to prevent OOM
            String logMessage = message.length() > 500 ? message.substring(0, 500) + "..." : message;
            log.info("Received payment event from topic:{}, partition:{}, offset:{}, message: {}", 
                    topic, partition, offset, logMessage);
            
            PaymentDto paymentDto = null;
            try {
                // First attempt with standard deserialization
                paymentDto = objectMapper.readValue(message, PaymentDto.class);
            } catch (MismatchedInputException e) {
                // If that fails, use our custom string constructor
                log.warn("Standard deserialization failed for offset:{}, using string constructor: {}", 
                        offset, e.getMessage());
                try {
                    paymentDto = new PaymentDto(message);
                } catch (Exception fallbackException) {
                    log.error("Both deserialization methods failed for offset:{}, message will be skipped: {}", 
                            offset, fallbackException.getMessage());
                    // Acknowledge to prevent reprocessing of bad messages
                    if (acknowledgment != null) {
                        acknowledgment.acknowledge();
                    }
                    return;
                }
            }
            
            // Process the payment
            if (paymentDto != null && paymentDto.getOrderId() != null && "SUCCESS".equals(paymentDto.getStatus())) {
                // Update order payment status to PAID
                orderService.updatePaymentStatus(paymentDto.getOrderId(), "PAID");
                
                // Update order status to PROCESSING
                //orderService.updateOrderStatus(paymentDto.getOrderId(), "PROCESSING");
                
                log.info("Successfully processed payment for order ID: {} at offset: {}", 
                        paymentDto.getOrderId(), offset);
            } else {
                log.warn("Invalid payment event at offset:{}, orderId:{}, status:{}", 
                        offset, 
                        paymentDto != null ? paymentDto.getOrderId() : "null",
                        paymentDto != null ? paymentDto.getStatus() : "null");
            }
            
            // Manual acknowledgment for better control
            if (acknowledgment != null) {
                acknowledgment.acknowledge();
            }
            
        } catch (JsonProcessingException e) {
            log.error("JSON processing error at offset:{}, error: {}", offset, e.getMessage());
            // Don't acknowledge - let it retry with backoff
        } catch (Exception e) {
            log.error("Unexpected error processing payment event at offset:{}, error: {}", 
                    offset, e.getMessage(), e);
            // Don't acknowledge - let it retry with backoff
        }
    }
} 