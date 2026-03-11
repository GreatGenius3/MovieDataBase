package compose.project;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoException;
import com.mongodb.ServerApi;
import com.mongodb.ServerApiVersion;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

public class MovieDatabaseProgram
{
    SearchMethods searchMethods = new SearchMethods();
    String url = "mongodb+srv://<username>:<Lösenord användare>.sxli0ec.mongodb.net/?retryWrites=true&w=majority";
    MongoClient mongoClient;
    MongoDatabase database;
    MongoCollection<Document> moviesCollection;
    MovieDatabaseProgram()
    {
        this(true); // Anropa den andra konstruktorn med startMenu = true
    }

    MovieDatabaseProgram(boolean startMenu)
    {
        // Börja med att skapa en anslutning till databsen på Atlas
        try
        {
            mongoClient = MongoClients.create(url);
        }
        catch (Exception e)
        {
            System.out.println("Något gick fel med anslutningen till databasen" + e.getMessage());
            System.exit(-1);
        }

        System.out.println("Anslutning till databasen lyckades");

        // Om vi lyckades så hämtar vi databasen
        try
        {
            database = mongoClient.getDatabase("sample_mflix");
        }
        catch (NullPointerException e)
        {
            System.out.println("Databasen är inte laddad" + e.getMessage());
            System.exit(-1);
        }
        catch (Exception e)
        {
            System.out.println("Fel med att hämta databasen sample_mflix" + e.getMessage());
            System.exit(-1);
        }
        System.out.println("Hämtning av databasen sample_mflix");

        moviesCollection = database.getCollection("movies");

        if (startMenu) {
            doMainMenu();
        }

    }

    public int IntegerInput(String inputtext)
    {
        int choose = 0;

        System.out.println(inputtext);
        Scanner scanner = new Scanner(System.in);
        choose = scanner.nextInt();
        scanner.nextLine(); // Konsumera newline-tecknet

        return choose;
    }

    public List<Movie> GetMovieList(String key, int value)
    {
        List<Movie> movieList = new ArrayList<>();
        for (Document doc : moviesCollection.find(new Document(key, value)))
        {
            movieList.add(Movie.fromDocument(doc));
        }

        return movieList;
    }

    public void doMainMenu()
    {
        int choose = 0;
        boolean bQuit = false;

        while(bQuit==false)
        {
            System.out.println("\nVideo butiken");
            System.out.println("************************************************************");
            System.out.println("\nHuvudmenyn");
            System.out.println("************************************************************");
            System.out.println("Välj nu ditt val");
            System.out.println("1. Ta fram antalet filmer från ett år");
            System.out.println("2. Filmen med längst tid");
            System.out.println("3. Visa film med mest unika genrer");
            System.out.println("4. Vilka skådisar spelade i en film med högst imdb värde");
            System.out.println("5. Titeln på filmen som hade minst antal skådespelare");
            System.out.println("6. Hur många skådisar var med i en film");
            System.out.println("7. Vad heter den skådis som var med i flest filmer");
            System.out.println("8, Hur många unika språk har filmerna");
            System.out.println("9, Finns det någon title som har mer än en filmtitel");
            System.out.println("10 Kör alla frågorna med årtal 1975");
            System.out.println("0 Avsluta");

            // Läs nu in ett val från användaren
            Scanner scanner = new Scanner(System.in);
            choose = scanner.nextInt();

            if (choose == 1)
            {
                findMovieByYear(0);
            }
            else if (choose == 2)
            {
                findLongestMovie(0);
            }
            else if (choose == 3)
            {
                findMovieMostGenres(0);
            }
            else if (choose == 4)
            {
                findActorsInMovieHighestIMDB(0);
            }
            else if (choose == 5)
            {
                findMovieWithFewestActors(0);
            }
            else if (choose == 6)
            {
                countActorsInMultipleMovies(0);
            }
            else if (choose == 7)
            {
                findActorInMostMovies(0);
            }
            else if (choose == 8)
            {
                countUniqueLanguages(0);
            }
            else if (choose == 9)
            {
                checkDuplicateTitles(0);
            }
            else if (choose == 10)
            {
                findMovieByYear(1975);
                findLongestMovie(1975);
                findMovieMostGenres(1975);
                findActorsInMovieHighestIMDB(1975);
                findMovieWithFewestActors(1975);
                countActorsInMultipleMovies(1975);
                findActorInMostMovies(1975);
                countUniqueLanguages(1975);
                checkDuplicateTitles(1975);
            }
            else if (choose == 0)
            {
                bQuit = true;
            }
        }
    }

