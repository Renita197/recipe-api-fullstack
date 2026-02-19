package com.example.demo.controller;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.example.demo.entity.Recipe;
import com.example.demo.repository.RecipeRepository;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    @Autowired
    private RecipeRepository recipeRepository;

    // 1️⃣ Get All Recipes (Pagination + Default Sorting by Rating DESC)
    @GetMapping
    public Page<Recipe> getAllRecipes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit) {

        Pageable pageable = PageRequest.of(page, limit, Sort.by("rating").descending());
        return recipeRepository.findAll(pageable);
    }

    // 2️⃣ Get Recipe By ID
    @GetMapping("/{id:\\d+}")
    public ResponseEntity<Recipe> getRecipeById(@PathVariable Long id) {

        return recipeRepository.findById(id)
                .map(recipe -> ResponseEntity.ok(recipe))
                .orElse(ResponseEntity.notFound().build());
    }


    // 3️⃣ Search By Title (Partial Match)
    @GetMapping("/search")
    public List<Recipe> searchByTitle(@RequestParam String title) {

        return recipeRepository.findByTitleContainingIgnoreCase(title);
    }

    // 4️⃣ Filter By Rating >= value
    @GetMapping("/rating")
    public List<Recipe> filterByRating(@RequestParam Float minRating) {

        return recipeRepository.findByRatingGreaterThanEqual(minRating);
    }
    
    @GetMapping("/calories")
    public Page<Recipe> filterByCalories(
            @RequestParam Integer maxCalories,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("rating").descending()
        );

        return recipeRepository.findByCaloriesLessThanEqual(maxCalories, pageable);
    }


    // 5️⃣ Filter By Cuisine
    @GetMapping("/cuisine")
    public List<Recipe> filterByCuisine(@RequestParam String cuisine) {

        return recipeRepository.findByCuisine(cuisine);
    }

    // 6️⃣ Filter By Cuisine AND Rating >=
    @GetMapping("/filter")
    public List<Recipe> filterByCuisineAndRating(
            @RequestParam String cuisine,
            @RequestParam Float rating) {

        return recipeRepository.findByCuisineAndRatingGreaterThanEqual(cuisine, rating);
    }

    // 7️⃣ Create Recipe
    @PostMapping
    public ResponseEntity<Recipe> createRecipe(
            @Valid @RequestBody Recipe recipe) {

        Recipe saved = recipeRepository.save(recipe);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 8️⃣ Update Recipe
    @PutMapping("/{id}")
    public ResponseEntity<Recipe> updateRecipe(
            @PathVariable Long id,
            @Valid @RequestBody Recipe updatedRecipe) {

        return recipeRepository.findById(id)
                .map(recipe -> {

                    recipe.setTitle(updatedRecipe.getTitle());
                    recipe.setCuisine(updatedRecipe.getCuisine());
                    recipe.setRating(updatedRecipe.getRating());
                    recipe.setDescription(updatedRecipe.getDescription());
                    recipe.setPrepTime(updatedRecipe.getPrepTime());
                    recipe.setCookTime(updatedRecipe.getCookTime());
                    recipe.setTotalTime(updatedRecipe.getTotalTime());
                    recipe.setServes(updatedRecipe.getServes());
                    recipe.setNutrients(updatedRecipe.getNutrients());

                    Recipe saved = recipeRepository.save(recipe);
                    return ResponseEntity.ok(saved);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 9️⃣ Delete Recipe
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRecipe(@PathVariable Long id) {

        if (!recipeRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Recipe Not Found");
        }

        recipeRepository.deleteById(id);
        return ResponseEntity.ok("Recipe Deleted Successfully");
    }
    
 


    // 🔟 Validation Exception Handler
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        return ResponseEntity.badRequest().body(errors);
    }
    
 // 🔟 Filter by Total Time <= value
    @GetMapping("/time")
    public List<Recipe> filterByTotalTime(@RequestParam Integer maxTime) {
        return recipeRepository.findByTotalTimeLessThanEqual(maxTime);
    }

}
