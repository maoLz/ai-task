package com.alc.workflow.aicode;

import com.alc.workflow.aicode.dto.FileNode;

import java.io.File;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;

public class DirectoryScanner {

    public static FileNode scan(String rootPath) {
        rootPath = URLDecoder.decode(rootPath);
        File root = new File(rootPath);
        if (!root.exists()) {
            throw new IllegalArgumentException("路径不存在: " + rootPath);
        }
        return buildTree(root,rootPath);
    }

    private static FileNode buildTree(File file,String rootPath) {
        FileNode node = new FileNode(
                file.getName(),
                file.getAbsolutePath().replace(rootPath, "."),
                file.isDirectory() ? "directory" : "file"
        );

        if (file.isDirectory()) {
            File[] files = file.listFiles();
            if (files != null) {
                for (File child : files) {
                    node.addChild(buildTree(child,rootPath));
                }
            }
        }
        return node;
    }
}