    public void findMovieByYear(int year)
    {
        int choose = year;
        if (year == 0)
            choose = IntegerInput("Ange ett årtal tex 1975");

        List<Movie> movieList = GetMovieList("year", choose);

        Scanner scanner = new Scanner(System.in);
        System.out.println("Hittade: " + searchMethods.howManyMovies(movieList));
        // System.out.print("Vill du skriva ut listan? (j/n): ");
        // String confirmation = scanner.nextLine().trim().toLowerCase();

        /*
        // Skriver ut alla filmer
        if (confirmation.equals("j") || confirmation.equals("ja"))
        {
            for (Movie movie : movieList)
            {
                System.out.println(movie);
            }
        }
        */
    }

    public void findLongestMovie(int year)
    {
        int choose = year;
        if (year == 0)
            choose = IntegerInput("Ange ett årtal tex 1975");

        List<Movie> movieList = GetMovieList("year", choose);

        System.out.println("Den film som har längst tid från " + choose + " är på " + searchMethods.lengthOfLongestMovie(movieList) + " min");
    }

    public void findMovieMostGenres(int year)
    {
        int choose = year;
        if (year == 0)
            choose = IntegerInput("Ange ett årtal tex 1975");

        List<Movie> movieList = GetMovieList("year", choose);

        System.out.println("Antal filmer som hade mest unika genrer år " + choose + ": " + searchMethods.howManyUniqueGenres(movieList));
    }

    public void findActorsInMovieHighestIMDB(int year)
    {
        int choose = year;
        if (year == 0)
            choose = IntegerInput("Ange ett årtal tex 1975");

        List<Movie> movieList = GetMovieList("year", choose);

        // Traditionella metoden (original)
        List<String> actors = searchMethods.actorsInHighestRatedMovie(movieList);

        System.out.println("Skådisar som spelade i den film som hade högst imdb-rating år " + choose + ":");
        actors.stream().forEach(actor -> System.out.println("- " + actor));

        // Demonstration av högre ordningens funktion
        System.out.println("\n--- Demonstration av högre ordningens funktion ---");
        
        // Använda den flexibla högre ordningens funktionen med IMDB rating
        List<String> actorsImdb = searchMethods.actorsInBestRatedMovieByCriteria(movieList, Movie::getImdbRating);
        System.out.println("Med högre ordningens funktion (IMDB):");
        actorsImdb.stream().forEach(actor -> System.out.println("- " + actor));

        // Skapa en specifik funktion för att hitta skådespelare baserat på runtime (exempel på flexibilitet)
        var runtimeActorFinder = searchMethods.createActorFinderByRating(movie -> (double) movie.getRuntime());
        List<String> actorsLongest = runtimeActorFinder.apply(movieList);
        System.out.println("\nMed högre ordningens funktion (längsta filmen):");
        actorsLongest.stream().forEach(actor -> System.out.println("- " + actor));
    }

    public void findMovieWithFewestActors(int year)
    {
        int choose = year;
        if (year == 0)
            choose = IntegerInput("Ange ett årtal tex 1975");

        List<Movie> movieList = GetMovieList("year", choose);

        // Vi anropar metoden från searchMethods
        /*
        String getname = searchMethods.movieWithTheFewestActorsListed(movieList);
         */

        // ELLER
        // Så skriver vi ut allt via en stream
        // först skapar vi en stream av filmer
        // filter som tar Movie objekt och filtrerar bort filmer utan skådespelare
        // min för att hitta filmen med minst antal skådespelare
        // map ta fram titeln på filmen
        // orElse om ingen film hittades
        String movieTitle = movieList.stream()
                .filter(movie -> movie.getCast() != null && !movie.getCast().isEmpty())
                .min(Comparator.comparingInt(movie -> movie.getCast().size()))
                .map(Movie::getTitle)
                .orElse("Ingen film hittades");

        System.out.println("Filmen med minst antal skådespelare år " + choose + ":\n " + movieTitle);
    }

