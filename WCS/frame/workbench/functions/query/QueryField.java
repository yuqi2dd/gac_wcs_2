package workbench.functions.query;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.model.ds.EnumLoader;
import workbench.core.model.ds.EnumMeta;

/**
 * Document ME!!!
 * @author WangTao 
 * @date 2011-12-26
 */
public class QueryField{
	public static final String OPERATOR_LIKE="like";
	public static final String OPERATOR_BETWEEN="between";
	public static final String OPERATOR_IN="in";
	
	public static final String FIELD_TYPE_DATE="Date";
	public static final String FIELD_TYPE_DATETIME="DateTime";
	
	private String fieldName;
	private String labelName;
	private String extraFrom;
	private String realFieldName;
	private String dataType;
	private String operators;
	private String enumName;
	private String extraCondition;
	private boolean tempEnum=false;
	private boolean enumNullValue=true;  //jayce 20120303下拉列表是否需要空值，true表示有，false表示无
	private List extraFromEntity=new ArrayList();
	
	public String getFieldName() {
		return fieldName;
	}
	public void setFieldName(String fieldName) {
		this.fieldName = fieldName;
	}
	
	public String getLabelName()
	{
		return labelName;
	}
	public void setLabelName(String labelName)
	{
		this.labelName = labelName;
	}
	
	public String getExtraFrom()
	{
		return extraFrom;
	}
	public void setExtraFrom(String extraFrom)
	{
		this.extraFrom = extraFrom;
	}
	public String getRealFieldName() {
		if(realFieldName==null)
			return fieldName;
		return realFieldName;
	}
	public void setRealFieldName(String realFieldName) {
		this.realFieldName = realFieldName;
	}
	public String getDataType() {
		return dataType;
	}
	public void setDataType(String dateType) {
		this.dataType = dateType;
	}
	public String getOperators() {
		return operators;
	}
	public List<String> getOperatorList() {
		if(operators!=null) {
			return Arrays.asList(operators.split(","));
		}
		return new ArrayList<String>();
	}
	public void setOperators(String operators) {
		this.operators = operators;
	}
	public String getExtraCondition() {
		return extraCondition;
	}
	public void setExtraCondition(String extraCondition) {
		this.extraCondition = extraCondition;
	}
	public String getEnumName() {
		return enumName;
	}
	public void setEnumName(String enumName) {
		this.enumName = enumName;
	}
	
	public boolean isTempEnum() {
		return tempEnum;
	}
	public void setTempEnum(boolean tempEnum) {
		this.tempEnum = tempEnum;
	}
	public List getEnumDataList(){
		return getEnumMEta().getData();
	}
	private EnumMeta getEnumMEta() {
		if(isI18n()) {
			return EnumLoader.getInstance().loadByI18NName(this.enumName);
		}
		return EnumLoader.getInstance().loadByName(this.enumName);
	}
	private boolean isI18n() {
		// TODO Auto-generated method stub
		return false;
	}
 
	public List getExtraFromEntity() {
		return extraFromEntity;
	}
	public void setExtraFromEntity(List extraFromEntity) {
		this.extraFromEntity = extraFromEntity;
	}
	public boolean isEnumNullValue() {
		return enumNullValue;
	}
	public void setEnumNullValue(boolean enumNullValue) {
		this.enumNullValue = enumNullValue;
	}
 
}