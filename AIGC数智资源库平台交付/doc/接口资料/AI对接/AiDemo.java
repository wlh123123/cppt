import cn.hutool.core.collection.CollUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.zjq.preparation.constant.Constants;
import com.zjq.preparation.dto.ai.AssistantChatParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class AiDemo {

    private static final String BASE_CHAT_URL = "https://aigc.zhijiaoqiao.cn/zjqAI/api/v1/chat/completions";

    private static final String BASE_COLLECTION_URL = "https://aigc.zhijiaoqiao.cn/zjqAI/api/core/dataset/collection/create/localFile";

    private static final String GENERATE_QUESTION_TOKEN = "fastgpt-wEnVMN2wHRaCt99J7JRJbIrdACNdS6QqFcS9yYaoVj0Qtd1twq4Ua0Qh4uS";


    /**
     * 题目生成
     * @param question 用户问题
     * @param fileName 文件名
     * @param fileUrl 文件链接
     * @return
     */
    public static List<Map> generateQuestion(String question, String fileName, String fileUrl) {
        List<Map<String, Object>> messages = new ArrayList<>();
        Map<String, Object> message = new HashMap<>();
        List<Map<String, Object>> contents = new ArrayList<>();
        message.put("role", "user");

        // 用户问题
        Map<String, Object> questionMap = new HashMap<>();
        questionMap.put("type", "text");
        questionMap.put("text", question);
        contents.add(questionMap);

        // 附件上传 (假如需要上传附件则需要传入文件名和文件链接)
        if (fileName != null && fileUrl != null) {
            Map<String, Object> fileMap = new HashMap<>();
            fileMap.put("type", "file_url");
            fileMap.put("name", fileName);
            fileMap.put("url", fileUrl);
            contents.add(fileMap);
        }

        message.put("content", contents); // 除了用户问题外，其他参数均为全局变量


        String chatId = String.valueOf(System.currentTimeMillis());
        // 全局变量
        Map<String, String> variables = new HashMap<>();
        variables.put("numbers", "3");
        variables.put("questiontypes", "判断题");
        variables.put("level", "1");
        variables.put("singleScore", "10");
        variables.put("Lession", "10");

        messages.add(message);
        String jsonBody = JSONUtil.toJsonStr(JSONUtil.createObj()
                .set("chaId", chatId)
                .set("stream", false)
                .set("detail", false)
                .set("variables", variables)
                .set("messages", messages)
        );
        List<Map> list = new ArrayList<>();
        try {
            HttpRequest  request = HttpUtil.createPost(BASE_CHAT_URL);
            request.timeout(600000);
            request.setReadTimeout(600000);
            request.setConnectionTimeout(600000);
            request.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            request.header(Constants.AUTHORIZATION, Constants.BEARER + GENERATE_QUESTION_TOKEN);
            String output = request.body(jsonBody).execute().body();
            JSON data = JSONUtil.parse(output);
            Object choices = data.getByPath("choices");
            list = JSONUtil.toList(JSONUtil.toJsonStr(choices), Map.class);
            if (CollUtil.isNotEmpty(list)) {
                return list;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 上传文件到知识库
     * @param datasetId 知识库ID
     */
    public static void uploadFile(MultipartFile file, String datasetId) {
        try {
//            File file = new File("E:\\技工网word\\机床切削加工（车工）专业国家技能人才培养工学一体化课程标准.docx"); // 本地测试用

            JSONObject jsonObject = JSONUtil.createObj();
            jsonObject.set("datasetId", datasetId); // 知识库ID
            jsonObject.set("parentId", null); // 父级ID，不填则默认为根目录
            jsonObject.set("trainingType", "chunk"); // 数据处理方式。chunk: 按文本长度进行分割;qa: 问答对提取
            jsonObject.set("chunkSize", 512); // 分块大小，默认 1500。chunkSettingMode=auto时不生效。
            jsonObject.set("chunkSplitter", ""); // 自定义最高优先分割符号，除非超出文件处理最大上下文，否则不会进行进一步拆分。chunkSettingMode=auto时不生效。
            jsonObject.set("qaPrompt", ""); // qa拆分提示词
            jsonObject.set("metadata", new HashMap<>());
            String jsonBody = JSONUtil.toJsonStr(jsonObject);
            HttpRequest request = HttpUtil.createPost(BASE_COLLECTION_URL);
            request.timeout(600000);
            request.setReadTimeout(600000);
            request.setConnectionTimeout(600000);
            request.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            request.header(Constants.AUTHORIZATION, Constants.BEARER + "fastgpt-yjnUkOYaEa8wREZgiMgzgI0jt4PD0iqR9UJZDBrn7ZO7LQJkoDwdmQftkI7AGgw");
            // 防止文件名乱码, 进行encode处理
            request.form("file", file, URLEncoder.encode(file.getName(), "UTF-8"));
            request.form("data", jsonBody);
            String output = request.execute().body();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static void main(String[] args) {
//        uploadFile("68db8f2b6b94560e3188fa22");
        generateQuestion("课程标准的学习任务", null, null);
    }

}
