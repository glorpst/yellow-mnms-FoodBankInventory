package com.foodbank.models;

public class Meal {
	private final String mealName;
	private final String mealDescription;
	private final String imageUrl;
	private final Ingredient main;
	private final Ingredient fruit;
	private final Ingredient drink;

	public Meal(String mealName,
			String mealDescription,
			String imageUrl,
			Ingredient main,
			Ingredient fruit,
			Ingredient drink) {
		this.mealName = mealName;
		this.mealDescription = mealDescription;
		this.imageUrl = imageUrl;
		this.main = main;
		this.fruit = fruit;
		this.drink = drink;
	}

	public String getMealName() {
		return mealName;
	}
	public String getMealDescription() {
		return mealDescription;
	}
	public String getImageUrl() {
		return imageUrl;
	}
	public Ingredient getMain() {
		return main;
	}
	public Ingredient getFruit() {
		return fruit;
	}
	public Ingredient getDrink() {
		return drink;
	}
}
