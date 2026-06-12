package workbench.core.services.spi;

import workbench.core.services.BeanLoader;
import workbench.core.services.IBeanLoader;
import workbench.exceptions.Debug;

public class PostfixBeanLoader implements IBeanLoader{
	String postfix;
	IBeanLoader loader;
	
	public PostfixBeanLoader(String postfix){
		Debug.check(postfix);
		this.postfix = postfix;
	}
	
	public PostfixBeanLoader(String postfix, IBeanLoader loader){
		this(postfix);
		this.loader = loader;
	}
	
	public Object getBean(String name){
		if(loader == null)
			return BeanLoader.getBean(name+postfix);
		return loader.getBean(name+postfix);
	}
	
	public boolean containsBean(String name){
		if(loader == null)
			return BeanLoader.containsBean(name+postfix);
		return loader.containsBean(name+postfix);
	}
}