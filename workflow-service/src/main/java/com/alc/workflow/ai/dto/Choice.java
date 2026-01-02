package com.alc.workflow.ai.dto;

import lombok.Data;

import java.util.List;
@Data
public class Choice {

    private Integer index;
    private String finishReason;    // stop | length | tool_calls ...
    private Message message;
    private LogProbs logprobs;

}
