package cn.nichenyang.websocketchat.Entity;

import lombok.Data;

import java.util.List;

@Data
public class SimulationResponse {
    private List<PracticeQuestion> questions;
    private Integer recordId;
}
