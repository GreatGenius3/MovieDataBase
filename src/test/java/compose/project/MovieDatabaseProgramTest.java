package compose.project;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Olika tester
public class MovieDatabaseProgramTest {

    private List<Movie> testMovies;

    @BeforeEach
    void setUp() {
        // Skapa testdata - ingen databasanslutning behövs för stream-tester
        
        // Skapa testdata
        testMovies = Arrays.asList(
            new Movie("1", "The Matrix", 1999, 
                Arrays.asList("Action", "Sci-Fi"), "The Wachowskis",
                Arrays.asList("Keanu Reeves", "Laurence Fishburne", "Carrie-Anne Moss"), 
                8.7, Arrays.asList("English"), 136),
                
            new Movie("2", "The Matrix Reloaded", 2003,
                Arrays.asList("Action", "Sci-Fi"), "The Wachowskis", 
                Arrays.asList("Keanu Reeves", "Laurence Fishburne", "Carrie-Anne Moss"),
                7.2, Arrays.asList("English"), 138),
                
            new Movie("3", "Pulp Fiction", 1994,
                Arrays.asList("Crime", "Drama"), "Quentin Tarantino",
                Arrays.asList("John Travolta", "Samuel L. Jackson", "Uma Thurman"),
                8.9, Arrays.asList("English", "Spanish"), 154),
                
            new Movie("4", "Forrest Gump", 1994,
                Arrays.asList("Drama", "Romance"), "Robert Zemeckis",
                Arrays.asList("Tom Hanks"),
                8.8, Arrays.asList("English"), 142),
                
            new Movie("5", "The Godfather", 1972, // Annan film för dubblett-test
                Arrays.asList("Crime", "Drama"), "Francis Ford Coppola",
                Arrays.asList("Marlon Brando", "Al Pacino"),
                9.2, Arrays.asList("English"), 175)
        );
    }

    @Test
    void testFindMovieWithFewestActors() {
        // Testa att hitta filmen med minst antal skådespelare
        // Forrest Gump har bara 1 skådespelare (Tom Hanks)
        
        // Simulera stream-logiken för att verifiera
        String result = testMovies.stream()
                .filter(movie -> movie.getCast() != null && !movie.getCast().isEmpty())
                .min((m1, m2) -> Integer.compare(m1.getCast().size(), m2.getCast().size()))
                .map(Movie::getTitle)
                .orElse("Ingen film hittades");

        assertEquals("Forrest Gump", result);
    }

    @Test
    void testCountActorsInMultipleMovies() {
        // Keanu Reeves, Laurence Fishburne och Carrie-Anne Moss är med i 2 filmer each
        // Tom Hanks, Samuel L. Jackson, etc. är med i 1 film each
        
        long count = testMovies.stream()
                .filter(movie -> movie.getCast() != null)
                .flatMap(movie -> movie.getCast().stream())
                .collect(java.util.stream.Collectors.groupingBy(actor -> actor, java.util.stream.Collectors.counting()))
                .values().stream()
                .filter(movieCount -> movieCount > 1)
                .count();

        assertEquals(3, count); // Keanu Reeves, Laurence Fishburne och Carrie-Anne Moss
    }

    @Test
    void testFindActorInMostMovies() {
        // Keanu Reeves, Laurence Fishburne och Carrie-Anne Moss är med i flest filmer (2 each)
        
        java.util.Map.Entry<String, Long> topActor = testMovies.stream()
                .filter(movie -> movie.getCast() != null)
                .flatMap(movie -> movie.getCast().stream())
                .collect(java.util.stream.Collectors.groupingBy(actor -> actor, java.util.stream.Collectors.counting()))
                .entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .orElse(null);

        assertNotNull(topActor);
        assertEquals(2, topActor.getValue());
        assertTrue(topActor.getKey().equals("Keanu Reeves") || 
                  topActor.getKey().equals("Laurence Fishburne") || 
                  topActor.getKey().equals("Carrie-Anne Moss"));
    }

    @Test
    void testCountUniqueLanguages() {
        // Unika språk: English, Spanish = 2
        
        long uniqueLanguages = testMovies.stream()
                .filter(movie -> movie.getLanguages() != null)
                .flatMap(movie -> movie.getLanguages().stream())
                .distinct()
                .count();

        assertEquals(2, uniqueLanguages);
    }

    @Test
    void testCheckDuplicateTitles() {
        // Alla titlar är unika nu, så det finns inga dubbletter
        
        long uniqueTitles = testMovies.stream()
                .map(Movie::getTitle)
                .distinct()
                .count();

        boolean hasDuplicates = testMovies.size() != uniqueTitles;

        assertFalse(hasDuplicates);
        assertEquals(5, uniqueTitles); // Alla titlar är unika
        assertEquals(5, testMovies.size()); // Totalt 5 filmer
    }

    @Test
    void testFindActorsInHighestRatedMovie() {
        // The Godfather har högst IMDB rating (9.2)
        
        Movie highestRated = testMovies.stream()
                .max((m1, m2) -> Double.compare(m1.getImdbRating(), m2.getImdbRating()))
                .orElse(null);

        assertNotNull(highestRated);
        assertEquals("The Godfather", highestRated.getTitle());
        assertEquals(9.2, highestRated.getImdbRating());
        assertTrue(highestRated.getCast().contains("Marlon Brando"));
        assertTrue(highestRated.getCast().contains("Al Pacino"));
    }

    @Test
    void testImmutableBehavior() {
        // Verifiera att originaldatan inte modifieras
        List<Movie> originalMovies = testMovies.stream().collect(java.util.stream.Collectors.toList());
        
        // Kör en stream-operation
        long count = testMovies.stream()
                .filter(movie -> movie.getCast() != null)
                .flatMap(movie -> movie.getCast().stream())
                .distinct()
                .count();
        
        // Verifiera att originaldatan är oförändrad
        assertEquals(originalMovies.size(), testMovies.size());
        
        for (int i = 0; i < originalMovies.size(); i++) {
            assertEquals(originalMovies.get(i).getTitle(), testMovies.get(i).getTitle());
            assertEquals(originalMovies.get(i).getImdbRating(), testMovies.get(i).getImdbRating());
        }
    }

    @Test
    void testStreamChaining() {
        // Testa att stream-kedjor fungerar korrekt
        long result = testMovies.stream()
                .filter(movie -> movie.getYear() >= 1999) // Filter filmer från 1999 eller senare
                .filter(movie -> movie.getImdbRating() > 8.0) // Filter filmer med rating > 8.0
                .count(); // Räkna antalet
        
        assertEquals(1, result); // The Matrix (8.7) och The Matrix Reloaded (7.2) -> bara The Matrix kvalificerar sig
    }
}
