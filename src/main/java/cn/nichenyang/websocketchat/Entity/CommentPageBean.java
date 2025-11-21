package cn.nichenyang.websocketchat.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentPageBean <T> {
    private long total;
    private List<T> items;
}
