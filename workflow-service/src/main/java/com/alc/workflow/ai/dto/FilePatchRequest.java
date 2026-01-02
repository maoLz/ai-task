package com.alc.workflow.ai.dto;


import lombok.Data;

import java.util.List;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2026/1/2
 */
@Data
public class FilePatchRequest {

    private String projectPath;

    private String patchStr;

}
