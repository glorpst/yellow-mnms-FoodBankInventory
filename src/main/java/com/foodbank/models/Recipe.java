package com.foodbank.models;

import java.util.List;
import java.util.ArrayList;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Recipe {
	private String title;
	private String image;
	private int id;
	@com.fasterxml.jackson.annotation.JsonProperty("missedIngredientCount")
	private int missedIngredientCount;


	// you can use this constructor if you manually want to create an object
	@JsonIgnoreProperties(ignoreUnknown = true)	
	public Recipe(int id, String title, String image) {
		this.id = id;
		this.title = title;
		this.image = image;
	}

	// this empty constructor is required for Jackson (which parses JSON) to work
	public Recipe() {}

	private List<SpoonacularIngredient> usedIngredients;

	@JsonIgnoreProperties(ignoreUnknown = true)
    public static class SpoonacularIngredient {
        private String name;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

	// getters and setters
	public int getId() { return id; }
	public void setId(int id) { this.id = id; }

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }

	public String getImage() { return image; }
	public void setImage(String image) { this.image = image; }

	public List<SpoonacularIngredient> getUsedIngredients() { return usedIngredients; }
    public void setUsedIngredients(List<SpoonacularIngredient> usedIngredients) { this.usedIngredients = usedIngredients; }

	public List<String> getUsedIngredientNames() {
        List<String> names = new ArrayList<>();
        if (usedIngredients != null) {
            for (SpoonacularIngredient ing : usedIngredients) {
                names.add(ing.getName());
            }
        }
        return names;
    }

	public int getMissedIngredientCount() { return missedIngredientCount; }
	public void setMissedIngredientCount(int missedIngredientCount) { this.missedIngredientCount = missedIngredientCount; }
}
