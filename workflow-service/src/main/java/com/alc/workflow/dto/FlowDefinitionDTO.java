package com.alc.workflow.dto;

import java.util.List;

import com.alc.model.flow.FlowStatus;
import lombok.*;

@Getter
@Setter
public class FlowDefinitionDTO {

    private String name;

    private String code;

    private String description;

    private Integer flowVersion;

    private FlowStatus status;

    private String contextConfig;
}
