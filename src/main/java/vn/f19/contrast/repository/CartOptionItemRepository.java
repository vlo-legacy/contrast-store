package vn.f19.contrast.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.f19.contrast.entity.CartOptionItem;

import java.util.Optional;

@Repository
public interface CartOptionItemRepository extends JpaRepository<CartOptionItem, Long> {
    
    Optional<CartOptionItem> findByCartIdAndProductOptionId(Long cartId, Long productOptionId);
} 