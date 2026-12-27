// Base URL where our Java Server is running
const API_URL = "";
let cartCount = 0;

// 1. Load all products when the page first opens
function loadAllProducts() {
  fetch(API_URL + "/api/products")
    .then(response => response.json())
    .then(products => showProducts(products));
}

// 2. Call our Java BK-Tree API when the user searches
function searchProducts() {
  const query = document.getElementById("searchBox").value.trim();

  // If search box is empty, show all products
  if (query === "") {
    document.getElementById("correctionBox").style.display = "none";
    loadAllProducts();
    return;
  }
// Add at the top of searchProducts() right after checking if query === ""
const statusText = document.getElementById("correctedWord");
document.getElementById("correctionBox").style.display = "block";
statusText.textContent = "Searching 370,122 words...";
  // Send the typo/query to Java Server.java
  fetch(API_URL + "/api/search?q=" + encodeURIComponent(query) + "&dist=3")
    .then(response => response.json())
    .then(data => {
      // Show BK-Tree vs Naive speed in milliseconds
      document.getElementById("bkTime").textContent = data.bkTimeMs + " ms";
      document.getElementById("naiveTime").textContent = data.naiveTimeMs + " ms";
      updateBenchmarkPanel(data.bkTimeMs, data.naiveTimeMs);
      updateCorrectionStrip(data.query, data.corrected, data.suggestions?.length || 0);

      // Show "Did you mean" banner if Java corrected the word
     // Always show the AutoCorrect banner for any search
const correctionBox = document.getElementById("correctionBox");
const list = document.getElementById("suggestionsList");
correctionBox.style.display = "block";
list.innerHTML = "";

if (data.corrected && data.corrected !== data.query) {
  document.getElementById("correctedWord").textContent = data.corrected;
} else {
  document.getElementById("correctedWord").textContent = data.query;
}

if (data.suggestions && data.suggestions.length > 0) {
  list.innerHTML = "Other suggestions: ";
  data.suggestions.forEach(word => {
    const btn = document.createElement("button");
    btn.className = "chip";
    btn.textContent = word;
    btn.onclick = function() {
      document.getElementById("searchBox").value = word;
      searchProducts();
    };
    list.appendChild(btn);
  });
} 
else 
{
  list.textContent = "No close dictionary words found within edit distance 3.";
}

      // Display the matching products
      showProducts(data.products);
    });
}

// 3. Draw product cards onto the screen
function showProducts(products) {
  const container = document.getElementById("productList");
  container.innerHTML = "";

  if (products.length === 0) {
    container.innerHTML = "<p>No products found.</p>";
    return;
  }

  products.forEach(product => {
    const card = document.createElement("div");
    card.className = "card";
    card.innerHTML = `
      <img src="${product.image}" alt="${product.name}">
      <h3>${product.name}</h3>
      <p>${product.category}</p>
      <p><b>₹${product.price}</b></p>
      <button onclick="addToCart()">Add to Cart</button>
    `;
    container.appendChild(card);
  });
}

// 4. Increase the cart counter
function addToCart() {
  cartCount++;
  document.getElementById("cartCount").textContent = cartCount;
}

// Run when the page loads
loadAllProducts();
function goHome() {
  // 1. Clear the search box
  const searchBox = document.getElementById("searchBox");
  if (searchBox) searchBox.value = "";

  // 2. Reload the page to show all products again
  window.location.href = "index.html";
}
async function filterByCategory(category, btn) {
  // Highlight the clicked button
  document.querySelectorAll(".cat-btn").forEach(b => b.classList.remove("active"));
  btn.classList.add("active");

  // Clear search box and suggestion banner
  const searchBox = document.getElementById("searchBox");
  if (searchBox) searchBox.value = "";
  const suggestionBox = document.getElementById("correctionBox");
  if (suggestionBox) suggestionBox.style.display = "none";

  try {
    const res = await fetch("/api/products");
    const data = await res.json();

    // Handle both [...] and { products: [...] } formats
    const allProducts = Array.isArray(data) ? data : (data.products || []);

    const filtered = category === "All"
      ? allProducts
      : allProducts.filter(p =>
          (p.category || "").toLowerCase() === category.toLowerCase()
        );

    showProducts(filtered);
  } catch (err) {
    console.error("Category filter failed:", err);
  }
}


function updateBenchmarkPanel(bkMs, naiveMs) {
  const bkText = document.getElementById("bkTimePanel");
  const naiveText = document.getElementById("naiveTimePanel");
  const speedup = document.getElementById("speedupBadge");
  const bkBar = document.getElementById("bkBar");
  const naiveBar = document.getElementById("naiveBar");

  if (bkText) bkText.textContent = bkMs + " ms";
  if (naiveText) naiveText.textContent = naiveMs + " ms";

  const maxTime = Math.max(bkMs, naiveMs, 1);
  if (bkBar) bkBar.style.width = Math.max((bkMs / maxTime) * 100, 3) + "%";
  if (naiveBar) naiveBar.style.width = Math.max((naiveMs / maxTime) * 100, 3) + "%";

  if (speedup && bkMs > 0) {
    speedup.textContent = `Speedup: ${(naiveMs / bkMs).toFixed(1)}x faster`;
  }
}
function updateCorrectionStrip(rawQuery, correctedWord, suggestionCount) {
  const inputEl = document.getElementById("acInputWord");
  const corrEl = document.getElementById("acCorrectedWord");
  const statusEl = document.getElementById("acStatus");

  if (inputEl) inputEl.textContent = rawQuery;
  if (corrEl) corrEl.textContent = correctedWord || "No match";

  if (statusEl) {
    if (!correctedWord) {
      statusEl.textContent = "No close dictionary word found";
    } else if (correctedWord.toLowerCase() === rawQuery.toLowerCase()) {
      statusEl.textContent = `Exact match (${suggestionCount} related suggestions)`;
    } else {
      statusEl.textContent = `Auto-corrected (${suggestionCount} suggestions found)`;
    }
  }
}
// Run search when the user presses Enter in the search box
document.getElementById("searchBox").addEventListener("keydown", function(event) {
  if (event.key === "Enter") {
    event.preventDefault();
    searchProducts();
  }
});
// Trigger search when pressing Enter inside the search box
document.getElementById("searchBox").addEventListener("keydown", function (event) {
    if (event.key === "Enter") {
        event.preventDefault();
        searchProducts();
    }
});