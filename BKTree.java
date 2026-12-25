import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BKTree {

    static class Node {
        String word;
        Map<Integer, Node> children = new HashMap<>();

        Node(String word) {
            this.word = word;
        }
    }

    // Pairs each matched word with its edit distance for sorting
    static class Suggestion {
        String word;
        int distance;

        Suggestion(String word, int distance) {
            this.word = word;
            this.distance = distance;
        }
    }

    private Node root;

    public void insert(String word) {
        if (word == null || word.isEmpty()) {
            return;
        }
        word = word.trim().toLowerCase();

        if (root == null) {
            root = new Node(word);
            return;
        }

        Node current = root;
        while (true) {
            int dist = Main.editDistance(word, current.word);
            if (dist == 0) {
                return;
            }
            Node child = current.children.get(dist);
            if (child == null) {
                current.children.put(dist, new Node(word));
                return;
            }
            current = child;
        }
    }

    public List<String> search(String target, int maxDistance) {
        List<Suggestion> matches = new ArrayList<>();
        if (root == null) {
            return new ArrayList<>();
        }
        searchRecursive(root, target.trim().toLowerCase(), maxDistance, matches);

        // Sort by smallest edit distance first, then alphabetically
        matches.sort(Comparator.comparingInt((Suggestion s) -> s.distance)
                .thenComparing(s -> s.word));

        List<String> results = new ArrayList<>();
        for (Suggestion s : matches) {
            results.add(s.word);
        }
        return results;
    }

    private void searchRecursive(Node node, String target, int maxDistance, List<Suggestion> matches) {
        int dist = Main.editDistance(target, node.word);

        if (dist <= maxDistance) {
            matches.add(new Suggestion(node.word, dist));
        }

        int min = dist - maxDistance;
        int max = dist + maxDistance;

        for (Map.Entry<Integer, Node> entry : node.children.entrySet()) {
            int edgeDist = entry.getKey();
            if (edgeDist >= min && edgeDist <= max) {
                searchRecursive(entry.getValue(), target, maxDistance, matches);
            }
        }
    }
}