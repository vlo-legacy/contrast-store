package vn.f19.contrast.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.f19.contrast.entity.Category;
import vn.f19.contrast.entity.Product;
import vn.f19.contrast.entity.Store;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByCategory(Category category, Pageable pageable);
    Page<Product> findByStore(Store store, Pageable pageable);
    Page<Product> findByStoreId(Long storeId, Pageable pageable);
    Page<Product> findByCategoryAndStore(Category category, Store store, Pageable pageable);
    Page<Product> findByIsDiscounted(Boolean isDiscounted, Pageable pageable);
    Page<Product> findByIsDiscountedAndStore(Boolean isDiscounted, Store store, Pageable pageable);
    List<Product> findTop10ByOrderByCreatedDateDesc();
    List<Product> findTop10ByStoreOrderByCreatedDateDesc(Store store);
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<Product> findByNameContainingIgnoreCaseAndStore(String name, Store store, Pageable pageable);
    Page<Product> findByCategoryAndNameContainingIgnoreCase(Category category, String name, Pageable pageable);
    Page<Product> findByCategoryAndStoreAndNameContainingIgnoreCase(Category category, Store store, String name, Pageable pageable);
    Optional<Product> findByCode(String code);
    
    @Query(value = 
        "SELECT p.* FROM products p " +
        "JOIN categories c ON p.category_id = c.id " +
        "WHERE (:categoryIdsEmpty = true OR c.id IN (:categoryIds)) " +
        "AND (CAST(:storeId AS bigint) IS NULL OR p.store_id = :storeId) " +
        "AND (CAST(:keyword AS text) IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS text), '%'))) " +
        "ORDER BY p.created_date DESC",
        countQuery = 
        "SELECT COUNT(*) FROM products p " +
        "JOIN categories c ON p.category_id = c.id " +
        "WHERE (:categoryIdsEmpty = true OR c.id IN (:categoryIds)) " +
        "AND (CAST(:storeId AS bigint) IS NULL OR p.store_id = :storeId) " +
        "AND (CAST(:keyword AS text) IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS text), '%')))",
        nativeQuery = true)
    Page<Product> searchProductsWithNativeQuery(
        @Param("categoryIds") List<Long> categoryIds,
        @Param("categoryIdsEmpty") boolean categoryIdsEmpty,
        @Param("storeId") Long storeId,
        @Param("keyword") String keyword,
        Pageable pageable);
        
    @Query(value = 
        "SELECT p.* FROM products p " +
        "JOIN categories c ON p.category_id = c.id " +
        "WHERE c.id = :categoryId " +
        "AND (CAST(:storeId AS bigint) IS NULL OR p.store_id = :storeId) " +
        "AND (CAST(:keyword AS text) IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS text), '%'))) " +
        "ORDER BY p.created_date DESC " +
        "LIMIT :limit",
        nativeQuery = true)
    List<Product> findProductsByCategoryWithLimit(
        @Param("categoryId") Long categoryId,
        @Param("storeId") Long storeId,
        @Param("keyword") String keyword,
        @Param("limit") int limit);
} 