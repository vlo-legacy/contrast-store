package vn.f19.contrast.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.f19.contrast.entity.ProductOption;

import java.util.List;

@Repository
public interface ProductOptionRepository extends JpaRepository<ProductOption, Long> {
    List<ProductOption> findByProductId(Long productId);

    List<ProductOption> findByProductIdAndOptionType(Long productId, String optionType);

    @Query("""
                SELECT new vn.f19.contrast.dto.res.ProductOptionResDto(po.id, po.name, po.optionType, po.additionalPrice, po.product.id, po.product.name) FROM ProductOption po
                WHERE (:name IS NULL OR po.name LIKE :name)
                  AND (:optionType IS NULL OR po.optionType = :optionType)
                  AND (:productId IS NULL OR po.product.id = :productId)
            """)
    Page<ProductOption> search(
            @Param("name") String name,
            @Param("optionType") String optionType,
            @Param("productId") Long productId,
            Pageable pageable
    );
}