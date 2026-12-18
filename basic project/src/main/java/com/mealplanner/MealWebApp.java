package com.mealplanner;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Lightweight built-in HTTP web application serving the MealDatabase recipes
 * as an interactive multi-page UI for manual use and Selenium TestNG automation.
 */
public class MealWebApp {

    private final HttpServer server;
    private final List<Recipe> meals;

    public MealWebApp(int port) throws IOException {
        this.meals = new CopyOnWriteArrayList<>(MealDatabase.loadMeals());
        this.server = HttpServer.create(new InetSocketAddress("localhost", port), 0);
        this.server.setExecutor(Executors.newFixedThreadPool(4));
        registerRoutes();
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    public int getPort() {
        return server.getAddress().getPort();
    }

    public String getBaseUrl() {
        return "http://localhost:" + getPort();
    }

    public void resetMeals() {
        meals.clear();
        meals.addAll(MealDatabase.loadMeals());
    }

    private void registerRoutes() {
        server.createContext("/", this::handleHome);
        server.createContext("/planner", this::handlePlanner);
        server.createContext("/about", this::handleAbout);
        server.createContext("/recipe", this::handleRecipeDetail);
        server.createContext("/api/add", this::handleAddMeal);
    }

    private void handleHome(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "text/plain; charset=UTF-8", "Method Not Allowed");
            return;
        }
        String mealsJson = buildMealsJson();
        String body = """
                <section class="card">
                    <h1 id="pageTitle">Meal Database &amp; Planner</h1>
                    <p id="pageSubtitle">Browse, filter, select, and manage recipes loaded from MealDatabase.java</p>
                </section>

                <section class="card">
                    <h2>Search &amp; Filter Meals</h2>
                    <div class="controls-row">
                        <input id="searchInput" type="text" placeholder="Search by meal name or ingredient...">
                        <input id="maxTimeInput" type="number" min="1" placeholder="Max prep time (mins)">
                        <button id="searchBtn" type="button" class="btn btn-primary">Search</button>
                        <button id="resetBtn" type="button" class="btn btn-secondary">Reset Filters</button>
                    </div>
                    <div class="checkbox-row">
                        <label><input id="catBreakfast" type="checkbox" name="category" value="Breakfast"> Breakfast</label>
                        <label><input id="catLunch" type="checkbox" name="category" value="Lunch"> Lunch</label>
                        <label><input id="catDinner" type="checkbox" name="category" value="Dinner"> Dinner</label>
                        <label><input id="catSnacks" type="checkbox" name="category" value="Snacks"> Snacks</label>
                        <label><input id="quickOnly" type="checkbox" value="quick"> Quick Meals (&le; 15 mins)</label>
                    </div>
                    <div class="toolbar-row">
                        <span id="mealCount" class="badge">Showing 0 of 0 meals</span>
                        <button id="calcTimeBtn" type="button" class="btn btn-accent">Calculate Selected Time</button>
                        <button id="openGuideWindowBtn" type="button" class="btn btn-secondary">Open Guide Window</button>
                    </div>
                    <div id="statusMessage" class="status-banner">Ready</div>
                    <div id="selectedSummary" class="summary-banner">Selected: 0 meal(s), Total Prep Time: 0 mins</div>
                </section>

                <section class="card">
                    <h2>Recipes</h2>
                    <table id="mealsTable">
                        <thead>
                            <tr>
                                <th>Select</th>
                                <th>ID</th>
                                <th>Name</th>
                                <th>Category</th>
                                <th>Ingredients</th>
                                <th>Time (min)</th>
                                <th>Details</th>
                            </tr>
                        </thead>
                        <tbody id="mealsBody"></tbody>
                    </table>
                </section>

                <section class="card">
                    <h2>Add New Meal</h2>
                    <form id="addMealForm" class="controls-row">
                        <input id="newName" name="name" type="text" placeholder="Meal Name" required>
                        <select id="newCategory" name="category">
                            <option value="Breakfast">Breakfast</option>
                            <option value="Lunch">Lunch</option>
                            <option value="Dinner">Dinner</option>
                            <option value="Snacks">Snacks</option>
                        </select>
                        <input id="newIngredients" name="ingredients" type="text" placeholder="Ingredients (comma separated)" required>
                        <input id="newTime" name="time" type="number" min="1" placeholder="Time (mins)" required>
                        <button id="addMealBtn" type="submit" class="btn btn-primary">Add Meal</button>
                    </form>
                </section>

                <script>
                    let allMeals = %s;
                    const selectedIds = new Set();

                    function renderMeals(list) {
                        const tbody = document.getElementById('mealsBody');
                        tbody.innerHTML = '';
                        list.forEach(meal => {
                            const tr = document.createElement('tr');
                            tr.setAttribute('data-meal-id', meal.id);

                            const checked = selectedIds.has(meal.id) ? 'checked' : '';
                            tr.innerHTML =
                                '<td><input type="checkbox" class="meal-select-cb" id="select-' + meal.id + '" data-id="' + meal.id + '" ' + checked + '></td>' +
                                '<td>' + meal.id + '</td>' +
                                '<td class="meal-name">' + escapeHtml(meal.name) + '</td>' +
                                '<td class="meal-category">' + escapeHtml(meal.category) + '</td>' +
                                '<td>' + escapeHtml(meal.ingredients) + '</td>' +
                                '<td class="meal-time">' + meal.time + '</td>' +
                                '<td><a class="open-window-link" id="open-' + meal.id + '" href="/recipe?id=' + meal.id + '" target="_blank">View in New Window</a></td>';
                            tbody.appendChild(tr);
                        });

                        document.querySelectorAll('.meal-select-cb').forEach(cb => {
                            cb.addEventListener('change', (e) => {
                                const id = parseInt(e.target.getAttribute('data-id'), 10);
                                if (e.target.checked) {
                                    selectedIds.add(id);
                                } else {
                                    selectedIds.delete(id);
                                }
                            });
                        });

                        document.getElementById('mealCount').textContent =
                            'Showing ' + list.length + ' of ' + allMeals.length + ' meals';
                    }

                    function applyFilters(sourceLabel) {
                        const query = document.getElementById('searchInput').value.trim().toLowerCase();
                        const maxTimeVal = document.getElementById('maxTimeInput').value.trim();
                        const maxTime = maxTimeVal ? parseInt(maxTimeVal, 10) : null;
                        const quickOnly = document.getElementById('quickOnly').checked;
                        const checkedCats = Array.from(document.querySelectorAll('input[name="category"]:checked'))
                            .map(el => el.value);

                        const filtered = allMeals.filter(meal => {
                            const matchesQuery = !query ||
                                meal.name.toLowerCase().includes(query) ||
                                meal.ingredients.toLowerCase().includes(query);
                            const matchesCat = checkedCats.length === 0 || checkedCats.includes(meal.category);
                            const matchesMaxTime = maxTime === null || meal.time <= maxTime;
                            const matchesQuick = !quickOnly || meal.time <= 15;
                            return matchesQuery && matchesCat && matchesMaxTime && matchesQuick;
                        });

                        renderMeals(filtered);
                        document.getElementById('statusMessage').textContent =
                            (sourceLabel || 'Filtered') + ': ' + filtered.length + ' meal(s) matched';
                    }

                    function resetFilters() {
                        document.getElementById('searchInput').value = '';
                        document.getElementById('maxTimeInput').value = '';
                        document.getElementById('quickOnly').checked = false;
                        document.querySelectorAll('input[name="category"]').forEach(cb => cb.checked = false);
                        selectedIds.clear();
                        document.getElementById('selectedSummary').textContent =
                            'Selected: 0 meal(s), Total Prep Time: 0 mins';
                        renderMeals(allMeals);
                        document.getElementById('statusMessage').textContent = 'Filters reset';
                    }

                    function escapeHtml(text) {
                        return String(text)
                            .replace(/&/g, '&amp;')
                            .replace(/</g, '&lt;')
                            .replace(/>/g, '&gt;')
                            .replace(/"/g, '&quot;');
                    }

                    document.getElementById('searchBtn').addEventListener('click', () => applyFilters('Search clicked'));
                    document.getElementById('resetBtn').addEventListener('click', resetFilters);
                    document.querySelectorAll('input[name="category"], #quickOnly').forEach(cb => {
                        cb.addEventListener('change', () => applyFilters('Checkbox filter'));
                    });

                    document.getElementById('searchInput').addEventListener('keydown', (e) => {
                        if (e.key === 'Enter') {
                            e.preventDefault();
                            applyFilters('Enter key');
                        } else if (e.key === 'Escape') {
                            document.getElementById('searchInput').value = '';
                            renderMeals(allMeals);
                            document.getElementById('statusMessage').textContent = 'Search cleared via Escape';
                        }
                    });

                    document.getElementById('calcTimeBtn').addEventListener('click', () => {
                        const chosen = allMeals.filter(m => selectedIds.has(m.id));
                        const totalTime = chosen.reduce((sum, m) => sum + m.time, 0);
                        document.getElementById('selectedSummary').textContent =
                            'Selected: ' + chosen.length + ' meal(s), Total Prep Time: ' + totalTime + ' mins';
                    });

                    document.getElementById('openGuideWindowBtn').addEventListener('click', () => {
                        window.open('/about', '_blank', 'width=850,height=650');
                    });

                    document.getElementById('addMealForm').addEventListener('submit', async (e) => {
                        e.preventDefault();
                        const params = new URLSearchParams({
                            name: document.getElementById('newName').value.trim(),
                            category: document.getElementById('newCategory').value,
                            ingredients: document.getElementById('newIngredients').value.trim(),
                            time: document.getElementById('newTime').value.trim()
                        });
                        const res = await fetch('/api/add', {
                            method: 'POST',
                            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                            body: params.toString()
                        });
                        if (res.ok) {
                            const created = await res.json();
                            allMeals.push(created);
                            document.getElementById('addMealForm').reset();
                            applyFilters('Added meal ' + created.name);
                        }
                    });

                    renderMeals(allMeals);
                </script>
                """.formatted(mealsJson);

