package com.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/welcomeData")
public class WelcomeServlet extends HttpServlet {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/dakshdb1";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "tiger";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        // Check if user is logged in
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.write("{\"message\":\"Not logged in. Please login first.\"}");
            return;
        }

        String accountId = (String) session.getAttribute("username");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.write("{\"message\":\"MySQL Driver not found.\"}");  
            return;
        }

        try (Connection con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String query = "SELECT c.FirstName, c.LastName, c.Email, c.Phone, cr.account_id " +
                           "FROM Customer c " +
                           "JOIN Credentials cr ON c.CustomerID = cr.CustomerID " +
                           "WHERE cr.account_id = ?";

            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, accountId);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    String json = String.format(
                        "{\"account_id\":\"%s\",\"firstName\":\"%s\",\"lastName\":\"%s\",\"email\":\"%s\",\"phone\":\"%s\"}",
                        rs.getString("account_id"),
                        rs.getString("FirstName"),
                        rs.getString("LastName"),
                        rs.getString("Email"),
                        rs.getString("Phone")
                    );
                    resp.setStatus(HttpServletResponse.SC_OK);
                    out.write(json);
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.write("{\"message\":\"User details not found.\"}");
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); // logs full error in server console
            out.println("<p>❌ Database error: " + e.getMessage() + "</p>");
        }

    }
}
