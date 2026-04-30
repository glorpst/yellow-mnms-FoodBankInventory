package com.foodbank.services;

import java.util.List;
import com.foodbank.models.Recipe;

public interface RecipeService {
	List<Recipe> searchRecipeIngredients(String ingredients) throws Exception;
}
