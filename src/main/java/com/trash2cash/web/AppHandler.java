package com.trash2cash.web;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import com.trash2cash.accounts.SessionManager;
import com.trash2cash.accounts.UserStore;
import com.trash2cash.model.AnalysisResult;
import com.trash2cash.model.ItemCondition;
import com.trash2cash.model.User;
import com.trash2cash.model.WasteItem;
import com.trash2cash.model.WasteItemInput;
import com.trash2cash.services.AnalysisService;
import com.trash2cash.services.ItemAnalysis;

/**
 * Receives every request from the browser and decides what to do.
 *
 *   GET  /  or /landing.html, /login.html, /style.css, /app.js, /login.js   the website files
 *   GET  /upload.html     the upload page          (needs sign in)
 *   POST /login           sign in                  POST /signup   create account
 *   GET  /logout          sign out
 *   POST /api/analyze     check the items          (needs sign in, answers with JSON)
 *
 * The website files are in src/main/resources/public.
 */
public class AppHandler implements HttpHandler {

    private static final int MAX_REQUEST_BYTES = 14 * 1024 * 1024;   // 3 photos of 4 MB + a little extra
    private static final int MAX_FORM_BYTES = 20 * 1024;             // normal small forms
    private static final int MAX_ITEMS = 3;

    // The only files we are allowed to send (name -> type). Anything else is "not found".
    private static final Map<String, String> FILE_TYPES = new HashMap<>();
    static {
        FILE_TYPES.put("landing.html", "text/html; charset=utf-8");
        FILE_TYPES.put("login.html", "text/html; charset=utf-8");
        FILE_TYPES.put("upload.html", "text/html; charset=utf-8");
        FILE_TYPES.put("style.css", "text/css; charset=utf-8");
        FILE_TYPES.put("app.js", "text/javascript; charset=utf-8");
        FILE_TYPES.put("login.js", "text/javascript; charset=utf-8");
    }

    private final UserStore userStore;
    private final SessionManager sessions;
    private final AnalysisService analysisService;

