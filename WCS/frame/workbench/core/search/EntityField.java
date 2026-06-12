package workbench.core.search;

import java.util.List;

public class EntityField {
 private String EntityClassName=null;
 private String FieldName=null;
 private String showName=null;
 private String operator=null;
 private boolean isSelect;
 private boolean isReturn;
 private int    ReturnID;
 private boolean isOrder;
 private int OrderID;
 private String orderType=null;
 private String Field_Value=null;
 private String type="String";
 private String validator="String";
 public EntityField(String FieldName,String operator,String value)
 {
	 this.setFieldName(FieldName);
	 this.setOperator(operator);
	 this.setField_Value(value);
	 
 }
 
 public EntityField(
		 String entityClassName,
		 String show_name,
		 String FieldName,
		 String operator,
		 String value,
		 boolean isS,
		 boolean isR,
		 int RID,
		 boolean isO,
		 int orderid,
		 String type,
		 String validator)
 {
	 
	 this.setEntityClassName(entityClassName);
	 this.setShowName(show_name);
	 this.setIsSelect(isS);
     this.setIsReturn(isR);
     this.setReturnID(RID);
     this.setIsOrder(isO);
     this.setOrderID(orderid);
	 this.setFieldName(FieldName);
	 this.setOperator(operator);
	 this.setField_Value(value);
	if(type!=null)  this.setType(type);
	if(validator!=null)  this.setValidator(validator);
 }
 public String getValidator()
 {
 	return this.validator;
 }
 public void setValidator(String type)
 {
 	this.validator=type;
 }
 public void setOrderType(String type)
 {
	 this.orderType=type;
 }
 public String getOrederType()
 {
	 return this.orderType;
 }
 public void setType(String Type)
 {
	 this.type=Type;
 }
 public String getType()
 {
	 return this.type;
 }
 public void setEntityClassName(String name)
 {
	 this.EntityClassName=name;
 }
 public String getEntityClassName()
 {
	 return this.EntityClassName;
 }
 public void setFieldName(String name)
 {
	 this.FieldName=name;
 }
 public String getFieldName()
 {
	 return this.FieldName;
 }
 public void setShowName(String show_Name)
 {
	  this.showName=show_Name;
 }
 public String getShowName()
 {
	 return this.showName;
 }
 public void setOperator(String op)
 {
	 this.operator=op;
 }
 public String getOperator()
 {
	 return this.operator;
 }
 public void setIsSelect(boolean isS)
 {
	 this.isSelect=isS;
 }
 public boolean getIsSelect()
 {
	return this.isSelect;
 }
 public void setIsReturn(boolean isS)
 {
	 this.isReturn=isS;
 }
 public boolean getIsReturn()
 {
	return this.isReturn;
 }
 public void setReturnID(int R_ID)
 {
	 this.ReturnID=R_ID;
 }
 public int getReturnID()
 {
	 return this.ReturnID;
 }
 public void setIsOrder(boolean isO)
 {
	 this.isOrder=isO;
 }
 public boolean getIsOrder()
 {
	 return this.isOrder;
 }
 public void setOrderID(int id)
 {
	 this.OrderID=id;
 }
 public int getOrderID()
 {
	 return this.OrderID;
 }
 public void setField_Value(String Fieldvalue)
 {
	 this.Field_Value=Fieldvalue;
 }
 public String getField_Value()
 {
	return this.Field_Value; 
 }
}
