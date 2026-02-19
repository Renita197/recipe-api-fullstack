const BASE_URL = "http://localhost:8082/api/recipes";

let currentPage = 1;
let limit = 10; // you can change between 15–50 if needed

// ================= FETCH ALL RECIPES =================
function fetchRecipes() {
    fetch(`${BASE_URL}?page=${currentPage - 1}&limit=${limit}`)
        .then(response => response.json())
        .then(data => {

            // Spring Boot Page response
            renderTable(data.content);

            document.getElementById("pageInfo").innerText =
                `Page ${data.number + 1} | Total: ${data.totalElements}`;
        })
        .catch(error => {
            console.error("Error:", error);
        });
}

// ================= RENDER TABLE =================
function renderTable(recipes) {

    const tbody = document.querySelector("#recipeTable tbody");
    tbody.innerHTML = "";

    if (!recipes || recipes.length === 0) {
        tbody.innerHTML =
            "<tr><td colspan='5'>No Data Found</td></tr>";
        return;
    }

    recipes.forEach(recipe => {

        const row = document.createElement("tr");

        row.innerHTML = `
            <td title="${recipe.title}">
                ${truncate(recipe.title, 25)}
            </td>
            <td>${recipe.cuisine || ""}</td>
            <td>${getStars(recipe.rating)}</td>
            <td>${recipe.total_time || recipe.totalTime || ""}</td>
            <td>${recipe.serves || ""}</td>
        `;

        row.onclick = () => openDrawer(recipe);

        tbody.appendChild(row);
    });
}

// ================= TRUNCATE TITLE =================
function truncate(text, length) {
    if (!text) return "";
    return text.length > length
        ? text.substring(0, length) + "..."
        : text;
}

// ================= STAR RATING =================
function getStars(rating) {
    if (!rating) return "";
    let stars = "";
    for (let i = 0; i < Math.round(rating); i++) {
        stars += "⭐";
    }
    return stars;
}

// ================= SEARCH RECIPES =================
function searchRecipes() {

    const title = document.getElementById("title").value;
    const cuisine = document.getElementById("cuisine").value;
    const calories = document.getElementById("calories").value;
    const rating = document.getElementById("rating").value;

    let query = `${BASE_URL}/search?`;

    if (title) query += `title=${title}&`;
    if (cuisine) query += `cuisine=${cuisine}&`;
    if (calories) query += `calories=${calories}&`;
    if (rating) query += `rating=${rating}&`;

    fetch(query)
        .then(response => response.json())
        .then(data => {

            // If search also returns Page object
            if (data.content) {
                renderTable(data.content);
            } else {
                renderTable(data);
            }

            document.getElementById("pageInfo").innerText =
                "Search Results";
        })
        .catch(error => {
            console.error("Search Error:", error);
        });
}

// ================= OPEN DRAWER =================
function openDrawer(recipe) {

    document.getElementById("drawer").classList.add("open");

    document.getElementById("drawerTitle").innerText =
        recipe.title || "";

    document.getElementById("drawerDesc").innerText =
        recipe.description || "";

    document.getElementById("drawerPrep").innerText =
        recipe.prepTime || recipe.prep_time || "";

    document.getElementById("drawerCook").innerText =
        recipe.cookTime || recipe.cook_time || "";

    const nutrientsTable =
        document.getElementById("nutrientsTable");

    nutrientsTable.innerHTML = "";

    if (recipe.nutrients) {
        for (let key in recipe.nutrients) {
            nutrientsTable.innerHTML += `
                <tr>
                    <td>${key}</td>
                    <td>${recipe.nutrients[key]}</td>
                </tr>
            `;
        }
    }
}

// ================= CLOSE DRAWER =================
function closeDrawer() {
    document.getElementById("drawer").classList.remove("open");
}

// ================= PAGINATION =================
function nextPage() {
    currentPage++;
    fetchRecipes();
}

function prevPage() {
    if (currentPage > 1) {
        currentPage--;
        fetchRecipes();
    }
}

// ================= INITIAL LOAD =================
fetchRecipes();
