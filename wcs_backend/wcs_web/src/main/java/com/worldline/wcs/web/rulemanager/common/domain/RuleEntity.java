package com.worldline.wcs.web.rulemanager.common.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

/** 规则定义中的业务实体（来自 ruleDef XML）。 */
public class RuleEntity {

    private String note;
    private String cls;
    private String alias;
    private List<RuleAttribute> attributes = new ArrayList<>();

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getCls() {
        return cls;
    }

    public void setCls(String cls) {
        this.cls = cls;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    /** 属性含反向 entity 引用，禁止进入 JSON。 */
    @JsonIgnore
    public List<RuleAttribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<RuleAttribute> attributes) {
        this.attributes = attributes;
    }
}
