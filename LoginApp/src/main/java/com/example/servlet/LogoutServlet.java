package com.example.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        HttpSession session = req.getSession(false); // don't create if doesn't exist
        if (session != null) {
            session.invalidate(); // destroy session
        }

        resp.setStatus(HttpServletResponse.SC_OK);
        out.write("{\"message\":\"Logged out successfully.\"}");
    }
}
