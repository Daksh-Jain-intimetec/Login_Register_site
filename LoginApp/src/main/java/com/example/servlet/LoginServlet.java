package com.example.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/dakshdb1";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "tiger";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        // 1. Get username and password from request
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        // 2. Validation
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.write("{\"message\":\"Username and Password must not be blank.\"}");
            return;
        }

        // 3. Load JDBC driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write("{\"message\":\"JDBC Driver not found.\"}");
            return;
        }

        // 4. Database connection and authentication
        String sql = "SELECT username FROM Customer WHERE username = ? AND password = ?";
        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Successful login
                    HttpSession session = req.getSession(true);
                    session.setAttribute("username", username);
                    session.setMaxInactiveInterval(15 * 60); // 15 min

                    resp.setStatus(HttpServletResponse.SC_OK);
                    out.write("{\"message\":\"Login Successful");
                } else {
                    // Wrong username/password
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    out.write("{\"message\":\"Invalid username or password.\"}");
                }
            }
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write("{\"message\":\"Database error: " + e.getMessage().replaceAll("\"", "'") + "\"}");
        }

    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        resp.getWriter().write("Login endpoint (POST username & password).");
    }
}
