package com.example.web;

import com.example.service.HistoryService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

public class HistoryExportServlet extends HttpServlet {
    @Inject
    private HistoryService historyService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        CurrentUser user = CurrentUser.from(request.getSession(false));
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"history.csv\"");
        PrintWriter out = response.getWriter();
        out.println("id,x,y,r,hit,created_at,area_version");
        historyService.export(user.id(), row -> out.println(
                row.id() + "," + row.x() + "," + row.y() + "," + row.r() + ","
                        + row.hit() + "," + row.createdAt() + "," + row.versionNumber()));
    }
}
