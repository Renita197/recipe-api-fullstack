package com.example.demo.specification;

import com.example.demo.entity.Recipe;
import org.springframework.data.jpa.domain.Specification;

public class RecipeSpecification {

    public static Specification<Recipe> hasTitle(String title) {
        return (root, query, cb) ->
                title == null ? null :
                cb.like(cb.lower(root.get("title")),
                        "%" + title.toLowerCase() + "%");
    }

    public static Specification<Recipe> hasCuisine(String cuisine) {
        return (root, query, cb) ->
                cuisine == null ? null :
                cb.equal(cb.lower(root.get("cuisine")),
                        cuisine.toLowerCase());
    }

    public static Specification<Recipe> hasRating(Float rating) {
        return (root, query, cb) ->
                rating == null ? null :
                cb.greaterThanOrEqualTo(root.get("rating"), rating);
    }

    public static Specification<Recipe> hasTotalTime(Integer totalTime) {
        return (root, query, cb) ->
                totalTime == null ? null :
                cb.lessThanOrEqualTo(root.get("totalTime"), totalTime);
    }

    public static Specification<Recipe> hasCalories(Integer calories) {
        return (root, query, cb) ->
                calories == null ? null :
                cb.like(root.get("nutrients"),
                        "%\"calories\": \"" + calories + "%");
    }
}

