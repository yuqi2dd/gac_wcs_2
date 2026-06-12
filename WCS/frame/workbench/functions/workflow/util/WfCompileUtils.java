package workbench.functions.workflow.util;

import java.util.List;

import org.dom4j.Element;

import workbench.core.java.util.GenericBean;
import workbench.core.services.BeanLoader;
import workbench.core.services.IServiceCall;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-9
 */
public class WfCompileUtils {
	public static final String BEAN_NAME = "bean";
	public static final String CLASS_NAME = "class";
	
	public static Object compileHandler(Element handlerNode){
		if(handlerNode == null)
			return null;
		String beanName = handlerNode.attributeValue(BEAN_NAME);
		if(beanName != null)
			return (IServiceCall)BeanLoader.getBean(beanName);
		
		String className = handlerNode.attributeValue(CLASS_NAME);
		if(className == null)
			throw Exceptions.code("stateMachine.err_handler_no_class_arg").param(handlerNode);
		Object call = (Object)GenericBean.instantiate(className);
		List args = handlerNode.elements();
		if(args != null){
			GenericBean bean = new GenericBean(call);
			int i,n=args.size();
			for(i=0;i<n;i++){
				Element arg = (Element)args.get(i);
				String argName = arg.getName();
				String argValue = arg.getText();
				bean.setPropertyValue(argName,argValue);
			}
		}
		return call;		
	}
}
