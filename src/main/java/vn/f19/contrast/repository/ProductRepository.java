package vn.f19.contrast.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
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
} 