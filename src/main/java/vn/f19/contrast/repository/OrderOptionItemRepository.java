package vn.f19.contrast.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.f19.contrast.entity.OrderOptionItem;

import java.util.List;

@Repository
public interface OrderOptionItemRepository extends JpaRepository<OrderOptionItem, Long> {
    
    List<OrderOptionItem> findByOrderId(Long orderId);
} 