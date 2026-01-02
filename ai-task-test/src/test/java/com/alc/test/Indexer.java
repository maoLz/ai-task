package com.alc.test;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;
import java.util.Map;
import java.util.stream.Collectors;

public class Indexer {
    public static void main(String[] args) {
        try (ScanResult scanResult = new ClassGraph()
                .enableClassInfo()
                .scan()) {

            Map<String, String> classIndex = scanResult.getAllClasses().stream()
                .collect(Collectors.toMap(
                    info -> info.getSimpleName(), // 简写名: List
                    info -> info.getName(),       // 全限定名: java.util.List
                    (existing, replacement) -> existing // 处理重名类冲突
                ));

            classIndex.forEach((k, v) -> System.out.println(k + " -> " + v));
        }
    }
}
