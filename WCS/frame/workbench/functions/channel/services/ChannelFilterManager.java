package workbench.functions.channel.services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import workbench.core.services.BeanLoader;
import workbench.exceptions.global.exceptions.Exceptions;

public class ChannelFilterManager {
private static Map chlFilMap=new HashMap(3) ;
private static ChannelFilterManager _instance;
public static ChannelFilterManager getInstance(){
	if(_instance!=null)
	{
		return _instance;
	}
	_instance=(ChannelFilterManager)BeanLoader.getBean(ChannelFilterManager.class);
	return _instance;
}
public ChannelFilterManager(){
	try {
		init();
	} catch (IOException e) {
		throw Exceptions.source(e);
	}
}
public IChannelFilter getChannelFilter(String name){
	if(chlFilMap!=null)
	{
		return (IChannelFilter)chlFilMap.get(name);
	}
	return null;
}
private void init() throws IOException{
	Properties properties = ChannelPropertieHelper.getProperties("/filterMapping.properties");
	chlFilMap.putAll(properties);
}
public HashMap produceSendList(){
	
	Set keySet=chlFilMap.keySet();
	Iterator it=keySet.iterator();
	List result=new ArrayList(keySet.size());
	HashMap resultMap=new HashMap(chlFilMap.size());
	while(it.hasNext()){
		String key=(String)it.next();
		if(!key.endsWith(".validator"))
		{
		    IChannelFilter filter=(IChannelFilter)chlFilMap.get(key);
		    List list=filter.produceSendList((IValidator)chlFilMap.get(key+".validator"));
		    resultMap.put(key,list);
		}

	}
	return resultMap;
}
}
