package com.alc.code;


import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson2.JSON;

import java.nio.charset.StandardCharsets;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/29
 */
public class IndexBuilder {


    public static void main(String[] args) {
        SourceCodeIndexer sourceCodeIndexer= new SourceCodeIndexer();
        ClassIndexer classIndexer = new ClassIndexer();
        JdkIndexer jdkIndexer = new JdkIndexer();
        JarIndexer jarIndexer = new JarIndexer();
        ImportIndex importIndex = new ImportIndex();
        sourceCodeIndexer.build("/Users/zhanglizhong/personalProjects/ai-task-service/workflow-service/src/main/java",importIndex);
        classIndexer.build("com.alc",importIndex);
      /*  jdkIndexer.builder(importIndex);
        jarIndexer.build(importIndex);*/
        FileUtil.writeString(JSON.toJSONString(importIndex.getSimpleNameIndex()),"/Users/zhanglizhong/personalProjects/ai-task-service/.cache/CacheIndex2.json", StandardCharsets.UTF_8);
    }

}
