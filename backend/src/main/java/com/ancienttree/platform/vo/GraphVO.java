package com.ancienttree.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 单案例图谱视图对象。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "单案例知识图谱")
public class GraphVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "节点列表")
    private List<GraphNodeVO> nodes;

    @Schema(description = "关系列表")
    private List<GraphLinkVO> links;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "图谱节点")
    public static class GraphNodeVO implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "节点唯一ID", example = "4:7b2b4d0d-52a6-4e64-8f0b-1d9f8e98b85b:12")
        private String id;

        @Schema(description = "节点显示标签", example = "海淀区某街道路侧银杏复壮案例")
        private String label;

        @Schema(description = "节点名称", example = "海淀区某街道路侧银杏复壮案例")
        private String name;

        @Schema(description = "节点类型中文名", example = "案例")
        private String type;

        @Schema(description = "节点原始类型", example = "Case")
        private String rawType;

        @Schema(description = "节点属性")
        private Map<String, Object> properties;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "图谱关系")
    public static class GraphLinkVO implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "起始节点ID", example = "4:7b2b4d0d-52a6-4e64-8f0b-1d9f8e98b85b:12")
        private String source;

        @Schema(description = "目标节点ID", example = "4:7b2b4d0d-52a6-4e64-8f0b-1d9f8e98b85b:19")
        private String target;

        @Schema(description = "关系中文显示名", example = "属于树种")
        private String type;

        @Schema(description = "关系底层英文编码", example = "BELONGS_TO_SPECIES")
        private String typeCode;

        @Schema(description = "源节点ID")
        private String sourceId;

        @Schema(description = "目标节点ID")
        private String targetId;

        @Schema(description = "源节点名称")
        private String sourceName;

        @Schema(description = "目标节点名称")
        private String targetName;

        @Schema(description = "关系类型")
        private String relationType;

        @Schema(description = "关系名称")
        private String relationName;

        @Schema(description = "关系标签")
        private String label;

        @Schema(description = "关系悬浮提示")
        private String tooltipText;

        public GraphLinkVO(String source, String target, String type, String typeCode) {
            this.source = source;
            this.target = target;
            this.type = type;
            this.typeCode = typeCode;
            this.sourceId = source;
            this.targetId = target;
            this.relationType = typeCode;
            this.relationName = type;
            this.label = type;
        }
    }
}
