package com.alc.workflow.aicode;

import cn.hutool.core.io.FileUtil;
import com.alc.workflow.ai.dto.FilePatchDTO;
import com.alc.workflow.ai.dto.FilePatchRequest;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Slf4j
public class FilePatchService {

    public static void applyFilePatch(Path projectRoot, FilePatchDTO patch) throws Exception {
        Path filePath = projectRoot.resolve(patch.getPath());
        log.info("ApplyFile path:{},isNew:{}", filePath.toString(), patch.isNew());
        if(patch.isNew()){
            FileUtil.writeString(filePath.toString(), patch.getEdits().get(0).getContent(), StandardCharsets.UTF_8);
            return;
        }

        String original = Files.readString(filePath);

        String modified;
        try {
            modified = PatchApplier.applyEdits(original, patch.getEdits());
        } catch (Exception e) {
            // 失败直接回滚
            throw new RuntimeException("Patch failed for " + patch.getPath(), e);
        }

        Files.writeString(filePath, modified);
    }

    public static void applyAll(Path projectRoot, List<FilePatchDTO> patches) throws Exception {
        for (FilePatchDTO patch : patches) {
            applyFilePatch(projectRoot, patch);
        }
    }

    public static void main(String[] args) {
        String patchStr = FileUtil.readString("/Users/zhanglizhong/personalProjects/ai-task-service/.cache/demo.json", StandardCharsets.UTF_8);
        FilePatchRequest patch = JSONObject.parseObject(patchStr, FilePatchRequest.class);
        List<FilePatchDTO> patchDTOS = JSONArray.parseArray(patch.getPatchStr(), FilePatchDTO.class);
        try {
            applyAll(Path.of(patch.getProjectPath()), patchDTOS);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
