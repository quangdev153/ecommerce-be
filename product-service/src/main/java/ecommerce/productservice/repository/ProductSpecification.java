package ecommerce.productservice.repository;

import ecommerce.productservice.entity.Product;
import ecommerce.productservice.entity.ProductVariants;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecification {

    public static Specification<Product> filterProducts(String keyword, BigDecimal minPrice, BigDecimal maxPrice, String sortBy, String sortDir) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            if (keyword != null && !keyword.trim().isEmpty()) {
                String searchPattern = "%" + keyword.trim().toLowerCase() + "%";
                Predicate namePredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), searchPattern);
                Predicate descPredicate = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), searchPattern);
                predicates.add(criteriaBuilder.or(namePredicate, descPredicate));
            }

            boolean needsVariantJoin = (minPrice != null || maxPrice != null) || "price".equalsIgnoreCase(sortBy);
            if (needsVariantJoin) {
                Join<Product, ProductVariants> variantJoin = root.join("variants", JoinType.LEFT);
                
                if (minPrice != null) {
                    predicates.add(criteriaBuilder.greaterThanOrEqualTo(variantJoin.get("price"), minPrice));
                }
                if (maxPrice != null) {
                    predicates.add(criteriaBuilder.lessThanOrEqualTo(variantJoin.get("price"), maxPrice));
                }

                if ("price".equalsIgnoreCase(sortBy)) {
                    if ("desc".equalsIgnoreCase(sortDir)) {
                        query.orderBy(criteriaBuilder.desc(variantJoin.get("price")));
                    } else {
                        query.orderBy(criteriaBuilder.asc(variantJoin.get("price")));
                    }
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
