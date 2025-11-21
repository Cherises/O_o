package cn.nichenyang.websocketchat.Service.Questions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.InputStream;

@Service
public class QuestionExplanationService {

    private static final String DB_PATH = "jdbc:sqlite:everything.db";
    private static final String API_KEY = "FR2ZJH9-PG5MHPP-QXC1YE3-EYKFTFE";
    private static final String WORKSPACE_ID = "nahidaworkspace";
    private static final String API_URL = "http://localhost:3001/api/v1/workspace/" + WORKSPACE_ID + "/chat";

    public void runExplanationJob() {
        try (Connection conn = DriverManager.getConnection(DB_PATH)) {
            String query = "SELECT * FROM practice_questions";
            try (PreparedStatement stmt = conn.prepareStatement(query);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    int pId = rs.getInt("p_id");
                    String explanation = rs.getString("p_explanation");
                    if (explanation != null && !explanation.isEmpty()) {
                        continue; // 已有解析
                    }

                    Map<String, String> row = getRowAsMap(rs);
                    String prompt = formatQuestion(row);
                    System.out.println("🚀 正在处理题目ID: " + pId + "...");

                    String rawResponse = getExplanationFromLLM(prompt);
                    String cleaned = cleanLLMResponse(rawResponse);

                    if (!cleaned.isEmpty()) {
                        System.out.println("返回内容为: " + cleaned);
                        String update = "UPDATE practice_questions SET p_explanation = ? WHERE p_id = ?";
                        try (PreparedStatement updateStmt = conn.prepareStatement(update)) {
                            updateStmt.setString(1, cleaned);
                            updateStmt.setInt(2, pId);
                            updateStmt.executeUpdate();
                        }
                        System.out.println("✅ 解析成功，已更新 ID: " + pId);
                    } else {
                        System.out.println("⚠️ 解析失败或返回空，ID: " + pId);
                    }

                    Thread.sleep(1500); // 避免请求过快
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("🎉 所有题目解析完成。");
    }

    private Map<String, String> getRowAsMap(ResultSet rs) throws SQLException {
        Map<String, String> map = new HashMap<>();
        ResultSetMetaData meta = rs.getMetaData();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            String name = meta.getColumnName(i);
            String value = rs.getString(name);
            map.put(name, value != null ? value : "");
        }
        return map;
    }

    private String formatQuestion(Map<String, String> row) {
        StringBuilder sb = new StringBuilder();
        sb.append("题目：").append(row.get("p_question")).append("\n");

        for (String label : List.of("A", "B", "C", "D", "E", "F", "G")) {
            String value = row.getOrDefault("p_option_" + label.toLowerCase(), "");
            if (!value.isBlank()) {
                sb.append(label).append(". ").append(value).append("\n");
            }
        }

        sb.append("答案：").append(row.get("p_answer")).append("\n");
        sb.append("请基于题干、选项和答案，提供不超过500字的简洁解析。");
        return sb.toString();
    }

    private String getExplanationFromLLM(String questionText) {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            String json = "{\"message\": " + new ObjectMapper().writeValueAsString(questionText) + ", \"mode\": \"chat\"}";
            try (OutputStream os = conn.getOutputStream()) {
                os.write(json.getBytes());
            }

            InputStream inputStream = conn.getInputStream();
            JsonNode responseJson = new ObjectMapper().readTree(inputStream);
            return responseJson.has("textResponse") ? responseJson.get("textResponse").asText().trim() : "";

        } catch (Exception e) {
            System.out.println("❌ 请求失败: " + e.getMessage());
            return "";
        }
    }

    private String cleanLLMResponse(String raw) {
        return raw.replaceAll("(?s)<think>.*?</think>", "").trim();
    }
}