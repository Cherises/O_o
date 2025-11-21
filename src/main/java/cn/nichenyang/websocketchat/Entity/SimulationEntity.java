package cn.nichenyang.websocketchat.Entity;

import lombok.Data;

@Data
public class SimulationEntity {
    String p_subjects;  //科目

    Integer u_id;      //用户id
    Integer total_score; //本次考试总分

    boolean single;     //是否有单选题
    boolean multiple;   //是否有多选题
    boolean judge;      //是否有判断题
    boolean shortAnswer;    //是否有简答题
    boolean blank;      //是否有填空题

    Integer singleNumber;   //单选题数量
    Integer multipleNumber; //多选题数量
    Integer judgeNumber;    //判断题数量
    Integer shortAnswerNumber;  //简答题数量
    Integer blankNumber;

    String endTime; //考试结束时间

    Integer singleScore;    //单选分值
    Integer multipleScore;  //多选分值
    Integer judgeScore;     //判断分值
    Integer shortAnswerScore;   //简答分值
    Integer blankScore;
}
