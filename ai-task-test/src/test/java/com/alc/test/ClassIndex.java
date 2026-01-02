/*
package com.alc.test;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;

*/
/**
 *
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/29
 *//*

public class ClassIndex {

    public static String file = "/Users/zhanglizhong/personalProjects/ai-task-service/.cache/CacheIndex.json";

    public static void main(String[] args) {
        try (ScanResult scanResult = new ClassGraph()
                .enableClassInfo()
                .scan()) {
            scanResult.getAllClasses().stream().forEach(e->{
                if(e.getName().startsWith("com.alc")) {
                    System.out.println(e.getName());
                }
            });
            Map<String, String> classIndex = scanResult.getAllClasses().stream()

                    .collect(Collectors.toMap(
                            info -> info.getSimpleName(), // 简写名: List
                            info -> info.getName(),       // 全限定名: java.util.List
                            (existing, replacement) -> existing // 处理重名类冲突
                    ));
            JSONObject jsonObject = new JSONObject();

            jsonObject.putAll(classIndex);
            FileUtil.writeString(jsonObject.toString(),new File(file), StandardCharsets.UTF_8);
        }
    }

}
*/
