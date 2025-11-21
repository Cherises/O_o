package cn.nichenyang.websocketchat.Mapper;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StatisticMapper {
    //获取活跃用户总数
    int getActiveUsers();

    //活跃用户总数+1
    void plusActiveUsers();

    //获取留言总数
    int getCommentCount();

    //获取文章总数
    int getArticleCount();

    //获取笔记总数
    int getNoteCount();

    //获取题库总数
    int getQuestionCount();

}
