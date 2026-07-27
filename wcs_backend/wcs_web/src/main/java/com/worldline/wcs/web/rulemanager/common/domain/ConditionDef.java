package com.worldline.wcs.web.rulemanager.common.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;

/** 决策表条件列定义。 */
public class ConditionDef {

    private String key;
    private String seq;
    private RuleAttribute attribute;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    /** 属性对象可能带 entity 环，禁止直接序列化；API 用扁平 DTO。 */
    @JsonIgnore
    public RuleAttribute getAttribute() {
        return attribute;
    }

    public void setAttribute(RuleAttribute attribute) {
        this.attribute = attribute;
    }
}
