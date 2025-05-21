package com.eyano.sokobackendspringboot.specification;

import com.eyano.sokobackendspringboot.entities.Product;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public class ProductSpecification {
    public static Specification<Product>hasCategory(UUID categoryId){
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("category").get("id"),categoryId);
    }
    public static  Specification<Product>hasCategoryTypeId (UUID typeId){
        return ((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("categoryType").get("id"),typeId));
    }
}
