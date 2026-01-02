package com.alc.code;


import cn.hutool.core.io.FileUtil;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/29
 */
public class SourceCodeIndexer {


    public ImportIndex build(String folder,ImportIndex importIndex) {
        try (Stream<Path> paths = Files.walk(Paths.get(folder))) {
            paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(e -> {
                        try {
                            load(FileUtil.readString(e.toString(), StandardCharsets.UTF_8), importIndex);
                        } catch (Exception e1) {
                            e1.printStackTrace();
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }
        return importIndex;
    }

    public void load(String sourceCode, ImportIndex idx) {
        try {
            CompilationUnit cu = StaticJavaParser.parse(sourceCode);

            for (ImportDeclaration imp : cu.getImports()) {
                String name = imp.getNameAsString(); // e.g. "java.util.List" or "java.util.Objects.requireNonNull"
                boolean isAsterisk = imp.isAsterisk();
                boolean isStatic = imp.isStatic();

                if (!isStatic) {
                    if (isAsterisk) {
                        // import a.b.*;
                    } else {
                        // import a.b.C;
                        String simple = simpleNameOf(name);
                        idx.put(simple, name);
                    }
                }
            }
        }catch (Exception e){

            System.out.println(sourceCode);
            throw new RuntimeException(e);
        }
    }

    private static String simpleNameOf(String qualified) {
        int i = qualified.lastIndexOf('.');
        return i >= 0 ? qualified.substring(i + 1) : qualified;
    }

    private static String ownerNameOf(String qualifiedMember) {
        int i = qualifiedMember.lastIndexOf('.');
        return i >= 0 ? qualifiedMember.substring(0, i) : qualifiedMember;
    }

}

