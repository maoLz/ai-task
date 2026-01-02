package com.alc.workflow.busniess;


import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.alc.workflow.busniess.api.ApiResponse;
import com.alc.workflow.busniess.api.FieldInfo;
import com.alc.workflow.busniess.api.FieldInfoJsonGenerator;
import com.alc.workflow.busniess.api.OpenApiLoader;
import com.alc.workflow.busniess.api.RequestSchemaExtractor;
import com.alc.workflow.busniess.api.ResponseSchemaExtractor;
import com.alc.workflow.busniess.api.SchemaParser;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Schema;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2026/1/1
 */
public class SwaggerApiController {

    public static OpenAPI openAPI = OpenApiLoader.load("http://127.0.0.1:8080/v3/api-docs");

    public static void main(String[] args) {

        PathItem pathItem = openAPI.getPaths().get("/rest/merchant/user/register/v2");
        ApiResponse apiResponse = new ApiResponse();
        Operation post = pathItem.getPost();
        apiResponse.setOperation(post);

        Schema<?> requestSchema =
                RequestSchemaExtractor.extract(post.getRequestBody());
        List<FieldInfo> requestFields =
                SchemaParser.parseSchema(openAPI, requestSchema);
        apiResponse.addSchema(requestSchema.get$ref(), FieldInfoJsonGenerator.generate(requestFields));
        Schema<?> responseSchema =
                ResponseSchemaExtractor.extract(post.getResponses());
        List<FieldInfo> responseFields =
                SchemaParser.parseSchema(openAPI, responseSchema);
        apiResponse.addSchema(responseSchema.get$ref(), FieldInfoJsonGenerator.generate(responseFields));
        System.out.println(JSON.toJSONString(apiResponse));
    }


}
