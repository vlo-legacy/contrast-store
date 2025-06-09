package vn.f19.contrast.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import vn.f19.contrast.entity.Category;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long>, JpaSpecificationExecutor<Category> {
    Optional<Category> findByCode(String code);
    List<Category> findByIsActiveOrderByOrderIndexAsc(Boolean isActive);
    Optional<Category> findByCodeAndIsActiveTrue(String code);
    List<Category> findAllByIsActiveTrue();
} 