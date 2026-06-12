package workbench.core.web.tpl;

import workbench.core.services.BeanLoader;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-2-24
 */
public class WebTemplateManager {
	static ITemplateManager _manager = null;
	
	public static ITemplateManager getInstance(){
		if(_manager != null)
			return _manager;
		_manager = (ITemplateManager)BeanLoader.getBean(WebTemplateManager.class);
		return _manager;
	}
}