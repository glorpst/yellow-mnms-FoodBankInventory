package com.foodbank.services;

import com.foodbank.models.DatabaseHandler;
import com.foodbank.models.Ingredient;
import com.foodbank.models.Recipe;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;
import java.io.FileInputStream;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;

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
		String url = "https://api.spoonacular.com/recipes/findByIngredients?ingredients=" + ingredients
				+ "&number=5&apiKey=" + apiKey;

		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.GET()
				.build();

		HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			throw new RuntimeException("API Error: " + response.statusCode());
		}

		ObjectMapper mapper = new ObjectMapper();

		return mapper.readValue(response.body(), new TypeReference<List<Recipe>>(){});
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

	// public Meal convertRecipeToMeal(Recipe recipe, List<Ingredient> allIngredients) {
	// 	Ingredient main = findRecipe
	// }

}

