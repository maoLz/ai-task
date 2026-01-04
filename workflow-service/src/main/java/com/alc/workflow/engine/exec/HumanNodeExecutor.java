package com.alc.workflow.engine.exec;

import com.alc.model.flow.*;
import com.alc.workflow.dto.FlowExecContext;
import com.alc.workflow.engine.exec.NodeExecutor;
import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

@Component
public class HumanNodeExecutor implements NodeExecutor {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public String execute(FlowExecContext context) throws Exception {
        FlowNode node = context.getCurrentNode();
        FlowInstance instance = context.getFlowInstance();
        NodeExecutorRecord record = context.getCurrentRecord();
        if(record.getStatus() == ExecutorStatus.RUNNING){
            record.setStatus(ExecutorStatus.WAITING);
        }else if(record.getStatus() == ExecutorStatus.WAITING){
            Map<String, Object> humanParam = context.getRequest().getHumanParam();
            String action = (String) humanParam.get("action");
            ActionType actionType = ActionType.valueOf(action);
            record.setAction(actionType);
            if(actionType == ActionType.GOTO){
                record.setNextNodeKey((String) humanParam.get("nextNodeKey"));
            }
            record.setStatus(ExecutorStatus.SUCCESS);
            return JSON.toJSONString(context.getRequest().getHumanParam());

        }
        return "";
    }



}
