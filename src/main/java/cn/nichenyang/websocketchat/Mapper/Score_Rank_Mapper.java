package cn.nichenyang.websocketchat.Mapper;

import cn.nichenyang.websocketchat.Entity.Score_Rank;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface Score_Rank_Mapper {
    Integer insert(Score_Rank score_rank);
    List<Score_Rank> listAll(Score_Rank score_rank);
    Integer getRank(Score_Rank score_rank);
    Long getLastInsertId();
}
