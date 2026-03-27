package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import data.QuestionBank;
import engine.TestEvaluator;
import model.EvaluationResult;
import model.Question;
import model.TestCase;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class APIServer {
    private HttpServer server;
    private QuestionBank bank;
    private TestEvaluator evaluator;
    
    // Configure this to point to the actual web directory relative to working dir
    private static final String WEB_DIR = "web";

    public APIServer(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        bank = new QuestionBank();
        evaluator = new TestEvaluator();

        // API Endpoints
        server.createContext("/api/problems", new ProblemsHandler());
        server.createContext("/api/submit", new SubmitHandler());

        // Static Files Handler
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null); // creates a default executor
    }

    public void start() {
        server.start();
        System.out.println("Server running on http://localhost:" + server.getAddress().getPort());
    }

    // Helper to send JSON responses
    private void sendJsonResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        
        if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    class ProblemsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                sendJsonResponse(exchange, 204, "");
                return;
            }

            if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            String query = exchange.getRequestURI().getQuery();
            if (query != null && query.startsWith("id=")) {
                // Get single problem by ID
                try {
                    int id = Integer.parseInt(query.split("=")[1]);
                    Question q = bank.getQuestionById(id);
                    if (q != null) {
                        sendJsonResponse(exchange, 200, questionToJson(q));
                    } else {
                        sendJsonResponse(exchange, 404, "{\"error\":\"Question not found\"}");
                    }
                } catch (Exception e) {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Invalid ID\"}");
                }
            } else {
                // Return all problems
                List<Question> questions = bank.getAllQuestions();
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < questions.size(); i++) {
                    json.append(questionToJson(questions.get(i)));
                    if (i < questions.size() - 1) json.append(",");
                }
                json.append("]");
                sendJsonResponse(exchange, 200, json.toString());
            }
        }
        
        private String questionToJson(Question q) {
            // Very simple JSON building to avoid external libs
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            sb.append("\"id\":").append(q.getId()).append(",");
            sb.append("\"title\":\"").append(escapeJson(q.getTitle())).append("\",");
            sb.append("\"description\":\"").append(escapeJson(q.getDescription())).append("\",");
            sb.append("\"company\":\"").append(escapeJson(q.getCompany())).append("\",");
            sb.append("\"topic\":\"").append(escapeJson(q.getTopic())).append("\",");
            sb.append("\"difficulty\":\"").append(escapeJson(q.getDifficulty())).append("\",");
            sb.append("\"solutionTemplate\":\"").append(escapeJson(q.getSolutionTemplate())).append("\"");
            
            // Add test cases safely
            sb.append(",\"testCases\":[");
            List<TestCase> tcs = q.getTestCases();
            for(int i=0; i<tcs.size(); i++) {
                TestCase t = tcs.get(i);
                sb.append("{");
                sb.append("\"input\":\"").append(escapeJson(t.getInput())).append("\",");
                sb.append("\"expectedOutput\":\"").append(escapeJson(t.getExpectedOutput())).append("\",");
                sb.append("\"description\":\"").append(escapeJson(t.getDescription())).append("\"");
                sb.append("}");
                if(i < tcs.size()-1) sb.append(",");
            }
            sb.append("]");
            
            sb.append("}");
            return sb.toString();
        }
    }

    class SubmitHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                sendJsonResponse(exchange, 204, "");
                return;
            }

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            // Read request body (assume simple JSON: {"questionId": 1, "code": "..."} )
            InputStream is = exchange.getRequestBody();
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            
            try {
                int qId = extractIntFromJson(body, "questionId");
                String code = extractStringFromJson(body, "code");

                if (qId == -1 || code == null) {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Invalid request format\"}");
                    return;
                }

                Question q = bank.getQuestionById(qId);
                if (q == null) {
                    sendJsonResponse(exchange, 404, "{\"error\":\"Question not found\"}");
                    return;
                }

                // Evaluate
                EvaluationResult res = evaluator.evaluate(q, code);
                sendJsonResponse(exchange, 200, resultToJson(res));
                
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, "{\"error\":\"Server processing error\"}");
            }
        }

        private String resultToJson(EvaluationResult res) {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            sb.append("\"compiled\":").append(res.isCompiled()).append(",");
            sb.append("\"compilationError\":\"").append(escapeJson(res.getCompilationError())).append("\",");
            sb.append("\"score\":").append(res.getScore()).append(",");
            sb.append("\"verdict\":\"").append(escapeJson(res.getVerdict())).append("\",");
            sb.append("\"aiFeedback\":\"").append(escapeJson(res.getAiFeedback())).append("\",");
            
            sb.append("\"testResults\":[");
            List<EvaluationResult.TestResult> trs = res.getTestResults();
            for(int i=0; i<trs.size(); i++) {
                EvaluationResult.TestResult tr = trs.get(i);
                sb.append("{");
                sb.append("\"testDescription\":\"").append(escapeJson(tr.getTestDescription())).append("\",");
                sb.append("\"input\":\"").append(escapeJson(tr.getInput())).append("\",");
                sb.append("\"expectedOutput\":\"").append(escapeJson(tr.getExpectedOutput())).append("\",");
                sb.append("\"actualOutput\":\"").append(escapeJson(tr.getActualOutput())).append("\",");
                sb.append("\"passed\":").append(tr.isPassed());
                sb.append("}");
                if (i < trs.size() -1) sb.append(",");
            }
            sb.append("]");
            
            sb.append("}");
            return sb.toString();
        }

        // Extremely basic JSON parser for {"questionId": 1, "code": "xyz"} without dependencies
        private int extractIntFromJson(String json, String key) {
            String target = "\"" + key + "\":";
            int idx = json.indexOf(target);
            if (idx == -1) return -1;
            idx += target.length();
            int endIdx = json.indexOf(",", idx);
            if (endIdx == -1) endIdx = json.indexOf("}", idx);
            try {
                return Integer.parseInt(json.substring(idx, endIdx).trim());
            } catch (Exception e) {
                return -1;
            }
        }

        private String extractStringFromJson(String json, String key) {
            String target = "\"" + key + "\":\"";
            int idx = json.indexOf(target);
            if (idx == -1) {
                // Try without quotes if it's not well formatted, but value should be string
                return null;
            }
            idx += target.length();
            
            // Find end quote that is not escaped
            int endIdx = idx;
            while(endIdx < json.length()) {
                if (json.charAt(endIdx) == '\"' && json.charAt(endIdx-1) != '\\') {
                    break;
                }
                endIdx++;
            }
            if (endIdx >= json.length()) return null;
            
            String val = json.substring(idx, endIdx);
            return unescapeJson(val);
        }
    }

    class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/landing.html"; // Default file — landing page
            }

            Path requestedFile = Paths.get(WEB_DIR, path).normalize();
            
            if (!Files.exists(requestedFile) || Files.isDirectory(requestedFile)) {
                String response = "404 (Not Found)\n";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            // Detect MIME type
            String mimeType = "text/plain";
            if (path.endsWith(".html")) mimeType = "text/html";
            else if (path.endsWith(".css")) mimeType = "text/css";
            else if (path.endsWith(".js")) mimeType = "application/javascript";
            else if (path.endsWith(".png")) mimeType = "image/png";

            exchange.getResponseHeaders().set("Content-Type", mimeType);
            exchange.sendResponseHeaders(200, Files.size(requestedFile));
            OutputStream os = exchange.getResponseBody();
            Files.copy(requestedFile, os);
            os.close();
        }
    }

    private String escapeJson(String s) {
        if (s == null) return null;
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }
    
    private String unescapeJson(String s) {
        if (s == null) return null;
        return s.replace("\\n", "\n").replace("\\r", "\r").replace("\\t", "\t").replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
