package com.alc.test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class JarClassIndex {

    // simpleName -> 全限定名列表（处理同名类冲突）
    private final Map<String, Set<String>> simpleNameIndex = new HashMap<>();

    // packageName -> simpleName 列表（给 wildcard import 用）
    private final Map<String, Set<String>> packageIndex = new HashMap<>();

    public Map<String, Set<String>> getSimpleNameIndex() {
        return simpleNameIndex;
    }

    public Map<String, Set<String>> getPackageIndex() {
        return packageIndex;
    }

    void add(String fqcn) {
        int lastDot = fqcn.lastIndexOf('.');
        if (lastDot < 0) return;

        String pkg = fqcn.substring(0, lastDot);
        String simple = fqcn.substring(lastDot + 1);

        simpleNameIndex
                .computeIfAbsent(simple, k -> new HashSet<>())
                .add(fqcn);

        packageIndex
                .computeIfAbsent(pkg, k -> new HashSet<>())
                .add(simple);
    }
}
