package com.example.web;

import com.example.service.CheckService;
import com.example.service.HistoryRow;
import com.example.validation.PointBatch;
import com.example.validation.PointRequest;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonException;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonValue;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public class AreaCheckServlet extends HttpServlet {
    private static final int MAX_BODY_BYTES = 100_000;
    private static final Pattern KEY_FORMAT = Pattern.compile("[A-Za-z0-9_-]{1,100}");

    @Inject
    private CheckService checkService;

    private static final class BadRequest extends Exception {
        BadRequest(String message) {
            super(message);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        CurrentUser user = CurrentUser.from(request.getSession(false));
        try {
            JsonValue body = readBody(request);
            boolean single = body instanceof JsonObject o && !o.containsKey("points");
            PointBatch batch = toBatch(body);
            String key = idempotencyKey(request);
            List<HistoryRow> results = key == null
                    ? checkService.check(user.id(), batch, null, null)
                    : checkWithKey(user.id(), batch, key, sha256(body.toString()), response);
            if (results != null) {
                JsonResponses.write(response, HttpServletResponse.SC_OK,
                        single ? JsonResponses.result(results.getFirst()).build() : JsonResponses.results(results));
            }
        } catch (BadRequest e) {
            JsonResponses.error(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (ConstraintViolationException e) {
            JsonResponses.error(response, HttpServletResponse.SC_BAD_REQUEST, describe(e));
        }
    }

    private List<HistoryRow> checkWithKey(long userId, PointBatch batch, String key, String hash,
                                         HttpServletResponse response) throws IOException {
        Optional<CheckService.Previous> previous = checkService.findPrevious(userId, key);
        if (previous.isEmpty()) {
            try {
                return checkService.check(userId, batch, key, hash);
            } catch (PersistenceException e) {
                previous = checkService.findPrevious(userId, key);
                if (previous.isEmpty()) {
                    throw e;
                }
            }
        }
        if (!previous.get().requestHash().equals(hash)) {
            JsonResponses.error(response, HttpServletResponse.SC_CONFLICT,
                    "Idempotency-Key was already used with a different request body");
            return null;
        }
        response.setHeader("Idempotent-Replayed", "true");
        return previous.get().results();
    }

    private static JsonValue readBody(HttpServletRequest request) throws BadRequest, IOException {
        String type = request.getContentType();
        if (type == null || !type.toLowerCase(Locale.ROOT).startsWith("application/json")) {
            throw new BadRequest("Content-Type must be application/json");
        }
        long length = request.getContentLengthLong();
        if (length < 0 || length > MAX_BODY_BYTES) {
            throw new BadRequest("Body must have a Content-Length up to " + MAX_BODY_BYTES + " bytes");
        }
        try (JsonReader reader = Json.createReader(request.getInputStream())) {
            return reader.readValue();
        } catch (JsonException e) {
            throw new BadRequest("Malformed JSON");
        }
    }

    private static PointBatch toBatch(JsonValue body) throws BadRequest {
        if (!(body instanceof JsonObject object)) {
            throw new BadRequest("JSON object expected");
        }
        if (!object.containsKey("points")) {
            return new PointBatch(List.of(toPoint(object, "")));
        }
        if (!(object.get("points") instanceof JsonArray array)) {
            throw new BadRequest("\"points\" must be an array");
        }
        List<PointRequest> points = new ArrayList<>();
        for (int i = 0; i < array.size(); i++) {
            if (!(array.get(i) instanceof JsonObject point)) {
                throw new BadRequest("points[" + i + "] must be an object");
            }
            points.add(toPoint(point, "points[" + i + "]."));
        }
        return new PointBatch(points);
    }

    private static PointRequest toPoint(JsonObject o, String prefix) throws BadRequest {
        Double x = number(o, "x", prefix);
        Double yValue = number(o, "y", prefix);
        Double r = number(o, "r", prefix);
        Integer y = null;
        if (yValue != null) {
            if (yValue != Math.rint(yValue) || Math.abs(yValue) > 1000) {
                throw new BadRequest(prefix + "y must be an integer");
            }
            y = yValue.intValue();
        }
        return new PointRequest(x, y, r);
    }

    private static Double number(JsonObject o, String name, String prefix) throws BadRequest {
        JsonValue value = o.get(name);
        if (value == null || value == JsonValue.NULL) {
            return null;
        }
        if (!(value instanceof JsonNumber n)) {
            throw new BadRequest(prefix + name + " must be a number");
        }
        return n.doubleValue();
    }

    private static String idempotencyKey(HttpServletRequest request) throws BadRequest {
        String key = request.getHeader("Idempotency-Key");
        if (key != null && !KEY_FORMAT.matcher(key).matches()) {
            throw new BadRequest("Idempotency-Key: 1-100 characters A-Z a-z 0-9 _ -");
        }
        return key;
    }

    private static String describe(ConstraintViolationException e) {
        List<String> messages = new ArrayList<>();
        for (ConstraintViolation<?> v : e.getConstraintViolations()) {
            messages.add(v.getPropertyPath() + ": " + v.getMessage());
        }
        messages.sort(null);
        return String.join("; ", messages);
    }

    private static String sha256(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