    public AppHandler(UserStore userStore, SessionManager sessions, AnalysisService analysisService) {
        this.userStore = userStore;
        this.sessions = sessions;
        this.analysisService = analysisService;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            route(ex);
        } catch (Exception e) {
            System.out.println("Error while handling " + ex.getRequestURI().getPath() + ": " + e);
            try {
                sendText(ex, 500, "Something went wrong. Please go back and try again.");
            } catch (Exception ignored) {
                // the answer was probably already sent
            }
        } finally {
            ex.close();
        }
    }

    // ------------------------------------------------------------------
    // deciding where the request goes
    // ------------------------------------------------------------------
    private void route(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();

        if (path.equals("/") && method.equals("GET")) {
            sendFile(ex, "landing.html");
        } else if (method.equals("GET") && FILE_TYPES.containsKey(path.substring(1))) {
            String name = path.substring(1);
            if (name.equals("upload.html") && !isSignedIn(ex)) {
                redirect(ex, "/login.html");     // the upload page is only for signed-in users
                return;
            }
            sendFile(ex, name);
        } else if (path.equals("/login") && method.equals("POST")) {
            doLogin(ex);
        } else if (path.equals("/signup") && method.equals("POST")) {
            doSignup(ex);
        } else if (path.equals("/logout") && method.equals("GET")) {
            doLogout(ex);
        } else if (path.equals("/api/analyze") && method.equals("POST")) {
            doAnalyze(ex);
        } else {
            sendText(ex, 404, "Page not found.");
        }
    }

    // ------------------------------------------------------------------
    // login, signup, logout
    // ------------------------------------------------------------------
    private void doLogin(HttpExchange ex) throws IOException {
        Map<String, String> form = readForm(ex);
        User user = userStore.login(form.get("email"), form.get("password"));
        if (user == null) {
            redirect(ex, "/login.html?error=login");
            return;
        }
        startSessionAndGoToUpload(ex, user.getEmail());
    }

    private void doSignup(HttpExchange ex) throws IOException {
        Map<String, String> form = readForm(ex);
        String problemCode = userStore.register(form.get("name"), form.get("email"),
                form.get("password"), form.get("confirm"));
        if (problemCode != null) {
            redirect(ex, "/login.html?mode=signup&error=" + URLEncoder.encode(problemCode, StandardCharsets.UTF_8));
            return;
        }
        startSessionAndGoToUpload(ex, form.get("email").trim().toLowerCase());
    }

    private void startSessionAndGoToUpload(HttpExchange ex, String email) throws IOException {
        String token = sessions.createSession(email);
        // HttpOnly: JavaScript cannot read it. SameSite=Lax: other websites cannot send it with a form.
        ex.getResponseHeaders().add("Set-Cookie",
                "sid=" + token + "; Path=/; HttpOnly; SameSite=Lax; Max-Age=7200");
        redirect(ex, "/upload.html");
    }

    private void doLogout(HttpExchange ex) throws IOException {
        sessions.remove(getSessionToken(ex));
        ex.getResponseHeaders().add("Set-Cookie", "sid=; Path=/; HttpOnly; SameSite=Lax; Max-Age=0");
        redirect(ex, "/landing.html");
    }

    // ------------------------------------------------------------------
    // the upload form -> JSON results
    // ------------------------------------------------------------------
    private void doAnalyze(HttpExchange ex) throws IOException {
        if (!isSignedIn(ex)) {
            sendJson(ex, 401, ResultJson.errorJson("Your session ended. Please sign in again."));
            return;
        }
        String contentType = ex.getRequestHeaders().getFirst("Content-Type");
        if (contentType == null || !contentType.toLowerCase().startsWith("multipart/form-data")) {
            sendJson(ex, 400, ResultJson.errorJson("Please send the items with the form on the upload page."));
            return;
        }

        byte[] body;
        try {
            body = readBody(ex, MAX_REQUEST_BYTES);
        } catch (IOException tooBig) {
            sendJson(ex, 413, ResultJson.errorJson("The upload is too big. Each photo can be 4 MB at most."));
            return;
        }

        // put all the pieces of the form in a Map so we can find them by name
        Map<String, MultipartPart> parts = new HashMap<>();
        for (MultipartPart part : MultipartParser.parse(body, contentType)) {
            parts.put(part.getName(), part);
        }

        List<AnalysisResult> results = new ArrayList<>();
        for (int n = 1; n <= MAX_ITEMS; n++) {
            WasteItemInput input;
            try {
                input = readInput(parts, n);
            } catch (IllegalArgumentException e) {
                sendJson(ex, 400, ResultJson.errorJson("Item " + n + ": " + e.getMessage()));
                return;
            }
            if (input == null) {
                continue;   // an empty item
            }
            String problem = input.getProblem();
            if (problem != null) {
                sendJson(ex, 400, ResultJson.errorJson("Item " + n + ": " + problem));
                return;
            }

            // every item is checked on its own
            ItemAnalysis analysis = analysisService.analyze(toWasteItem(input));
            results.add(ResultMapper.toDto(analysis, n));
        }

        if (results.isEmpty()) {
            sendJson(ex, 400, ResultJson.errorJson("Add a photo or description for at least one item."));
            return;
        }
        sendJson(ex, 200, ResultJson.toJson(results));
    }

    /**
     * Reads item number n of the form. Returns null for an empty item.
     * Throws IllegalArgumentException with a sentence the user can read.
     */
    private WasteItemInput readInput(Map<String, MultipartPart> parts, int n) {
        WasteItemInput input = new WasteItemInput();
        input.setRowNumber(n);
        input.setDescription(textOf(parts, "description" + n));
        input.setCondition(textOf(parts, "condition" + n));
        input.setUserMarkedRecyclable(textOf(parts, "recyclable" + n).equals("yes"));

        String weightText = textOf(parts, "weight" + n).replace(',', '.');
        if (!weightText.isBlank()) {
            try {
                double weight = Double.parseDouble(weightText);
                if (weight < 0 || weight > 100000) {
                    throw new NumberFormatException();
                }
                input.setWeightKg(weight);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("the weight must be a number (kg).");
            }
        }

        String quantityText = textOf(parts, "quantity" + n);
        if (!quantityText.isBlank()) {
            try {
                int quantity = Integer.parseInt(quantityText);
                if (quantity < 1 || quantity > 100000) {
                    throw new NumberFormatException();
                }
                input.setQuantity(quantity);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("the quantity must be a whole number, 1 or more.");
            }
        }

        MultipartPart photo = parts.get("photo" + n);
        if (photo != null && photo.getBytes().length > 0) {
            input.setPhotoBytes(photo.getBytes());
            // we look at the real bytes, not at the name the browser says
            String type = PhotoCheck.detectType(photo.getBytes());
            input.setMimeType(type == null ? "unknown" : type);
        }

        if (input.isEmpty()) {
            return null;
        }
        return input;
    }

    /** Turns the form data (WasteItemInput) into the item our analysis works with (WasteItem). */
    private WasteItem toWasteItem(WasteItemInput input) {
        WasteItem item = new WasteItem(input.getDescription(),
                ItemCondition.valueOf(input.getCondition()), input.isUserMarkedRecyclable());
        item.setWeightKg(input.getWeightKg());
        item.setQuantity(input.getQuantity());
        if (input.getPhotoBytes() != null && input.getPhotoBytes().length > 0) {
            item.setPhoto(input.getPhotoBytes(), input.getMimeType());
        }
        return item;
    }

    private String textOf(Map<String, MultipartPart> parts, String name) {
        MultipartPart part = parts.get(name);
        if (part == null) {
            return "";
        }
        return part.getText().trim();
    }

    // ------------------------------------------------------------------
    // small helpers
    // ------------------------------------------------------------------
    private boolean isSignedIn(HttpExchange ex) {
        return sessions.getEmail(getSessionToken(ex)) != null;
    }

    private Map<String, String> readForm(HttpExchange ex) throws IOException {
        byte[] body = readBody(ex, MAX_FORM_BYTES);
        return FormParser.parse(new String(body, StandardCharsets.UTF_8));
    }

    /** Reads the body, but stops with an error if it is bigger than the limit. */
    private byte[] readBody(HttpExchange ex, int maxBytes) throws IOException {
        InputStream in = ex.getRequestBody();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int count;
        while ((count = in.read(buffer)) != -1) {
            total += count;
            if (total > maxBytes) {
                throw new IOException("The request is too big");
            }
            out.write(buffer, 0, count);
        }
        return out.toByteArray();
    }

    private String getSessionToken(HttpExchange ex) {
        List<String> cookieHeaders = ex.getRequestHeaders().get("Cookie");
        if (cookieHeaders == null) return null;
        for (String header : cookieHeaders) {
            for (String cookie : header.split(";")) {
                String trimmed = cookie.trim();
                if (trimmed.startsWith("sid=")) {
                    return trimmed.substring(4);
                }
            }
        }
        return null;
    }

    private void addSafetyHeaders(HttpExchange ex) {
        // these headers tell the browser to be careful
        ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        // data: is needed for the photos (data pictures) and the green hill in style.css
        ex.getResponseHeaders().set("Content-Security-Policy",
                "default-src 'self'; img-src 'self' data:; style-src 'self'; "
                + "form-action 'self'; frame-ancestors 'none'; base-uri 'self'");
        ex.getResponseHeaders().set("Referrer-Policy", "same-origin");
    }

    /** Sends one of the website files from src/main/resources/public. */
    private void sendFile(HttpExchange ex, String name) throws IOException {
        try (InputStream in = AppHandler.class.getResourceAsStream("/public/" + name)) {
            if (in == null) {
                sendText(ex, 404, "Missing file: " + name);
                return;
            }
            byte[] bytes = in.readAllBytes();
            addSafetyHeaders(ex);
            ex.getResponseHeaders().set("Content-Type", FILE_TYPES.get(name));
            ex.getResponseHeaders().set("Cache-Control", "no-cache");
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = ex.getResponseBody()) {
                out.write(bytes);
            }
        }
    }

    private void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        addSafetyHeaders(ex);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    private void sendText(HttpExchange ex, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        addSafetyHeaders(ex);
        ex.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    private void redirect(HttpExchange ex, String location) throws IOException {
        addSafetyHeaders(ex);
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(303, -1);
    }
}
