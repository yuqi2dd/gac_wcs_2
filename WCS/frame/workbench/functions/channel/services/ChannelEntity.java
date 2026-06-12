package workbench.functions.channel.services;




public class ChannelEntity implements IChannelEntity{
private String channelName;//渠道名称
private IChannelFilter filter;//渠道过滤实现类实例
//private IContentTemplate  template;//渠道模板实现类实例
private IChannel channel;//单笔实现类实例
private IContent  content;
private String templateClassName;
private String actionTypeName;
private IValidator validator;//内容校验器
//private IContentHelper mch =(ILetterContentHelper) BeanLoader.getBean("ILetterContentHelper");
public ChannelEntity(String name){
	channelName=name;
}
public void setChannelName(String name){
	this.channelName=name;
	
}
public String getChannelName(){
	return this.channelName;
}
public IChannelFilter getfilter() {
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
public IContentTemplate getTemplate() {
	try{
		return (IContentTemplate)Class.forName(templateClassName).newInstance();
		
		}catch(Exception e){
			e.printStackTrace();
		}
	return null;
}
public void setTemplate(String className) {
	try{
//	IContentTemplate template=(IContentTemplate)Class.forName(className).newInstance();
//	this.template = template;
	this.templateClassName=className;
	}catch(Exception e){
		e.printStackTrace();
	}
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
public IChannel getChannel() {
	return channel;
}
public void setChannel(String className) {
	try{
		IChannel channel=(IChannel)Class.forName(className).newInstance();
		this.channel = channel;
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
