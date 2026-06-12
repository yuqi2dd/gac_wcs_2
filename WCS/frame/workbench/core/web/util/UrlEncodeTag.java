package workbench.core.web.util;

import java.net.URLEncoder;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.PageContext;
import javax.servlet.jsp.tagext.BodyTagSupport;

import org.apache.taglibs.standard.lang.support.ExpressionEvaluatorManager;

import workbench.exceptions.Versions;
import workbench.exceptions.global.exceptions.Exceptions;

public class UrlEncodeTag extends BodyTagSupport{
	static final long serialVersionUID = Versions.WEB_VERSION;
	
	String var;
	String value;
	
	public void setVar(String var){
		this.var = var;
	}
	
	public void setValue(String value){
		this.value = value;
	}

	public int doStartTag() throws JspException {
        Object o = ExpressionEvaluatorManager.evaluate("value", value, java.lang.Object.class, this, pageContext);
        String s = o == null ? "" : o.toString();
        try{
        	s = URLEncoder.encode(s,pageContext.getResponse().getCharacterEncoding());
        }catch(Exception e){
        	throw Exceptions.source(e);
        }
        pageContext.setAttribute(var,s,PageContext.PAGE_SCOPE);
		return SKIP_BODY;
	}	
}
