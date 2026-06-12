package workbench.core.web.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.jsp.PageContext;

import org.apache.struts.upload.MultipartRequestWrapper;

import workbench.core.db.SQL;
import workbench.core.ext.ognl.OgnlExpression;
import workbench.core.ext.ognl.OgnlUtils;
import workbench.core.model.ds.FieldMeta;
import workbench.core.web.WebConstants;
import workbench.core.web.WebContext;
import workbench.exceptions.global.exceptions.Exceptions;

public class WebUtils implements WebConstants{
	public static void removeELListField(String listName, String fieldName, PageContext pageContext){
		List list = (List)pageContext.getAttribute(listName);
		if(fieldName != null && fieldName.length() > 0){
		    int i,n=list.size();
		    for(i=0;i<n;i++){
		    	FieldMeta field = (FieldMeta)list.get(i);
		    	if(field.getName().equals(fieldName)){
		    	   list.remove(i);
		    	   break;
		    	}
		    }
		}		
	}
	
	public static Object evaluateExpr(String expr, WebContext context){
		Map vars = new HashMap(2);
		vars.put(VAR_CONTEXT, context);
		vars.put(VAR_THIS_OBJ, context.getThisObj());
		return new OgnlExpression(expr).evaluate(vars);
	}
	
	public static String evaluateTemplate(String expr, WebContext context){
		return expr;
	}
	
	public static List evaluateExprList(List exprs, WebContext context){
		if(exprs == null)
			return null;
		if(exprs.isEmpty())
			return new ArrayList(0);
		Map vars = new HashMap(2);
		vars.put(VAR_CONTEXT, context);
		vars.put(VAR_THIS_OBJ, context.getThisObj());
		return OgnlUtils.evaluateList(exprs,vars);
	}
	
	public static SQL evaluateParams(SQL sql, WebContext context){
		String text = sql.getText();
		List params = sql.getParams();
		Map namedParams = sql.getNamedParams();

		Map vars = new HashMap(2);
		vars.put(VAR_CONTEXT, context);
		vars.put(VAR_THIS_OBJ, context.getThisObj());

		List paramValues = OgnlUtils.evaluateList(params,vars);
		Map namedParamValues = OgnlUtils.evaluateMapValues(namedParams, vars);
		
		return new SQL(text, paramValues).addNamedParams(namedParamValues);
	}
	
	public static List evaluateSQLParams(List sqls, WebContext context){
		if(sqls == null)
			return null;
		List ret = new ArrayList(sqls.size());
		int i,n=sqls.size();
		for(i=0;i<n;i++){
			SQL sql = (SQL)sqls.get(i);
			sql = evaluateParams(sql,context);
			ret.add(sql);
		}
		return ret;
	}
	
	public static String getVirtualPath(HttpServletRequest request, String path){
		if(path == null)
			return null;
		if(path.startsWith("/"))
			return path;
		String uri = request.getRequestURI();
		String contextPath = request.getContextPath();
		if(contextPath == null)
			contextPath = "";
		uri = uri.substring(contextPath.length());
		if(uri.endsWith("/"))
			return uri + path;
		int pos = uri.lastIndexOf('/');
		if(pos >= 0)
			uri = uri.substring(0,pos+1);
		return uri + path;
	}
	
	public static String getVirtualPath(PageContext pageContext, String path){
		return getVirtualPath((HttpServletRequest)pageContext.getRequest(),path);
	}
	
	public static String getVirtualRequestURI(HttpServletRequest request){
		String uri = request.getRequestURI();
		String contextPath = request.getContextPath();
		if(contextPath == null)
			contextPath = "";
		uri = uri.substring(contextPath.length());
		return uri;
	}
	
	public static void forward(String uri, HttpServletRequest request, HttpServletResponse response){
        if(request instanceof MultipartRequestWrapper)
            request = ((MultipartRequestWrapper)request).getRequest();
        RequestDispatcher rd = request.getSession().getServletContext().getRequestDispatcher(uri);
        try{
	        if(rd == null)
	        {
	            response.sendError(500,uri);
	            return;
	        } else
	        {
	            rd.forward(request, response);
	            return;
	        }		
        }catch(Exception e){
        	throw Exceptions.source(e);
        }
	}
	
	public static void redirect(String uri, HttpServletRequest request, HttpServletResponse response){
		try{
			response.sendRedirect(uri);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}	
}