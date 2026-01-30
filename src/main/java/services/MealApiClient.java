package services;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import Exceptions.MealAPIException;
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
	public List<Recipe> searchRecipes(String query) throws MealAPIException {
		// Χρησιμοποιούμε το search.php?s= για αναζήτηση βάσει ονόματος/υλικού
		String url = BASE_URL + "search.php?s=" + query;

		try {
			// 1. Κλήση
			List<Recipe> results = executeCall(url);

			if (results == null || results.isEmpty()) {

				throw new MealAPIException("Δεν βρέθηκαν συνταγές για: " + query);
			}

			return results;

		} catch (Exception e) {

			if (e instanceof MealAPIException) {
				throw (MealAPIException) e;
			}

			// αν έχει προβλημα ιντερνετ
			throw new MealAPIException("Σφάλμα επικοινωνίας.", e);
		}
	}

	// 2. Λήψη Λεπτομερειών βάσει ID
	public Recipe getRecipeDetails(String id) throws MealAPIException {
		String url = BASE_URL + "lookup.php?i=" + id;
		try {
			List<Recipe> list = executeCall(url);

			// Έλεγχος λογικής
			if (list == null || list.isEmpty()) {
				throw new MealAPIException("Δεν βρέθηκαν λεπτομέρειες για το ID: " + id);
			}
			return list.get(0);
		} catch (Exception e) {

			if (e instanceof MealAPIException)
				throw (MealAPIException) e;
			System.out.println("TESTING");
			throw new MealAPIException("Σφάλμα κατά τη λήψη λεπτομερειών.", e);
		}
	}

	// 3. Πρόταση για τυχαία συνταγή

	public Recipe getRandomRecipe() throws MealAPIException {
		String url = BASE_URL + "random.php";
		try {
			List<Recipe> list = executeCall(url);

			if (list == null || list.isEmpty()) {
				throw new MealAPIException("Το API δεν επέστρεψε τυχαία συνταγή.");
			}
			return list.get(0);

		} catch (Exception e) {
			if (e instanceof MealAPIException)
				throw (MealAPIException) e;
			throw new MealAPIException("Αδυναμία εύρεσης τυχαίας συνταγής.", e);
		}
	}

	// Βοηθητική μέθοδος για την επικοινωνία και το Deserialization
	private List<Recipe> executeCall(String url) throws MealAPIException {
		try {
			HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url.replace(" ", "%20"))) // Διαχείριση κενών
					.build();

			HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

			JsonObject jsonObject = gson.fromJson(response.body(), JsonObject.class);

			if (jsonObject.get("meals") == null || jsonObject.get("meals").isJsonNull()) {
				return new ArrayList<>();

			}

			// Μετατροπή του JSON array "meals" σε List<Recipe>
			return gson.fromJson(jsonObject.get("meals"), new TypeToken<List<Recipe>>() {
			}.getType());

		} catch (Exception e) {

			if (e instanceof MealAPIException) {
				throw (MealAPIException) e;
			}
			throw new MealAPIException("Σφάλμα κατά την επικοινωνία με το API", e);
		}
	}
}
