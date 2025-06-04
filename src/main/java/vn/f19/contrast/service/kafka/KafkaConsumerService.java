package vn.f19.contrast.service.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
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
    public void consumePaymentEvent(String message) {
        try {
            log.info("Received payment event: {}", message);
            
            PaymentDto paymentDto;
            try {
                // First attempt with standard deserialization
                paymentDto = objectMapper.readValue(message, PaymentDto.class);
            } catch (MismatchedInputException e) {
                // If that fails, use our custom string constructor
                log.warn("Standard deserialization failed, using string constructor: {}", e.getMessage());
                paymentDto = new PaymentDto(message);
            }
            
            if (paymentDto.getOrderId() != null && "SUCCESS".equals(paymentDto.getStatus())) {
                // Update order payment status to PAID
                orderService.updatePaymentStatus(paymentDto.getOrderId(), "PAID");
                
                // Update order status to PROCESSING
                //orderService.updateOrderStatus(paymentDto.getOrderId(), "PROCESSING");
                
                log.info("Successfully processed payment for order ID: {}", paymentDto.getOrderId());
            } else {
                log.warn("Invalid payment event: {}", message);
            }
        } catch (JsonProcessingException e) {
            log.error("Error processing payment event: {}", e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error processing payment event: {}", e.getMessage(), e);
        }
    }
} 