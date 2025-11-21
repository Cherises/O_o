package cn.nichenyang.websocketchat.Controller;


import cn.nichenyang.websocketchat.Entity.*;
import cn.nichenyang.websocketchat.Mapper.LogMapper;
import cn.nichenyang.websocketchat.Mapper.UsersMapper;
import cn.nichenyang.websocketchat.Mapper.WD_FILE_Mapper;
import cn.nichenyang.websocketchat.Service.*;
import cn.nichenyang.websocketchat.funtion.BaseFunction;
import cn.nichenyang.websocketchat.funtion.JwtFun;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.SimpleDateFormat;
import java.util.*;


import static cn.nichenyang.websocketchat.WebSocketChatApplication.PrivateFilePath;

@RestController
@RequestMapping("/manage")
public class ManageController {


    @Autowired
    UserService userService;

    @Autowired
    FilesService filesService;
    @Autowired
    LogMapper logMapper;

    @Autowired
    PracticeQuestionService practiceQuestionService;

    @Autowired
    WD_FILE_Service wdFileService;

    @Autowired
    UsersMapper usersMapper;

    /*-----------------------------------------Question Manage---------------------------------------*/
    /*-----------------------------------------批量导入题库---------------------------------------*/
    @GetMapping("/batchImportQuestions")
    public ResultNew batchImportQuestions(@RequestParam String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return ResultNew.failure("文件名不能为空");
        }

