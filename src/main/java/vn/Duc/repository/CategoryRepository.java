package vn.Duc.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import vn.Duc.model.Category;

/**
 * Repository for Category entity.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
}