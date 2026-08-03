package com.ancienttree.platform.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AiDiagnosisTextRequestDTO {

    @Size(max = 100, message = "树种不能超过100字")
    private String treeSpecies;

    @Size(max = 1000, message = "症状描述不能超过1000字")
    @JsonAlias("description")
    private String symptoms;

    @Size(max = 300, message = "地点或生境不能超过300字")
    private String location;

    @Size(max = 1000, message = "补充说明不能超过1000字")
    private String notes;
}
