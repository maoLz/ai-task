package com.alc.model.flow;

import com.alc.model.BaseModel;
import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

@Entity
@Table(name = "flow_instance")
@Getter
@Setter
public class FlowInstance extends BaseModel {

    @Column(nullable = false)
    private Long flowId;

    private Integer flowVersion;

    private String businessKey;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50)")
    private FlowInstanceStatus status;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "varchar(50)")
    private FlowOperationType flowOperationType;

    private Date startTime;

    private Date endTime;

    @Column(columnDefinition = "json")
    private String context;

    @Column(columnDefinition = "json")
    private String input;

    @Column(columnDefinition = "text")
    private String output;


}
