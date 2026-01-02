package com.alc.model.api;

import com.alc.common.HttpConstants;
import com.alc.model.BaseModel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "api_param")
@Getter
@Setter
public class ApiParamEntity extends BaseModel {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "api_id", nullable = false)
    private ApiEntity api;

    @Column(name = "name", nullable = false)
    private String name;

    /**
     * 参数来源：query / path / header / body
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "location", nullable = false,columnDefinition = "varchar(50)")
    private HttpConstants.ParamLocation location;

    /**
     * 参数类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false,columnDefinition = "varchar(50)")
    private HttpConstants.ParamType type;

    @Column(name = "required")
    private Boolean required = false;

    /**
     * JSON Schema（对象 / 嵌套结构）
     */
    @Lob
    @Column(name = "spec", columnDefinition = "TEXT")
    private String spec;

    /**
     * enum 定义（JSON）
     */
    @Lob
    @Column(name = "enum_def", columnDefinition = "TEXT")
    private String enumDef;

    @Column(name = "description", length = 1024)
    private String description;
}
