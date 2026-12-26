import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class Server {
    private static final BKTree bkTree = new BKTree();
    private static final List<String> allWords = new ArrayList<>();
    private static final Set<String> seenWords = new HashSet<>();
    private static final List<Product> products = new ArrayList<>();

    static class Product {
        int id;
        String name;
        String category;
        int price;
        String image;
        String[] tags;

        Product(int id, String name, String category, int price, String image, String[] tags) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.image = image;
            this.tags = tags;
        }
    }

    public static void main(String[] args) throws IOException {
        loadProducts();
        loadDictionary("words.txt");

        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/search", Server::handleSearch);
        server.createContext("/api/products", Server::handleAllProducts);
        server.setExecutor(null);
        server.start();
        System.out.println("E-Commerce AutoCorrect Server running at http://localhost:" + port);
    }

    private static void loadProducts() {
        products.add(new Product(1, "Vega Bolt Black Helmet", "Riding Gear", 1999,
                "https://images.unsplash.com/photo-1558981806-ec527fa84c39?w=400&q=80",
                new String[]{"helmet", "riding", "black", "bike", "gear", "vega", "safety"}));
        products.add(new Product(2, "Rynox Tornado Pro Gloves", "Riding Gear", 3250,
                "https://images.unsplash.com/photo-1558981403-c5f9899a28bc?w=400&q=80",
                new String[]{"gloves", "riding", "black", "bike", "gear", "protection"}));
        products.add(new Product(3, "Dell Inspiron 15 Laptop", "Electronics", 54999,
                "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&q=80",
                new String[]{"laptop", "dell", "computer", "windows", "coding", "electronics"}));
        products.add(new Product(4, "Sony WH-CH720N Headphones", "Audio", 8990,
                "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&q=80",
                new String[]{"headphones", "audio", "bluetooth", "sony", "wireless", "music"}));
        products.add(new Product(5, "Mechanical Gaming Keyboard", "Electronics", 2499,
                "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400&q=80",
                new String[]{"keyboard", "mechanical", "gaming", "usb", "typing", "electronics"}));
        products.add(new Product(6, "Logitech Wireless Mouse", "Electronics", 1299,
                "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400&q=80",
                new String[]{"mouse", "wireless", "logitech", "computer", "electronics"}));
        products.add(new Product(7, "Noise Pulse Smart Watch", "Wearables", 1799,
                "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&q=80",
                new String[]{"watch", "smartwatch", "fitness", "wearable", "black", "tracker"}));
        products.add(new Product(8, "Electric Egg Boiler", "Kitchen", 499,
                "https://images.unsplash.com/photo-1582722872445-44dc5f7e3c8f?w=400&q=80",
                new String[]{"egg", "boiler", "electric", "kitchen", "protein", "appliance"}));
        products.add(new Product(9, "Anker 20000mAh Power Bank", "Electronics", 2999,
                "https://images.unsplash.com/photo-1609091839311-d5365f9ff1c5?w=400&q=80",
                new String[]{"powerbank", "charger", "battery", "mobile", "travel", "usb"}));
        products.add(new Product(10, "JBL Go 3 Bluetooth Speaker", "Audio", 2799,
                "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&q=80",
                new String[]{"speaker", "bluetooth", "jbl", "audio", "portable", "music"}));

        // Index product tags into BK-Tree
        for (Product p : products) {
            for (String tag : p.tags) {
                if (seenWords.add(tag)) {
                    allWords.add(tag);
                    bkTree.insert(tag);
                }
                
            }
        }
    }

    private static void loadDictionary(String path) {
        if (!Files.exists(Paths.get(path))) return;
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                String w = line.trim().toLowerCase();
                if (!w.isEmpty() && seenWords.add(w)) {
                    allWords.add(w);
                    bkTree.insert(w);
                }
            }
            System.out.println("Loaded " + allWords.size() + " words into BK-Tree.");
        } catch (IOException e) {
            System.out.println("Warning: could not read " + path);
        }
    }

    private static void handleAllProducts(HttpExchange exchange) throws IOException {
        addCors(exchange);
        String json = buildProductsJson(products);
        sendJson(exchange, 200, json);
    }

    private static void handleSearch(HttpExchange exchange) throws IOException {
        addCors(exchange);
        Map<String, String> params = parseQuery(exchange.getRequestURI().getQuery());
        String rawQuery = params.getOrDefault("q", "").trim().toLowerCase();
        int maxDist = 2;
        try {
            if (params.containsKey("dist")) maxDist = Integer.parseInt(params.get("dist"));
        } catch (NumberFormatException ignored) {}

        if (rawQuery.isEmpty()) {
            sendJson(exchange, 200, "{\"corrected\":\"\",\"suggestions\":[],\"bkTimeMs\":0,\"naiveTimeMs\":0,\"products\":" + buildProductsJson(products) + "}");
            return;
        }

        // 1. BK-Tree search + timing
        long t1 = System.nanoTime();
        List<String> suggestions = bkTree.search(rawQuery, maxDist);
        long t2 = System.nanoTime();
        double bkTimeMs = (t2 - t1) / 1_000_000.0;

        // 2. Naive linear scan + timing (for benchmark display)
        long t3 = System.nanoTime();
        List<String> naiveHits = new ArrayList<>();
        for (String w : allWords) {
            if (levenshtein(rawQuery, w) <= maxDist) {
                naiveHits.add(w);
            }
        }
        long t4 = System.nanoTime();
        double naiveTimeMs = (t4 - t3) / 1_000_000.0;

        // Sort suggestions by edit distance
        suggestions.sort(Comparator.comparingInt(w -> levenshtein(rawQuery, w)));
        String corrected = suggestions.isEmpty() ? rawQuery : suggestions.get(0);
        if (suggestions.size() > 6) suggestions = suggestions.subList(0, 6);

        // Filter products matching query OR corrected term OR any top suggestion
        List<Product> matched = new ArrayList<>();
        for (Product p : products) {
            String haystack = (p.name + " " + p.category + " " + String.join(" ", p.tags)).toLowerCase();
            boolean hit = haystack.contains(rawQuery) || haystack.contains(corrected);
            if (!hit) {
                for (String s : suggestions) {
                    if (haystack.contains(s)) {
                        hit = true;
                        break;
                    }
                }
            }
            if (hit) matched.add(p);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"query\":\"").append(escape(rawQuery)).append("\",");
        sb.append("\"corrected\":\"").append(escape(corrected)).append("\",");
        sb.append("\"bkTimeMs\":").append(String.format(Locale.US, "%.3f", bkTimeMs)).append(",");
        sb.append("\"naiveTimeMs\":").append(String.format(Locale.US, "%.3f", naiveTimeMs)).append(",");
        sb.append("\"suggestions\":[");
        for (int i = 0; i < suggestions.size(); i++) {
            sb.append("\"").append(escape(suggestions.get(i))).append("\"");
            if (i < suggestions.size() - 1) sb.append(",");
        }
        sb.append("],\"products\":").append(buildProductsJson(matched));
        sb.append("}");

        sendJson(exchange, 200, sb.toString());
    }

    private static int levenshtein(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
            }
        }
        return dp[a.length()][b.length()];
    }

    private static String buildProductsJson(List<Product> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            Product p = list.get(i);
            sb.append("{")
              .append("\"id\":").append(p.id).append(",")
              .append("\"name\":\"").append(escape(p.name)).append("\",")
              .append("\"category\":\"").append(escape(p.category)).append("\",")
              .append("\"price\":").append(p.price).append(",")
              .append("\"image\":\"").append(escape(p.image)).append("\"")
              .append("}");
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    private static void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null) return map;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(kv[0], URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}