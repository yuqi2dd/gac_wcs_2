package workbench.core.ext.freemrker;

import workbench.exceptions.global.exceptions.Exceptions;
import freemarker.ext.beans.BeansWrapper;
import freemarker.template.TemplateException;
import freemarker.template.TemplateHashModel;

public class FreeMarkerUtils {
	
	public static TemplateHashModel getStaticModel(String className){

		BeansWrapper wrapper = BeansWrapper.getDefaultInstance();
		TemplateHashModel staticModels = wrapper.getStaticModels();
		try {
			return (TemplateHashModel) staticModels.get(className);
		} catch (TemplateException e) {
			throw Exceptions.source(e);
		}
	}	
}
