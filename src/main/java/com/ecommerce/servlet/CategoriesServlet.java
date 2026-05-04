package com.ecommerce.servlet;

import com.ecommerce.DAO.CategoriesDao;
import com.ecommerce.DAO.UserDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/categories")
public class CategoriesServlet extends HttpServlet {
    private CategoriesService categoriesService;
    public void init() {
        CategoriesDao categoriesDao = new CategoriesDao();

    }
    public void doGet(HttpServletRequest req, HttpServletResponse res) {
        try {

        } catch () {

        }
    }
}
