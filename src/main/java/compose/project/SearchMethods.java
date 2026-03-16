package compose.project;

import java.util.*;
import java.util.stream.Collectors;
import java.util.Comparator;

// Olika sökmetoder
public class SearchMethods
{
    // 1. Antal filmer i listan
    public int howManyMovies(List<Movie> movieList)
    {
        return movieList.size();
    }

    // 2. Längden på den längsta filmen (i minuter)
    public int lengthOfLongestMovie(List<Movie> movieList)
    {
        int maxLength = 0;
        for (Movie movie : movieList)
        {
            if (movie.getRuntime() > maxLength)
            {
                maxLength = movie.getRuntime();
            }
        }
        return maxLength;
    }

    // 3. Antal unika genrer
    public int howManyUniqueGenres(List<Movie> movieList)
    {
        Set<String> uniqueGenres = new HashSet<>();
        for (Movie movie : movieList)
        {
            if (movie.getGenres() != null)
            {
                uniqueGenres.addAll(movie.getGenres());
            }
        }
        return uniqueGenres.size();
    }

    // 4. Skådespelare i högst rankade filmen
    public List<String> actorsInHighestRatedMovie(List<Movie> movieList)
    {
        Movie highestRated = null;
        double maxRating = -1;

        for (Movie movie : movieList)
        {
            if (movie.getImdbRating() > maxRating)
            {
                maxRating = movie.getImdbRating();
                highestRated = movie;
            }
        }

        return highestRated != null ? highestRated.getCast() : new ArrayList<>();
    }

    // 5. Film med minst antal skådespelare
    public String movieWithTheFewestActorsListed(List<Movie> movieList)
    {
        Movie fewestActors = null;
        int minActors = Integer.MAX_VALUE;

        for (Movie movie : movieList)
        {
            if (movie.getCast() != null && movie.getCast().size() < minActors)
            {
                minActors = movie.getCast().size();
                fewestActors = movie;
            }
        }

        return fewestActors != null ? fewestActors.getTitle() : "Ingen film hittades";
    }

    // 6. Antal skådespelare som är med i mer än en film
    public int amountOfActorsInMoreThanOneMovie(List<Movie> movieList)
    {
        Map<String, Integer> actorMovieCount = new HashMap<>();

        // Räkna hur många filmer varje skådespelare är med i
        for (Movie movie : movieList)
        {
            if (movie.getCast() != null)
            {
                for (String actor : movie.getCast())
                {
                    actorMovieCount.put(actor, actorMovieCount.getOrDefault(actor, 0) + 1);
                }
            }
        }

        // Räkna hur många skådespelare är med i mer än en film
        int count = 0;
        for (int movieCount : actorMovieCount.values())
        {
            if (movieCount > 1)
            {
                count++;
            }
        }

        return count;
    }

    // 7. Skådespelare som är med i flest filmer
    public String actorInTheMostMovies(List<Movie> movieList)
    {
        Map<String, Integer> actorMovieCount = new HashMap<>();

        // Räkna hur många filmer varje skådespelare är med i
        for (Movie movie : movieList)
        {
            if (movie.getCast() != null)
            {
                for (String actor : movie.getCast())
                {
                    actorMovieCount.put(actor, actorMovieCount.getOrDefault(actor, 0) + 1);
                }
            }
        }

        // Hitta skådespelaren med flest filmer
        String topActor = null;
        int maxMovies = 0;

        for (Map.Entry<String, Integer> entry : actorMovieCount.entrySet())
        {
            if (entry.getValue() > maxMovies)
            {
                maxMovies = entry.getValue();
                topActor = entry.getKey();
            }
        }

        return topActor != null ? topActor + " (" + maxMovies + " filmer)" : "Ingen skådespelare hittades";
    }

    // 8. Antal unika språk
    public int allUniqueLanguages(List<Movie> movieList)
    {
        Set<String> uniqueLanguages = new HashSet<>();
        for (Movie movie : movieList)
        {
            if (movie.getLanguages() != null)
            {
                uniqueLanguages.addAll(movie.getLanguages());
            }
        }
        return uniqueLanguages.size();
    }

    // 9. Kollar om det finns dubbletter av titlar
    public boolean anyDoubletteTitles(List<Movie> movieList)
    {
        Set<String> titles = new HashSet<>();
        for (Movie movie : movieList)
        {
            if (!titles.add(movie.getTitle()))
            {
                return true; // Hittade dubblett
            }
        }
        return false;
    }

    // 4. Högre ordningens funktion - Skådespelare i film med bästa rating enligt kriterium
    public List<String> actorsInBestRatedMovieByCriteria(List<Movie> movieList, java.util.function.Function<Movie, Double> ratingFunction)
    {
        return movieList.stream()
                .max(Comparator.comparing(movie -> ratingFunction.apply(movie)))
                .map(Movie::getCast)
                .orElseGet(ArrayList::new);
    }

    // 4. Högre ordningens funktion - Returnerar en funktion som hittar skådespelare baserat på rating-kriterium
    public java.util.function.Function<List<Movie>, List<String>> createActorFinderByRating(java.util.function.Function<Movie, Double> ratingFunction)
    {
        return movieList -> actorsInBestRatedMovieByCriteria(movieList, ratingFunction);
    }
}

