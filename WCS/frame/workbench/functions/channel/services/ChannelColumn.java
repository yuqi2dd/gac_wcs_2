package workbench.functions.channel.services;

public class ChannelColumn {
private String columnName=null;
private boolean isMutiple=false;
private String originalName=null;
private boolean isSystem=false;
private int minSize=-1;//minSize和maxSize都是实现返回某个数值末几位功能中描述返回字段开始index和结束index的数值 都为-1表示不限制该字段 返回整个字段
private int maxSize=-1;
private int index=0;
private String prefix=null;
private String replaceName=null;
public String getPrefix() {
	return prefix;
}
public void setPrefix(String prefix) {
	this.prefix = prefix;
}
public int getIndex() {
	return index;
}
public void setIndex(int index) {
	this.index = index;
}
public String getColumnName() {
	return columnName;
}
public void setColumnName(String columnName) {
	this.columnName = columnName;
}
public boolean isMutiple() {
	return isMutiple;
}
public void setMutiple(boolean isMutiple) {
	this.isMutiple = isMutiple;
}
public boolean isSystem() {
	return isSystem;
}
public void setSystem(boolean isSystem) {
	this.isSystem = isSystem;
}
public int getMaxSize() {
	return maxSize;
}
public void setMaxSize(int maxSize) {
	this.maxSize = maxSize;
}
public int getMinSize() {
	return minSize;
}
public void setMinSize(int minSize) {
	this.minSize = minSize;
}
public String getOriginalName() {
	return originalName;
}
public void setOriginalName(String originalName) {
	this.originalName = originalName;
}

public String getReplaceName() {
	if(replaceName==null){
		if(isSystem&&originalName.indexOf(".")!=-1){
           replaceName= originalName.split("\\.",2)[1];
		}else{
			replaceName=originalName;
		}
	}
	return replaceName;
}
public void setReplaceName(String replaceName) {
	this.replaceName = replaceName;
}

}
