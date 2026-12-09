package com.example.web;

import com.example.service.HistoryRow;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

final class JsonResponses {
    private JsonResponses() {
    }

    static void error(HttpServletResponse response, int status, String message) throws IOException {
        write(response, status, Json.createObjectBuilder().add("error", message).build());
    }

    static void write(HttpServletResponse response, int status, JsonObject body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(body.toString());
    }

    static JsonObject results(List<HistoryRow> results) {
        JsonArrayBuilder array = Json.createArrayBuilder();
        for (HistoryRow r : results) {
            array.add(result(r));
        }
        return Json.createObjectBuilder().add("count", results.size()).add("results", array).build();
    }

    static JsonObjectBuilder result(HistoryRow r) {
        return Json.createObjectBuilder()
                .add("id", r.id())
                .add("x", r.x())
                .add("y", r.y())
                .add("r", r.r())
                .add("hit", r.hit())
                .add("areaVersion", r.versionNumber());
    }
}
