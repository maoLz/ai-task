package com.alc.code;

import com.alc.code.ImportIndex;
import com.alibaba.fastjson2.JSON;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class JarIndexer {

    public static List<String> white = List.of("lombok", "spring");

    public ImportIndex build(ImportIndex importIndex) {
        try (ScanResult scanResult = new ClassGraph().scan()) {
            scanResult.getClasspathFiles().stream()
                    .map(File::getAbsolutePath)
                    .filter(p -> p.endsWith(".jar"))
                    .filter(p -> {
                        boolean contain = false;
                        for (String str : white) {
                            contain = contain || p.contains(str);
                        }
                        return contain;
                    }).forEach(e -> {
                        indexJar(e, importIndex);
                    });

        }
        return importIndex;
    }


    public static ImportIndex indexJar(String jarPath, ImportIndex importIndex) {

        try (JarFile jar = new JarFile(jarPath)) {
            jar.stream()
                    .filter(JarIndexer::isTopLevelClass)
                    .forEach(entry -> {
                        String fqcn = toFqcn(entry.getName());
                        int lastDot = fqcn.lastIndexOf('.');
                        if (lastDot < 0) return;

                        String pkg = fqcn.substring(0, lastDot);
                        String simple = fqcn.substring(lastDot + 1);

                        importIndex.put(simple, fqcn);
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }

        return importIndex;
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
