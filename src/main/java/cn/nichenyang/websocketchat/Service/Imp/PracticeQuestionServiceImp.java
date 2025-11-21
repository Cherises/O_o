package cn.nichenyang.websocketchat.Service.Imp;

import cn.nichenyang.websocketchat.Entity.*;
import cn.nichenyang.websocketchat.Mapper.PracticeQuestionMapper;
import cn.nichenyang.websocketchat.Service.PracticeQuestionService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PracticeQuestionServiceImp implements PracticeQuestionService {
    @Autowired
    PracticeQuestionMapper practiceQuestionMapper;


    @Override
    public void insertPracticeQuestion(PracticeQuestion practiceQuestion) {
        practiceQuestionMapper.insertPracticeQuestion(practiceQuestion);
    }

    @Override
    public CommentPageBean<PracticeQuestion> selectPracticeQuestion(Integer pageNum,
                                                                    Integer pageSize,
                                                                    String p_subjects,
                                                                    boolean random,
                                                                    String p_question) {
        PracticeQuestion practiceQuestion = new PracticeQuestion();
        practiceQuestion.setP_subjects(p_subjects);
        practiceQuestion.setP_question(p_question);
        CommentPageBean<PracticeQuestion> practiceQuestionBean = new CommentPageBean<>();
        PageHelper.startPage(pageNum, pageSize);
        List<PracticeQuestion> practiceQuestionList =
                random?practiceQuestionMapper.listPracticeQuestionRandom(practiceQuestion)
                        :practiceQuestionMapper.listPracticeQuestion(practiceQuestion);
        Page<PracticeQuestion> page = (Page<PracticeQuestion>) practiceQuestionList;
        practiceQuestionBean.setItems(page.getResult());
        practiceQuestionBean.setTotal(page.getTotal());
        return practiceQuestionBean;
    }
    @Override
    public CommentPageBean<PracticeQuestion> selectCollectedPracticeQuestion(Integer uid,
                                                                             Integer pageNum,
                                                                             Integer pageSize,
                                                                             String p_subjects,
                                                                             String p_question) {
        PracticeQuestion practiceQuestion = new PracticeQuestion();
        practiceQuestion.setP_subjects(p_subjects);
        practiceQuestion.setP_question(p_question);

        CommentPageBean<PracticeQuestion> practiceQuestionBean = new CommentPageBean<>();
        PageHelper.startPage(pageNum, pageSize);
        List<PracticeQuestion> collectedList = practiceQuestionMapper.listCollectedPracticeQuestion(uid, practiceQuestion);
        Page<PracticeQuestion> page = (Page<PracticeQuestion>) collectedList;
        practiceQuestionBean.setItems(page.getResult());
        practiceQuestionBean.setTotal(page.getTotal());

        return practiceQuestionBean;
    }
    @Override
    public boolean collectQuestion(Integer uid, Integer pid) {
        // 判断是否已存在
        Integer count = practiceQuestionMapper.checkCollected(uid, pid);
        if (count != null && count > 0) {
            return false; // 已收藏
        }
        return practiceQuestionMapper.insertCollect(uid, pid) > 0;
    }

    @Override
    public boolean uncollectQuestion(Integer uid, Integer pid) {
        return practiceQuestionMapper.deleteCollect(uid, pid) > 0;
    }

    @Override
    public boolean checkCollected(Integer uid, Integer pid) {
        return practiceQuestionMapper.checkCollected(uid, pid) > 0;
    }

    @Override
    public List<String> listSubjects(String p_subjects) {
        return practiceQuestionMapper.listSubjects(p_subjects);
    }

    @Override
    public List<PracticeQuestion> listQuestionRandomAndSimulate(PracticeQuestion practiceQuestion) {
        return practiceQuestionMapper.listQuestionRandomAndSimulate(practiceQuestion);
    }

    @Override
    public List<Integer> getSubjectsPerTypeNumber(PracticeQuestion practiceQuestion) {
        int singleChoiceCount = practiceQuestionMapper.getSubjectsSingleNumber(practiceQuestion);
        int multipleChoiceCount = practiceQuestionMapper.getSubjectsMultipleNumber(practiceQuestion);
        int trueFalseCount = practiceQuestionMapper.getSubjectsTrueFalseNumber(practiceQuestion);
        int shortAnswerCount = practiceQuestionMapper.getSubjectsShortAnswerNumber(practiceQuestion);
        int blankCount = practiceQuestionMapper.getSubjectsBlankAnswerNumber(practiceQuestion);

        // 将结果封装到一个 List<Integer> 中
        List<Integer> result = new ArrayList<>();
        result.add(singleChoiceCount);
        result.add(multipleChoiceCount);
        result.add(trueFalseCount);
        result.add(shortAnswerCount);
        result.add(blankCount);

        return result;
    }

    @Override
    public PracticeQuestion getQuestionByID(Integer p_id) {
        return practiceQuestionMapper.getQuestionByID(p_id);
    }

    @Override
        public void updateQuestionByID(PracticeQuestion practiceQuestion) {
        practiceQuestionMapper.updateQuestionByID(practiceQuestion);
    }

    @Override
    public void deleteQuestionByID(Integer p_id) {
        practiceQuestionMapper.deleteQuestionByID(p_id);
    }

    @Override
    public List<PracticeQuestion> getSingleQuestionWithLimit(SimulationEntity simulationEntity) {
        return practiceQuestionMapper.getSingleQuestionWithLimit(simulationEntity);
    }

    @Override
    public List<PracticeQuestion> getMultipleQuestionWithLimit(SimulationEntity simulationEntity) {
        return practiceQuestionMapper.getMultipleQuestionWithLimit(simulationEntity);
    }

    @Override
    public List<PracticeQuestion> getJudgeQuestionWithLimit(SimulationEntity simulationEntity) {
        return practiceQuestionMapper.getJudgeQuestionWithLimit(simulationEntity);
    }

    @Override
    public List<PracticeQuestion> getShortAnswerQuestionWithLimit(SimulationEntity simulationEntity) {
        return practiceQuestionMapper.getShortAnswerQuestionWithLimit(simulationEntity);
    }

    @Override
    public List<PracticeQuestion> getBlankQuestionWithLimit(SimulationEntity simulationEntity) {
        return practiceQuestionMapper.getBlankQuestionWithLimit(simulationEntity);
    }

    @Override
    public int getLastInsertId() {
        return practiceQuestionMapper.getLastInsertId();
    }

    @Override
    public void insertRecord(QuestionRecord questionRecord) {
        practiceQuestionMapper.insertRecord(questionRecord);
    }

    @Override
    public void insertRecordItem(QuestionRecordItem questionRecordItem) {
        practiceQuestionMapper.insertRecordItem(questionRecordItem);
    }

    @Override
    public void updateRecordItem(QuestionRecordItem questionRecordItem) {
        practiceQuestionMapper.updateRecordItem(questionRecordItem);
    }

    @Override
    public void updateRecord(QuestionRecord questionRecord) {
        practiceQuestionMapper.updateRecord(questionRecord);
    }

    @Override
    public List<QuestionRecord> getUserRecord(int u_id) {
        return practiceQuestionMapper.getUserRecord(u_id);
    }

    @Override
    public List<QuestionRecordItem> getUserRecordItem(QuestionRecordItem questionRecordItem) {
        return practiceQuestionMapper.getUserRecordItem(questionRecordItem);
    }

    @Override
    public QuestionRecord getUserRecordByQrIDAndUid(QuestionRecord questionRecord) {
        return practiceQuestionMapper.getUserRecordByQrIDAndUid(questionRecord);
    }

    @Override
    public CommentPageBean<QuestionRecordItem> listSimulateItem(Integer pageNum,
                                                                Integer pageSize,
                                                                QuestionRecordItem questionRecordItem,
                                                                boolean only_incorrect) {
        CommentPageBean<QuestionRecordItem> questionRecordItemCommentPageBean = new CommentPageBean<>();
        PageHelper.startPage(pageNum, pageSize);
        List<QuestionRecordItem> questionRecordItems =
                (only_incorrect)?practiceQuestionMapper.getUserRecordItemForIncorrect(questionRecordItem)
                        :practiceQuestionMapper.getUserRecordItem(questionRecordItem);
        Page<QuestionRecordItem> questionRecordItemPage = (Page<QuestionRecordItem>) questionRecordItems;
        questionRecordItemCommentPageBean.setItems(questionRecordItemPage.getResult());
        questionRecordItemCommentPageBean.setTotal(questionRecordItemPage.getTotal());
        return questionRecordItemCommentPageBean;
    }

    @Override
    public List<PracticeQuestion> getQuestionsWithoutExplanation(String subject) {
        return practiceQuestionMapper.getQuestionsWithoutExplanation(subject);
    }

    @Override
    public boolean updateQuestionExplanation(PracticeQuestion practiceQuestion) {
        return practiceQuestionMapper.updateQuestionExplanation(practiceQuestion);
    }


}
