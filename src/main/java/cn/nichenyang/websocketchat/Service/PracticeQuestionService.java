package cn.nichenyang.websocketchat.Service;

import cn.nichenyang.websocketchat.Entity.*;

import java.util.List;

public interface PracticeQuestionService {
    void insertPracticeQuestion(PracticeQuestion practiceQuestion);

    CommentPageBean<PracticeQuestion> selectPracticeQuestion(Integer pageNum,
                                                             Integer pageSize,
                                                             String p_subjects,
                                                             boolean random,
                                                             String p_question);
    CommentPageBean<PracticeQuestion> selectCollectedPracticeQuestion(Integer uid,
                                                                      Integer pageNum,
                                                                      Integer pageSize,
                                                                      String p_subjects,
                                                                      String p_question);
    boolean collectQuestion(Integer uid, Integer pid);
    boolean uncollectQuestion(Integer uid, Integer pid);
    boolean checkCollected(Integer uid, Integer pid);

    List<String> listSubjects(String p_subjects);
    List<PracticeQuestion> listQuestionRandomAndSimulate(PracticeQuestion practiceQuestion);

    List<Integer> getSubjectsPerTypeNumber(PracticeQuestion practiceQuestion);

    PracticeQuestion getQuestionByID(Integer p_id);
    void updateQuestionByID(PracticeQuestion practiceQuestion);
    void deleteQuestionByID(Integer p_id);
    List<PracticeQuestion> getSingleQuestionWithLimit(SimulationEntity simulationEntity);
    List<PracticeQuestion> getMultipleQuestionWithLimit(SimulationEntity simulationEntity);
    List<PracticeQuestion> getJudgeQuestionWithLimit(SimulationEntity simulationEntity);
    List<PracticeQuestion> getShortAnswerQuestionWithLimit(SimulationEntity simulationEntity);
    List<PracticeQuestion> getBlankQuestionWithLimit(SimulationEntity simulationEntity);



    int getLastInsertId();

    //插入用户模拟考试记录
    void insertRecord(QuestionRecord questionRecord);

    void insertRecordItem(QuestionRecordItem questionRecordItem);
    void updateRecordItem(QuestionRecordItem questionRecordItem);

    void updateRecord(QuestionRecord questionRecord);

    List<QuestionRecord> getUserRecord(int u_id);

    List<QuestionRecordItem> getUserRecordItem(QuestionRecordItem questionRecordItem);
    QuestionRecord getUserRecordByQrIDAndUid(QuestionRecord questionRecord);

    CommentPageBean<QuestionRecordItem> listSimulateItem(Integer pageNum,Integer pageSize,QuestionRecordItem questionRecordItem,boolean only_incorrect);

    //获取没有解析的题目列表
    List<PracticeQuestion> getQuestionsWithoutExplanation(String subject);
    //添加解析
    boolean updateQuestionExplanation(PracticeQuestion practiceQuestion);

}
