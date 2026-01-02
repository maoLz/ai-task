package com.alc.test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ImportIndex {
    // SimpleName -> fully qualified class name (highest priority)
    private final Map<String, String> explicitTypeImports = new HashMap<>();

    // wildcard packages, e.g. "com.foo"
    private final Set<String> wildcardPackages = new HashSet<>();

    // static single-member imports: member -> ownerFqcn
    private final Map<String, String> explicitStaticMembers = new HashMap<>();

    // static wildcard owners: ownerFqcn, e.g. "java.util.Objects"
    private final Set<String> staticWildcardOwners = new HashSet<>();

    // Optional: record conflicts for diagnostics
    private final Map<String, Set<String>> conflicts = new HashMap<>();

    public void putExplicitType(String simple, String fqcn) {
        String old = explicitTypeImports.putIfAbsent(simple, fqcn);
        if (old != null && !old.equals(fqcn)) {
            conflicts.computeIfAbsent(simple, k -> new HashSet<>()).add(old);
            conflicts.get(simple).add(fqcn);
            // 保守策略：不覆盖，保留第一次出现的；也可以改为“同文件优先”等策略
        }
    }

    public Map<String, String> getExplicitTypeImports() { return explicitTypeImports; }
    public Set<String> getWildcardPackages() { return wildcardPackages; }
    public Map<String, String> getExplicitStaticMembers() { return explicitStaticMembers; }
    public Set<String> getStaticWildcardOwners() { return staticWildcardOwners; }
    public Map<String, Set<String>> getConflicts() { return conflicts; }
}
