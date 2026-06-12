package workbench.core.model.ds;

import workbench.core.db.SQL;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

public class EntityRelation {
	public static final String TYPE_TO_ONE = "to-one";
	public static final String TYPE_TO_MANY = "to-many";
	public static final String TYPE_TO_MAPPING = "to-mapping";
	
	String name;
//	String url;
	String showName;
	boolean visible;
	String type;
	
	String relatedEntityName;
	String relatedField;
	String localField;
	String relatedNameField;
	String localNameField;
	SQL filter;
		
	public SQL getFilter(){
		return filter;
	}
	
	public void setFilter(SQL filter){
		this.filter = filter;
	}
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		Debug.check(name);
		this.name = name;
	}


	public String getShowName() {
		return showName;
	}


	public void setShowName(String showName) {
		Debug.check(showName);
		this.showName = showName;
	}
	
	public boolean isVisible(){
		return visible;
	}

	public void setVisible(boolean visible){
		this.visible = visible;
	}
	
	public String getType(){
		return type;
	}
	
	public boolean isToOne(){
		return TYPE_TO_ONE.equals(getType());
	}
	
	public boolean isToMany(){
		return TYPE_TO_MANY.equals(getType());
	}
	
	public boolean isToMapping(){
		return TYPE_TO_MAPPING.equals(getType());
	}
	
	public void setType(String type){
		if(!TYPE_TO_ONE.equals(type) && !TYPE_TO_MANY.equals(type) 
				&& !TYPE_TO_MAPPING.equals(type))
			throw Exceptions.code("ds.err_unknown_relation_type").param(type);
		this.type = type;
	}

	public String getLocalField() {
		return localField;
	}

	public void setLocalField(String localField) {
		this.localField = localField;
	}

	public String getRelatedEntityName() {
		return relatedEntityName;
	}

	public void setRelatedEntityName(String relatedEntityName) {
		this.relatedEntityName = relatedEntityName;
	}

	public String getRelatedField() {
		return relatedField;
	}

	public void setRelatedField(String relatedPkField) {
		this.relatedField = relatedPkField;
	}

	public String getLocalNameField() {
		return localNameField;
	}

	public void setLocalNameField(String localNameField) {
		this.localNameField = localNameField;
	}

	public String getRelatedNameField() {
		return relatedNameField;
	}

	public void setRelatedNameField(String relatedNameField) {
		this.relatedNameField = relatedNameField;
	}


/*	
	public String getUrl(Serializable pkValue){
		String s = pkValue == null ? "" : pkValue.toString();
		String viewUrl = StringUtils.replace(url,"${"+pkValue+"}",s);
		return viewUrl;
	}
*/	
}