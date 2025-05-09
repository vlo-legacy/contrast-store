package vn.f19.contrast.dto;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentDto {
    private Long walletTxnId;
    private BigDecimal amount;
    private Long orderId;
    private String status;
    
    /**
     * Constructor for string-based deserialization
     * This addresses the Jackson error: "no String-argument constructor/factory method to deserialize from String value"
     */
    public PaymentDto(String json) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonNode = mapper.readTree(json);
        
        if (jsonNode.has("walletTxnId")) {
            this.walletTxnId = jsonNode.get("walletTxnId").asLong();
        }
        
        if (jsonNode.has("amount")) {
            this.amount = new BigDecimal(jsonNode.get("amount").asText());
        }
        
        if (jsonNode.has("orderId")) {
            this.orderId = jsonNode.get("orderId").asLong();
        }
        
        if (jsonNode.has("status")) {
            this.status = jsonNode.get("status").asText();
        }
    }
} 