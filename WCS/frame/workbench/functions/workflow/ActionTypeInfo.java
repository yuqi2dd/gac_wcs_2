package workbench.functions.workflow;

import java.util.Locale;

import org.springframework.context.i18n.LocaleContextHolder;

import workbench.entities.constants.WfConstantsImpl;



/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-7
 */
public class ActionTypeInfo {
	String id;
	String name;
	String description;
	String descriptionEn;
	boolean hidden;
	boolean needCheckAuth;
	boolean global;
	int owfActionId;
	String tag;
	String screen;
	boolean auto;
	
	/**
	 * should this action be logged as workflow history
	 */
	boolean needRecord;
	
	public String getDescription() {
		return description;
	}
	public String getDescriptionI18N() {
		Locale locale = LocaleContextHolder.getLocale();
		if(Locale.US.equals(locale)) {
			return getDescriptionEn();
		}else {
			return getDescription();
		}
	}
	
	public void setDescription(String description) {
		this.description = description;
	}
	public String getDescriptionEn() {
		return descriptionEn;
	}

	public void setDescriptionEn(String descriptionEn) {
		this.descriptionEn = descriptionEn;
	}

	public String getScreen(){
		return screen;
	}
	public void setScreen(String screenURL){
		screen=screenURL;
	}
	public String getId() {
		return id;
	}
	
	public void setId(String id) {
		this.id = id;
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}

	public int getOwfActionId() {
		return owfActionId;
	}

	public void setOwfActionId(int wfActionId) {
		this.owfActionId = wfActionId;
	}	
	
	public boolean isHidden(){
		return hidden;
	}
	
	public void setHidden(boolean hidden){
		this.hidden = hidden;
	}
	
	public String getTag(){
		return tag;
	}
	
	public void setTag(String tag){
		this.tag = tag;
	}
	
	public boolean isNeedRecord(){
		if(id.startsWith(WfConstantsImpl.SYS_ID_PREFIX))
			return false;
		return needRecord;
	}
	
	public void setNeedRecord(boolean needRecord){
		this.needRecord = needRecord;
	}

	public boolean isNeedCheckAuth() {
		return needCheckAuth;
	}

	public void setNeedCheckAuth(boolean needCheckAuth) {
		this.needCheckAuth = needCheckAuth;
	}

	public boolean isGlobal() {
		return global;
	}

	public void setGlobal(boolean global) {
		this.global = global;
	}
		
	public boolean isAuto(){
		return auto;
	}
	
	public void setAuto(boolean auto){
		this.auto = auto;
	}
	
	public String toString(){
		return "id=" + getId() +
				", name=" + getName() +
				", description=" + getDescription() +
				", hidden=" + isHidden() +
				", needCheckAuth" + isNeedCheckAuth() +
				", global" + isGlobal() +
				", wfActionId" + getOwfActionId() +
				", tag=" + getTag() +
				", auto=" + isAuto();
	}
	public int getNameLength(){
		if(name!=null){
			return name.length();
		}
		return 0;
	}
	public int getDescLen(){
		if(description!=null){
			return description.length();
		}
		return 0;
	}
	
}
