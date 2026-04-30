package com.foodbank.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Recipe {
	private String title;
	private String image;
	private int id;


	// you can use this constructor if you manually want to create an object
	@JsonIgnoreProperties(ignoreUnknown = true)	
	public Recipe(int id, String title, String image) {
		this.id = id;
		this.title = title;
		this.image = image;
	}

	// this empty constructor is required for Jackson (which parses JSON) to work
	public Recipe() {}

	// getters and setters
	public int getId() { return id; }
	public void setId(int id) { this.id = id; }

	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }

	public String getImage() { return image; }
	public void setImage(String image) { this.image = image; }
}
