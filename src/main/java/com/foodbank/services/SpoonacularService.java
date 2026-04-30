package com.foodbank.services;

import java.io.FileInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.Ingredient;
import com.foodbank.models.Meal;
import com.foodbank.models.Recipe;

public class SpoonacularService implements RecipeService {
	private String apiKey;
	private final HttpClient httpClient;

	public SpoonacularService() {
		this.httpClient = HttpClient.newHttpClient();
		loadApiKey();
	}

	private void loadApiKey() {
		try (FileInputStream f = new FileInputStream("config.properties")) {
			Properties prop = new Properties();
			prop.load(f);
			this.apiKey = prop.getProperty("spoonacular.api.key");
		} catch (Exception e) {
			System.err.println("Error: Could not load API key. Check 'config.properties'.");
		}
	}

	@Override
	public List<Recipe> searchRecipeIngredients(String ingredients) throws Exception {
		String encodedIngredients = java.net.URLEncoder.encode(ingredients,
				java.nio.charset.StandardCharsets.UTF_8.toString());

		String url = "https://api.spoonacular.com/recipes/findByIngredients?ingredients=" + encodedIngredients
				+ "&number=5&apiKey=61fd29c8a6bf48c08511cc34734a4d05";
		// String url =
		// "https://api.spoonacular.com/recipes/findByIngredients?ingredients=" +
		// ingredients
		// + "&number=5&apiKey=" + apiKey;

		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.GET()
				.build();

		HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			throw new RuntimeException("API Error: " + response.statusCode());
		}

		ObjectMapper mapper = new ObjectMapper();

		return mapper.readValue(response.body(), new TypeReference<List<Recipe>>() {
		});
	}

	public List<Recipe> findRecipeIngredients() {
		try {
			List<Ingredient> availableIngredients = DatabaseHandler.getAvailableInventoryIngredients();

			String ingredientNames = availableIngredients.stream()
					.map(Ingredient::getName)
					.collect(Collectors.joining(","));

			return this.searchRecipeIngredients(ingredientNames);
		} catch (Exception e) {
			System.err.println("Failed to bridge DB and API: " + e.getMessage());
			return new ArrayList<>();
		}
	}

	public Meal createMealRecipe(Recipe recipe, List<Ingredient> allIngredients) {
        String mealName = recipe.getTitle();
        String description = "Spoonacular Recipe ID: " + recipe.getId();

        List<String> ingredientNames = recipe.getUsedIngredientNames(); 

        Ingredient mainItem = null;
        Ingredient sideItem = null;
        Ingredient fruitItem = null;
        Ingredient drinkItem = null;

        for (String ingredientName : ingredientNames) {
            for (Ingredient ingredient : allIngredients) {
                if (ingredient.getName().toLowerCase().contains(ingredientName.toLowerCase())) {
                    if (mainItem == null) {
                        mainItem = ingredient;
                    } else if (sideItem == null) {
                        sideItem = ingredient;
                    }
                    break;
                }
            }
        }

        if (mainItem == null) mainItem = allIngredients.get(0); 
        if (sideItem == null) sideItem = allIngredients.size() > 1 ? allIngredients.get(1) : mainItem;
    
        fruitItem = allIngredients.size() > 2 ? allIngredients.get(2) : sideItem;
        drinkItem = allIngredients.size() > 3 ? allIngredients.get(3) : fruitItem;

        return new Meal(mealName, description, mainItem, sideItem, fruitItem, drinkItem, 10);
    }
}
