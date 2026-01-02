package com.alc.model.api;

import com.alc.common.HttpConstants;
import com.alc.model.BaseModel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Entity
@Table(name = "api")
@Getter
@Setter
public class ApiEntity extends BaseModel {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "path", nullable = false)
    private String path;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false)
    private HttpConstants.HttpMethod method;

    @Column(name = "description", length = 1024)
    private String description;

    /**
     * API 标签（标记）
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "api_tag_rel",
        joinColumns = @JoinColumn(name = "api_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<ApiTagEntity> tags;

}
