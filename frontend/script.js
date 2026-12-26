// Base URL where our Java Server is running
const API_URL = "http://localhost:8080";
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

  // Send the typo/query to Java Server.java
  fetch(API_URL + "/api/search?q=" + encodeURIComponent(query) + "&dist=2")
    .then(response => response.json())
    .then(data => {
      // Show BK-Tree vs Naive speed in milliseconds
      document.getElementById("bkTime").textContent = data.bkTimeMs + " ms";
      document.getElementById("naiveTime").textContent = data.naiveTimeMs + " ms";

      // Show "Did you mean" banner if Java corrected the word
      const correctionBox = document.getElementById("correctionBox");
      if (data.corrected && data.corrected !== data.query) {
        correctionBox.style.display = "block";
        document.getElementById("correctedWord").textContent = data.corrected;

        // Create clickable buttons for each suggestion
        const list = document.getElementById("suggestionsList");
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
      } else {
        correctionBox.style.display = "none";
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