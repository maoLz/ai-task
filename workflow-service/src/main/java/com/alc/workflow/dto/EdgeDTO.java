package com.alc.workflow.dto;

import lombok.*;

@Getter
@Setter
public class EdgeDTO {

    private String source;

    private String target;

    private String conditionExpression;
}
