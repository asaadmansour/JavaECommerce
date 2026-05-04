package com.ecommerce.servlet;

import com.ecommerce.DAO.CategoriesDao;
import com.ecommerce.service.CategoriesService;
import com.ecommerce.model.Category;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet("/api/categories/*")
public class CategoriesServlet extends HttpServlet {
    private CategoriesService categoriesService;
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class,
                (com.google.gson.JsonSerializer<LocalDateTime>) (src, type, ctx) ->
                    new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)))
            .create();

    @Override
    public void init() {
        CategoriesDao categoriesDao = new CategoriesDao();
        categoriesService = new CategoriesService(categoriesDao);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        String path = req.getPathInfo();
        try {
            if (path == null || path.equals("/")) {
                List<Category> categories = categoriesService.getCategories();
                res.setStatus(200);
                res.getWriter().write(gson.toJson(categories));
            } else {
                Long id = Long.valueOf(path.substring(1));
                Category category = categoriesService.getCategory(id);
                if (category == null) {
                    res.setStatus(404);
                    res.getWriter().write("{\"error\": \"Category not found\"}");
                    return;
                }
                res.setStatus(200);
                res.getWriter().write(gson.toJson(category));
            }
        } catch (NumberFormatException e) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"Invalid category ID\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        JsonObject body = gson.fromJson(req.getReader(), JsonObject.class);
        String name = body.has("name") ? body.get("name").getAsString() : null;
        String slug = body.has("slug") ? body.get("slug").getAsString() : null;
        try {
            Category category = categoriesService.addCategory(name, slug);
            res.setStatus(201);
            res.getWriter().write(gson.toJson(category));
        } catch (IllegalArgumentException e) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"Category ID is required\"}");
            return;
        }
        try {
            Long id = Long.valueOf(path.substring(1));
            JsonObject body = gson.fromJson(req.getReader(), JsonObject.class);
            String name = body.has("name") ? body.get("name").getAsString() : null;
            String slug = body.has("slug") ? body.get("slug").getAsString() : null;
            Category category = categoriesService.updateCategory(id, name, slug);
            res.setStatus(200);
            res.getWriter().write(gson.toJson(category));
        } catch (NumberFormatException e) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"Invalid category ID\"}");
        } catch (IllegalArgumentException e) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("application/json");
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"Category ID is required\"}");
            return;
        }
        try {
            Long id = Long.valueOf(path.substring(1));
            Category category = categoriesService.deleteCategoryById(id);
            res.setStatus(200);
            res.getWriter().write(gson.toJson(category));
        } catch (NumberFormatException e) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"Invalid category ID\"}");
        } catch (IllegalArgumentException e) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }
}
