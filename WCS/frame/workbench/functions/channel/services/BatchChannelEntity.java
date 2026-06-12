package workbench.functions.channel.services;

import workbench.functions.content.services.IContentSQL;



public class BatchChannelEntity implements IChannelEntity{
private String channelName;//渠道名称
private IBatchChannel channel;//批量实现类实例
private IChannelFilter filter;//渠道过滤实现类实例
//private IContentTemplate  template;//渠道模板实现类实例
private IContent  content;
private String templateClassName;
private String actionTypeName;
private IValidator validator;//内容校验器
private IContentSQL ictSQL;
public BatchChannelEntity(String name){
	channelName=name;
}



public IContentSQL getIctSQL() {
	return ictSQL;
}



public void setIctSQL(String ictSQLClassName) {
	try{
		IContentSQL ictSQLClass=(IContentSQL)Class.forName(ictSQLClassName).newInstance();
		this.ictSQL = ictSQLClass;
		}catch(Exception e){
			e.printStackTrace();
		}
}



public void setChannelName(String name){
	this.channelName=name;
	
}
public String getChannelName(){
	return this.channelName;
}
public IChannelFilter getFilter() {
	return filter;
}
public void setFilter(String className) {
	try{
	IChannelFilter filter=(IChannelFilter)Class.forName(className).newInstance();
	this.filter = filter;
	}catch(Exception e){
		e.printStackTrace();
	}
}


public IBatchChannel getChannel() {
	return channel;
}
public void setChannel(String className) {
	try{
	IBatchChannel channel=(IBatchChannel)Class.forName(className).newInstance();
	this.channel = channel;
	}catch(Exception e){
		e.printStackTrace();
	}
}



public IContentTemplate getTemplate() {
	
	try{
		return (IContentTemplate)Class.forName(this.templateClassName).newInstance();
	
		}catch(Exception e){
			e.printStackTrace();
		}
	return null;
}
public void setTemplate(String className) {
//	try{
//		IContentTemplate template=(IContentTemplate)Class.forName(className).newInstance();
//		this.template = template;
//		}catch(Exception e){
//			e.printStackTrace();
//		}
	this.templateClassName=className;
}

public IContent getContent() {
	return content;
}

public void setContent(String className) {
	try{
		IContent content=(IContent)Class.forName(className).newInstance();
		this.content = content;
		}catch(Exception e){
			e.printStackTrace();
		}

}



public String getActionTypeName() {
	return actionTypeName;
}



public void setActionTypeName(String actionTypeName) {
	this.actionTypeName = actionTypeName;
}

public IValidator getValidator() {
	
	return validator;
}
public void setValidator(String className) {
	try{
		IValidator validator=(IValidator)Class.forName(className).newInstance();
		this.validator = validator;
		}catch(Exception e){
			e.printStackTrace();
		}
}

}
