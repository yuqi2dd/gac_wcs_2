package workbench.core.web.spi;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import workbench.core.web.IEngineURL;
import workbench.core.web.IEngineURLBuilder;
import workbench.core.web.WebConstants;
import workbench.core.web.IEngineURL.IPageURL;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2005-10-19
 */
public class EngineURLBuilder implements IEngineURLBuilder,WebConstants{
	String defaultEnginePath = WEB_ENGINE_URL;
	
	String getContextPath(HttpServletRequest request){
		String ctxPath = request.getContextPath();
		if(ctxPath == null)
			ctxPath = "";
		while(ctxPath.endsWith("/") || ctxPath.endsWith("\\"))
			ctxPath = ctxPath.substring(0, ctxPath.length()-1);
		return ctxPath;
	}
	
	String getViewPath(HttpServletRequest request){
		String path = request.getRequestURI();
		int pos = path.indexOf("?");
		if(pos >= 0)
			path = path.substring(0,pos);
		return path;
	}
	
	String getEnginePath(HttpServletRequest request){
		String path = getViewPath(request);
		if(path.indexOf(WEB_ENGINE_PATH) >= 0){
			return path;
		}
		return getContextPath(request)+defaultEnginePath;
	}
	
	IPageURL getGobackURL(HttpServletRequest request){
		String gobackURL = request.getParameter(VAR_GOBACK_URL);
		if(gobackURL == null)
			return null;
		return new PageURL(gobackURL);
	}
	
	public String getDefaultEnginePath(){
		return defaultEnginePath;
	}
	
	public void setDefaultEnginePath(String enginePath){
		this.defaultEnginePath = enginePath;
	}
	
	public IEngineURL buildEngineURL(HttpServletRequest request, HttpServletResponse response){
		String contextPath = getContextPath(request);
		
		String viewPath = getViewPath(request);
		String enginePath = getEnginePath(request);
		
		String encoding = response.getCharacterEncoding();
		
		String objectName = request.getParameter(OBJECT_NAME_NAME);
		//String objectEvent = request.getParameter(OBJECT_EVENT);
		//String eventTarget = request.getParameter(EVENT_TARGET);
		String tpl = request.getParameter(TPL_NAME);
		if(tpl != null && tpl.indexOf(':')>= 0)
			tpl = tpl.substring(0,tpl.indexOf(':'));
		String relatedField = request.getParameter(VAR_RELATED_FIELD);
		String relatedFieldValue = request.getParameter(VAR_RELATED_FIELD_VALUE);
		String relatedNameField = request.getParameter(VAR_RELATED_NAME_FIELD);
		String ops = request.getParameter(VAR_OPS);
		
		
		List params = new ArrayList();
		if(objectName != null)
			params.add(new String[]{OBJECT_NAME_NAME, objectName});
		if(tpl != null)
			params.add(new String[]{TPL_NAME, tpl});
		if(relatedField != null)
			params.add(new String[]{VAR_RELATED_FIELD, relatedField});
		if(relatedFieldValue != null)
			params.add(new String[]{VAR_RELATED_FIELD_VALUE, relatedFieldValue});
		if(relatedNameField != null)
			params.add(new String[]{VAR_RELATED_NAME_FIELD, relatedNameField});
		if(ops != null)
			params.add(new String[]{VAR_OPS,ops});
		
		EngineURL engineURL = new EngineURL();
		engineURL.setBase(new PageURL(contextPath));
		engineURL.setView(new PageURL(viewPath));
		engineURL.setEngine(new PageURL(enginePath));		
		engineURL.setParams(params);
		engineURL.setBack(getGobackURL(request));
		
		engineURL.setEncoding(encoding);
		return engineURL;
	}
}
