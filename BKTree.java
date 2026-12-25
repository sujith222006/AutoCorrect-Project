import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BKTree {

    // Each node stores a word and a map of (editDistance -> childNode)
    static class Node {
        String word;
        Map<Integer, Node> children = new HashMap<>();

        Node(String word) {
            this.word = word;
        }
    }

    private Node root;

    // Insert a word into the BK-Tree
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
                return; // Word already exists in the tree
            }
            Node child = current.children.get(dist);
            if (child == null) {
                current.children.put(dist, new Node(word));
                return;
            }
            current = child;
        }
    }

    // Search for all words within maxDistance of target
    public List<String> search(String target, int maxDistance) {
        List<String> results = new ArrayList<>();
        if (root == null) {
            return results;
        }
        searchRecursive(root, target.trim().toLowerCase(), maxDistance, results);
        return results;
    }

    private void searchRecursive(Node node, String target, int maxDistance, List<String> results) {
        int dist = Main.editDistance(target, node.word);

        if (dist <= maxDistance) {
            results.add(node.word);
        }

        // Triangle inequality pruning: only explore children in [dist - maxDistance, dist + maxDistance]
        int min = dist - maxDistance;
        int max = dist + maxDistance;

        for (Map.Entry<Integer, Node> entry : node.children.entrySet()) {
            int edgeDist = entry.getKey();
            if (edgeDist >= min && edgeDist <= max) {
                searchRecursive(entry.getValue(), target, maxDistance, results);
            }
        }
    }
}