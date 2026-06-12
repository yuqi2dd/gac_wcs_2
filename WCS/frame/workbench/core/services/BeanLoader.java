package workbench.core.services;

import workbench.core.services.spi.PostfixBeanLoader;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

public class BeanLoader {
	static IBeanLoader _instance;
	
	public static IBeanLoader getInstance(){
		if(_instance == null)
			throw Exceptions.code("service.err_bean_loader_not_inited");
		return _instance;
	}
	
	public static void registerBeanLoader(IBeanLoader loader){
		Debug.check(loader);
		_instance = loader;
	}
	
	public static Object getBean(String name){
		return getInstance().getBean(name);
	}
	
	static String mapBeanName(Class clazz){
		String name = clazz.getName();
		int pos = name.lastIndexOf('.');
		if(pos > 0)
			name = name.substring(pos+1); 
		return name.substring(0,1).toLowerCase()+name.substring(1);		
	}
	
	public static Object getBean(Class clazz){
		return getBean(mapBeanName(clazz));
	}
	
	public static boolean containsBean(String name){
		return getInstance().containsBean(name);
	}
	
	public static boolean containsBean(Class clazz){
		return containsBean(mapBeanName(clazz));
	}
	
	public static IBeanLoader postfix(String postfix){
		return new PostfixBeanLoader(postfix);
	}
}

