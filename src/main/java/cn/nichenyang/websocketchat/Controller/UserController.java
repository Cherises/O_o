package cn.nichenyang.websocketchat.Controller;


import cn.nichenyang.websocketchat.Entity.*;
import cn.nichenyang.websocketchat.Mapper.LogMapper;
import cn.nichenyang.websocketchat.Mapper.PracticeQuestionMapper;
import cn.nichenyang.websocketchat.Mapper.Score_Rank_Mapper;

import cn.nichenyang.websocketchat.Service.OllamaService;
import cn.nichenyang.websocketchat.Service.PracticeQuestionService;
import cn.nichenyang.websocketchat.Service.UserService;
import cn.nichenyang.websocketchat.funtion.BaseFunction;
import cn.nichenyang.websocketchat.funtion.JwtFun;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    PracticeQuestionService practiceQuestionService;

    @Autowired
    Score_Rank_Mapper scoreRankMapper;

    @Autowired
    UserService userService;


    @Autowired
    private PracticeQuestionMapper practiceQuestionMapper;

    @Autowired
    private OllamaService ollamaService;








    @GetMapping("/getUserInfo")
    public ResponseEntity<Users> getUserInfo(@RequestParam Integer u_id){
        Users users = userService.getUserInfoByUid(u_id);
        return new ResponseEntity<>(users, HttpStatus.OK);
    }
    /*-----------------------------------------Question Manage---------------------------------------*/

    // 在UserController中添加获取总结的接口
    @GetMapping("/getExamSummary")
    public ResponseEntity<String> getExamSummary(@RequestParam Integer qr_id, @RequestParam Integer u_id) {
        QuestionRecord record = new QuestionRecord();
        record.setQr_id(qr_id);
        record.setU_id(u_id);

        QuestionRecord userRecord = practiceQuestionService.getUserRecordByQrIDAndUid(record);
        if (userRecord != null && userRecord.getQr_ai_summary() != null) {
            return new ResponseEntity<>(userRecord.getQr_ai_summary(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("暂无考试总结", HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/submitExam")
    public ResponseEntity<List<String>> submitExam(@RequestParam Integer qr_id, @RequestParam Integer u_id) {
        if (qr_id == null) {
            return new ResponseEntity<>(null, HttpStatus.FORBIDDEN);
        }

        // 获取考试记录和题目列表
        QuestionRecordItem userRecordItem = new QuestionRecordItem();
        userRecordItem.setQr_id(qr_id);
        userRecordItem.setU_id(u_id);

        QuestionRecord temp = new QuestionRecord();
        temp.setU_id(u_id);
        temp.setQr_id(qr_id);
        QuestionRecord userRecord = practiceQuestionService.getUserRecordByQrIDAndUid(temp);

        if (userRecord == null) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }

        userRecord.setQr_submit_time(BaseFunction.getNowTimeNormal());
        userRecord.setQr_status(0);
        practiceQuestionService.updateRecord(userRecord);//及时更新用户记录，告知考试状态以结束，正在批阅

        List<QuestionRecordItem> questionRecordItemList = practiceQuestionService.getUserRecordItem(userRecordItem);

        // 启动异步批阅任务
        CompletableFuture.runAsync(() -> {
            try {
                gradeCompleteExam(userRecord, questionRecordItemList);
            } catch (Exception e) {
                // 记录错误日志
                System.err.println("批阅任务失败: " + e.getMessage());
                e.printStackTrace();
            }
        });

        // 立即返回，提示批阅中
        List<String> resultList = new ArrayList<>();
        resultList.add("批阅中");
        resultList.add(String.valueOf(userRecord.getQr_total_score()));
        resultList.add("计算中");
        resultList.add("计算中");

        return new ResponseEntity<>(resultList, HttpStatus.ACCEPTED);
    }

    /**
     * 完整批阅考试（后台异步执行）
     */
    private void gradeCompleteExam(QuestionRecord record, List<QuestionRecordItem> items) {
        System.out.println("开始批阅考试，记录ID: " + record.getQr_id() + ", 题目数量: " + items.size());

        int totalScore = 0;
        int rightCount = 0;
        int errorCount = 0;

        for (int i = 0; i < items.size(); i++) {
            QuestionRecordItem item = items.get(i);
            PracticeQuestion question = practiceQuestionService.getQuestionByID(item.getP_id());

            if (question == null) {
                System.out.println("跳过题目 " + (i + 1) + ": 未找到题目信息");
                continue;
            }

            String questionType = question.getP_type();
            int maxScore = getScoreByType(record, questionType);

            System.out.println("批阅题目 " + (i + 1) + "/" + items.size() +
                    ": ID=" + item.getP_id() + ", 类型=" + questionType);

            // 根据题目类型进行批阅
            GradingResult gradingResult = gradeQuestion(item, question, maxScore);

            System.out.println("批阅结果: 正确=" + gradingResult.isCorrect() +
                    ", 得分=" + gradingResult.getScore() + "/" + maxScore);

            // 更新题目记录
            item.setQri_is_correct(gradingResult.isCorrect() ? 1 : 0);
            item.setQri_get_score(gradingResult.getScore());
            item.setQri_comments(gradingResult.getComment());
            practiceQuestionService.updateRecordItem(item);

            // 统计分数
            totalScore += gradingResult.getScore();
            if (gradingResult.isCorrect()) {
                rightCount++;
            } else {
                errorCount++;
            }
        }

        System.out.println("批阅完成: 总分=" + totalScore + ", 正确=" + rightCount + ", 错误=" + errorCount);

        // 更新考试记录
        record.setQr_user_score(totalScore);
        record.setQr_right_count(rightCount);
        record.setQr_error_count(errorCount);
        record.setQr_is_analyzed(1);//1表示批阅完成
        practiceQuestionService.updateRecord(record);

        // 计算排名并更新排行榜
        updateRanking(record, totalScore);

        // 新增：生成考试总结
        generateExamSummary(record, items, totalScore, rightCount, errorCount);

        System.out.println("考试批阅流程完成");


    }

    // 添加生成总结的方法
    private void generateExamSummary(QuestionRecord record, List<QuestionRecordItem> items,
                                     int totalScore, int rightCount, int errorCount) {
        try {
            // 收集题目摘要信息
            List<QuestionSummary> questionSummaries = new ArrayList<>();
            for (QuestionRecordItem item : items) {
                PracticeQuestion question = practiceQuestionService.getQuestionByID(item.getP_id());
                if (question != null) {
                    int maxScore = getScoreByType(record, question.getP_type());
                    questionSummaries.add(new QuestionSummary(
                            question.getP_type(),
                            item.getQri_is_correct() == 1,
                            item.getQri_get_score(),
                            maxScore
                    ));
                }
            }

            // 调用AI生成总结
            String summary = ollamaService.generateExamSummary(
                    record.getP_subject(),
                    items.size(),
                    rightCount,
                    errorCount,
                    totalScore,
                    record.getQr_total_score(),
                    questionSummaries
            );

            // 保存总结到考试记录（需要先在QuestionRecord实体中添加总结字段）
            record.setQr_ai_summary(summary);
            practiceQuestionService.updateRecord(record);

            System.out.println("考试总结已生成并保存");
        } catch (Exception e) {
            System.err.println("生成考试总结失败: " + e.getMessage());
            e.printStackTrace();
        }
    }



    /**
     * 根据题目类型进行批阅
     */
    private GradingResult gradeQuestion(QuestionRecordItem item, PracticeQuestion question, int maxScore) {
        String questionType = question.getP_type();
        String userAnswer = item.getQri_user_answer() != null ? item.getQri_user_answer() : "";
        String correctAnswer = question.getP_answer() != null ? question.getP_answer() : "";

        // 选择题和判断题：直接对比答案
        if ("单选".equals(questionType) || "多选".equals(questionType) || "判断".equals(questionType)) {
            boolean isCorrect = isAnswerCorrect(userAnswer, correctAnswer, questionType);
            String comment = isCorrect ? "答案正确" : "答案错误，正确答案: " + correctAnswer;
            int score = isCorrect ? maxScore : 0;

            return new GradingResult(isCorrect, score, comment);
        }
        // 填空题和简答题：调用大模型智能批阅
        else if ("填空".equals(questionType) || "简答".equals(questionType)) {
            try {
                System.out.println("调用大模型批阅" + questionType + "题: " + question.getP_question());
                System.out.println("参考答案: " + correctAnswer);
                System.out.println("用户答案: " + userAnswer);

                String ollamaResponse = ollamaService.gradeAnswer(
                        userAnswer,
                        correctAnswer,
                        questionType,
                        maxScore,
                        question.getP_question()
                );

                // 验证JSON格式
                if (!ollamaService.isValidJsonResponse(ollamaResponse)) {
                    System.err.println("大模型返回格式无效，使用备用方案");
                    return getFallbackGradingResult(userAnswer, correctAnswer, maxScore, questionType);
                }

                GradingResult result = ollamaService.parseGradingResult(ollamaResponse);
                System.out.println("大模型批阅结果: " + result.isCorrect() + ", 得分: " + result.getScore());

                return result;

            } catch (Exception e) {
                System.err.println("大模型批阅失败，使用备用方案: " + e.getMessage());
                return getFallbackGradingResult(userAnswer, correctAnswer, maxScore, questionType);
            }
        }

        return new GradingResult(false, 0, "未知题目类型");
    }
    /**
     * 备用批阅方案（当大模型调用失败时使用）
     */
    private GradingResult getFallbackGradingResult(String userAnswer, String correctAnswer, int maxScore, String questionType) {
        if ("填空".equals(questionType)) {
            // 填空题的备用方案：宽松匹配
            boolean isCorrect = isFillInBlankCorrect(userAnswer, correctAnswer);
            String comment = isCorrect ? "填空正确" : "填空错误，参考答案: " + correctAnswer;
            int score = isCorrect ? maxScore : 0;
            return new GradingResult(isCorrect, score, comment);
        } else {
            // 简答题的备用方案：关键词匹配
            boolean isCorrect = isShortAnswerPartiallyCorrect(userAnswer, correctAnswer);
            String comment = isCorrect ? "答案部分正确" : "答案错误，参考答案: " + correctAnswer;
            int score = isCorrect ? maxScore / 2 : 0; // 简答题备用方案给一半分数
            return new GradingResult(isCorrect, score, comment);
        }
    }

    /**
     * 简答题备用方案：关键词匹配
     */
    private boolean isShortAnswerPartiallyCorrect(String userAnswer, String correctAnswer) {
        if (userAnswer == null || correctAnswer == null) return false;

        // 提取关键词进行匹配
        String[] keywords = extractKeywords(correctAnswer);
        if (keywords.length == 0) return false;

        int matchCount = 0;
        String cleanUserAnswer = userAnswer.toLowerCase();

        for (String keyword : keywords) {
            if (cleanUserAnswer.contains(keyword.toLowerCase())) {
                matchCount++;
            }
        }

        // 如果匹配超过一半的关键词，认为部分正确
        return matchCount >= keywords.length / 2;
    }

    /**
     * 从答案中提取关键词
     */
    private String[] extractKeywords(String answer) {
        if (answer == null || answer.trim().isEmpty()) {
            return new String[0];
        }

        // 简单的关键词提取逻辑
        return answer.replaceAll("[，。；！？、]", " ")
                .split("\\s+");
    }

    /**
     * 单个题目批阅接口（实时同步）
     */
    @PostMapping("/gradeSingleQuestion")
    public ResponseEntity<GradingResult> gradeSingleQuestion(@RequestBody SingleGradingRequest request) {
        try {
            System.out.println("开始单个题目批阅，题目ID: " + request.getP_id() + ", 类型: " + request.getQuestionType());

            // 获取题目信息
            PracticeQuestion question = practiceQuestionService.getQuestionByID(request.getP_id());
            if (question == null) {
                return new ResponseEntity<>(new GradingResult(false, 0, "题目不存在"), HttpStatus.NOT_FOUND);
            }

            String questionType = question.getP_type();
            //int maxScore = getMaxScoreByType(questionType); // 根据类型获取满分
            int maxScore = request.getMaxScore();

            System.out.println("批阅题目: " + question.getP_question());
            System.out.println("参考答案: " + question.getP_answer());
            System.out.println("用户答案: " + request.getUserAnswer());

            // 根据题目类型进行批阅
            GradingResult gradingResult;

            if ("单选".equals(questionType) || "多选".equals(questionType) || "判断".equals(questionType)) {
                // 客观题：直接对比答案
                boolean isCorrect = isAnswerCorrect(request.getUserAnswer(), question.getP_answer(), questionType);
                String comment = isCorrect ? "答案正确" : "答案错误，正确答案: " + question.getP_answer();
                int score = isCorrect ? maxScore : 0;
                gradingResult = new GradingResult(isCorrect, score, comment);
            } else if ("填空".equals(questionType) || "简答".equals(questionType)) {
                // 主观题：调用大模型批阅
                try {
                    System.out.println("调用大模型批阅" + questionType + "题");
                    String ollamaResponse = ollamaService.gradeAnswer(
                            request.getUserAnswer(),
                            question.getP_answer(),
                            questionType,
                            maxScore,
                            question.getP_question()
                    );

                    if (!ollamaService.isValidJsonResponse(ollamaResponse)) {
                        System.err.println("大模型返回格式无效，使用备用方案");
                        gradingResult = getFallbackGradingResult(request.getUserAnswer(), question.getP_answer(), maxScore, questionType);
                    } else {
                        gradingResult = ollamaService.parseGradingResult(ollamaResponse);
                    }
                } catch (Exception e) {
                    System.err.println("大模型批阅失败，使用备用方案: " + e.getMessage());
                    gradingResult = getFallbackGradingResult(request.getUserAnswer(), question.getP_answer(), maxScore, questionType);
                }
            } else {
                gradingResult = new GradingResult(false, 0, "未知题目类型");
            }

            System.out.println("批阅完成: 正确=" + gradingResult.isCorrect() + ", 得分=" + gradingResult.getScore());
            return new ResponseEntity<>(gradingResult, HttpStatus.OK);

        } catch (Exception e) {
            System.err.println("单个题目批阅异常: " + e.getMessage());
            e.printStackTrace();
            return new ResponseEntity<>(new GradingResult(false, 0, "批阅失败: " + e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 根据题目类型获取满分（这里使用默认值，可以根据需要调整）
     */
    private int getMaxScoreByType(String questionType) {
        switch (questionType) {
            case "单选": return 1;
            case "多选": return 1;
            case "判断": return 1;
            case "填空": return 5;
            case "简答": return 5;
            default: return 0;
        }
    }

    /**
     * 判断选择题和判断题答案是否正确
     */
    private boolean isAnswerCorrect(String userAnswer, String correctAnswer, String questionType) {
        if (userAnswer == null || correctAnswer == null) return false;

        if ("多选".equals(questionType)) {
            // 多选题：答案顺序无关，内容相同即可
            Set<String> userAnswers = new HashSet<>(Arrays.asList(userAnswer.split(",")));
            Set<String> correctAnswers = new HashSet<>(Arrays.asList(correctAnswer.split(",")));
            return userAnswers.equals(correctAnswers);
        } else {
            // 单选题和判断题：直接比较
            return userAnswer.trim().equalsIgnoreCase(correctAnswer.trim());
        }
    }

    /**
     * 判断填空题答案是否正确（宽松匹配）
     */
    private boolean isFillInBlankCorrect(String userAnswer, String correctAnswer) {
        if (userAnswer == null || correctAnswer == null) return false;

        // 去除空格和标点符号进行宽松匹配
        String cleanUser = userAnswer.replaceAll("[\\s\\p{P}]", "").toLowerCase();
        String cleanCorrect = correctAnswer.replaceAll("[\\s\\p{P}]", "").toLowerCase();

        return cleanUser.contains(cleanCorrect) || cleanCorrect.contains(cleanUser);
    }

    /**
     * 更新排名
     */
    private void updateRanking(QuestionRecord record, int totalScore) {
        Score_Rank score_rank = new Score_Rank();
        score_rank.setSr_subject(record.getP_subject());
        score_rank.setSr_use_time(BaseFunction.calcDuration(record.getQr_start_time(), record.getQr_submit_time()));
        score_rank.setSr_score(totalScore);
        score_rank.setSr_start_time(record.getQr_start_time());
        score_rank.setSr_uid(record.getU_id());

        scoreRankMapper.insert(score_rank);
    }

    /**
     * 批阅结果封装类
     */


    /**
     * 根据题目类型获取本题满分
     */
    private int getScoreByType(QuestionRecord record, String type) {
        switch (type) {
            case "单选": return record.getQr_single_score();
            case "多选": return record.getQr_multiple_score();
            case "判断": return record.getQr_judge_score();
            case "填空": return record.getQr_blank_score(); // 假设填空和简答共用分数
            case "简答": return record.getQr_short_score();
            default: return 0;
            /*2025年8月29日11点02分
            * 我去，真没谁了，在考试开始的时候需要写入数据库，考试记录，其中填空题分数的脚本没写，导致填空题是默认的值，默认居然还是0分，
            * 我当时就想默认0分咋大模型还能当1分来分析呢？没想到问题出在这里，误打误撞，当初测试的时候由于没来得及写数据库，就拿简答题的分值来
            * 作为填空题的分值了，这里有注释，现在，问题终于找到了。
            *
            * */
        }
    }




    //由于前端不稳定，因此把交卷统计分数的功能也交给后端，
    //前端提交考试ID，后端需要获取此ID下的所有题目，遍历后计算结果，顺便把排行也计算出来
    //然后返回后端的信息为[考试分数]，[考试用时]，[排名]
//    @GetMapping("/submitExam")
//    public ResponseEntity<List<String>> submitExam(@RequestParam Integer qr_id,@RequestParam Integer u_id){
//        if (Objects.equals(qr_id,"")||Objects.equals(qr_id,null)){
//            return new ResponseEntity<>(null,HttpStatus.FORBIDDEN);
//        }else {
//            QuestionRecordItem userRecordItem = new QuestionRecordItem();
//            userRecordItem.setQr_id(qr_id);
//            userRecordItem.setU_id(u_id);
//            QuestionRecord temp = new QuestionRecord();
//            temp.setU_id(u_id);
//            temp.setQr_id(qr_id);
//            QuestionRecord userRecord = practiceQuestionService.getUserRecordByQrIDAndUid(temp);
//
//            userRecord.setQr_submit_time(BaseFunction.getNowTimeNormal());
//            userRecord.setQr_status(0);
//
//            //把考试ID所对应的所有题目列出来
//            List<QuestionRecordItem> questionRecordItemList = practiceQuestionService.getUserRecordItem(userRecordItem);
//
//
//            //开始遍历并计算结果是否正确
//            int right=0,error=0,user_score=0;
//            for(QuestionRecordItem item:questionRecordItemList){
//                //由于每次用户选择后已经把分值和正确答案提交给数据库了，也就是现在只需要统计总分和正确的数量即可
//                if(Objects.equals(item.getQri_is_correct(),1)){
//                    //等于1则代表题目正确
//                    right++;
//                    user_score+=item.getQri_get_score();
//                }else {
//                    error++;
//                }
////                if(Objects.equals(item.getQ_answer(),item.getQri_user_answer())){
////                    //如果答案正确，那么判断这道题的类型是单选、多选、判断、还是简答、并加上相应的分值
////                    if(Objects.equals(practiceQuestionService.getQuestionByID(item.getP_id()).getP_type(),"单选")){
////                        user_score+=questionRecord.getQr_single_score();
////                        item.setQri_get_score(questionRecord.getQr_single_score());
////                    } else if (Objects.equals(practiceQuestionService.getQuestionByID(item.getP_id()).getP_type(),"多选")) {
////                        user_score+=questionRecord.getQr_multiple_score();
////                        item.setQri_get_score(questionRecord.getQr_multiple_score());
////                    } else if (Objects.equals(practiceQuestionService.getQuestionByID(item.getP_id()).getP_type(),"判断")) {
////                        user_score+=questionRecord.getQr_judge_score();
////                        item.setQri_get_score(questionRecord.getQr_judge_score());
////                    } else if (Objects.equals(practiceQuestionService.getQuestionByID(item.getP_id()).getP_type(),"简答")) {
////                        user_score+=questionRecord.getQr_short_score();
////                        item.setQri_get_score(questionRecord.getQr_short_score());
////                    }
////                    item.setQri_is_correct(1);
////                    right++;
////                    //并且更新Item词条告知此题结果
////
////                }else {
////                    error++;
////                }
//            }
//            //遍历结束后拿到了正确数量，错误数量，和分数，
//            //更新考试记录
//            userRecord.setQr_user_score(user_score);
//            userRecord.setQr_right_count(right);
//            userRecord.setQr_error_count(error);
//            practiceQuestionService.updateRecord(userRecord);
//            //现在获取排名
//            //科目
//            Score_Rank score_rank = new Score_Rank();
//            score_rank.setSr_subject(userRecord.getP_subject());
//
//            score_rank.setSr_use_time(BaseFunction.calcDuration(userRecord.getQr_start_time(),userRecord.getQr_submit_time()));
//
//
//            score_rank.setSr_score(user_score);
//            score_rank.setSr_start_time(userRecord.getQr_start_time());
//            score_rank.setSr_uid(userRecord.getU_id());
//            scoreRankMapper.insert(score_rank);
//
//            score_rank.setSr_id(scoreRankMapper.getLastInsertId());
//            Integer rank = scoreRankMapper.getRank(score_rank);
//            List<String> resultList = new ArrayList<>();
//
//            //返回结果：分数，总分,用时，排行
//
//            resultList.add(String.valueOf(user_score));
//            resultList.add(String.valueOf(userRecord.getQr_total_score()));
//            resultList.add(score_rank.getSr_use_time());
//            resultList.add(String.valueOf(rank));
//            return new ResponseEntity<>(resultList, HttpStatus.OK);
//        }
//    }
//    private void gradeExam(QuestionRecord record, List<QuestionRecordItem> items) {
//        for (QuestionRecordItem item : items) {
//            PracticeQuestion question = practiceQuestionService.getQuestionByID(item.getP_id());
//            if (!"简答".equals(question.getP_type())) {
//                continue; // 仅批阅简答题
//            }
//
//            String ollamaResponse = ollamaService.gradeAnswer(
//                    item.getQri_user_answer(),
//                    question.getP_answer(),
//                    question.getP_type(),
//                    getScoreByType(record, question.getP_type())
//            );
//
//            // 解析Ollama返回的JSON
//            try {
//                Map<String, Object> result = new ObjectMapper().readValue(ollamaResponse, Map.class);
//                boolean isCorrect = (Boolean) result.get("isCorrect");
//                int score = (Integer) result.get("score");
//                String comment = (String) result.get("comment");
//
//                item.setQri_is_correct(isCorrect ? 1 : 0);
//                item.setQri_get_score(score);
//                item.setQri_comments(comment);
//
//                practiceQuestionService.updateRecordItem(item);
//            } catch (Exception e) {
//                item.setQri_comments("批阅失败: " + e.getMessage());
//                practiceQuestionService.updateRecordItem(item);
//            }
//        }
//
//        // 标记本场考试已批阅完成
//        record.setQr_is_analyzed(1);
//        practiceQuestionService.updateRecord(record);
//    }
//
//    /**
//     * 根据题目类型获取本题满分
//     */
//    private int getScoreByType(QuestionRecord record, String type) {
//        switch (type) {
//            case "单选": return record.getQr_single_score();
//            case "多选": return record.getQr_multiple_score();
//            case "判断": return record.getQr_judge_score();
//            case "简答": return record.getQr_short_score();
//            default: return 0;
//        }
//    }


    //把总分上传，然后返回整型排行结果
    //batchExplainQuestions

    /**
     * 启动批量题目解析
     */
    @GetMapping("/startBatchExplanation")
    public ResponseEntity<ResultNew> startBatchExplanation(@RequestParam String subject) {
        System.out.println(subject);
        try {
            // 获取需要解析的题目列表
            List<PracticeQuestion> questions = practiceQuestionService.getQuestionsWithoutExplanation(subject);

            if (questions.isEmpty()) {
                return new ResponseEntity<>(ResultNew.success("没有需要解析的题目"), HttpStatus.OK);
            }

            // 异步执行批量解析
            CompletableFuture.runAsync(() -> {
                ollamaService.processBatchExplanation(questions);
            });

            return new ResponseEntity<>(
                    ResultNew.success("开始解析 " + questions.size() + " 道题目，请稍后查看结果"),
                    HttpStatus.ACCEPTED
            );
        } catch (Exception e) {
            return new ResponseEntity<>(
                    ResultNew.failure("启动解析失败: " + e.getMessage()),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }


    @PostMapping("/addScore")
    public ResponseEntity<Integer> addScore(@RequestBody Score_Rank scoreRank)
    {
        scoreRank.setSr_start_time(BaseFunction.getNowTimeNormal());
        scoreRankMapper.insert(scoreRank);

        scoreRank.setSr_id(scoreRankMapper.getLastInsertId());
        Integer rank = scoreRankMapper.getRank(scoreRank);
        return new ResponseEntity<>(rank, HttpStatus.OK);
    }
    //获取排行榜接口，是某科目的所有排行信息
    @GetMapping("/listAll")
    public ResponseEntity<List<Score_Rank>> listRank(@RequestParam String sr_subject){
        Score_Rank scoreRank = new Score_Rank();
        scoreRank.setSr_subject(sr_subject);
        List<Score_Rank> scoreRankList = scoreRankMapper.listAll(scoreRank);
        return new ResponseEntity<>(scoreRankList, HttpStatus.OK);
    }


    //准备考试
    @PostMapping("/listQuestionRandomAndSimulatePro")
    public ResponseEntity<SimulationResponse> listQuestionRandomAndSimulatePro(@RequestBody SimulationEntity simulationEntity){

        List<PracticeQuestion> list = new ArrayList<>();
        if(simulationEntity.isSingle()){
            list.addAll(practiceQuestionService.getSingleQuestionWithLimit(simulationEntity));
        }
        if (simulationEntity.isMultiple()) {
            list.addAll(practiceQuestionService.getMultipleQuestionWithLimit(simulationEntity));
        }
        if (simulationEntity.isJudge()){
            list.addAll(practiceQuestionService.getJudgeQuestionWithLimit(simulationEntity));
        }
        if(simulationEntity.isBlank()){
            list.addAll(practiceQuestionService.getBlankQuestionWithLimit(simulationEntity));
        }
        if(simulationEntity.isShortAnswer()) {
            list.addAll(practiceQuestionService.getShortAnswerQuestionWithLimit(simulationEntity));
        }

        //将本次考试记录到record记录表中，并获取记录id，然后将所有获取的题目list插入到record_item表中
        //循环遍历列表
        QuestionRecord questionRecord = new QuestionRecord();
        questionRecord.setU_id(simulationEntity.getU_id());

        questionRecord.setQr_start_time(BaseFunction.getNowTimeNormal());

        questionRecord.setQr_end_time(simulationEntity.getEndTime());

        questionRecord.setQr_submit_time(simulationEntity.getEndTime());//设置用户交卷时间，默认为结束时间
        questionRecord.setQr_user_score(0);
        questionRecord.setQr_right_count(0);
        questionRecord.setQr_error_count(0);
        questionRecord.setQr_total_score(simulationEntity.getTotal_score());
        questionRecord.setP_subject(simulationEntity.getP_subjects());
        questionRecord.setQr_status(1);//1代表正在考试中，0代表考试结束，第一次创建都默认，认为考试中

        questionRecord.setQr_single_score(simulationEntity.getSingleScore());
        questionRecord.setQr_multiple_score(simulationEntity.getMultipleScore());
        questionRecord.setQr_judge_score(simulationEntity.getJudgeScore());
        questionRecord.setQr_short_score(simulationEntity.getShortAnswerScore());
        questionRecord.setQr_blank_score(simulationEntity.getBlankScore());

        practiceQuestionService.insertRecord(questionRecord);
        Integer recordId = practiceQuestionService.getLastInsertId();

        //原本只需要返回列表即可，但现在需要多返回一个recordID
        SimulationResponse simulationResponse = new SimulationResponse();
        //simulationResponse.setQuestions(list);
        simulationResponse.setRecordId(recordId);

        for (PracticeQuestion item:list){
            QuestionRecordItem questionRecordItem = new QuestionRecordItem();
            questionRecordItem.setU_id(simulationEntity.getU_id());
            questionRecordItem.setP_id(item.getP_id());
            questionRecordItem.setQr_id(recordId);
            questionRecordItem.setQ_answer(item.getP_answer());
            questionRecordItem.setQri_user_answer("");
            questionRecordItem.setQri_is_correct(0);
            questionRecordItem.setQri_get_score(0);

            practiceQuestionService.insertRecordItem(questionRecordItem);
        }

        return new ResponseEntity<>(simulationResponse, HttpStatus.OK);
    }


    //这里返回用户每次滚动获得的题目信息
    @GetMapping("/listSimulateItem")
    public CommentPageBean<QuestionRecordItem> listSimulateItem(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam Integer qr_id,
            @RequestParam Integer u_id,
            @RequestParam boolean only_incorrect
    ){
        //System.out.println(only_incorrect);
        QuestionRecordItem questionRecordItem = new QuestionRecordItem();
        questionRecordItem.setU_id(u_id);
        questionRecordItem.setQr_id(qr_id);
        return practiceQuestionService.listSimulateItem(pageNum,pageSize,questionRecordItem,only_incorrect);
    }


    @PostMapping("/updateUserRecordItem")
    public void insertUserRecordItem(@RequestBody QuestionRecordItem questionRecordItem){
        //需要记录id，题目id，用户id，正确答案，用户答案，是否正确，得分
        practiceQuestionService.updateRecordItem(questionRecordItem);
    }
    @PostMapping("/updateRecord")
    public void updateRecord(@RequestBody QuestionRecord questionRecord){
//        System.out.println(questionRecord.getQr_id());
//        System.out.println(questionRecord.getU_id());
//        System.out.println(questionRecord.getQr_status());

        practiceQuestionService.updateRecord(questionRecord);
    }

    @GetMapping("/getUserRecord")
    public ResponseEntity<List<QuestionRecord>> getUserRecord(@RequestParam Integer u_id){
        if(!Objects.equals(u_id,null)){
            List<QuestionRecord> list = practiceQuestionService.getUserRecord(u_id);
            return new ResponseEntity<>(list, HttpStatus.OK);
        }else {
            return new ResponseEntity<>(null, HttpStatus.FORBIDDEN);
        }

    }
    @PostMapping("/getUserRecordItem")
    public ResponseEntity<List<QuestionRecordItem>> getUserRecordItem(@RequestBody QuestionRecordItem questionRecordItem){
        if(!Objects.equals(questionRecordItem.getQr_id(),null)&&!(Objects.equals(questionRecordItem.getU_id(),null))){
            List<QuestionRecordItem> questionRecordItems = practiceQuestionService.getUserRecordItem(questionRecordItem);
            return new ResponseEntity<>(questionRecordItems, HttpStatus.OK);
        }else {
            return new ResponseEntity<>(null, HttpStatus.FORBIDDEN);
        }
    }
    @GetMapping("/getQuestionByID")
    public ResponseEntity<PracticeQuestion> getQuestionByID(@RequestParam Integer p_id){
        return new ResponseEntity<>(practiceQuestionService.getQuestionByID(p_id), HttpStatus.OK);
    }
    @GetMapping("/questionList")
    public CommentPageBean<PracticeQuestion> questionList(@RequestParam Integer pageNum,
                                                          @RequestParam Integer pageSize,
                                                          @RequestParam String p_subjects,
                                                          @RequestParam boolean random,
                                                          @RequestParam(required = false) String p_question){
        return practiceQuestionService.selectPracticeQuestion(pageNum,pageSize,p_subjects,random,p_question);
    }
    @GetMapping("/collectQuestionList")
    public CommentPageBean<PracticeQuestion> collectQuestionList(@RequestParam Integer uid,
                                                                 @RequestParam Integer pageNum,
                                                                 @RequestParam Integer pageSize,
                                                                 @RequestParam(required = false) String p_subjects,
                                                                 @RequestParam(required = false) String p_question) {
        return practiceQuestionService.selectCollectedPracticeQuestion(uid, pageNum, pageSize, p_subjects, p_question);
    }


    @PostMapping("/collectQuestion")
    public ResultNew collectQuestion(@RequestParam Integer uid, @RequestParam Integer pid) {
        if (uid == null || pid == null) {
            return ResultNew.failure("用户ID或题目ID不能为空");
        }
        boolean collected = practiceQuestionService.checkCollected(uid, pid);
        if(collected){
            return ResultNew.failure("已经收藏过了！，不用再收藏啦");
        }else {
        boolean success = practiceQuestionService.collectQuestion(uid, pid);
        return success ? ResultNew.success("收藏成功") : ResultNew.failure("题目收藏失败");
        }
    }
    @PostMapping("/uncollectQuestion")
    public ResultNew uncollectQuestion(@RequestParam Integer uid, @RequestParam Integer pid) {
        if (uid == null || pid == null) {
            return ResultNew.failure("用户ID或题目ID不能为空");
        }

        boolean success = practiceQuestionService.uncollectQuestion(uid, pid);
        return success ? ResultNew.success("取消收藏成功") : ResultNew.failure("取消收藏失败");
    }
    @GetMapping("/collect/checkQuestion")
    public ResultNew checkCollect(@RequestParam Integer uid, @RequestParam Integer pid) {
        if (uid == null || pid == null) {
            return ResultNew.failure("用户ID或题目ID不能为空");
        }

        boolean collected = practiceQuestionService.checkCollected(uid, pid);
        //System.out.println("检查结果:uid="+uid+" pid="+pid+" "+collected);
        return ResultNew.success(String.valueOf(collected));
    }




    @GetMapping("/listSubjects/")
    public ResponseEntity<List<String>> listSubjects(@RequestParam String p_subjects){
        List<String> list = practiceQuestionService.listSubjects(p_subjects);
        return new ResponseEntity<>(list,HttpStatus.OK);
    }


//    @RequestMapping("/user")
//    public String user(){
//            return "UserInformation";
//    }
//
//    @PostMapping("/user/get/")
//    @ResponseBody
//    public Users getUserInfo(@RequestBody Users users){
//        try{
//            int status = usersMapper.getStatusByUid(users.getUid());
//            if (status > 0){
//                String userPassword = usersMapper.getPasswordByUid(users.getUid());
//                if (Objects.equals(users.getPassword(), userPassword)){
//                    users = usersMapper.getInfoByUid(users.getUid());
//                    users.setPassword("这里看不到密码的");
//                    usersMapper.updateStatusByUid(users.getUid());
//                    return users;
//                } else {
//                    usersMapper.loginError(users.getUid());
//                    users.setPassword("这里看不到密码的");
//                    users.setStatus(0);
//
//                    users.setResume("帐号或密码错误，还有"+status+"次尝试机会！");
//                    return users;
//
//                }
//            } else {
//                users.setResume("帐号已被禁用，请联系管理员！");
//                return users;
//            }
//        }catch (Exception e){
//            users.setStatus(0);
//            users.setResume("帐号已被禁用，请联系管理员！");
//            return users;
//        }
//
//
//    }
//
//    @PostMapping("/user/update/")
//    @ResponseBody
//    public Users updateUsers(@RequestBody Users users){
//        if (users.getStatus()==1){
//            String relPass = usersMapper.getPasswordByUid(users.getUid());
//            if (Objects.equals(users.getPassword(), relPass)){
//                usersMapper.changeLogoByUser(users);
//                users.setStatus(1);
//                users.setResume("头像更新成功！");
//
//                return users;
//            } else {
//                users.setStatus(0);
//                users.setResume("验证失败，无法更新头像！");
//                return users;
//            }
//            //如果状态等于1,那么是更新Logo图片地址
//
//        }else {
//            users.setStatus(0);
//            users.setResume("头像更新失败！");
//            return users;
//        }
//    }
}
