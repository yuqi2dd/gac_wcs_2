package workbench.functions.infmodule.online.query;


import java.util.List;
import java.util.Map;

import workbench.core.java.util.GenericBean;
import workbench.core.model.ds.EnumLoader;

public class InputItem {
	String name;
	String showName;
	String enumName = null ; //下拉列表名字;
	String dataType;
	String caseId;
	/**
	 *
	 * n：	表示字段类型为数字，长度为4Bytes,无小数位
	   n-11.2	：表示字段类型为数字，长度为13Bytes,有两位小数位
	   数据右对齐存放，左补0，不放小数点，例如：
	   数字123456.78用n-10.2表示时内部数据为000012345678

	类型a表示字符型，

	a：	数据左对齐存放，右补空格。

	类型an表示数据中可同时包含数字/字符，按照字符处理，左对齐存放。

	类型ans表示数据中可同时包含数字/字符/双字节字符，按照字符处理，左对齐存放。
	对于双字节字符，请将SI/SO转换为空格
	
	 */
	String type="a";
	boolean nullable = true;
	int partId;
	int inputLength;
	int length;//
	String value;
	int precision;//
	String format="yyyyMMdd";
	
	public InputItem(int part,String itemname, String enumname,String datatype,int inputlength){
		partId = part;
		name=itemname;
		enumName=enumname;
		dataType=datatype;
		inputLength=inputlength;
		length=inputlength;
		}
	
	public InputItem(String itemname, String showName, String enumname, String datatype, int inputlength, boolean nullable) {
		name = itemname;
		enumName = enumname;
		dataType = datatype;
		this.showName = showName;
		this.nullable = nullable;
		inputLength = inputlength;
		length=inputlength;
	}
	//add for test
	public InputItem(int part_Id,String itemname,String enumname,String datatype,int inputlength,String value){
		partId=part_Id;
		name=itemname;
		enumName=enumname;
		dataType=datatype;
		inputLength=inputlength;
		length=inputlength;
		this.value=value;
		
		}
	//add for test
	public void setValue(String value){
		 this.value=value;
	}
	
	public int getInputLength(){
	   return this.inputLength;
	}
	public void setInputLength(int length){
		this.inputLength=length;
	}
	public int getLength(){
		  return this.length;
	}
	public void setLength(int length){
		this.length=length;
	}
/*	public int getPartId(){
		return this.partId;
	}
	public void setPartId(int part_id){
		this.partId=part_id;
	}*/
	public void setName(String itemName){
		this.name=itemName;
	}
	public String getName(){
		return this.name;
	}
	public void setShowName(String showname){
		this.showName=showname;
	}
	public String getShowName(){
		return this.showName;
	}
	public void setEnumName(String enum_name){
		this.enumName=enum_name;
	}
	public String getEnumName(){
		return this.enumName;
	}
	public void setType(String type){
		this.type=type;
	}
	public String getType(){
		return this.type;
	}
	public void setDataType(String datatype){
		this.dataType=datatype;
	}
	public String getDataType(){
		return this.dataType;
	}
	public List getEnumDataList(){
		return EnumLoader.getInstance().loadByName("List",this.enumName).getData();
	}
	
	public Map getEnumDataMap(){
		return EnumLoader.getInstance().loadByName("List",this.enumName).getDataMap();
	}
	public boolean isNullable() {
		return nullable;
	}
	public void setNullable(boolean nullable) {
		this.nullable = nullable;
	}

	public int getPrecision() {
		return precision;
	}

	public void setPrecision(int precision) {
		this.precision = precision;
	}
	
	public InputItem(InputItem ii){
		GenericBean obj=new GenericBean(this);
		obj.copyPropertiesFrom(ii);
	}
	public String getValueType(){
		if(value!=null&&value.startsWith("_$")){
			return "Y";
		}else{
			return "N";
		}
	}
	public String getValue(){
		if(value!=null&&value.startsWith("_$")){
			return value.substring(2);
		}else{
			return value;
		}
	}

	public String getFormat() {
		return format;
	}

	public void setFormat(String format) {
		this.format = format;
	}
	
}
