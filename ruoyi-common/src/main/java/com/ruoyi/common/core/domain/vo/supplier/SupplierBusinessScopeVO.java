package com.ruoyi.common.core.domain.vo.supplier;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 供应商主营业务分布 VO
 * - sunburstData: 旭日图树形数据 (L1→L2→L3)
 * - topL2List: 二级分类 TOP10 柱状图数据
 *
 * 数据来源: applyContent JSON → all.formData.businessDetails[]
 *
 * @author ruoyi
 */
public class SupplierBusinessScopeVO implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** 旭日图树形数据 [{name, value, children:[...]}] */
    private List<SunburstNode> sunburstData;

    /** 二级分类 TOP10 */
    private List<SupplierDashboardItemVO> topL2List;

    // ==================== getters & setters ====================

    public List<SunburstNode> getSunburstData() { return sunburstData; }
    public void setSunburstData(List<SunburstNode> sunburstData) { this.sunburstData = sunburstData; }

    public List<SupplierDashboardItemVO> getTopL2List() { return topL2List; }
    public void setTopL2List(List<SupplierDashboardItemVO> topL2List) { this.topL2List = topL2List; }

    /**
     * 旭日图树节点
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class SunburstNode implements Serializable
    {
        private static final long serialVersionUID = 1L;

        private String name;
        private Long value;
        private List<SunburstNode> children;

        public SunburstNode() {}

        public SunburstNode(String name, Long value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public Long getValue() { return value; }
        public void setValue(Long value) { this.value = value; }

        public List<SunburstNode> getChildren() { return children; }
        public void setChildren(List<SunburstNode> children) { this.children = children; }

        public void addChild(SunburstNode child) {
            if (this.children == null) this.children = new ArrayList<>();
            this.children.add(child);
        }
    }
}
