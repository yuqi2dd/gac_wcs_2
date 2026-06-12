package workbench.core.web;

public interface IWebflow {
	String VIEW_DEFAULT = "default";
	
	
	String DISPATCH_METHOD_FORWARD = "forward";
	String DISPATCH_METHOD_REDIRECT = "redirect";
	
	public Object getNextView(WebContext context, String dispatchMethod, String viewName);
}