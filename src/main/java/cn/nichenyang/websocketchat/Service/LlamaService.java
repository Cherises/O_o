package cn.nichenyang.websocketchat.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class LlamaService {
    private final RestTemplate restTemplate;
    @Value("${ollama.api.url}")
    private String ollamaApiUrl;

    public LlamaService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;

    }
    public String callLlamaModel(Object input) {
        String url = ollamaApiUrl + "/llama3.2";

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");

        // 如果需要认证，可以在此添加 Token
        // headers.set("Authorization", "Bearer YOUR_API_KEY");

        // 创建请求体
        HttpEntity<Object> requestEntity = new HttpEntity<>(input, headers);

        // 发送 POST 请求
        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                requestEntity,
                String.class
        );

        // 返回响应结果
        return response.getBody();
    }
}