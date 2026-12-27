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

        String portEnv = System.getenv("PORT");
        int port = (portEnv != null) ? Integer.parseInt(portEnv) : 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/api/search", Server::handleSearch);
        server.createContext("/", Server::handleStatic);
        server.createContext("/api/products", Server::handleAllProducts);
        server.setExecutor(null);
        server.start();
        System.out.println("E-Commerce AutoCorrect Server running at http://localhost:" + port);
    }

    private static void loadProducts() {
        products.add(new Product(1, "Vega Bolt Black Helmet", "Riding Gear", 1999,
                "https://images.unsplash.com/photo-1558981403-c5f9899a28bc?w=400&q=80",
                new String[]{"helmet", "vega", "riding", "black", "bike", "gear", "safety"}));
        products.add(new Product(2, "Rynox Tornado Pro Gloves", "Riding Gear", 3250,
                "https://images.unsplash.com/photo-1616422285623-13ff0162193c?w=400&q=80",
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
        // --- MORE RIDING GEAR (IDs 11–13) ---
        products.add(new Product(11, "Steelbird SBA-7 Full Face Helmet", "Riding Gear", 1649,
    "https://images.unsplash.com/photo-1622185135505-2d795003994a?w=400&q=80",
    new String[]{"helmet", "steelbird", "riding", "bike", "black", "gear"}));

products.add(new Product(12, "Studds Thunder D5 Graphic Helmet", "Riding Gear", 1895,
    "https://images.unsplash.com/photo-1568772585407-9361f9bf3a87?w=400&q=80",
    new String[]{"helmet", "studds", "riding", "bike", "safety", "gear"}));

products.add(new Product(13, "Bobo Waterproof Bike Phone Mount", "Riding Gear", 1199,
    "https://images.unsplash.com/photo-1586953208448-b95a79798f07?w=400&q=80",
    new String[]{"mount", "phone", "bike", "riding", "holder", "gear"}));

// --- MORE LAPTOPS & ELECTRONICS (IDs 14–18) ---
products.add(new Product(14, "HP Pavilion 15 Laptop (16GB/512GB)", "Electronics", 56990,
    "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&q=80",
    new String[]{"laptop", "hp", "computer", "windows", "coding", "electronics"}));
products.add(new Product(15, "Apple MacBook Air M2 Laptop", "Electronics", 89990,
    "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&q=80",
    new String[]{"laptop", "apple", "macbook", "computer", "electronics"}));
products.add(new Product(16, "Lenovo IdeaPad Gaming 3 Laptop", "Electronics", 64990,
    "https://images.unsplash.com/photo-1603302576837-37561b2e2302?w=400&q=80",
    new String[]{"laptop", "lenovo", "gaming", "computer", "electronics"}));
products.add(new Product(17, "Samsung Galaxy S23 5G Phone", "Electronics", 54999,
    "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=400&q=80",
    new String[]{"phone", "smartphone", "samsung", "mobile", "android", "electronics"}));
products.add(new Product(18, "Apple iPhone 15 (128GB) Phone", "Electronics", 65999,
    "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400&q=80",
    new String[]{"phone", "smartphone", "apple", "iphone", "mobile", "electronics"}));

// --- MORE AUDIO & HEADPHONES (IDs 19–21) ---
products.add(new Product(19, "boAt Rockerz 450 Bluetooth Headphones", "Audio", 1499,
    "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&q=80",
    new String[]{"headphones", "boat", "bluetooth", "audio", "wireless", "music"}));
products.add(new Product(20, "OnePlus Buds 3 TWS Earbuds", "Audio", 4999,
    "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=400&q=80",
    new String[]{"earbuds", "tws", "oneplus", "bluetooth", "audio", "music"}));
products.add(new Product(21, "JBL Flip 6 Portable Speaker", "Audio", 9999,
    "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&q=80",
    new String[]{"speaker", "jbl", "bluetooth", "portable", "audio", "music"}));

// --- MORE WEARABLES & ACCESSORIES (IDs 22–25) ---
products.add(new Product(22, "Samsung Galaxy Watch 6 Smartwatch", "Wearables", 21999,
    "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&q=80",
    new String[]{"watch", "smartwatch", "samsung", "wearable", "fitness", "tracker"}));
products.add(new Product(23, "Fire-Boltt Ninja Call Pro Smartwatch", "Wearables", 1499,
    "https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=400&q=80",
    new String[]{"watch", "smartwatch", "calling", "wearable", "fitness", "black"}));
products.add(new Product(24, "Redragon K552 Mechanical Keyboard", "Electronics", 2799,
    "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400&q=80",
    new String[]{"keyboard", "mechanical", "gaming", "usb", "typing", "electronics"}));
products.add(new Product(25, "Logitech G102 Gaming Mouse", "Electronics", 1395,
    "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400&q=80",
    new String[]{"mouse", "logitech", "gaming", "wired", "computer", "electronics"}));
    // --- MORE PHONES & TABLETS (IDs 26–29) ---
products.add(new Product(26, "OnePlus Nord CE 4 5G Phone", "Electronics", 24999,
    "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=400&q=80",
    new String[]{"phone", "smartphone", "oneplus", "mobile", "android", "5g", "electronics"}));
products.add(new Product(27, "Realme Narzo 70 Pro 5G Phone", "Electronics", 18999,
    "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400&q=80",
    new String[]{"phone", "smartphone", "realme", "mobile", "android", "5g", "electronics"}));
products.add(new Product(28, "Google Pixel 8a Smartphone", "Electronics", 42999,
    "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=400&q=80",
    new String[]{"phone", "smartphone", "google", "pixel", "mobile", "camera", "electronics"}));
products.add(new Product(29, "Samsung Galaxy Tab A9+ Tablet", "Electronics", 19999,
    "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400&q=80",
    new String[]{"tablet", "ipad", "samsung", "screen", "study", "electronics"}));

// --- MORE AUDIO & SPEAKERS (IDs 30–33) ---
products.add(new Product(30, "JBL Tune 760NC Headphones", "Audio", 5499,
    "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&q=80",
    new String[]{"headphones", "headset", "jbl", "bluetooth", "audio", "wireless", "music"}));
products.add(new Product(31, "Apple AirPods Pro (2nd Gen)", "Audio", 24900,
    "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=400&q=80",
    new String[]{"earbuds", "airpods", "apple", "tws", "bluetooth", "audio", "music"}));
products.add(new Product(32, "Sony SRS-XB100 Bluetooth Speaker", "Audio", 4490,
    "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=400&q=80",
    new String[]{"speaker", "sony", "bluetooth", "portable", "audio", "music"}));
products.add(new Product(33, "boAt Airdopes 141 Earbuds", "Audio", 1299,
    "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=400&q=80",
    new String[]{"earbuds", "boat", "tws", "bluetooth", "audio", "wireless", "music"}));

// --- MORE LAPTOPS & COMPUTER ACCESSORIES (IDs 34–37) ---
products.add(new Product(34, "ASUS VivoBook 15 OLED Laptop", "Electronics", 52990,
    "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=400&q=80",
    new String[]{"laptop", "asus", "computer", "windows", "coding", "electronics"}));
products.add(new Product(35, "SanDisk Extreme 1TB External SSD", "Electronics", 8499,
    "https://images.unsplash.com/photo-1597872200969-2b65d56bd16b?w=400&q=80",
    new String[]{"ssd", "storage", "sandisk", "hard", "drive", "backup", "computer"}));
products.add(new Product(36, "Dell Wireless Keyboard & Mouse Combo", "Electronics", 1299,
    "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400&q=80",
    new String[]{"keyboard", "mouse", "dell", "wireless", "combo", "computer", "electronics"}));
products.add(new Product(37, "Samsung 24 inch FHD Monitor", "Electronics", 9999,
    "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=400&q=80",
    new String[]{"monitor", "screen", "display", "samsung", "computer", "electronics"}));

// --- MORE WEARABLES & KITCHEN (IDs 38–41) ---
products.add(new Product(38, "Apple Watch SE (2nd Gen) Smartwatch", "Wearables", 24999,
    "https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=400&q=80",
    new String[]{"watch", "smartwatch", "apple", "wearable", "fitness", "tracker"}));
products.add(new Product(39, "Amazfit Bip 5 Smartwatch", "Wearables", 5999,
    "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&q=80",
    new String[]{"watch", "smartwatch", "amazfit", "wearable", "fitness", "tracker"}));
products.add(new Product(40, "Philips Electric Kettle 1.5L", "Kitchen", 1495,
    "https://images.unsplash.com/photo-1594213114663-d94db9b17125?w=400&q=80",
    new String[]{"kettle", "electric", "water", "boiler", "kitchen", "appliance"}));
products.add(new Product(41, "Prestige Induction Cooktop", "Kitchen", 2499,
    "https://images.unsplash.com/photo-1556910103-1c02745aae4d?w=400&q=80",
    new String[]{"induction", "stove", "cooktop", "kitchen", "cooking", "appliance"}));

// --- EVERYDAY ESSENTIALS: BAGS, SHOES, CHARGERS & CAMERA (IDs 42–45) ---
products.add(new Product(42, "Wildcraft 35L Laptop Backpack", "Riding Gear", 1499,
    "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400&q=80",
    new String[]{"bag", "backpack", "laptop", "travel", "college", "black"}));
products.add(new Product(43, "Nike Revolution 7 Running Shoes", "Wearables", 3695,
    "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&q=80",
    new String[]{"shoes", "sneakers", "running", "nike", "gym", "footwear"}));
products.add(new Product(44, "Anker 65W Fast USB-C Charger", "Electronics", 2999,
    "https://images.unsplash.com/photo-1583863788434-e58a36330cf0?w=400&q=80",
    new String[]{"charger", "adapter", "usb", "fast", "phone", "laptop", "electronics"}));
products.add(new Product(45, "Canon EOS 1500D DSLR Camera", "Electronics", 39990,
    "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=400&q=80",
    new String[]{"camera", "dslr", "canon", "photo", "video", "electronics"}));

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
    private static void handleStatic(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/") || path.isEmpty()) {
            path = "/index.html";
        }

        File file = new File("frontend" + path);
        if (!file.exists() || file.isDirectory()) {
            String msg = "404 Not Found";
            exchange.sendResponseHeaders(404, msg.length());
            exchange.getResponseBody().write(msg.getBytes());
            exchange.getResponseBody().close();
            return;
        }

        String contentType = "text/plain";
        if (path.endsWith(".html")) contentType = "text/html";
        else if (path.endsWith(".css")) contentType = "text/css";
        else if (path.endsWith(".js")) contentType = "application/javascript";

        byte[] bytes = Files.readAllBytes(file.toPath());
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
}