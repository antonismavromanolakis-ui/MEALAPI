package model;


import com.google.gson.annotations.SerializedName;

public class Recipe {
    @SerializedName("idMeal")
    private String id;
    
    @SerializedName("strMeal")
    private String title;

    @SerializedName("strInstructions")
    private String strInstructions;

    @SerializedName("strMealThumb")
    private String strMealThumb;

    @SerializedName("strCategory")
    private String category;

    @SerializedName("strArea")
    private String area;

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getInstructions() { return strInstructions; }
    public String getImagePath() { return strMealThumb; }
    public String getCategory() { return category; }
    public String getArea() { return area; }

    @Override
    public String toString() {
        return title;
    }
}
