package workbench.functions.infmodule.online.query;
/**
 * 
 * @author cn01350
 *
 */
public class FieldItem {
  String name;//name="$_lineSize"为专用域名，其表示
  String showName;
  int length;
  String type="ans";
  boolean isDetailItem=true; //是否是明细中的域
  boolean isInputItem=false;//是否是输入条件列
  boolean isListItem=false;//是否在输出域的List列表中显示
  boolean isNullable=true;//是否可空
  int precision;
  String iotype="o";
  public FieldItem(String name,String showname,int len,String type){
	  this.name=name;
	  this.showName=showname;
	  this.length=len;
	  this.type=type;
  }
  
  public String getIotype() {
	return iotype;
}

public void setIotype(String iotype) {
	this.iotype = iotype;
}

public FieldItem()
{}
	  
  //add for test
  public FieldItem(String name,String showname,int len,String type,boolean isInputItem,boolean isDetailItem){
	  this.name=name;
	  this.showName=showname;
	  this.length=len;
	  this.type=type;
	  this.isInputItem=isInputItem;
	  this.isDetailItem=isDetailItem;
  }
  public boolean isListItem() {
	return isListItem;
}

public void setListItem(boolean isListItem) {
	this.isListItem = isListItem;
}


public void setDetailItem(boolean isDetailItem) {
	this.isDetailItem = isDetailItem;
}

public void setInputItem(boolean isInputItem) {
	this.isInputItem = isInputItem;
}

public String getName(){
	  return this.name;
  }
  public void setName(String name){
	  this.name=name;
  }
  public String getShowName(){
	  return this.showName;
  }
  public void setShowName(String name){
	  this.showName=name;
  }
  public String getType(){
	  return this.type;
  }
  public void setType(String type){
	  this.type=type;
  }
  public int getLength(){
	  return this.length;
  }
  public void setLength(int length){
	  this.length=length;
  }
  public boolean getIsDetailItem(){
	  return this.isDetailItem;
  }
  public void setIsDetailItem(boolean isdetail){
	  this.isDetailItem=isdetail;
  }
  public boolean getIsInputItem(){
	  return this.isInputItem;
  }
  public void setIsInputItem(boolean isInput){
	  this.isInputItem=isInput;
  }
public boolean isNullable() {
	return isNullable;
}
public void setNullable(boolean isNullable) {
	this.isNullable = isNullable;
}
public int getPrecision() {
	return precision;
}
public void setPrecision(int precision) {
	this.precision = precision;
}
  

}
