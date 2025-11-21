package cn.nichenyang.websocketchat.funtion;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import java.util.concurrent.CompletableFuture;

public class OllamaApiClient {

    public String getResponse(String prompt) {
        HttpClient client = HttpClient.newHttpClient();
        StringBuilder responseValue = new StringBuilder();
        // 构造 JSON 输入字符串，使用用户提供的 prompt
        String cleanedPrompt = prompt.replaceAll("[\\n\\r]", " ");

        String jsonInputString = String.format("{\"model\": \"llama3.2\", \"prompt\": \"%s\"}", cleanedPrompt);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:11434/api/generate"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonInputString))
                .build();

        // 异步请求，获取响应结果
//        System.out.println(jsonInputString);
//        System.out.println(cleanedPrompt);
        CompletableFuture<HttpResponse<String>> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        response.thenAccept(res -> {
//            System.out.println("Response Code: " + res.statusCode());
            String responseBody = res.body();
//            System.out.println("Response: " + responseBody);
            try {
                // 创建 ObjectMapper 实例
                ObjectMapper objectMapper = new ObjectMapper();
                // 将响应体按行分割
                String[] lines = responseBody.split("\n");

                for (String line : lines) {
                    if (!line.trim().isEmpty()) {
                        // 解析每一行的 JSON 对象
                        JsonNode jsonResponse = objectMapper.readTree(line);
                        // 获取 response 和 done 字段
                        String responseText = jsonResponse.get("response").asText();
                        //boolean done = jsonResponse.get("done").asBoolean();
                        // 打印每个响应的内容
//                        System.out.print(responseText);
                        responseValue.append(responseText);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                responseValue.append(e.getMessage());
            }
        }).join(); // 等待响应
        return responseValue.toString();
    }
}