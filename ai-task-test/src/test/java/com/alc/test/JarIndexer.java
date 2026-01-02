package com.alc.test;

import com.alibaba.fastjson2.JSON;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class JarIndexer {

    public static List<String> white = List.of("lombok","spring");

    public static void main(String[] args)  throws Exception{
        JarClassIndex jarClassIndex =  indexJar("/Users/zhanglizhong/.m2/repository/org/springframework/spring-web/6.2.11/spring-web-6.2.11.jar");
        System.out.println(JSON.toJSONString(jarClassIndex));
    }

    @Test
    public  void test(){
        try (ScanResult scanResult = new ClassGraph().scan()) {
            List<String> jarPaths = scanResult.getClasspathFiles().stream()
                    .map(File::getAbsolutePath)
                    .filter(p -> p.endsWith(".jar"))
                    .filter(p-> {
                        boolean contain = true;
                        for (String str : white){
                            contain = contain || p.contains(str);
                        }
                        return contain;
                    })
                    .toList();
            System.out.println(JSON.toJSONString(jarPaths));
        }
    }


    public static JarClassIndex indexJar(String jarPath) throws IOException {
        JarClassIndex index = new JarClassIndex();

        try (JarFile jar = new JarFile(jarPath)) {
            jar.stream()
               .filter(JarIndexer::isTopLevelClass)
               .forEach(entry -> {
                   String fqcn = toFqcn(entry.getName());
                   index.add(fqcn);
               });
        }

        return index;
    }

    private static boolean isTopLevelClass(JarEntry e) {
        String name = e.getName();
        return name.endsWith(".class")
                && !name.contains("module-info")
                && !name.contains("$"); // 排除内部类（非常关键）
    }

    private static String toFqcn(String entryName) {
        // com/foo/Bar.class -> com.foo.Bar
        return entryName
                .substring(0, entryName.length() - ".class".length())
                .replace('/', '.');
    }
}
