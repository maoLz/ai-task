package com.alc.code;


import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/29
 */
public class ClassIndexer {


    public ImportIndex build(String packagePath, ImportIndex importIndex) {
        try (ScanResult scanResult = new ClassGraph()
                .enableClassInfo()
                .scan()) {
            scanResult.getAllClasses().stream().forEach(e -> {
                if (e.getName().startsWith(packagePath)) {
                    System.out.println(e.getName());
                }
            });
            scanResult.getAllClasses().stream()
                    .filter(e -> {
                        return e.getName().startsWith(packagePath);
                    }).forEach(e -> {
                        importIndex.put(e.getSimpleName(), e.getName());

                    });
        }
        return importIndex;
    }
}
