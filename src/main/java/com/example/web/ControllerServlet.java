package com.example.web;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/*")
public class ControllerServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/check".equals(request.getPathInfo())) {
            forward("AreaCheckServlet", request, response);
        } else {
            JsonResponses.error(response, HttpServletResponse.SC_NOT_FOUND, "Unknown API endpoint");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/history.csv".equals(request.getPathInfo())) {
            forward("HistoryExportServlet", request, response);
        } else {
            JsonResponses.error(response, HttpServletResponse.SC_NOT_FOUND, "Unknown API endpoint");
        }
    }

    private void forward(String servletName, HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = getServletContext().getNamedDispatcher(servletName);
        dispatcher.forward(request, response);
    }
}
