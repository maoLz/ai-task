package com.alc.model.flow;

import com.alc.model.BaseModel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "flow_node")
@Getter
@Setter
public class FlowNode extends BaseModel {

    @Column(nullable = false)
    private Long flowId;

    @Column(nullable = false)
    private String nodeKey;

    private String nodeName;

    @Column(columnDefinition = "varchar(50)")
    @Enumerated(EnumType.STRING)
    private NodeType nodeType;

    @Column(columnDefinition = "varchar(50)")
    @Enumerated(EnumType.STRING)
    private ExecutorType executorType;

    @Column(columnDefinition = "json")
    private String config;

    private Integer positionX;

    private Integer positionY;

    private Integer sortNo;


}
