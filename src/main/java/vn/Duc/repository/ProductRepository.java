package vn.Duc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import vn.Duc.model.Product;

import java.util.List;

/**
 * Repository for Product entity.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
    /**
     * Returns all products belonging to a given category ID.
     *
     * @param categoryId the category identifier
     * @return list of products
     */
    List<Product> findByCategoryId(Long categoryId);

    /**
     * Returns all products sorted by price ascending.
     *
     * @return list of products sorted by price
     */
    List<Product> findAllByOrderByPriceAsc();

    /**
     * Returns all products created by a specific user.
     *
     * @param userId the identifier of the user
     * @return list of products
     */
    List<Product> findByUserId(Long userId);
}