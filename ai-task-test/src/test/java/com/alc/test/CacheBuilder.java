package com.alc.test;


import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson2.JSON;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/29
 */
public class CacheBuilder {


    @Test
    public  void indexFromSource() {
        String sourceCode = FileUtil.readString("/Users/zhanglizhong/personalProjects/ai-task-service/workflow-service/src/main/java/com/alc/workflow/controller/FlowController.java", StandardCharsets.UTF_8);
        CompilationUnit cu = StaticJavaParser.parse(sourceCode);
        ImportIndex idx= new ImportIndex();

        for (ImportDeclaration imp : cu.getImports()) {
            String name = imp.getNameAsString(); // e.g. "java.util.List" or "java.util.Objects.requireNonNull"
            boolean isAsterisk = imp.isAsterisk();
            boolean isStatic = imp.isStatic();

            if (!isStatic) {
                if (isAsterisk) {
                    // import a.b.*;
                    idx.getWildcardPackages().add(name);
                } else {
                    // import a.b.C;
                    String simple = simpleNameOf(name);
                    idx.putExplicitType(simple, name);
                }
            } else {
                if (isAsterisk) {
                    // import static a.b.C.*;
                    idx.getStaticWildcardOwners().add(name);
                } else {
                    // import static a.b.C.MEMBER;
                    String member = simpleNameOf(name);          // MEMBER
                    String ownerFqcn = ownerNameOf(name);        // a.b.C
                    idx.getExplicitStaticMembers().put(member, ownerFqcn);
                }
            }
        }
        System.out.println(JSON.toJSONString(idx));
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
