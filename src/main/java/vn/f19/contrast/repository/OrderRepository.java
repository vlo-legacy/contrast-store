package vn.f19.contrast.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.f19.contrast.constant.OrderStatus;
import vn.f19.contrast.constant.PaymentStatus;
import vn.f19.contrast.entity.Member;
import vn.f19.contrast.entity.Order;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {
    
    Page<Order> findByMemberIdAndStatusIn(Long memberId, Collection<OrderStatus> status, Pageable pageable);
    
    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findByStatus(OrderStatus status);
    
    List<Order> findByMemberIdAndStatus(Long memberId, OrderStatus status);
    
    List<Order> findByPaymentStatus(PaymentStatus paymentStatus);
    
    List<Order> findByMemberIdAndPaymentStatus(Long memberId, PaymentStatus paymentStatus);
    
    Page<Order> findByStoreId(Long storeId, Pageable pageable);

    Optional<Order> findByIdAndMemberIdAndStatusAndPaymentStatus(Long id, Long memberId, OrderStatus status, PaymentStatus paymentStatus);
    
    // Fixed method to use createdDate instead of createdAt
    long countByMemberAndStatusAndCreatedDateAfter(Member member, OrderStatus status, Date date);

    /**
     * Find all distinct user IDs who have placed at least one completed order after the given date
     */
    @Query("SELECT DISTINCT o.member.userId FROM Order o WHERE o.createdDate >= :date AND o.status = 'COMPLETED'")
    List<String> findDistinctUserIdsWithOrdersAfter(@Param("date") Date date);

    Long countByStatus(OrderStatus status);
}  