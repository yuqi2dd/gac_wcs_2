package workbench.functions.reui.input;

public class OptionItem {

	private String key;
	private String value;
	private boolean invalidVal;
	private boolean check;
	
	
	public OptionItem(boolean check, boolean invalidVal, String key, String value) {
		super();
		this.invalidVal = invalidVal;
		this.check = check;
		this.key = key;
		this.value = value;
	}
	
	
	public boolean isInvalidVal() {
		return invalidVal;
	}


	public void setInvalidVal(boolean invalidVal) {
		this.invalidVal = invalidVal;
	}


	public boolean isCheck() {
		return check;
	}
	public void setCheck(boolean check) {
		this.check = check;
	}
	public String getKey() {
		return key;
	}
	public void setKey(String key) {
		this.key = key;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	
	
}
