package workbench.core.model.ds;

import java.util.List;

public class GroupMeta {
	String groupField;
	String enumName;
	
	public String getGroupEnum() {
		return enumName;
	}
	public void setGroupEnum(String enumName) {
		this.enumName = enumName;
	}
	public String getGroupField() {
		return groupField;
	}
	public void setGroupField(String groupField) {
		this.groupField = groupField;
	}

	public List getEnumData(){
		if(enumName == null)
			return null;
		return EnumLoader.getInstance().loadByName(enumName).getData();
	}
}
