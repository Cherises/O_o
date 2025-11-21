package cn.nichenyang.websocketchat.Service;

import cn.nichenyang.websocketchat.Entity.GradingResult;
import cn.nichenyang.websocketchat.Entity.PracticeQuestion;
import cn.nichenyang.websocketchat.Entity.QuestionSummary;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class OllamaService {

    @Autowired
    PracticeQuestionService practiceQuestionService;

    // 方式1：直接使用 @Value 注解
    @Value("${ollama.model.checkName}")
    private String ollamaModelCheckName;

    @Value("${ollama.model.explanationName}")
    private String ollamaModelExplanationName;

    private static final String OLLAMA_API_URL = "http://localhost:11434/api/generate";
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public OllamaService() {
        this.restTemplate = new RestTemplate();
        // 设置超时时间
        this.restTemplate.getInterceptors().add((request, body, execution) -> {
            return execution.execute(request, body);
        });
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 快速批阅题目（优化版）
     */
    public String gradeAnswer(String userAnswer, String referenceAnswer,
                              String questionType, int maxScore, String questionContent) {
        System.out.println("开始批阅题目，类型: " + questionType + ", 满分: " + maxScore);

        // 新增：检查空白答案
        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            System.out.println("检测到空白答案，直接返回0分");
            return String.format(
                    "{\"isCorrect\": false, \"score\": 0, \"comment\": \"答案为空，不得分\"}"
            );
        }
        String prompt = buildOptimizedPrompt(userAnswer, referenceAnswer, questionType, maxScore, questionContent);
        System.out.println("生成的提示词长度: " + prompt.length());

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", ollamaModelCheckName);
        requestBody.put("prompt", prompt);
        requestBody.put("stream", false);
        requestBody.put("options", getGradingOptions());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            System.out.println("正在调用Ollama API...");
            long startTime = System.currentTimeMillis();

            ResponseEntity<String> response = restTemplate.exchange(
                    OLLAMA_API_URL,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            long endTime = System.currentTimeMillis();
            System.out.println("Ollama API调用完成，耗时: " + (endTime - startTime) + "ms");

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseMap = objectMapper.readValue(response.getBody(), Map.class);
                String result = (String) responseMap.get("response");
                System.out.println("Ollama返回结果: " + result);
                return result;
            } else {
                System.err.println("Ollama API调用失败: " + response.getStatusCode());
                return getFallbackResponse(userAnswer, referenceAnswer, maxScore);
            }
        } catch (Exception e) {
            System.err.println("调用Ollama异常: " + e.getMessage());
            e.printStackTrace();
            return getFallbackResponse(userAnswer, referenceAnswer, maxScore);
        }
    }

    /**
     * 优化模型参数
     */
    /**
     * 优化模型参数（用于批阅，输出较短）
     */
    private Map<String, Object> getGradingOptions() {
        Map<String, Object> options = new HashMap<>();
        options.put("temperature", 0.1);
        options.put("top_p", 0.9);
        options.put("top_k", 40);
        options.put("num_predict", 2048); // 批阅不需要太长
        options.put("repeat_penalty", 1.1);
        return options;
    }

    /**
     * 优化模型参数（用于解析，输出较长）
     */
    private Map<String, Object> getExplanationOptions() {
        Map<String, Object> options = new HashMap<>();
        options.put("temperature", 0.1);
        options.put("top_p", 0.9);
        options.put("top_k", 40);
        options.put("num_predict", 4096); // 大幅提高输出长度，支持长解析
        options.put("repeat_penalty", 1.1);
        return options;
    }

    /**
     * 构建优化的提示词
     */
    /**
     * 构建优化的提示词
     */
    private String buildOptimizedPrompt(String userAnswer, String referenceAnswer,
                                        String questionType, int maxScore, String questionContent) {
        String gradingInstructions;

        if ("填空".equals(questionType)) {
            gradingInstructions =
                    "【填空题批阅要求 - 严格执行】\n" +
                            "1. 必须与参考答案在语义和内容上高度一致\n" +
                            "2. 仅允许同义词替换，不允许改变原意\n" +
                            "3. 关键信息必须准确无误，错别字、漏字均不得分\n" +
                            "4. 答案为空白、不完整、部分正确不得分\n" +
                            "5. 完全无关、胡乱作答、空白答案一律0分\n" +
                            "6. 不存在同情分、鼓励分，严格按照标准评分\n" +
                            "7. 参考答案为数值的，必须完全一致，否则直接0分" +
                            "【评分原则】：非对即错，不存在部分得分";
        } else if ("简答".equals(questionType)) {
            gradingInstructions =
                    "【简答题批阅要求 - 分级评分】\n" +
                            "1. 按要点分级给分，每个要点根据准确程度给分\n" +
                            "2. 核心知识点必须准确，次要知识点允许适当偏差\n" +
                            "3. 答案相关性：必须与题目直接相关，无关内容不得分\n" +
                            "4. 表述清晰度：逻辑清晰、表述准确可适当加分\n" +
                            "5. 完整性：覆盖所有要点，遗漏要点按比例扣分\n" +
                            "6. 准确性：关键信息错误扣分，次要信息偏差适当扣分\n" +
                            "7. 无意义答案（空白、'不知道'、乱写等）直接0分\n" +
                            "8. 跑题、完全无关内容直接0分\n" +
                            "9. 参考答案为数值的，必须完全一致，否则直接0分"+
                            "【评分等级】：\n" +
                            "- 优秀：所有要点准确，表述清晰\n" +
                            "- 良好：主要要点准确，次要要点有偏差\n" +
                            "- 及格：部分要点正确，但遗漏重要内容\n" +
                            "- 不及格：关键信息错误或严重遗漏";
        } else {
            gradingInstructions = "请根据参考答案严格批阅，按实际表现给分";
        }

        // 构建完整的格式字符串
        String formatString =
                "你是一个专业客观的题目批阅老师。请根据评分标准对%s题进行细致评分。\n" +
                        "【题目内容】%s\n" +
                        "【参考答案】%s\n" +
                        "【用户答案】%s\n" +
                        "【满分】%d\n\n" +
                        "%s\n\n" +
                        "【重要指令】：\n" +
                        "- 必须严格按照评分标准执行，不得有任何通融\n" +
                        "- 答案为空、空白、未作答一律给0分\n" + // 新增这一行
                        "- 根据实际表现给出合理的分数（0-满分之间）\n" +
                        "- 禁止给予任何形式的同情分、鼓励分、格式分\n" +
                        "- 对于'不知道'、'不会'等无意义答案，直接给0分\n" +
                        "- 对于回答为空、跑题、乱写、无关内容，直接给0分\n\n" +
                        "请以严格的JSON格式返回批阅结果：\n" +
                        "{\n" +
                        "  \"isCorrect\": true/false,\n" +
                        "  \"score\": 数字分数,\n" +
                        "  \"comment\": \"具体批语，说明得分点和扣分点，给出改进建议\"\n" +
                        "}\n\n" +
                        "注意：只返回JSON，不要有其他内容。";

        return String.format(
                formatString,
                questionType,
                (questionContent != null ? questionContent : "无题目内容"),
                (referenceAnswer != null ? referenceAnswer : "无参考答案"),
                (userAnswer != null ? userAnswer : "无用户答案"),
                maxScore,
                gradingInstructions
        );
    }
    /**
     * 快速失败时的默认响应
     */
    private String getFallbackResponse(String userAnswer, String referenceAnswer, int maxScore) {
        boolean isCorrect = userAnswer != null && referenceAnswer != null &&
                userAnswer.trim().equalsIgnoreCase(referenceAnswer.trim());
        int score = isCorrect ? maxScore : 0;
        String comment = isCorrect ? "答案正确" : "答案错误，正确答案: " + referenceAnswer;

        return String.format(
                "{\"isCorrect\": %b, \"score\": %d, \"comment\": \"%s\"}",
                isCorrect, score, comment
        );
    }

    /**
     * 验证JSON格式
     */
    public boolean isValidJsonResponse(String response) {
        System.out.println("验证JSON响应: " + (response != null ? response.substring(0, Math.min(100, response.length())) : "null"));
        try {
            if (response == null || response.trim().isEmpty()) {
                return false;
            }

            // 尝试清理可能的多余文本
            String cleanResponse = response.trim();
            if (!cleanResponse.startsWith("{")) {
                int startIndex = cleanResponse.indexOf('{');
                if (startIndex >= 0) {
                    cleanResponse = cleanResponse.substring(startIndex);
                }
            }
            if (!cleanResponse.endsWith("}")) {
                int endIndex = cleanResponse.lastIndexOf('}');
                if (endIndex >= 0) {
                    cleanResponse = cleanResponse.substring(0, endIndex + 1);
                }
            }

            Map<String, Object> result = objectMapper.readValue(cleanResponse, Map.class);
            boolean valid = result.containsKey("isCorrect") &&
                    result.containsKey("score") &&
                    result.containsKey("comment");

            System.out.println("JSON验证结果: " + valid);
            return valid;
        } catch (Exception e) {
            System.err.println("JSON验证失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 解析批阅结果
     */
    public GradingResult parseGradingResult(String response) {
        try {
            if (response == null) {
                return new GradingResult(false, 0, "无响应结果");
            }

            String cleanResponse = response.trim();
            // 提取JSON部分
            if (!cleanResponse.startsWith("{")) {
                int start = cleanResponse.indexOf('{');
                if (start >= 0) {
                    cleanResponse = cleanResponse.substring(start);
                }
            }
            if (!cleanResponse.endsWith("}")) {
                int end = cleanResponse.lastIndexOf('}');
                if (end >= 0) {
                    cleanResponse = cleanResponse.substring(0, end + 1);
                }
            }

            Map<String, Object> result = objectMapper.readValue(cleanResponse, Map.class);
            boolean isCorrect = Boolean.TRUE.equals(result.get("isCorrect"));
            int score = ((Number) result.getOrDefault("score", 0)).intValue();
            String comment = (String) result.getOrDefault("comment", "无批语");

            return new GradingResult(isCorrect, score, comment);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("解析批阅结果失败: " + e.getMessage());
            return new GradingResult(false, 0, "批阅结果解析失败: " + e.getMessage());
        }
    }



    /**
     * 生成考试总结分析
     */
    public String generateExamSummary(String subject, int totalQuestions, int rightCount,
                                      int errorCount, int totalScore, int maxScore,
                                      List<QuestionSummary> questionSummaries) {
        System.out.println("开始生成考试总结，科目: " + subject + ", 总分: " + totalScore + "/" + maxScore);

        StringBuilder summaryBuilder = new StringBuilder();
        summaryBuilder.append("请作为专业教师对本次考试进行总结分析：\n\n");
        summaryBuilder.append("【考试概况】\n");
        summaryBuilder.append("- 考试科目: ").append(subject).append("\n");
        summaryBuilder.append("- 题目总数: ").append(totalQuestions).append("\n");
        summaryBuilder.append("- 答对题目: ").append(rightCount).append("\n");
        summaryBuilder.append("- 答错题目: ").append(errorCount).append("\n");
        summaryBuilder.append("- 得分情况: ").append(totalScore).append("/").append(maxScore).append("\n");
        summaryBuilder.append("- 正确率: ").append(String.format("%.1f%%", (rightCount * 100.0 / totalQuestions))).append("\n\n");

        summaryBuilder.append("【题目详情】\n");
        for (int i = 0; i < questionSummaries.size(); i++) {
            QuestionSummary qs = questionSummaries.get(i);
            summaryBuilder.append(i + 1).append(". ").append(qs.getQuestionType())
                    .append("题: ").append(qs.isCorrect() ? "✓" : "✗")
                    .append(" (得分: ").append(qs.getScore()).append("/").append(qs.getMaxScore()).append(")\n");
        }
        summaryBuilder.append("\n");

        summaryBuilder.append("【总结要求】\n");
        summaryBuilder.append("1. 分析整体表现：优秀、良好、及格或需要改进\n");
        summaryBuilder.append("2. 指出主要优势和薄弱环节\n");
        summaryBuilder.append("3. 针对错题类型提出具体改进建议\n");
        summaryBuilder.append("4. 给出学习方向和重点复习内容\n");
        summaryBuilder.append("5. 用鼓励的语气结尾，保持建设性态度\n\n");

        summaryBuilder.append("请提供专业、详细的分析总结：");

        Map<String, Object> requestBody = new HashMap<>();
        //若是需要快速出解析可以使用Qwen模型，若是需要精确一些的可以使用DeepSeek，但目前ds太慢了
        requestBody.put("model", ollamaModelCheckName);
        requestBody.put("prompt", summaryBuilder.toString());
        requestBody.put("stream", false);
        requestBody.put("options", getExplanationOptions());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            System.out.println("正在调用Ollama生成考试总结...");
            ResponseEntity<String> response = restTemplate.exchange(
                    OLLAMA_API_URL,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseMap = objectMapper.readValue(response.getBody(), Map.class);
                String result = (String) responseMap.get("response");
                //若是使用Deepseek需要添加过滤think标签
                System.out.println("考试总结生成完成");
                return result;
            } else {
                System.err.println("生成考试总结失败: " + response.getStatusCode());
                return generateFallbackSummary(subject, totalScore, maxScore, rightCount, totalQuestions);
            }
        } catch (Exception e) {
            System.err.println("生成考试总结异常: " + e.getMessage());
            return generateFallbackSummary(subject, totalScore, maxScore, rightCount, totalQuestions);
        }
    }

    /**
     * 备用总结方案
     */
    private String generateFallbackSummary(String subject, int totalScore, int maxScore,
                                           int rightCount, int totalQuestions) {
        double accuracy = (rightCount * 100.0) / totalQuestions;
        String performanceLevel;

        if (accuracy >= 85) performanceLevel = "优秀";
        else if (accuracy >= 70) performanceLevel = "良好";
        else if (accuracy >= 60) performanceLevel = "及格";
        else performanceLevel = "需要改进";

        return String.format("【%s考试总结】\n得分：%d/%d\n正确率：%.1f%%\n表现等级：%s\n建议：请针对错题进行重点复习，加强薄弱环节的练习。",
                subject, totalScore, maxScore, accuracy, performanceLevel);
    }




    /**
     * 批量解析题目（异步执行）
     */
    public void batchExplainQuestions(String subject) {
        CompletableFuture.runAsync(() -> {
            try {
                System.out.println("开始批量解析题目...");
                long startTime = System.currentTimeMillis();

                // 这里需要注入PracticeQuestionService来获取题目数据
                // 由于Service间循环依赖问题，建议通过方法参数传递
                // 实际实现时需要在调用处传入题目列表

                processBatchExplanation(practiceQuestionService.getQuestionsWithoutExplanation(subject));

                System.out.println("题目解析完成，总耗时: " + (System.currentTimeMillis() - startTime) + "ms");
            } catch (Exception e) {
                System.err.println("批量解析题目异常: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * 解析单个题目
     */
    public String explainSingleQuestion(String subject, String question,
                                        Map<String, String> options, String answer) {
        System.out.println("开始解析题目，科目: " + subject);

        String prompt = buildExplanationPrompt(subject, question, options, answer);
        System.out.println("生成的解析提示词长度: " + prompt.length());

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", ollamaModelExplanationName);
        requestBody.put("prompt", prompt);
        requestBody.put("stream", false);
        requestBody.put("options", getExplanationOptions());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            System.out.println("调用Ollama解析题目...");
            ResponseEntity<String> response = restTemplate.exchange(
                    OLLAMA_API_URL,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseMap = objectMapper.readValue(response.getBody(), Map.class);
                String result = (String) responseMap.get("response");
                System.out.println("题目解析完成");
                return cleanExplanationResponse(result);
            } else {
                System.err.println("解析题目失败: " + response.getStatusCode());
                return "解析失败，请重试";
            }
        } catch (Exception e) {
            System.err.println("解析题目异常: " + e.getMessage());
            return "解析异常: " + e.getMessage();
        }
    }

    /**
     * 构建题目解析提示词
     */
    private String buildExplanationPrompt(String subject, String question,
                                          Map<String, String> options, String answer) {
        StringBuilder optionsBuilder = new StringBuilder();
        for (Map.Entry<String, String> entry : options.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().trim().isEmpty()) {
                optionsBuilder.append(entry.getKey()).append(". ").append(entry.getValue()).append("\n");
            }
        }

        return String.format(
                "你是一个专业的教育专家，请对以下题目进行详细解析：\n\n" +
                        "科目：%s\n\n" +
                        "题目：%s\n\n" +
                        "选项：\n%s\n" +
                        "答案：%s\n\n" +
                        "请按照以下结构进行解析：\n" +
                        "1. 【题目分析】：分析题干的考点、难点，解释题目的考查方向和相关知识点；\n" +
                        "2. 【正确选项解析】：说明正确答案为什么正确，结合题干进行推理或知识点应用；\n" +
                        "3. 【错误选项分析】：逐项指出错误选项的问题，说明为什么不符合题意或考点；\n" +
                        "4. 【总结】：用一句话总结本题的解题技巧或知识点。\n\n" +
                        "要求语言表达清晰，逻辑严谨，条理分明，尽可能详尽且准确。",
                subject, question, optionsBuilder.toString(), answer
        );
    }

    /**
     * 清理解析响应（移除<think>标签等）
     */
    /**
     * 清理解析响应（移除<think>标签等）
     * 使用 DOTALL 标志（在Java中通过 (?s) 内联标志实现）来匹配跨行内容
     */
    private String cleanExplanationResponse(String rawResponse) {
        if (rawResponse == null || rawResponse.isEmpty()) {
            return "";
        }
        // 使用 (?s) 使 '.' 匹配包括换行符在内的所有字符，彻底移除<think>...</think>及其内部所有内容
        String cleanedResponse = rawResponse.replaceAll("(?s)<think>.*?</think>", "").trim();

        // 可选：额外清理，如果移除后只剩下空白字符，则返回一个提示
        if (cleanedResponse.isEmpty()) {
            return "[解析内容仅为模型思考过程，已过滤]";
        }
        return cleanedResponse;
    }

    /**
     * 批量解析题目的具体实现（需要PracticeQuestionService）
     */
    public void processBatchExplanation(List<PracticeQuestion> questions) {
        for (PracticeQuestion question : questions) {
            if (question.getP_explanation() != null && !question.getP_explanation().isEmpty()) {
                System.out.println("题目 " + question.getP_id() + " 已有解析，跳过");
                continue;
            }

            // 构建选项映射
            Map<String, String> options = new HashMap<>();
            options.put("A", question.getP_option_a());
            options.put("B", question.getP_option_b());
            options.put("C", question.getP_option_c());
            options.put("D", question.getP_option_d());
            options.put("E", question.getP_option_e());
            options.put("F", question.getP_option_f());
            options.put("G", question.getP_option_g());

            try {
                String explanation = explainSingleQuestion(
                        question.getP_subjects(),
                        question.getP_question(),
                        options,
                        question.getP_answer()
                );
                System.out.println("解析结果："+explanation);
                // 更新题目解析（这里需要调用Mapper或Service来更新数据库）
                question.setP_explanation(explanation);
                practiceQuestionService.updateQuestionExplanation(question);

                System.out.println("题目 " + question.getP_id() + " 解析完成");

                // 避免请求过于频繁
                Thread.sleep(1500);
            } catch (Exception e) {
                System.err.println("解析题目 " + question.getP_id() + " 失败: " + e.getMessage());
            }
        }
    }
}