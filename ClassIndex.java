import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson2.JSONObject;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/29
 */
public class ClassIndex {

    public static String file = "/Users/zhanglizhong/personalProjects/ai-task-service/.cache/CacheIndex.json";

    public static void main(String[] args) {
        try (ScanResult scanResult = new ClassGraph()
                .enableClassInfo()
                .scan()) {
            scanResult.getAllClasses().stream().forEach(e->{
                System.out.println(e.getSimpleName());
            });
          /*  Map<String, String> classIndex = scanResult.getAllClasses().stream()

                    .collect(Collectors.toMap(
                            info -> info.getSimpleName(), // 简写名: List
                            info -> info.getName(),       // 全限定名: java.util.List
                            (existing, replacement) -> existing // 处理重名类冲突
                    ));
            JSONObject jsonObject = new JSONObject();

            jsonObject.putAll(classIndex);
            FileUtil.writeString(jsonObject.toString(),new File(file), StandardCharsets.UTF_8);*/
        }
    }

}
