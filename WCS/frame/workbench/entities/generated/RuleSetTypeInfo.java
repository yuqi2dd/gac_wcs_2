/*
 * Created on Dec 2, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.entities.generated;

import java.io.Serializable;
import java.util.Locale;
import java.util.Set;

import org.springframework.context.i18n.LocaleContextHolder;

/**
 * @author Ivan Yang
 *
 */
public class RuleSetTypeInfo implements Serializable {

	private String seq;//规则集类型的序号 由手工指定 应与规则集的定义文件(XML)同名
	private String ruleSetName;//规则集名称
	private String description;//规则集描述
	private String descriptionEn;//规则集英文描述
	private String curRuleSetSeq;
	private String preRuleSetSeq;
	private String scriptContent;
	
	private Set ruleSets;

	
	/**
	 * @return Returns the description.
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * @param description The description to set.
	 */
	public void setDescription(String description) {
		this.description = description;
	}

	public String getCurRuleSetSeq() {
		return curRuleSetSeq;
	}

	public void setCurRuleSetSeq(String curRuleSetSeq) {
		this.curRuleSetSeq = curRuleSetSeq;
	}

	public String getPreRuleSetSeq() {
		return preRuleSetSeq;
	}

	public void setPreRuleSetSeq(String preRuleSetSeq) {
		this.preRuleSetSeq = preRuleSetSeq;
	}

	public String getRuleSetName() {
		return ruleSetName;
	}

	public void setRuleSetName(String ruleSetName) {
		this.ruleSetName = ruleSetName;
	}

	public Set getRuleSets() {
		return ruleSets;
	}

	public void setRuleSets(Set ruleSets) {
		this.ruleSets = ruleSets;
	}

	public String getSeq() {
		return seq;
	}

	public void setSeq(String seq) {
		this.seq = seq;
	}

	public String getDescriptionEn() {
		return descriptionEn;
	}

	public void setDescriptionEn(String descriptionEn) {
		this.descriptionEn = descriptionEn;
	}
	
	public String getScriptContent() {
		return scriptContent;
	}

	public void setScriptContent(String scriptContent) {
		this.scriptContent = scriptContent;
	}

	public String getDescriptionI18N() {
		Locale locale = LocaleContextHolder.getLocale();
		if(Locale.US.equals(locale)) {
			return getDescriptionEn();
		}else {
			return getDescription();
		}
	}
	
}

