package com.museum.frontend.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.museum.frontend.model.ArtifactModel;
import com.museum.frontend.model.CategoryModel;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for making HTTP calls to the Spring Boot backend.
 * Uses Java 17 built-in HttpClient.
 */
public class ApiClient {

    private static final String BASE_URL = "http://localhost:8080";

    private static final HttpClient httpClient = HttpClient.newHttpClient();
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    // ── ARTIFACTS ─────────────────────────────────────────────────────────────

    public static List<ArtifactModel> getAllArtifacts() {
        try {
            String json = get("/artifacts");
            return objectMapper.readValue(json, new TypeReference<List<ArtifactModel>>() {});
        } catch (Exception e) {
            System.err.println("Error fetching artifacts: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static ArtifactModel getArtifactById(Long id) {
        try {
            String json = get("/artifacts/" + id);
            return objectMapper.readValue(json, ArtifactModel.class);
        } catch (Exception e) {
            System.err.println("Error fetching artifact: " + e.getMessage());
            return null;
        }
    }

    public static List<ArtifactModel> searchArtifacts(String keyword) {
        try {
            String json = get("/artifacts/search?keyword=" + encodeParam(keyword));
            return objectMapper.readValue(json, new TypeReference<List<ArtifactModel>>() {});
        } catch (Exception e) {
            System.err.println("Error searching: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static List<ArtifactModel> getArtifactsByCategory(Long categoryId) {
        try {
            String json = get("/artifacts/category/" + categoryId);
            return objectMapper.readValue(json, new TypeReference<List<ArtifactModel>>() {});
        } catch (Exception e) {
            System.err.println("Error fetching by category: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ── CATEGORIES / DYNASTIES / REGIONS ──────────────────────────────────────

    public static List<CategoryModel> getCategories() {
        try {
            String json = get("/categories");
            return objectMapper.readValue(json, new TypeReference<List<CategoryModel>>() {});
        } catch (Exception e) {
            System.err.println("Error fetching categories: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static List<CategoryModel> deriveCategoriesFromArtifacts() {
        List<ArtifactModel> artifacts = getAllArtifacts();
        Map<Long, CategoryModel> byId = new LinkedHashMap<>();
        for (ArtifactModel artifact : artifacts) {
            Long categoryId = artifact.getCategoryId();
            String categoryName = artifact.getCategoryName();
            if (categoryId == null || categoryName == null || categoryName.isBlank()) continue;
            byId.computeIfAbsent(categoryId, id -> {
                CategoryModel model = new CategoryModel();
                model.setId(id);
                model.setName(categoryName);
                return model;
            });
        }
        return new ArrayList<>(byId.values());
    }

    public static List<CategoryModel> deriveDynastiesFromArtifacts() {
        List<ArtifactModel> artifacts = getAllArtifacts();
        Map<Long, CategoryModel> byId = new LinkedHashMap<>();
        for (ArtifactModel artifact : artifacts) {
            Long dynastyId = artifact.getDynastyId();
            String dynastyName = artifact.getDynastyName();
            if (dynastyId == null || dynastyName == null || dynastyName.isBlank()) continue;
            byId.computeIfAbsent(dynastyId, id -> {
                CategoryModel model = new CategoryModel();
                model.setId(id);
                model.setName(dynastyName);
                return model;
            });
        }
        return new ArrayList<>(byId.values());
    }

    public static List<CategoryModel> getDynasties() {
        try {
            String json = get("/dynasties");
            return objectMapper.readValue(json, new TypeReference<List<CategoryModel>>() {});
        } catch (Exception e) {
            System.err.println("Error fetching dynasties: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static CategoryModel createCategory(String name) {
        try {
            Map<String, Object> bodyMap = new HashMap<>();
            bodyMap.put("name", name);
            String body = objectMapper.writeValueAsString(bodyMap);
            String response = post("/admin/categories", body);
            return objectMapper.readValue(response, CategoryModel.class);
        } catch (Exception e) {
            System.err.println("Error creating category: " + e.getMessage());
            return null;
        }
    }

    public static CategoryModel createDynasty(String name) {
        try {
            Map<String, Object> bodyMap = new HashMap<>();
            bodyMap.put("name", name);
            String body = objectMapper.writeValueAsString(bodyMap);
            String response = post("/admin/dynasties", body);
            return objectMapper.readValue(response, CategoryModel.class);
        } catch (Exception e) {
            System.err.println("Error creating dynasty: " + e.getMessage());
            return null;
        }
    }

    public static List<CategoryModel> getRegions() {
        try {
            String json = get("/regions");
            return objectMapper.readValue(json, new TypeReference<List<CategoryModel>>() {});
        } catch (Exception e) {
            System.err.println("Error fetching regions: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ── ARTIFACT CRUD (Admin) ─────────────────────────────────────────────────

    public static ArtifactModel createArtifact(ArtifactModel artifact) {
        try {
            String body = objectMapper.writeValueAsString(artifact);
            String response = post("/admin/artifacts", body);
            return objectMapper.readValue(response, ArtifactModel.class);
        } catch (Exception e) {
            System.err.println("Error creating artifact: " + e.getMessage());
            return null;
        }
    }

    public static ArtifactModel updateArtifact(Long id, ArtifactModel artifact) {
        try {
            String body = objectMapper.writeValueAsString(artifact);
            String response = put("/admin/artifacts/" + id, body);
            return objectMapper.readValue(response, ArtifactModel.class);
        } catch (Exception e) {
            System.err.println("Error updating artifact: " + e.getMessage());
            return null;
        }
    }

    public static boolean deleteArtifact(Long id) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/admin/artifacts/" + id))
                    .DELETE()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            // Spring Boot DELETE returns 200 or 204 (No Content) — accept any 2xx
            return response.statusCode() >= 200 && response.statusCode() < 300;
        } catch (Exception e) {
            System.err.println("Error deleting artifact: " + e.getMessage());
            return false;
        }
    }

    // ── FEEDBACK ──────────────────────────────────────────────────────────────

    /**
     * Submit a feedback entry. Returns true on success.
     */
    public static boolean submitFeedback(String visitorName, String comment, int rating) {
        try {
            Map<String, Object> bodyMap = new HashMap<>();
            bodyMap.put("visitorName", visitorName);
            bodyMap.put("comment", comment);
            bodyMap.put("rating", rating);
            String body = objectMapper.writeValueAsString(bodyMap);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/feedback"))
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .header("Content-Type", "application/json")
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 201;
        } catch (Exception e) {
            System.err.println("Error submitting feedback: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get all feedback entries (newest first).
     */
    public static List<FeedbackEntry> getAllFeedback() {
        try {
            String json = get("/feedback");
            return objectMapper.readValue(json, new TypeReference<List<FeedbackEntry>>() {});
        } catch (Exception e) {
            System.err.println("Error fetching feedback: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Get feedback summary (average rating + total count).
     */
    public static FeedbackSummary getFeedbackSummary() {
        try {
            String json = get("/feedback/summary");
            Map<String, Object> map = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
            FeedbackSummary summary = new FeedbackSummary();
            Object avg = map.get("averageRating");
            Object count = map.get("totalCount");
            summary.setAverageRating(avg != null ? Double.parseDouble(avg.toString()) : 0.0);
            summary.setTotalCount(count != null ? Long.parseLong(count.toString()) : 0L);
            return summary;
        } catch (Exception e) {
            System.err.println("Error fetching feedback summary: " + e.getMessage());
            return null;
        }
    }

    // ── HTTP HELPERS ──────────────────────────────────────────────────────────

    private static String get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .GET()
                .header("Content-Type", "application/json")
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode() + " for: " + path);
        }
        return response.body();
    }

    private static String post(String path, String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .header("Content-Type", "application/json")
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    private static String put(String path, String body) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .header("Content-Type", "application/json")
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    private static String encodeParam(String value) {
        // FIX: use proper URL encoding, not just space replacement
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
