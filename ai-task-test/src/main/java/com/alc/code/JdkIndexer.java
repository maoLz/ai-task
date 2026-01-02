package com.alc.code;


import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/29
 */
public class JdkIndexer {


    public  void builder(ImportIndex importIndex){
        try (ScanResult scanResult = new ClassGraph()
                .enableClassInfo()
                .enableSystemJarsAndModules() // 👈 关键
                .scan()) {

            scanResult.getAllClasses().forEach(ci -> {
                String fqcn = ci.getName();          // java.util.List
                String pkg = ci.getPackageName();    // java.util
                String simple = ci.getSimpleName();  // List

                // 你可以只保留 java.* / javax.*
                if (fqcn.startsWith("java.") || fqcn.startsWith("javax.")) {
                    importIndex.put(simple,fqcn);
                }
            });
        }catch (Exception e){
            e.printStackTrace();
        }
    }

}
