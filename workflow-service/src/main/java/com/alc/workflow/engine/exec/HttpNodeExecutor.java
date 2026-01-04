package com.alc.workflow.engine.exec;

import com.alc.model.flow.ExecutorStatus;
import com.alc.model.flow.FlowInstance;
import com.alc.model.flow.FlowNode;
import com.alc.model.flow.NodeExecutorRecord;
import com.alc.workflow.dto.FlowExecContext;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;

/**
 * HTTP 执行器（增强版）：
 * 支持：
 * - PATH / QUERY / BODY / HEADER 参数
 * - ${context.xxx} 取 FlowInstance.context
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class HttpNodeExecutor implements NodeExecutor {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public String execute(FlowExecContext context) throws Exception {
        FlowNode node = context.getCurrentNode();
        FlowInstance instance = context.getFlowInstance();
        NodeExecutorRecord record = context.getCurrentRecord();

        if (node.getConfig() == null || node.getConfig().isBlank()) {
            throw new IllegalArgumentException("HTTP node config is empty");
        }

        /**
         * step1. 加载node config 配置
         */
        JsonNode cfg = objectMapper.readTree(node.getConfig());
        String url = text(cfg, "url");
        String method = text(cfg, "method").toUpperCase();

        // -------- context --------
        JsonNode contextNode = parseContext(instance.getContext());

        // -------- headers --------
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        if (cfg.has("headers") && cfg.get("headers").isObject()) {
            Iterator<Map.Entry<String, JsonNode>> it = cfg.get("headers").fields();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> e = it.next();
                String value = resolve(e.getValue().asText(), contextNode);
                headers.add(e.getKey(), value);
            }
        }

        // -------- params --------
        ObjectNode bodyNode = objectMapper.createObjectNode();
        StringBuilder queryBuilder = new StringBuilder();

        if (cfg.has("params") && cfg.get("params").isArray()) {
            for (JsonNode p : cfg.get("params")) {
                String name = text(p, "name");
                String location = text(p, "location");
                JsonNode raw = p.get("value");
                JsonNode resolvedNode = resolveTemplate(raw, contextNode);

                switch (location) {
                    case "PATH" -> {
                        url = url.replace("{" + name + "}", resolvedNode.asText());
                    }
                    case "QUERY" -> {
                        if (queryBuilder.length() > 0) queryBuilder.append("&");
                        queryBuilder.append(name)
                                .append("=")
                                .append(URLEncoder.encode(resolvedNode.asText(), StandardCharsets.UTF_8));
                    }
                    case "HEADER" -> headers.add(name, resolvedNode.asText());
                    case "BODY" -> {
                        if (resolvedNode.isTextual() && p.has("type")) {
                            bodyNode.putPOJO(name, cast(resolvedNode.asText(), p.get("type").asText()));
                        } else {
                            bodyNode.set(name, resolvedNode);
                        }
                    }
                }
            }
        }

        if (queryBuilder.length() > 0) {
            url += (url.contains("?") ? "&" : "?") + queryBuilder;
        }

        // -------- http entity --------
        HttpEntity<?> entity;
        JSONObject input = new JSONObject();
        input.put("url", url);
        input.put("headers", headers);
        input.put("body", bodyNode);
        record.setInput(input.toString());
        if ("GET".equals(method)) {
            entity = new HttpEntity<>(headers);
        } else {
            entity = new HttpEntity<>(bodyNode.toString(), headers);
            log.info("HTTP request body: {}", bodyNode.toString());
        }


        ResponseEntity<String> resp = restTemplate.exchange(
                url,
                HttpMethod.valueOf(method),
                entity,
                String.class
        );

        // -------- response --------
        ObjectNode result = objectMapper.createObjectNode();
        result.put("status", resp.getStatusCodeValue());
        String res = resp.getBody();
        try {
            record.setOutput(JSONObject.parse(res).toString());
        }catch (Exception e){
            record.setOutput(res);
        }
        try {
            result.set("body", objectMapper.readTree(res));
        } catch (Exception e) {
            result.put("body", resp.getBody());
        }
        record.setStatus(ExecutorStatus.SUCCESS);
        return result.toString();
    }


    // ================= helper =================

    private JsonNode parseContext(String ctx) {
        try {
            return (ctx == null || ctx.isBlank())
                    ? objectMapper.createObjectNode()
                    : objectMapper.readTree(ctx);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid FlowInstance.context JSON", e);
        }
    }

    /**
     * 支持 ${context.xxx}""
     */
    private String resolve(String value, JsonNode context) {
        return TemplateResolver.resolve(value, context);

    }

    private Object cast(String value, String type) {
        return switch (type) {
            case "NUMBER" -> value.contains(".") ? Double.valueOf(value) : Long.valueOf(value);
            case "BOOLEAN" -> Boolean.valueOf(value);
            case "STRING" -> value;
            default -> value;
        };
    }

    private String text(JsonNode cfg, String key) {
        if (!cfg.hasNonNull(key) || cfg.get(key).asText().isBlank()) {
            throw new IllegalArgumentException("Missing config field: " + key);
        }
        return cfg.get(key).asText();
    }

    private JsonNode resolveTemplate(JsonNode template, JsonNode context) {
        if (template.isTextual()) {
            String v = template.asText();
            return new TextNode(resolve(v, context));
        }

        if (template.isObject()) {
            ObjectNode obj = objectMapper.createObjectNode();
            template.fields().forEachRemaining(e ->
                    obj.set(e.getKey(), resolveTemplate(e.getValue(), context))
            );
            return obj;
        }

        if (template.isArray()) {
            ArrayNode arr = objectMapper.createArrayNode();
            template.forEach(n -> arr.add(resolveTemplate(n, context)));
            return arr;
        }

        return template;
    }


}
