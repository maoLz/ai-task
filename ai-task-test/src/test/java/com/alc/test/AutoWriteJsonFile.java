package com.alc.test;


import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson2.JSON;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.util.StringUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/29
 */
public class AutoWriteJsonFile {

    private static String filePath = "/Users/zhanglizhong/personalProjects/ai-task-service/ai-task-test/src/test/resources/demo.json";

    private static String basePath = "/Users/zhanglizhong/personalProjects/ai-task-service/workflow-service/src/main/java/com/alc/workflow";


    @Test

    public void readFromJson(){
        String fileContent = FileUtil.readString(filePath, StandardCharsets.UTF_8);
        JsonFiles jsonFiles = JSON.parseObject(fileContent,JsonFiles.class);
        List<JsonFiles.FileItem> fileItems = jsonFiles.getFiles();
        String path = StringUtils.isBlank(jsonFiles.getBaseFilePath()) ? basePath: basePath;
        for(JsonFiles.FileItem fileItem : fileItems){
            createFile(fileItem,path);
        }
    }

    public void createFile(JsonFiles.FileItem fileItem,String path){
        File file = new File(path + "/" +fileItem.getName());
        FileUtil.writeString(fileItem.getContent(),file,StandardCharsets.UTF_8);
    }





    @Data
    public static class JsonFiles{

        private String baseFilePath;

        private List<FileItem> files;

        @Data
        public static class FileItem{
            String name;

            String content;
        }

    }
}