        try {
            // 构建文件路径
            String filePath = new File(PrivateFilePath).getAbsolutePath() + "/" + fileName;
            File excelFile = new File(filePath);

            if (!excelFile.exists()) {
                return ResultNew.failure("文件不存在: " + fileName);
            }

            // 解析Excel文件并导入
            int successCount = 0;
            StringBuilder errorMessage = new StringBuilder();

            try (InputStream inputStream = new FileInputStream(excelFile)) {
                Workbook workbook = WorkbookFactory.create(inputStream);
                Sheet sheet = workbook.getSheetAt(0);

                // 从第2行开始读取（跳过表头）
                for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) continue;

                    try {
                        PracticeQuestion question = new PracticeQuestion();

                        // 读取各列数据
                        question.setP_subjects(getCellStringValue(row.getCell(1)));
                        question.setP_type(getCellStringValue(row.getCell(2)));
                        question.setP_question(getCellStringValue(row.getCell(3)));
                        question.setP_answer(getCellStringValue(row.getCell(4)));

                        // 选项
                        question.setP_option_a(getCellStringValue(row.getCell(5)));
                        question.setP_option_b(getCellStringValue(row.getCell(6)));
                        question.setP_option_c(getCellStringValue(row.getCell(7)));
                        question.setP_option_d(getCellStringValue(row.getCell(8)));
                        question.setP_option_e(getCellStringValue(row.getCell(9)));
                        question.setP_option_f(getCellStringValue(row.getCell(10)));
                        question.setP_option_g(getCellStringValue(row.getCell(11)));

                        question.setP_explanation(getCellStringValue(row.getCell(12)));
                        question.setP_chapter(getCellStringValue(row.getCell(13)));

                        // 跳过空行
                        if (question.getP_question() == null || question.getP_question().trim().isEmpty()) {
                            continue;
                        }

                        // 验证必要字段
                        if (question.getP_type() == null || question.getP_type().trim().isEmpty()) {
                            throw new Exception("题型不能为空");
                        }

                        // 处理答案格式
                        if (Arrays.asList("单选", "多选", "判断").contains(question.getP_type())) {
                            String cleanAnswer = question.getP_answer()
                                    .replace("<p>", "")
                                    .replace("</p>", "")
                                    .replace("<br>", "")
                                    .replaceAll("<[^>]*>", "")
                                    .trim();
                            question.setP_answer(cleanAnswer);
                        }

                        // 插入数据库
                        practiceQuestionService.insertPracticeQuestion(question);
                        successCount++;

                    } catch (Exception e) {
                        errorMessage.append("第").append(i + 1).append("行导入失败: ").append(e.getMessage()).append("; ");
                    }
                }
            }

            // 导入完成后删除临时文件
            excelFile.delete();

            String resultMessage = "导入完成！成功导入 " + successCount + " 道题目";
            if (errorMessage.length() > 0) {
                resultMessage += "，有部分题目导入失败：" + errorMessage.toString();
            }

            return ResultNew.success(resultMessage);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultNew.failure("批量导入失败: " + e.getMessage());
        }
    }


    private String getCellStringValue(Cell cell) {
        if (cell == null) {
            return "";
        }

        // 使用新的 Apache POI API
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                    return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(cell.getDateCellValue());
                } else {
                    // 处理数字值
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == (int) numericValue) {
                        return String.valueOf((int) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BLANK:
                return "";
            default:
                return "";
        }
    }


    @PostMapping("/addQuestion")
    public ResultNew addQuestion(@RequestBody PracticeQuestion  practiceQuestion){
        if (!Objects.equals(practiceQuestion.getP_question(),"")){
            try {
                practiceQuestionService.insertPracticeQuestion(practiceQuestion);
                return ResultNew.success("提交成功");
            }catch (Exception e){
                return ResultNew.failure("提交失败,"+e);
            }
        }else {
            return ResultNew.failure("提交失败，请完善表单后再次提交");
        }
    }
    @GetMapping("/listSimulate")
    public ResponseEntity<List<PracticeQuestion>> listSimulate(@RequestBody PracticeQuestion practiceQuestion)
    {
        List<PracticeQuestion> list = practiceQuestionService.listQuestionRandomAndSimulate(practiceQuestion);
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    @GetMapping("/getQuestion")
    public PracticeQuestion getQuestion(@RequestParam Integer p_id){
        if (p_id != null){
            return practiceQuestionService.getQuestionByID(p_id);
        }else {
            return null;
        }
    }
    @PostMapping("/updateQuestion")
    public ResultNew updateQuestion(@RequestBody PracticeQuestion practiceQuestion){
        if (!Objects.equals(practiceQuestion.getP_id(),"")){
            try{
                practiceQuestionService.updateQuestionByID(practiceQuestion);
                return ResultNew.success("更新成功！");
            }catch (Exception e){
                return ResultNew.failure("更新失败:"+e);
            }
        }
        return ResultNew.failure("更新失败");
    }

    @GetMapping("/deleteQuestion")
    public ResultNew deleteQuestion(@RequestParam Integer p_id){
        if (!Objects.equals(p_id,"")){
            try {
                practiceQuestionService.deleteQuestionByID(p_id);
                return ResultNew.success("删除成功");
            }catch (Exception e){
                return ResultNew.failure("删除失败");
            }
        }
        return ResultNew.failure("删除失败");
    }




    @PostMapping("/privateUpload")
    public ResultNew privateUpload(MultipartFile file){
        if (file.isEmpty()){
        return ResultNew.failure("上传文件为空！");
        }else {
            try {
                String path = BaseFunction.getNowTime() + Objects.requireNonNull(file.getOriginalFilename()).replace(" ", "_");
                file.transferTo(new File(new File(PrivateFilePath).getAbsolutePath()+"/"+path));
                return ResultNew.success("/api/private/"+path);
            }catch (Exception e){
                return ResultNew.failure("文件上传失败"+e);
            }

        }
    }




    @GetMapping("/getMyInfo")
    public Users getUserInfo(@RequestParam String token){
        Map<String,Object> stringObjectMap = JwtFun.parseToken(token);
        System.out.println(stringObjectMap.get("id"));
        System.out.println(stringObjectMap.get("username"));
        return userService.getUserInfoByUid((Integer) stringObjectMap.get("id"));
    }






    /*-----------------------------------------User Manage---------------------------------------*/

    @PostMapping("/addUser")
    public ResultNew addUser(@RequestBody Users users){
        //添加用户之前先判断是否UID已存在
        if(Objects.equals(users.getName(),"")){
            return ResultNew.failure("昵称不能为空");
        }
        try {
            userService.addUser(users);
            return ResultNew.success("新用户注册成功！");
        }catch (Exception e){
            return ResultNew.failure("用户注册失败"+e);
        }
    }

    @PostMapping("/deleteUser")
    public ResultNew deleteUser(@RequestBody Users users){
        try {
            userService.deleteUser(users.getUid());
            return ResultNew.success("用户删除成功！");
        }catch (Exception e){
            return ResultNew.failure("用户删除失败"+e);
        }
    }

    @PostMapping("/updateUser")
    public ResultNew updateUser(@RequestBody Users users){
        try {
            userService.updateUser(users);
            return ResultNew.success("用户信息修改成功！");
        }catch (Exception e){
            e.printStackTrace();
            return ResultNew.failure("用户信息更新失败"+e);
        }
    }
    @GetMapping("/listAllUser")
    public CommentPageBean<Users> listAllUsers(
            Integer pageNum,
            Integer pageSize){
        return userService.list(pageNum,pageSize) ;
    }

    // 获取登录状态设置
    @GetMapping("/loginStatus")
    public ResultNew getLoginStatusSettings() {
        try {
            int status = usersMapper.getLoginStatusSettings();
            return ResultNew.success(String.valueOf(status));
        } catch (Exception e) {
            e.printStackTrace();
            return ResultNew.failure("获取登录状态失败：" + e.getMessage());
        }
    }

    // 获取登录通知设置
    @GetMapping("/loginNotification")
    public ResultNew getLoginNotificationSettings() {
        try {
            String notification = usersMapper.getLoginNotificationSettings();
            return ResultNew.success(notification);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultNew.failure("获取登录通知失败：" + e.getMessage());
        }
    }

    // 设置登录状态
    @PostMapping("/loginStatus")
    public ResultNew setLoginStatusSettings(@RequestParam int loginStatus) {
        try {
            usersMapper.setLoginStatusSettings(loginStatus);
            return ResultNew.success("登录状态更新成功！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResultNew.failure("更新登录状态失败：" + e.getMessage());
        }
    }

    // 设置登录通知
    @PostMapping("/loginNotification")
    public ResultNew setLoginNotificationSettings(@RequestParam String notification) {
        try {
            usersMapper.setLoginNotificationSettings(notification);
            return ResultNew.success("登录通知更新成功！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResultNew.failure("更新登录通知失败：" + e.getMessage());
        }
    }


    /*-----------------------------------------Log Manage---------------------------------------*/
    @GetMapping("/logList")
    public CommentPageBean<LogEntity> logList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword) {

        CommentPageBean<LogEntity> pageBean = new CommentPageBean<>();
        PageHelper.startPage(pageNum, pageSize);

        // 调用Mapper时传入type和keyword参数
        List<LogEntity> logMappers = logMapper.list(type, keyword);

        Page<LogEntity> logEntityPage = (Page<LogEntity>) logMappers;
        pageBean.setTotal(logEntityPage.getTotal());
        pageBean.setItems(logEntityPage.getResult());
        return pageBean;
    }


}



