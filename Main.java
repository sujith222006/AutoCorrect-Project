import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Main {

    // Step 2: Calculate Levenshtein Edit Distance between two strings
    public static int editDistance(String a, String b) {
        int m = a.length();
        int n = b.length();
        int[][] dp = new int[m + 1][n + 1];

        // Base cases: turning a string into an empty string takes length edits
        for (int i = 0; i <= m; i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= n; j++) {
            dp[0][j] = j;
        }

        // Fill the DP table
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    // Characters match, no extra edit needed
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    int insert = dp[i][j - 1];
                    int delete = dp[i - 1][j];
                    int replace = dp[i - 1][j - 1];
                    dp[i][j] = 1 + Math.min(insert, Math.min(delete, replace));
                }
            }
        }
        return dp[m][n];
    }
    // Step 3a: Read all words from words.txt into a List
    public static List<String> loadDictionary(String filePath) throws IOException {
        List<String> words = new ArrayList<>();
        for (String line : Files.readAllLines(Paths.get(filePath))) {
            String clean = line.trim().toLowerCase();
            if (!clean.isEmpty()) {
                words.add(clean);
            }
        }
        return words;
    }

    // Step 3b: Scan every word in the dictionary and return close matches
    public static List<String> getSuggestionsNaive(String input, List<String> dictionary, int maxDistance) {
        List<String> suggestions = new ArrayList<>();
        String target = input.trim().toLowerCase();

        for (String word : dictionary) {
            int dist = editDistance(target, word);
            if (dist <= maxDistance) {
                suggestions.add(word);
            }
        }
        return suggestions;
    }

    // Step 3c: Run and test it
   public static void main(String[] args) throws IOException {
        List<String> dictionary = loadDictionary("words.txt");
        System.out.println("Loaded dictionary with " + dictionary.size() + " words.\n");

        // 1. Build BK-Tree once at startup
        long buildStart = System.nanoTime();
        BKTree tree = new BKTree();
        for (String word : dictionary) {
            tree.insert(word);
        }
        long buildEnd = System.nanoTime();
        System.out.printf("BK-Tree build time: %.2f ms%n%n", (buildEnd - buildStart) / 1_000_000.0);

        // 2. Test queries (realistic typos)
        String[] testWords = {"aple", "recieve", "langauge", "programing", "compter"};
        int maxDist = 2;

        // Warmup (so JVM JIT doesn't skew the first measurement)
        getSuggestionsNaive("test", dictionary, maxDist);
        tree.search("test", maxDist);

        long totalNaiveNs = 0;
        long totalTreeNs = 0;

        for (String query : testWords) {
            long startNaive = System.nanoTime();
            List<String> naiveResults = getSuggestionsNaive(query, dictionary, maxDist);
            long naiveTime = System.nanoTime() - startNaive;
            totalNaiveNs += naiveTime;

            long startTree = System.nanoTime();
            List<String> treeResults = tree.search(query, maxDist);
            long treeTime = System.nanoTime() - startTree;
            totalTreeNs += treeTime;

            System.out.println("Query: \"" + query + "\"");
            System.out.printf("  Naive:   %.2f ms | %d matches%n", naiveTime / 1_000_000.0, naiveResults.size());
            System.out.printf("  BK-Tree: %.2f ms | Top suggestions: %s%n",
                    treeTime / 1_000_000.0,
                    treeResults.subList(0, Math.min(5, treeResults.size())));
        }

        double speedup = (double) totalNaiveNs / totalTreeNs;
        System.out.printf("%nTotal Naive time:   %.2f ms%n", totalNaiveNs / 1_000_000.0);
        System.out.printf("Total BK-Tree time: %.2f ms%n", totalTreeNs / 1_000_000.0);
        System.out.printf("Average Speedup:    %.2fx faster%n", speedup);
        // Interactive testing loop
        java.util.Scanner sc = new java.util.Scanner(System.in);
        while (true) {
            System.out.print("\nType a word to check (or 'exit' to quit): ");
            String input = sc.nextLine().trim();
            if (input.equalsIgnoreCase("exit")) {
                break;
            }
            if (input.isEmpty()) {
                continue;
            }
            List<String> suggestions = tree.search(input, maxDist);
            System.out.println("Suggestions: " + suggestions.subList(0, Math.min(5, suggestions.size())));
        }
        sc.close();
    }
} 