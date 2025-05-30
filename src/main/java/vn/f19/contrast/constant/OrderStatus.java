package vn.f19.contrast.constant;

/**
 * Enum representing the possible statuses of an order
 */
public enum OrderStatus {
    PENDING,
    PROCESSING,
    PICKUP,
    COMPLETED,
    CANCELLED;
    
    /**
     * Safely converts a string to an OrderStatus enum value
     * 
     * @param status the string representation of the status
     * @return the corresponding OrderStatus or PENDING if null/invalid
     */
    public static OrderStatus fromString(String status) {
        if (status == null) {
            return PENDING;
        }
        
        try {
            return OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return PENDING;
        }
    }
} 