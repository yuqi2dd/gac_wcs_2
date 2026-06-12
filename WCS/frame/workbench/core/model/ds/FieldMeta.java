package workbench.core.model.ds;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.db.SQL;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.functions.reui.IStatusModifiable;

public class FieldMeta  implements java.io.Serializable{
	String name;//实际程序中的名字
	String baseName;
	String showName;//页面显示的信息
	String enumName=null;//下拉列表的名字
	boolean editable;//可否编辑：true 可编辑，false 不可编辑
	boolean visible;//可否显示在页面，true 可显示，false  不可显示
	boolean listable;
	boolean viewable;
	boolean addable;
	boolean nullable;
	boolean orderable; //TODO remove.
	boolean queriable;
	boolean i18n;
	boolean isCompositeId;//对应复合主键的字段名称，用于查询时添加前缀，比如 id.taskTypeId
	List selectors;
	int maxLength;//input check
	int minLength;//input check
	String type;	
	String dataType; // for js validator
	boolean updatable; // this property will replace editable
	String idField; // for complex field
	String nameField; // for complex field
    int maxRange=0;
    int minRange=0;
	boolean showForEdit;
	//EnumMeta thisEnumMeta;
	public boolean isShowForEdit(){
		return showForEdit;
	}
	
	public void setShowForEdit(boolean showForEdit){
		this.showForEdit = showForEdit;
	}
	
	public boolean isQueriable(){
		return queriable;
	}
	
	public void setQueriable(boolean queriable){
		this.queriable = queriable;
	}


	
	public boolean isOrderable(){
		return orderable;
	}
	
	public void setOrderable(boolean orderable){
		this.orderable = orderable;
	}
	
	public String getDataType() {
		return dataType;
	}

	public void setDataType(String dataType) {
		this.dataType = dataType;
	}
   
	public int getMaxLength() {
		return maxLength;
	}
    public int getMaxRange(){
    	return maxRange;
    }
    public int getMinLength() {
		return minLength;
	}

	public void setMinLength(int minLength) {
		this.minLength = minLength;
	}

	public void setMaxRange(int max){
    	maxRange=max;
    }
    public int getMinRange(){
    	return minRange;
    }
    public void setMinRange(int min){
    	minRange=min;
    }
    
	public void setMaxLength(int maxLength) {
		this.maxLength = maxLength;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public boolean isNullable(){
		return nullable;
	}
	
	public void setNullable(boolean nullable){
		this.nullable = nullable;
	}
	
	public boolean isAddable(){
		return addable;
	}
	
	public void setAddable(boolean addable){
		this.addable = addable;
	}
	
	public boolean isListable() {
		return listable;
	}
	
	public void setListable(boolean listable) {
		this.listable = listable;
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
	
	public String getBaseName(){
		return baseName;
	}
	
	public void setBaseName(String baseName){
		this.baseName = baseName;
	}
	
	public String getShowName() {
		return showName;
	}
	
	public void setShowName(String showName) {
		this.showName = showName;
	}
	
	public boolean isViewable() {
		return viewable;
	}
	
	public void setViewable(boolean viewable) {
		this.viewable = viewable;
	}
	
	public boolean isEditable() {
		return editable;
	}
	public void setEditable(boolean editable){
		this.editable=editable;
	}

	
	public boolean isVisible() {
		return visible;
	}
	
	public void setVisible(boolean visible) {
		this.visible = visible;
	}
	
	public String getEnumName(){
		return this.enumName;
	}
    
	public void setEnumName(String enumname){
		this.enumName=enumname;
	}
	
	public String  getEnumNameI18N() {
		if(this.i18n==true)
			 return WebContextLocaleUtils.postFixLocale(enumName);
		return this.enumName;
	}
	
	public List getSelectors(){
		return selectors;
	}
	
	public void setSelectors(List selectors){
		this.selectors = selectors;
	}
	
	public boolean matchSelector(String selector){
		if(selectors == null)
			return false;
		return selectors.contains(selector);
	}

	public boolean isUpdatable() {
		return updatable;
	}

	public void setUpdatable(boolean updatable) {
		this.updatable = updatable;
	}

	public String getIdField() {
		return idField;
	}

	public void setIdField(String idField) {
		this.idField = idField;
	}

	public String getNameField() {
		return nameField;
	}

	public void setNameField(String nameField) {
		this.nameField = nameField;

	}
	/*public boolean equals(Object obj)
	{
		if(obj==null)
			return false;
	    if(((FieldMeta)obj).getName().equals(this.getName()))
		return true;
	    else
	    return false;
	}*/

	public boolean isCompositeId() {
		return isCompositeId;
	}

	public void setCompositeId(boolean isCompositeId) {
		this.isCompositeId = isCompositeId;
	}

/**
 * New method for enumType processing.
 * 
 */
	public String getEnumMetaType(){
		return getEnumMEta().getType();
	}
	public List getEnumDataList(){
		return getEnumMEta().getData();
	}
	public SQL getEnumDataSQL(){
		String sql=getEnumMEta().getSql();
		if(sql!=null)
			return SQL.begin().sql(sql).end();
		return null; 
	}
	public Map getEnumDataMap(){
		return getEnumMEta().getDataMap();
	}

	private EnumMeta getEnumMEta() {
		if(isI18n()) {
			return EnumLoader.getInstance().loadByI18NName(this.enumName);
		}
		return EnumLoader.getInstance().loadByName(this.enumName);
	}
 

	public boolean isI18n() {
		return i18n;
	}

	public void setI18n(boolean i18n) {
		this.i18n = i18n;
	}
	

}
