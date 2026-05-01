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
import com.foodbank.models.CategoryCatalog;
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
				+ "&number=5&ranking=2&ignorePantry=true&apiKey=" + this.apiKey;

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

			List<Recipe> rawRecipes = this.searchRecipeIngredients(ingredientNames);

			// filters recipes out when the database is missing too many ingredients to reasonably create the recipe
			return rawRecipes.stream()
				.filter(recipe -> recipe.getMissedIngredientCount() <= 2)
				.filter(recipe -> !recipe.getTitle().toLowerCase().contains("water")) // prevents abundance of "water smoothies"
				.collect(Collectors.toList());

		} catch (Exception e) {
			System.err.println("Failed to bridge DB and API: " + e.getMessage());
			return new ArrayList<>();
		}
	}

	public Meal createMealRecipe(Recipe recipe, List<Ingredient> allIngredients) {
        String mealName = recipe.getTitle();
        String description = "Spoonacular Recipe ID: " + recipe.getId();
        String imageUrl = recipe.getImage();

        Ingredient keyIngredient = null;
        Ingredient fruitItem = null;
        Ingredient drinkItem = null;

        for (Ingredient ingredient : allIngredients) {
            if (ingredient.getCategory().equalsIgnoreCase("Protein") ||
                ingredient.getCategory().equalsIgnoreCase("Vegetable") ||
                ingredient.getCategory().equalsIgnoreCase("Prepared Food")) {

                for (String word : ingredient.getName().toLowerCase().split(" ")) {
                    if (word.length() > 3 && !word.equals("fresh") && !word.equals("frozen")
                            && !word.equals("canned") && !word.equals("ground")) {
                        if (mealName.toLowerCase().contains(word)) {
                            keyIngredient = ingredient;
                            break;
                        }
                    }
                }
            }
            if (keyIngredient != null) break;
        }

        if (keyIngredient == null) {
            for (String ingredientName : recipe.getUsedIngredientNames()) {
                for (Ingredient ingredient : allIngredients) {
                    if (ingredient.getName().toLowerCase().contains(ingredientName.toLowerCase()) &&
                        !CategoryCatalog.isDrinkCategory(ingredient.getCategory()) &&
                        !CategoryCatalog.isFruitCategory(ingredient.getCategory())) {
                        keyIngredient = ingredient;
                        break;
                    }
                }
                if (keyIngredient != null) break;
            }
        }

        if (keyIngredient == null) {
            keyIngredient = allIngredients.stream()
                    .filter(i -> i.getCategory().equalsIgnoreCase("Protein")
                            || i.getCategory().equalsIgnoreCase("Prepared Food")
                            || i.getCategory().equalsIgnoreCase("Vegetable"))
                    .findFirst()
                    .orElse(allIngredients.isEmpty() ? null : allIngredients.get(0));
        }

        fruitItem = allIngredients.stream()
                .filter(i -> CategoryCatalog.isFruitCategory(i.getCategory()))
                .findFirst()
                .orElse(null);

        drinkItem = allIngredients.stream()
                .filter(i -> CategoryCatalog.isDrinkCategory(i.getCategory()))
                .findFirst()
                .orElse(null);

        return new Meal(mealName, description, imageUrl, keyIngredient, fruitItem, drinkItem);
    }
}
