package com.smartfridge.dto;

public class RecipeRecommendRequest {
    private Long[] ingredientIds;

    public RecipeRecommendRequest() {
    }

    public Long[] getIngredientIds() {
        return ingredientIds;
    }

    public void setIngredientIds(Long[] ingredientIds) {
        this.ingredientIds = ingredientIds;
    }
}
