package com.example.demo.config;

import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import com.example.demo.entity.Recipe;
import com.example.demo.repository.RecipeRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class DataLoader {

    @Autowired
    private RecipeRepository recipeRepository;

    @PostConstruct
    public void loadData() {
        try {

            // Prevent duplicate loading
            if (recipeRepository.count() > 0) {
                return;
            }

            ObjectMapper mapper = new ObjectMapper();

            InputStream inputStream =
                    new ClassPathResource("data/US_recipes_null.json")
                            .getInputStream();

            Map<String, Recipe> recipeMap =
                    mapper.readValue(inputStream,
                            new TypeReference<Map<String, Recipe>>() {});

            List<Recipe> recipes =
                    new ArrayList<>(recipeMap.values());

            recipes.removeIf(recipe ->
                    recipe.getTitle() == null ||
                    recipe.getTitle().isBlank());

            // 🔥 Calculate totalTime
            for (Recipe recipe : recipes) {
                if (recipe.getPrepTime() != null &&
                    recipe.getCookTime() != null) {

                    recipe.setTotalTime(
                        recipe.getPrepTime() + recipe.getCookTime()
                    );
                }
            }

            recipeRepository.saveAll(recipes);

            System.out.println("JSON Data Loaded Successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


