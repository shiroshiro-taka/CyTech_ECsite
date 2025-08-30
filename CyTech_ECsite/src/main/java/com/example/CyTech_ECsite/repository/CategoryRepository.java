package com.example.CyTech_ECsite.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.CyTech_ECsite.model.Category;

@Repository
public interface CategoryRepository  extends JpaRepository<Category, Integer>  {

    Optional<Category> findByCategoryName(String categoryName);

    List<Category> findByParent_CategoryId(Integer parentId);

    List<Category> findByParentIsNull();

    List<Category> findByCategoryNameContaining(String keyword);
}