        sendResponse(exchange, 200, "text/html; charset=UTF-8", wrapPage("Meal Database - Home", body));
    }

    private void handlePlanner(HttpExchange exchange) throws IOException {
        Map<String, List<Recipe>> byCategory = meals.stream()
                .collect(Collectors.groupingBy(Recipe::getCategory));

        StringBuilder sections = new StringBuilder();
        for (String category : List.of("Breakfast", "Lunch", "Dinner", "Snacks")) {
            List<Recipe> items = byCategory.getOrDefault(category, List.of());
            sections.append("<div class=\"card\"><h2>").append(escapeHtml(category)).append(" (")
                    .append(items.size()).append(")</h2><ul>");
            items.stream().limit(3).forEach(r ->
                    sections.append("<li><strong>").append(escapeHtml(r.getName()))
                            .append("</strong> &mdash; ").append(escapeHtml(r.getIngredients()))
                            .append(" (").append(r.getTime()).append(" mins)</li>"));
            sections.append("</ul></div>");
        }

        String body = """
                <section class="card">
                    <h1 id="plannerTitle">Weekly Meal Planner</h1>
                    <p>Sample daily picks grouped from MealDatabase.</p>
                    <a id="backHomeLink" href="/" class="btn btn-primary">Back to Home</a>
                </section>
                """ + sections;

        sendResponse(exchange, 200, "text/html; charset=UTF-8", wrapPage("Meal Planner - Weekly Schedule", body));
    }

    private void handleAbout(HttpExchange exchange) throws IOException {
        long quickCount = meals.stream().filter(m -> m.getTime() <= 15).count();
        double avgTime = meals.stream().mapToInt(Recipe::getTime).average().orElse(0.0);

        String body = """
                <section class="card">
                    <h1 id="aboutTitle">Nutrition &amp; Cooking Guide</h1>
                    <p id="aboutStats">Total Recipes: %d | Quick Recipes (&le; 15 mins): %d | Average Prep Time: %.1f mins</p>
                    <p>Use the home page filters to search by ingredient, filter by meal category, or open recipes in a new window.</p>
                    <a id="backHomeLink" href="/" class="btn btn-primary">Back to Home</a>
                </section>
                """.formatted(meals.size(), quickCount, avgTime);

        sendResponse(exchange, 200, "text/html; charset=UTF-8", wrapPage("Nutrition Guide - Meal Database", body));
    }

    private void handleRecipeDetail(HttpExchange exchange) throws IOException {
        Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
        int id = parseIntOrDefault(query.get("id"), -1);
        Optional<Recipe> found = meals.stream().filter(m -> m.getId() == id).findFirst();

        if (found.isEmpty()) {
            String notFound = """
                    <section class="card">
                        <h1 id="recipeTitle">Recipe Not Found</h1>
                        <a href="/" class="btn btn-primary">Back to Home</a>
                    </section>
                    """;
            sendResponse(exchange, 404, "text/html; charset=UTF-8", wrapPage("Recipe Not Found", notFound));
            return;
        }

        Recipe r = found.get();
        String body = """
                <section class="card">
                    <h1 id="recipeTitle">%s</h1>
                    <p><strong>ID:</strong> <span id="recipeId">%d</span></p>
                    <p><strong>Category:</strong> <span id="recipeCategory">%s</span></p>
                    <p><strong>Ingredients:</strong> <span id="recipeIngredients">%s</span></p>
                    <p><strong>Prep Time:</strong> <span id="recipeTime">%d mins</span></p>
                    <button id="closeWindowBtn" type="button" class="btn btn-secondary" onclick="window.close()">Close Window</button>
                </section>
                """.formatted(
                escapeHtml(r.getName()),
                r.getId(),
                escapeHtml(r.getCategory()),
                escapeHtml(r.getIngredients()),
                r.getTime()
        );

        sendResponse(exchange, 200, "text/html; charset=UTF-8", wrapPage("Recipe Details - " + r.getName(), body));
    }

    private void handleAddMeal(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "text/plain; charset=UTF-8", "Method Not Allowed");
            return;
        }
        String formBody = readStream(exchange.getRequestBody());
        Map<String, String> params = parseQuery(formBody);

        String name = params.getOrDefault("name", "").trim();
        String category = params.getOrDefault("category", "Snacks").trim();
        String ingredients = params.getOrDefault("ingredients", "").trim();
        int time = parseIntOrDefault(params.get("time"), 10);

        if (name.isEmpty() || ingredients.isEmpty()) {
            sendResponse(exchange, 400, "application/json; charset=UTF-8", "{\"error\":\"Missing fields\"}");
            return;
        }

        int nextId = meals.stream().mapToInt(Recipe::getId).max().orElse(500) + 1;
        Recipe created = new Recipe(nextId, name, category, ingredients, time);
        meals.add(created);

        sendResponse(exchange, 200, "application/json; charset=UTF-8", recipeToJson(created));
    }

    private String buildMealsJson() {
        return meals.stream()
                .map(this::recipeToJson)
                .collect(Collectors.joining(",", "[", "]"));
    }

    private String recipeToJson(Recipe r) {
        return "{\"id\":" + r.getId()
                + ",\"name\":\"" + escapeJson(r.getName()) + "\""
                + ",\"category\":\"" + escapeJson(r.getCategory()) + "\""
                + ",\"ingredients\":\"" + escapeJson(r.getIngredients()) + "\""
                + ",\"time\":" + r.getTime() + "}";
    }

    private String wrapPage(String title, String body) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>%s</title>
                    <style>
                        body { font-family: 'Segoe UI', Arial, sans-serif; margin: 0; background: #f4f6f9; color: #1f2937; }
                        nav { background: #1e3a5f; padding: 12px 24px; display: flex; gap: 16px; align-items: center; }
                        nav a { color: #ffffff; text-decoration: none; font-weight: 600; padding: 6px 10px; border-radius: 4px; }
                        nav a:hover { background: rgba(255,255,255,0.15); }
                        main { max-width: 1100px; margin: 24px auto; padding: 0 16px; }
                        .card { background: #ffffff; border-radius: 8px; padding: 18px 20px; margin-bottom: 18px; box-shadow: 0 1px 4px rgba(0,0,0,0.08); }
                        .controls-row, .checkbox-row, .toolbar-row { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; margin-bottom: 12px; }
                        input[type="text"], input[type="number"], select { padding: 8px 10px; border: 1px solid #cbd5e1; border-radius: 5px; font-size: 14px; }
                        .btn { padding: 8px 14px; border: none; border-radius: 5px; cursor: pointer; font-size: 14px; font-weight: 600; text-decoration: none; display: inline-block; }
                        .btn-primary { background: #2563eb; color: #fff; }
                        .btn-secondary { background: #64748b; color: #fff; }
                        .btn-accent { background: #059669; color: #fff; }
                        .badge { background: #e0f2fe; color: #0369a1; padding: 5px 10px; border-radius: 12px; font-weight: 600; font-size: 13px; }
                        .status-banner { padding: 8px 12px; background: #fef3c7; border-left: 4px solid #d97706; margin-bottom: 8px; border-radius: 4px; }
                        .summary-banner { padding: 8px 12px; background: #dcfce7; border-left: 4px solid #16a34a; border-radius: 4px; }
                        table { width: 100%%; border-collapse: collapse; font-size: 14px; }
                        th, td { border-bottom: 1px solid #e2e8f0; padding: 9px 10px; text-align: left; }
                        th { background: #f8fafc; }
                        .open-window-link { color: #2563eb; font-weight: 600; }
                    </style>
                </head>
                <body>
                    <nav>
                        <a id="navHome" href="/">Home</a>
                        <a id="navPlanner" href="/planner">Weekly Planner</a>
                        <a id="navAbout" href="/about">Nutrition Guide</a>
                    </nav>
                    <main>%s</main>
                </body>
                </html>
                """.formatted(escapeHtml(title), body);
    }

    private static void sendResponse(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String readStream(InputStream is) throws IOException {
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> result = new HashMap<>();
        if (raw == null || raw.isEmpty()) {
            return result;
        }
        for (String pair : raw.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                result.put(k, v);
            }
        }
        return result;
    }

    private static int parseIntOrDefault(String value, int fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    public static void main(String[] args) throws IOException {
        MealWebApp app = new MealWebApp(8085);
        app.start();
        System.out.println("MealWebApp running at " + app.getBaseUrl());
    }
}
