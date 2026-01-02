package com.alc.model.flow;

import com.alc.model.BaseModel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "flow_edge")
@Getter
@Setter
public class FlowEdge extends BaseModel {

    @Column(nullable = false)
    private Long flowId;

    @Column(nullable = false)
    private String sourceNodeKey;

    @Column(nullable = false)
    private String targetNodeKey;

    private Long fromNodeId;

    private Long toNodeId;

    private String conditionExpression;
}
