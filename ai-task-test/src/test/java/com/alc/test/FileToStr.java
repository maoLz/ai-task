package com.alc.test;


import cn.hutool.core.io.FileUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2026/1/2
 */
public class FileToStr {


    public static void main(String[] args) throws Exception {
        String path = "/Users/zhanglizhong/personalProjects/ai-frontend/.ai/codediff.md";
        String content = FileUtil.readString(path, "utf-8");

        ObjectMapper mapper = new ObjectMapper();

        // 直接把字符串序列化成 JSON 字符串
        String jsonString = mapper.writeValueAsString(content);

        System.out.println(jsonString);
    }
    @Test
    public  void test() throws Exception {
        String json = "{\n" +
                " \"patches\": [\n" +
                "  {\n" +
                "    \"path\": \"文件相对路径\",\n" +
                "    \"edits\": [\n" +
                "      {\n" +
                "        \"type\": \"insert_after | insert_before | replace | delete\",\n" +
                "        \"anchor\": \"原文件中【唯一存在】的一段完整代码字符串\",\n" +
                "        \"content\": \"要插入或替换的新代码（保留原有缩进和换行）\"\n" +
                "      }\n" +
                "    ]\n" +
                "  }\n" +
                "]\n" +
                "}";
        ObjectMapper mapper = new ObjectMapper();
        String jsonString = mapper.writeValueAsString(json);

        System.out.println(jsonString.replace("\\n","").replace(" ",""));

    }


}
