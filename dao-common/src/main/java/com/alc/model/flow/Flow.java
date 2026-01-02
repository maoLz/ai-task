package com.alc.model.flow;

import com.alc.model.BaseModel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "flow")
@Getter
@Setter
public class Flow extends BaseModel {

    @Column(nullable = false)
    private String name;

    @Column(unique = true)
    private String code;

    private String description;

    @Column(nullable = false)
    private Integer flowVersion;

    @Enumerated(EnumType.STRING)
    private FlowStatus status;

    private Long createdBy;

    @Column(columnDefinition = "TEXT")
    private String contextConfig;
}

