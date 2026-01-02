package com.alc.workflow;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

import cn.hutool.core.io.FileUtil;
import io.github.classgraph.ScanResult;
import io.github.classgraph.ClassGraph;
import cn.hutool.json.JSONObject;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/29
 */
public class ClassIndex {

    public static String file = "/Users/zhanglizhong/personalProjects/ai-task-service/.cache/CacheIndex.json";

    public static void main(String[] args) {
        try (ScanResult scanResult = new ClassGraph().enableClassInfo().scan()) {
            Map<String, String> classIndex = // 简写名: List
                    scanResult.getAllClasses().stream().// 简写名: List
                            collect(// 简写名: List
                            Collectors.// 全限定名: java.util.List
                                    toMap(// 处理重名类冲突
                                    info -> info.getSimpleName(), info -> info.getName(), (existing, replacement) -> existing));
            JSONObject jsonObject = new JSONObject();
            jsonObject.putAll(classIndex);
            FileUtil.writeString(jsonObject.toString(), new File(file), StandardCharsets.UTF_8);
        }
    }
}
