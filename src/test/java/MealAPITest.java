
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test; // Το νέο @Test

import model.Recipe;
import services.MealApiClient;

public class MealAPITest {

	// Αρχικοποίηση απευθείας στη δήλωση για να αποφύγουμε το NullPointerException
	private MealApiClient api = new MealApiClient();

	@Test
	public void testSearchRecipesWithValidQuery() throws Exception {

		List<Recipe> results = api.searchRecipes("pizza");

		assertNotNull(results, "Η λίστα δεν πρέπει να είναι null");
		assertFalse(results.isEmpty(), "Πρέπει να επιστραφούν αποτελέσματα για τη λέξη 'pizza'");
	}

	@Test
	public void testGetRandomRecipeReturnsCompleteData() throws Exception {
		// 1. Act: Καλούμε τη μέθοδο για τυχαίο γεύμα
		Recipe randomRecipe = api.getRandomRecipe();

		// 2. Assert: Βασικοί έλεγχοι οντότητας
		assertNotNull(randomRecipe, "Το τυχαίο γεύμα δεν πρέπει να είναι null");

		// 3. Έλεγχος βασικών πληροφοριών (Validation of Fields)
		assertNotNull(randomRecipe.getTitle(), "Το όνομα του γεύματος λείπει");
		assertFalse(randomRecipe.getTitle().isEmpty(), "Το όνομα δεν πρέπει να είναι κενό");

		assertNotNull(randomRecipe.getCategory(), "Η κατηγορία λείπει");

		// Έλεγχος αν υπάρχουν οδηγίες μαγειρικής
		assertNotNull(randomRecipe.getInstructions(), "Οι οδηγίες λείπουν");
		assertTrue(randomRecipe.getInstructions().length() > 10, "Οι οδηγίες φαίνονται πολύ σύντομες ή ελλιπείς");

		// Εκτύπωση για επιβεβαίωση στην κονσόλα
		System.out.println("Τυχαίο γεύμα που βρέθηκε: " + randomRecipe.getTitle());
	}

	@Test
	public void testSearchRecipesWithSpaces1() throws Exception {
		// Arrange: Αναζήτηση με κενό, που δοκιμάζει το url.replace(" ", "%20")
		String query = "chocolate cake";

		// Act & Assert
		assertDoesNotThrow(() -> {
			List<Recipe> results = api.searchRecipes(query);
			assertNotNull(results);
		}, "Η αναζήτηση με κενά δεν θα έπρεπε να πετάει Exception");
	}
}
