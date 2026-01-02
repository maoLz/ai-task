package com.alc.dto.request;


import com.alc.common.HttpConstants;
import lombok.Data;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/26
 */
@Data
public class ApiCreateRequest {

    private String controllerPath;

    private String controllerName;

    private String title;

    private String methodName;

    private HttpConstants.HttpMethod httpMethod;

    private String path;

    private boolean active = true;

}
