package cn.nichenyang.websocketchat.Service.Imp;

import cn.nichenyang.websocketchat.Entity.CommentPageBean;
import cn.nichenyang.websocketchat.Entity.WD_FILE;
import cn.nichenyang.websocketchat.Mapper.WD_FILE_Mapper;
import cn.nichenyang.websocketchat.Service.WD_FILE_Service;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WD_FILE_ServiceImp implements WD_FILE_Service {
    @Autowired
    private WD_FILE_Mapper wd_fileMapper;

    @Override
    public CommentPageBean<WD_FILE> list(Integer pageNum, Integer pageSize, String f_name) {
        CommentPageBean<WD_FILE> commentPageBean = new CommentPageBean<>();
        PageHelper.startPage(pageNum, pageSize);

        List<WD_FILE> wdFileList = wd_fileMapper.selectAllFileName(f_name);
        Page<WD_FILE> page = (Page<WD_FILE>) wdFileList;


        commentPageBean.setTotal(page.getTotal());
        commentPageBean.setItems(page.getResult());

        return commentPageBean;
    }
}
