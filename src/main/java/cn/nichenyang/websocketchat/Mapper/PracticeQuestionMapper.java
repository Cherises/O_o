package cn.nichenyang.websocketchat.Mapper;

import cn.nichenyang.websocketchat.Entity.PracticeQuestion;
import cn.nichenyang.websocketchat.Entity.QuestionRecord;
import cn.nichenyang.websocketchat.Entity.QuestionRecordItem;
import cn.nichenyang.websocketchat.Entity.SimulationEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PracticeQuestionMapper {
    void insertPracticeQuestion(PracticeQuestion practiceQuestion);
    List<PracticeQuestion> listPracticeQuestion(PracticeQuestion practiceQuestion);

    List<PracticeQuestion> listCollectedPracticeQuestion(@Param("uid") Integer uid, @Param("practiceQuestion") PracticeQuestion practiceQuestion);
    int insertCollect(@Param("uid") Integer uid, @Param("pid") Integer pid);
    int deleteCollect(@Param("uid") Integer uid, @Param("pid") Integer pid);
    Integer checkCollected(@Param("uid") Integer uid, @Param("pid") Integer pid);


    List<PracticeQuestion> listPracticeQuestionRandom(PracticeQuestion practiceQuestion);

    List<String> listSubjects(String p_subjects);

    List<PracticeQuestion> listQuestionRandomAndSimulate(PracticeQuestion practiceQuestion);

    //通过p_id获取题目
    PracticeQuestion getQuestionByID(Integer p_id);
    //通过p_id更新题目
    void updateQuestionByID(PracticeQuestion practiceQuestion);
    //通过p_id删除题目
    void deleteQuestionByID(Integer p_id);

    // 获取单选题数量
    int getSubjectsSingleNumber(PracticeQuestion practiceQuestion);

    // 获取多选题数量
    int getSubjectsMultipleNumber(PracticeQuestion practiceQuestion);

    // 获取判断题数量
    int getSubjectsTrueFalseNumber(PracticeQuestion practiceQuestion);

    // 获取简答题数量
    int getSubjectsShortAnswerNumber(PracticeQuestion practiceQuestion);

    //获取填空题数量
    int getSubjectsBlankAnswerNumber(PracticeQuestion practiceQuestion);

    List<PracticeQuestion> getSingleQuestionWithLimit(SimulationEntity simulationEntity);
    List<PracticeQuestion> getMultipleQuestionWithLimit(SimulationEntity simulationEntity);
    List<PracticeQuestion> getJudgeQuestionWithLimit(SimulationEntity simulationEntity);
    List<PracticeQuestion> getShortAnswerQuestionWithLimit(SimulationEntity simulationEntity);
    List<PracticeQuestion> getBlankQuestionWithLimit(SimulationEntity simulationEntity);


    //获取最近插入的记录id
    int getLastInsertId();

    //插入用户模拟考试记录
    void insertRecord(QuestionRecord questionRecord);
    //更新用户模拟考试记录，是在用户考试结束后接收的，用于更新用户得分，错题数和正确数
    void updateRecord(QuestionRecord questionRecord);

    void insertRecordItem(QuestionRecordItem questionRecordItem);
    void updateRecordItem(QuestionRecordItem questionRecordItem);

    List<QuestionRecord> getUserRecord(int u_id);

    QuestionRecord getUserRecordByQrIDAndUid(QuestionRecord questionRecord);
    List<QuestionRecordItem> getUserRecordItem(QuestionRecordItem questionRecordItem);
    List<QuestionRecordItem> getUserRecordItemForIncorrect(QuestionRecordItem questionRecordItem);

    //获取没有解析的题目列表
    List<PracticeQuestion> getQuestionsWithoutExplanation(String subject);
    boolean updateQuestionExplanation(PracticeQuestion practiceQuestion);

}
