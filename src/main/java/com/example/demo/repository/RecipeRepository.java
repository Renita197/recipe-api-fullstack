package com.example.demo.repository;

import com.example.demo.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface RecipeRepository 
        extends JpaRepository<Recipe, Long>, 
                JpaSpecificationExecutor<Recipe> {
	 @Query(value = """
	            SELECT * FROM recipes 
	            WHERE CAST(
	                JSON_UNQUOTE(JSON_EXTRACT(nutrients, '$.calories'))
	                AS UNSIGNED
	            ) <= :maxCalories
	            """, nativeQuery = true)
	    List<Recipe> findByMaxCalories(@Param("maxCalories") Integer maxCalories);
	List<Recipe> findByCuisine(String cuisine);
    List<Recipe> findByRatingGreaterThanEqual(Float rating);
	List<Recipe> findByCuisineAndRatingGreaterThanEqual(String cuisine, Float rating);
	List<Recipe> findByTitleContainingIgnoreCase(String title);
	List<Recipe> findByTotalTimeLessThanEqual(Integer totalTime);
	
	@Query(value = """
            SELECT * FROM recipes 
            WHERE CAST(
                REPLACE(
                    JSON_UNQUOTE(JSON_EXTRACT(nutrients, '$.calories')),
                    ' kcal',
                    ''
                ) AS UNSIGNED
            ) <= :maxCalories
            """,
            countQuery = """
            SELECT COUNT(*) FROM recipes 
            WHERE CAST(
                REPLACE(
                    JSON_UNQUOTE(JSON_EXTRACT(nutrients, '$.calories')),
                    ' kcal',
                    ''
                ) AS UNSIGNED
            ) <= :maxCalories
            """,
            nativeQuery = true)
    Page<Recipe> findByCaloriesLessThanEqual(
            @Param("maxCalories") Integer maxCalories,
            Pageable pageable);

	



}
