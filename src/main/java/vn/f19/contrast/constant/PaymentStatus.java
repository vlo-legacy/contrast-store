package vn.f19.contrast.constant;

/**
 * Enum representing the possible payment statuses of an order
 */
public enum PaymentStatus {
    PENDING,
    PROCESSING,
    PAID,
    FAILED,
    REFUNDED;
    
    /**
     * Safely converts a string to a PaymentStatus enum value
     * 
     * @param status the string representation of the payment status
     * @return the corresponding PaymentStatus or PENDING if null/invalid
     */
    public static PaymentStatus fromString(String status) {
        if (status == null) {
            return PENDING;
        }
        
        try {
            return PaymentStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return PENDING;
        }
    }
} 