package workbench.core.web;

public class DefaultWebflow implements IWebflow{
	static final DefaultWebflow SINGLETON = new DefaultWebflow();
	
	public Object getNextView(WebContext context, String dispatchMethod, String viewName) {
		if(VIEW_DEFAULT.equals(viewName))
			return null;
		return new WebEventResult(dispatchMethod,viewName);
	}
}
