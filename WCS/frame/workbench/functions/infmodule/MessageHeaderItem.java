package workbench.functions.infmodule;

public class MessageHeaderItem {
	  String name;
	  int length;
	  String type;
	  boolean isNullable=false;//ÊÇ·ñ¿É¿Õ
	  String value=null;
	  public MessageHeaderItem(boolean nullable, int length, String name, String type) {
		this.isNullable = nullable;
		this.length = length;
		this.name = name;
		this.type = type;
	}
	 public String getName(){
		  return this.name;
	  }
	  public void setName(String name){
		  this.name=name;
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
	public boolean getIsNullable() {
		return isNullable;
	}
	public void setNullable(boolean isNullable) {
		this.isNullable = isNullable;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public MessageHeaderItem(String name, int length, String type, boolean isNullable, String value) {
		super();
		this.name = name;
		this.length = length;
		this.type = type;
		this.isNullable = isNullable;
		this.value = value;
	}
	public MessageHeaderItem(MessageHeaderItem mhi) {
		this.name = mhi.getName();
		this.length = mhi.getLength();
		this.type = mhi.getType();
		this.isNullable = mhi.getIsNullable();
		this.value =mhi.getValue();
	}
	  
}
