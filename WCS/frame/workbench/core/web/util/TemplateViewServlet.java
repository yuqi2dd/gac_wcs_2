package workbench.core.web.util;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.servlet.HttpServletBean;

import workbench.core.web.IWebflow;
import workbench.core.web.WebContext;
import workbench.core.web.WebEngine;
import workbench.core.web.WebEventResult;
import workbench.core.web.tpl.WebTemplateManager;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-2-24
 */
public class TemplateViewServlet extends HttpServletBean{

	private static final long serialVersionUID = 3453430407951773711L;
	
	String encoding;

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		process(request,response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		process(request, response);
	}
	
	public void setEncoding(String encoding){
		this.encoding = encoding;
	}
	
	
	public void process(HttpServletRequest request, HttpServletResponse response){
		//response.setCharacterEncoding("GBK");
		response.setContentType("text/html");
		WebEventResult result = WebEngine.getInstance().process(request,response);
		if(result != null){
			if(IWebflow.DISPATCH_METHOD_FORWARD.equals(result.getDispatchMethod())){
				WebUtils.forward(result.getUrl(),request,response);
			}else if(IWebflow.DISPATCH_METHOD_REDIRECT.equals(result.getDispatchMethod())){
				WebUtils.redirect(result.getUrl(),request,response);
			}else{
				throw Exceptions.code("web.err_unknown_dispatch_method").param(result.getDispatchMethod());
			}
		}else{
			String uri = WebUtils.getVirtualRequestURI(request);
			WebContext webContext = WebEngine.getInstance().getWebContext(request,response,null);
			WebTemplateManager.getInstance().render(uri,null,webContext);
		}
	}
}