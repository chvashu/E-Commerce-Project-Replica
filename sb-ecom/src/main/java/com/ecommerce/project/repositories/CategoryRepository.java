package com.ecommerce.project.repositories;

import com.ecommerce.project.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CategoryRepository extends JpaRepository<Category,Long> {

    // we dont have to write any implementation code for this CategotryRepository.
    // Spring data Jpa will automatically generates the implementation at the run time and we can use to perform crud operation on category repository

    Category findByCategoryName(String categoryName);
}
