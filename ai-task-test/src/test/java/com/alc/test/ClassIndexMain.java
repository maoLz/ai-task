package com.alc.test;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.Cache;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ClassIndexMain {

    public static void main(String[] args) throws Exception {
        JSONObject cache = load("/Users/zhanglizhong/personalProjects/ai-task-service/.cache/CacheIndex.json");
        JSONObject cache2 = load("/Users/zhanglizhong/personalProjects/ai-task-service/.cache/custom.json");
        cache.putAll(cache2);
        System.out.println(cache.getString("List"));
        FileUtil.writeString(cache.toString(),"/Users/zhanglizhong/personalProjects/ai-task-service/.cache/CacheIndex.json",StandardCharsets.UTF_8);
    }

    public static JSONObject load(String path){
        return JSONObject.parseObject(FileUtil.readString(path, StandardCharsets.UTF_8));
    }

}
