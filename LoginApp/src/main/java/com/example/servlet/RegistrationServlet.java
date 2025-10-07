package com.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/register")
public class RegistrationServlet extends HttpServlet {

    // Database connection settings
    private static final String DB_URL = "jdbc:mysql://localhost:3306/dakshdb1";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "tiger";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        // Validate inputs
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST); // 400
            out.write("{\"message\":\"Username and password are required.\"}");
            return;
        }

    Connection con = null;
    PreparedStatement checkStmt = null;
    PreparedStatement insertCustomerStmt = null;

        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to database
            con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);

            // Step 1: Check if username already exists in Customer table
            String checkQuery = "SELECT accountID FROM Customer WHERE username = ?";
            checkStmt = con.prepareStatement(checkQuery);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                resp.setStatus(HttpServletResponse.SC_CONFLICT); // 409
                out.write("{\"message\":\"Username already exists.\"}");
                return;
            }

            // Step 2: Insert into Customer table (with password)
            String insertCustomer = "INSERT INTO Customer (username, password) VALUES (?, ?)";
            insertCustomerStmt = con.prepareStatement(insertCustomer);
            insertCustomerStmt.setString(1, username);
            insertCustomerStmt.setString(2, password); // ⚠️ store plain text only for demo
            insertCustomerStmt.executeUpdate();

            resp.setStatus(HttpServletResponse.SC_CREATED); // 201
            out.write("{\"message\":\"User registered successfully." + "\"}");

        } catch (ClassNotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write("{\"message\":\"MySQL Driver not found." + "\"}");
            e.printStackTrace();
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write("{\"message\":\"Database error: " + e.getMessage() + "\"}");
            e.printStackTrace();
        } finally {
            // Cleanup
            try { if (checkStmt != null) checkStmt.close(); } catch (Exception ignored) {}
            try { if (insertCustomerStmt != null) insertCustomerStmt.close(); } catch (Exception ignored) {}
            try { if (con != null) con.close(); } catch (Exception ignored) {}
        }
    }
}
