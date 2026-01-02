package com.alc.model.api;

import com.alc.model.BaseModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "api_tag")
@Getter
@Setter
public class ApiTagEntity extends BaseModel {

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "color")
    private String color;

    @Column(name = "description")
    private String description;
}
