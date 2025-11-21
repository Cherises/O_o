package cn.nichenyang.websocketchat.Entity;

import lombok.Data;
import lombok.Getter;

@Getter
@Data
public class ResultNew {
    private int code;
    private String result;

    private ResultNew(int code, String result) {
        this.code = code;
        this.result = result;
    }

    public static ResultNew success(String result) {
        return new ResultNew(0, result);
    }

    public static ResultNew failure(String result) {
        return new ResultNew(1, result);
    }
}
