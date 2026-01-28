package services;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import model.Recipe;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class MealApiClient {
	private static final String BASE_URL = "https://www.themealdb.com/api/json/v1/1/";
	private final Gson gson = new Gson();
	private final HttpClient client = HttpClient.newHttpClient();

	// 1. Αναζήτηση βάσει υλικού ή ονόματος
	public List<Recipe> searchRecipes(String query) throws Exception {
		// Χρησιμοποιούμε το search.php?s= για αναζήτηση βάσει ονόματος/υλικού
		String url = BASE_URL + "search.php?s=" + query;
		return executeCall(url);
	}

	// 2. Λήψη Λεπτομερειών βάσει ID
	public Recipe getRecipeDetails(String id) throws Exception {
		String url = BASE_URL + "lookup.php?i=" + id;
		List<Recipe> list = executeCall(url);
		return (list != null && !list.isEmpty()) ? list.get(0) : null;
	}

	// 3. Πρόταση για τυχαία συνταγή
	public Recipe getRandomRecipe() throws Exception {
		String url = BASE_URL + "random.php";
		List<Recipe> list = executeCall(url);
		return (list != null && !list.isEmpty()) ? list.get(0) : null;
	}

	// Βοηθητική μέθοδος για την επικοινωνία και το Deserialization
	private List<Recipe> executeCall(String url) throws Exception {
		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url.replace(" ", "%20"))) // Διαχείριση κενών στο
																								// URL
				.build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

		JsonObject jsonObject = gson.fromJson(response.body(), JsonObject.class);

		// Έλεγχος αν το API επέστρεψε αποτελέσματα
		if (jsonObject.get("meals").isJsonNull()) {
			return new ArrayList<>();
		}

		// Μετατροπή του JSON array "meals" σε List<Recipe>
		return gson.fromJson(jsonObject.get("meals"), new TypeToken<List<Recipe>>() {
		}.getType());
	}
}