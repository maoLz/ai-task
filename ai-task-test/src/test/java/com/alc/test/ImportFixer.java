package com.alc.test;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.resolution.UnsolvedSymbolException;
import com.github.javaparser.resolution.declarations.ResolvedReferenceTypeDeclaration;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;
import lombok.SneakyThrows;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public class ImportFixer {

    private  static JSONObject classIndex = JSONObject.parseObject(FileUtil.readString("/Users/zhanglizhong/personalProjects/ai-task-service/.cache/CacheIndex.json", StandardCharsets.UTF_8));


    public static void main(String[] args) {
        String folder = "/Users/zhanglizhong/personalProjects/ai-task-service/workflow-service/src/main/java/com/alc/workflow";

        try (Stream<Path> paths = Files.walk(Paths.get(folder))) {
            paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(e->{
                        try {
                            fix(e.toString());
                        }catch (Exception e1){
                            e1.printStackTrace();
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void fix(String path) throws Exception {
        System.out.println(path);
        Path sourceRoot = Path.of("/Users/zhanglizhong/personalProjects/ai-task-service/workflow-service/src/main/java");

        CombinedTypeSolver typeSolver = new CombinedTypeSolver();
        typeSolver.add(new ReflectionTypeSolver());                  // JDK
        typeSolver.add(new JavaParserTypeSolver(sourceRoot));        // 项目源码
        // TODO: 真实项目还需要把 Maven/Gradle 依赖 jar 加进来（JarTypeSolver / Maven Resolver）

        ParserConfiguration config = new ParserConfiguration()
                .setSymbolResolver(new JavaSymbolSolver(typeSolver));

        JavaParser parser = new JavaParser(config);

        File file = new File(path);
        CompilationUnit cu = parser.parse(file).getResult().orElseThrow();

        // ========= 1) 收集“真的被用到的简单类型名” =========
        // 只从 Type/Annotation/new 表达式里收集（避免把变量名当类型名）
        Set<String> usedSimpleNames = new HashSet<>();

        cu.findAll(ClassOrInterfaceType.class).forEach(t -> usedSimpleNames.add(t.getName().getIdentifier()));
        cu.findAll(AnnotationExpr.class).forEach(a -> usedSimpleNames.add(a.getName().getIdentifier()));
        cu.findAll(ObjectCreationExpr.class).forEach(o -> usedSimpleNames.add(o.getType().getName().getIdentifier()));

        System.out.println(JSON.toJSONString(usedSimpleNames));

        // ========= 2) 清理 import：未使用 or 无法解析 =========
        // 注意：ImportDeclaration 本身不能 resolve；我们用 classpath 查询“import 的 FQN 是否存在”
        cu.getImports().removeIf(imp -> shouldRemoveImport(typeSolver, usedSimpleNames, imp));

        // ========= 3) 找出缺失的类型（resolve 失败的 Type/Annotation/new） =========
        Set<String> missingSimpleNames = new LinkedHashSet<>(); // 保持顺序，输出更稳定

        cu.findAll(ClassOrInterfaceType.class).forEach(t -> {
            // 如果写的是全限定名就不用补
            if (t.getScope().isPresent()) return;

            try {
                t.resolve();
            } catch (Exception e) {
                missingSimpleNames.add(t.getName().getIdentifier());
            }
        });

        cu.findAll(AnnotationExpr.class).forEach(a -> {
            // @a.b.C 这种也不补
            if (a.getName().getQualifier().isPresent()) return;

            try {
                a.resolve();
            } catch (Exception e) {
                missingSimpleNames.add(a.getName().getIdentifier());
            }
        });

        cu.findAll(ObjectCreationExpr.class).forEach(o -> {
            // new a.b.C() 这种也不补
            if (o.getType().getScope().isPresent()) return;

            try {
                o.getType().resolve();
            } catch (Exception e) {
                missingSimpleNames.add(o.getType().getName().getIdentifier());
            }
        });

        System.out.println(JSON.toJSONString(missingSimpleNames));

        // ========= 4) 用 classIndex 补 import（Demo：硬编码映射） =========

        for (String simpleName : missingSimpleNames) {
            Object fqcn = classIndex.get(simpleName);
            if (fqcn != null) {
                String str = fqcn.toString();
                // 避免重复 import
                if (!alreadyImported(cu, str)) {
                    cu.addImport(str);
                }
            }
        }

        System.out.println("==== FIXED CODE ====");
        FileUtil.writeString(cu.toString(),file,StandardCharsets.UTF_8);
    }

    private static boolean alreadyImported(CompilationUnit cu, String fqcn) {
        for (ImportDeclaration imp : cu.getImports()) {
            if (!imp.isAsterisk() && !imp.isStatic() && imp.getNameAsString().equals(fqcn)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 决定某条 import 是否应该删除：
     * 1) 没被使用（按 simple name 统计）
     * 2) 指向的类型在当前 TypeSolver 下不可解析（import 错/依赖缺失）
     *
     * 说明：
     * - 对 asterisk import（import a.b.*）和 static import，这里采取保守策略：不删（你也可以扩展为可删）
     */
    private static boolean shouldRemoveImport(CombinedTypeSolver typeSolver,
                                              Set<String> usedSimpleNames,
                                              ImportDeclaration imp) {

        // 保守：先不动星号/静态导入（否则容易误删）
        if (imp.isAsterisk() || imp.isStatic()) {
            return false;
        }

        String fqcn = imp.getNameAsString();
        String simpleName = imp.getName().getIdentifier();

        // 1) 没被使用 -> 删
        if (!usedSimpleNames.contains(simpleName)) {
            return true;
        }

        // 2) 被使用，但 FQN 在 classpath 不存在/不可解析 -> 删
        try {
            // 只要能拿到声明，就认为该 import 在 classpath 是有效的
            ResolvedReferenceTypeDeclaration decl = typeSolver.solveType(fqcn);
            return decl == null;
        } catch (RuntimeException e) {
            return true;
        }
    }
}
