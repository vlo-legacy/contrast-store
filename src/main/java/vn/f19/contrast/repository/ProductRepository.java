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
    
    @Query("SELECT p FROM Product p JOIN p.stores s WHERE s = :store")
    Page<Product> findByStore(@Param("store") Store store, Pageable pageable);
    
    @Query("SELECT p FROM Product p JOIN p.stores s WHERE s.id = :storeId")
    Page<Product> findByStoreId(@Param("storeId") Long storeId, Pageable pageable);
    
    @Query("SELECT p FROM Product p JOIN p.stores s WHERE p.category = :category AND s = :store")
    Page<Product> findByCategoryAndStore(@Param("category") Category category, @Param("store") Store store, Pageable pageable);
    
    Page<Product> findByIsDiscounted(Boolean isDiscounted, Pageable pageable);
    
    @Query("SELECT p FROM Product p JOIN p.stores s WHERE p.isDiscounted = :isDiscounted AND s = :store")
    Page<Product> findByIsDiscountedAndStore(@Param("isDiscounted") Boolean isDiscounted, @Param("store") Store store, Pageable pageable);
    
    List<Product> findTop10ByOrderByCreatedDateDesc();
    
    @Query("SELECT p FROM Product p JOIN p.stores s WHERE s = :store ORDER BY p.createdDate DESC")
    List<Product> findTop10ByStoreOrderByCreatedDateDesc(@Param("store") Store store, Pageable pageable);
    
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);
    
    @Query("SELECT p FROM Product p JOIN p.stores s WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')) AND s = :store")
    Page<Product> findByNameContainingIgnoreCaseAndStore(@Param("name") String name, @Param("store") Store store, Pageable pageable);
    
    Page<Product> findByCategoryAndNameContainingIgnoreCase(Category category, String name, Pageable pageable);
    
    @Query("SELECT p FROM Product p JOIN p.stores s WHERE p.category = :category AND s = :store AND LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Product> findByCategoryAndStoreAndNameContainingIgnoreCase(@Param("category") Category category, @Param("store") Store store, @Param("name") String name, Pageable pageable);
    
    Optional<Product> findByCode(String code);
    
    @Query(value = 
        "SELECT DISTINCT p.* FROM products p " +
        "JOIN categories c ON p.category_id = c.id " +
        "LEFT JOIN product_stores ps ON p.id = ps.product_id " +
        "WHERE (:categoryIdsEmpty = true OR c.id IN (:categoryIds)) " +
        "AND (CAST(:storeId AS bigint) IS NULL OR ps.store_id = :storeId) " +
        "AND (CAST(:keyword AS text) IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS text), '%'))) " +
        "AND (CAST(:isAvailable AS boolean) IS NULL OR p.is_available = :isAvailable) " +
        "ORDER BY p.created_date DESC",
        countQuery = 
        "SELECT COUNT(DISTINCT p.id) FROM products p " +
        "JOIN categories c ON p.category_id = c.id " +
        "LEFT JOIN product_stores ps ON p.id = ps.product_id " +
        "WHERE (:categoryIdsEmpty = true OR c.id IN (:categoryIds)) " +
        "AND (CAST(:storeId AS bigint) IS NULL OR ps.store_id = :storeId) " +
        "AND (CAST(:keyword AS text) IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS text), '%'))) " +
        "AND (CAST(:isAvailable AS boolean) IS NULL OR p.is_available = :isAvailable)",
        nativeQuery = true)
    Page<Product> searchProductsWithNativeQuery(
        @Param("categoryIds") List<Long> categoryIds,
        @Param("categoryIdsEmpty") boolean categoryIdsEmpty,
        @Param("storeId") Long storeId,
        @Param("keyword") String keyword,
        @Param("isAvailable") Boolean isAvailable,
        Pageable pageable);
        
    @Query(value = 
        "SELECT DISTINCT p.* FROM products p " +
        "JOIN categories c ON p.category_id = c.id " +
        "LEFT JOIN product_stores ps ON p.id = ps.product_id " +
        "WHERE c.id = :categoryId " +
        "AND (CAST(:storeId AS bigint) IS NULL OR ps.store_id = :storeId) " +
        "AND (CAST(:keyword AS text) IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:keyword AS text), '%'))) " +
        "AND (CAST(:isAvailable AS boolean) IS NULL OR p.is_available = :isAvailable) " +
        "ORDER BY p.created_date DESC " +
        "LIMIT :limit",
        nativeQuery = true)
    List<Product> findProductsByCategoryWithLimit(
        @Param("categoryId") Long categoryId,
        @Param("storeId") Long storeId,
        @Param("keyword") String keyword,
        @Param("isAvailable") Boolean isAvailable,
        @Param("limit") int limit);
} 