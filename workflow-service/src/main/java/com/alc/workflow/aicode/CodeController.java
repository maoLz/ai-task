package com.alc.workflow.aicode;


import cn.hutool.core.io.FileUtil;
import com.alc.common.R;
import com.alc.workflow.ai.client.DeepSeekClient;
import com.alc.workflow.ai.dto.AskRequest;
import com.alc.workflow.ai.dto.FilePatchDTO;
import com.alc.workflow.ai.dto.FilePatchRequest;
import com.alc.workflow.aicode.dto.FileContentRequest;
import com.alc.workflow.aicode.dto.FileContentResponse;
import com.alc.workflow.aicode.dto.FileNode;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

import static com.alc.workflow.aicode.FilePatchService.applyAll;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2026/1/2
 */
@RestController
@RequestMapping("/api/code")
public class CodeController {


    @GetMapping("/tree")
    public R<String> getFileTree(@RequestParam String path) {
        return R.ok(JSON.toJSONString(DirectoryScanner.scan(path)));
    }

    @PostMapping("/content")
    public R<String> getFileContents(
            @RequestBody FileContentRequest request) {
        FileContentRequest.Request requestObj = JSON.parseObject(request.getRequestStr(), FileContentRequest.Request.class);
        return R.ok(JSON.toJSONString(FileContentService.readFiles(
                requestObj.getProjectPath(),
                requestObj.getRelativePaths()
        )));
    }

    @PostMapping("/ask")
    public R<JSONObject> ask(@RequestBody AskRequest request) {
        return R.ok(DeepSeekClient.send(request.getMessages()));
    }
    @PostMapping("/applyPatches")
    public R<String> applyPatches(@RequestBody FilePatchRequest request) {
        List<FilePatchDTO> patchDTOS = JSONArray.parseArray(request.getPatchStr(), FilePatchDTO.class);
        try {
            applyAll(Path.of(request.getProjectPath()), patchDTOS);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return R.ok("success");
    }

}
