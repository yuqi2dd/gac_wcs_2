package workbench.core.web.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.jsp.JspException;
import javax.servlet.jsp.tagext.BodyTagSupport;

import workbench.core.web.WebConstants;
import workbench.core.web.WebContext;
import workbench.core.web.tpl.WebTemplateManager;
import workbench.exceptions.Versions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-2-24
 */
public class WebTemplateTag extends BodyTagSupport{
	static final long serialVersionUID = Versions.WEB_VERSION;
	
	String src;
	
	public void setSrc(String src){
		this.src = src;
	}
	
	public int doStartTag() throws JspException {
		WebContext context = (WebContext)pageContext.getRequest().getAttribute(WebConstants.VAR_CONTEXT);
		if(context == null){
			context = new WebContext();
			context.setRequest((HttpServletRequest)pageContext.getRequest());
			context.setResponse((HttpServletResponse)pageContext.getResponse());
		}
		context.setOut(pageContext.getOut());
		String uri = WebUtils.getVirtualPath(pageContext, src);
        WebTemplateManager.getInstance().render(uri,null,context);
        //pageContext.getServletContext().get
		return SKIP_BODY;
	}	
}
