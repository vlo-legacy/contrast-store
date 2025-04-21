package vn.f19.contrast.constant;

/**
 * Enum đại diện cho các trạng thái khác nhau của voucher trong quá trình xử lý đơn hàng
 */
public enum VoucherStatus {
    /**
     * Voucher đang khả dụng và chưa được sử dụng
     */
    AVAILABLE,
    
    /**
     * Voucher đã được đặt chỗ cho một đơn hàng đang xử lý
     */
    RESERVED,
    
    /**
     * Voucher đã được sử dụng thành công trong một đơn hàng
     */
    USED,
    
    /**
     * Voucher đã được đặt chỗ nhưng đơn hàng đã bị hủy
     */
    CANCELED,
    
    /**
     * Voucher đã hết hạn và không thể sử dụng
     */
    EXPIRED
} 