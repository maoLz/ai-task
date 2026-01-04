package com.alc.workflow.engine.exec;

import com.alc.model.flow.ExecutorStatus;
import com.alc.model.flow.FlowInstance;
import com.alc.model.flow.FlowNode;
import com.alc.model.flow.NodeExecutorRecord;
import com.alc.workflow.dto.FlowExecContext;

import java.util.Date;

/**
 * 节点执行器：负责执行 TASK 节点。
 * 返回 output（建议JSON字符串），FlowEngine 会写入 node_executor_record.output。
 */
public interface NodeExecutor {

    String execute(FlowExecContext context) throws Exception;
}
