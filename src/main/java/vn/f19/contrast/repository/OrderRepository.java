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

import java.math.BigDecimal;
import java.time.LocalDate;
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

    /**
     * Get daily sales totals - sum of total amounts grouped by day
     */
    @Query("SELECT DATE(o.createdDate) as date, SUM(o.totalAmount) as totalAmount " +
           "FROM Order o " +
           "WHERE o.status = 'COMPLETED' AND o.paymentStatus = 'PAID' " +
           "AND DATE(o.createdDate) BETWEEN :startDate AND :endDate " +
           "GROUP BY DATE(o.createdDate) " +
           "ORDER BY DATE(o.createdDate)")
    List<Object[]> findDailySalesTotals(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * Get monthly sales totals - sum of total amounts grouped by year and month
     */
    @Query("SELECT YEAR(o.createdDate) as year, MONTH(o.createdDate) as month, SUM(o.totalAmount) as totalAmount " +
           "FROM Order o " +
           "WHERE o.status = 'COMPLETED' AND o.paymentStatus = 'PAID' " +
           "AND o.createdDate BETWEEN :startDate AND :endDate " +
           "GROUP BY YEAR(o.createdDate), MONTH(o.createdDate) " +
           "ORDER BY YEAR(o.createdDate), MONTH(o.createdDate)")
    List<Object[]> findMonthlySalesTotals(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Get year-to-date sales total - sum of total amounts from January 1st to current date
     */
    @Query("SELECT SUM(o.totalAmount) " +
           "FROM Order o " +
           "WHERE o.status = 'COMPLETED' AND o.paymentStatus = 'PAID' " +
           "AND o.createdDate BETWEEN :startDate AND :endDate")
    BigDecimal findYearToDateSalesTotal(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Get monthly sales totals for chart from January to current month of current year
     */
    @Query("SELECT MONTH(o.createdDate) as month, SUM(o.totalAmount) as totalAmount " +
           "FROM Order o " +
           "WHERE o.status = 'COMPLETED' AND o.paymentStatus = 'PAID' " +
           "AND YEAR(o.createdDate) = :year " +
           "AND MONTH(o.createdDate) <= :currentMonth " +
           "GROUP BY MONTH(o.createdDate) " +
           "ORDER BY MONTH(o.createdDate)")
    List<Object[]> findMonthlyChartData(@Param("year") Integer year, @Param("currentMonth") Integer currentMonth);
}  