import java.util.*;
import java.util.stream.Collectors;

public class debug_test {
    public static void main(String[] args) {
        List<String> cast1 = Arrays.asList("Keanu Reeves", "Laurence Fishburne", "Carrie-Anne Moss");
        List<String> cast2 = Arrays.asList("Keanu Reeves", "Laurence Fishburne", "Carrie-Anne Moss");
        List<String> cast3 = Arrays.asList("John Travolta", "Samuel L. Jackson", "Uma Thurman");
        List<String> cast4 = Arrays.asList("Tom Hanks");
        List<String> cast5 = Arrays.asList("Marlon Brando", "Al Pacino");
        
        List<List<String>> allCasts = Arrays.asList(cast1, cast2, cast3, cast4, cast5);
        
        Map<String, Long> actorCounts = allCasts.stream()
                .flatMap(cast -> cast.stream())
                .collect(Collectors.groupingBy(actor -> actor, Collectors.counting()));
        
        System.out.println("Actor counts:");
        actorCounts.forEach((actor, count) -> System.out.println(actor + ": " + count));
        
        long actorsInMultipleMovies = actorCounts.values().stream()
                .filter(count -> count > 1)
                .count();
        
        System.out.println("Actors in multiple movies: " + actorsInMultipleMovies);
    }
}
