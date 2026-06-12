package workbench.functions.common.web.servlet;

import java.io.IOException;
import java.util.Locale;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;

import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.java.util.GenericBean;

public class SetCharacterEncodingFilter implements Filter {
	protected static String encoding = null;

	protected FilterConfig filterConfig = null;

	protected boolean ignore = true;

	public void destroy() {
		this.encoding = null;
		this.filterConfig = null;
	}

	public void doFilter(ServletRequest request, ServletResponse response,
			FilterChain chain) throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request; 
		if (req.getHeader("X-Requested-With") != null && req.getHeader("X-Requested-With").equalsIgnoreCase("XMLHttpRequest")) { 
			request.setCharacterEncoding("utf-8"); 
		}
		else if(isWikiPage(request)){
			request.setCharacterEncoding("UTF-8");
		}else if (ignore || (request.getCharacterEncoding() == null)) {
			String encoding = selectEncoding(request);
			if (encoding != null) {
				request.setCharacterEncoding(encoding);
				Locale locale = request.getLocale();
				LocaleContextHolder.setLocale(locale);
				try {
					GenericBean bean = new GenericBean(response, false);
					Class[] paras = new Class[1];
					paras[0] = String.class;
					java.lang.reflect.Method m = response.getClass().getMethod(
							"setCharacterEncoding", paras);
					if (m != null)
						bean.safeSetPropertyValue("characterEncoding",
								encoding);
				} catch (Exception e) {
					// e.printStackTrace();
				}
				response.setContentType("charset=" + encoding);
			}
		}
		// Pass control on to the next filter
		// 加上try...catch解决出错无法返回的问题
		try {
			chain.doFilter(request, response);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}

	public static String getEncoding() {
		return encoding;
	}

	public void init(FilterConfig filterConfig) throws ServletException {
		this.filterConfig = filterConfig;
		this.encoding = filterConfig.getInitParameter("encoding");
		String value = filterConfig.getInitParameter("ignore");
		if (value == null)
			this.ignore = true;
		else if (value.equalsIgnoreCase("true"))
			this.ignore = true;
		else if (value.equalsIgnoreCase("yes"))
			this.ignore = true;
		else
			this.ignore = false;
	}

	protected String selectEncoding(ServletRequest request) {
		return (this.encoding);
	}
	
	protected HttpServletRequest getHttpServletRequest(ServletRequest request){
		return (HttpServletRequest)request;
	}
	
	private boolean isWikiPage(ServletRequest request){
		String url = getHttpServletRequest(request).getRequestURI();
		if(url.indexOf("JSPWiki")!= -1)
			return true;
		return false;
	}
	/*
	 * protected String selectEncoding2(ServletResponse response) {
	 * response.setContentType("text/html;charset=gb2312"); //)
	 * .setContentType("text/html;charset=gb2312"); return (this.encoding); }
	 */
}