    public void countActorsInMultipleMovies(int year)
    {
        int choose = year;
        if (year == 0)
            choose = IntegerInput("Ange ett årtal tex 1975");

        List<Movie> movieList = GetMovieList("year", choose);

        /*
        int getcount = searchMethods.amountOfActorsInMoreThanOneMovie(movieList);
        */

        // ELLER

        // Här tar vi em stream från movielist
        // Sen  filtrerar bort filmer utan skådespelare
        //  plattar ut till en stream av alla skådespelare
        // grupperar skådespelare och räknar deras förekomster
        //  skapar en stream av antal filmer per skådespelare
        // filtrerar bort de som bara var med i en film
        long count = movieList.stream()
                .filter(movie -> movie.getCast() != null)
                .flatMap(movie -> movie.getCast().stream())
                .collect(Collectors.groupingBy(actor -> actor, Collectors.counting()))
                .values().stream()
                .filter(movieCount -> movieCount > 1)
                .count();

        System.out.println("Antal skådespelare som var med i mer än en film år " + choose + ": " + count);
    }

    public void findActorInMostMovies(int year)
    {
        int choose = year;
        if (year == 0)
            choose = IntegerInput("Ange ett årtal tex 1975");

        List<Movie> movieList = GetMovieList("year", choose);

        /*
        int getMostMovies = searchMethods.amountOfActorsInMoreThanOneMovie(movieList);
         */

        // ELLER

        // skapar en stream av filmer
        // filtrerar bort filmer utan skådespelare
        // plattar ut till en stream av alla skådespelare
        // grupperar skådespelare och räknar deras förekomster
        // skapar en stream av Map.Entry (skådespelare + antal filmer)
        // hitta entryt med högsta värde (flest filmer)
        // hantera fallet när ingen skådespelare hittas
        Map.Entry<String, Long> topActor = movieList.stream()
                .filter(movie -> movie.getCast() != null)
                .flatMap(movie -> movie.getCast().stream())
                .collect(Collectors.groupingBy(actor -> actor, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);

        if (topActor != null)
        {
            System.out.println("Skådespelaren som var med i flest filmer år " + choose + ": " + 
                             topActor.getKey() + " (" + topActor.getValue() + " filmer)");
        }
        else
        {
            System.out.println("Ingen skådespelare hittades för år " + choose);
        }
    }

    public void countUniqueLanguages(int year)
    {
        int choose = year;
        if (year == 0)
            choose = IntegerInput("Ange ett årtal tex 1975");

        List<Movie> movieList = GetMovieList("year", choose);

        /*
        int getunique = searchMethods.allUniqueLanguages(movieList);
         */

        // ELLER

        // skapar en stream av filmer
        // filtrerar bort filmer utan språkinformation
        // plattar ut till en stream av alla språk
        // tar bort dubbletter och behåller bara unika språk
        // räknar antalet unika språk
        long uniqueLanguages = movieList.stream()
                .filter(movie -> movie.getLanguages() != null)
                .flatMap(movie -> movie.getLanguages().stream())
                .distinct()
                .count();

        System.out.println("Antal unika språk i filmerna år " + choose + ": " + uniqueLanguages);
    }

    public void checkDuplicateTitles(int year)
    {
        int choose = year;
        if (year == 0)
            choose = IntegerInput("Ange ett årtal tex 1975");

        List<Movie> movieList = GetMovieList("year", choose);

        /*
        boolean getdubble = searchMethods.anyDoubletteTitles(movieList);
        */

        // ELLER

        // skapar en stream av filmer
        // extraherar titlarna från filmerna
        // tar bort dubbletter och behåller bara unika titlar
        // räknar antalet unika titlar
        long uniqueTitles = movieList.stream()
                .map(Movie::getTitle)
                .distinct()
                .count();

        boolean hasDuplicates = movieList.size() != uniqueTitles;

        System.out.println("Finns det dubbletter av filmtitlar år " + choose + "? " + 
                         (hasDuplicates ? "Ja" : "Nej"));
    }
}
