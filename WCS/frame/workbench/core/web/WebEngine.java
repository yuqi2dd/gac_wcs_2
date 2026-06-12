package workbench.core.web;

import java.io.Writer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.jsp.PageContext;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.core.web.spi.EngineURLBuilder;
import workbench.exceptions.global.exceptions.Exceptions;


public class WebEngine implements WebConstants{
	
	static WebEngine _instance = new WebEngine();
	
	Log logger = LogFactory.getLog(getClass());
	
	IEngineURLBuilder engineURLBuilder = new EngineURLBuilder();
	
	public static WebEngine getInstance(){
		return _instance;
	}
	
	public void setEngineURLBuilder(IEngineURLBuilder urlBuilder){
		this.engineURLBuilder = urlBuilder;
	}
	
	public IEngineURL buildEngineURL(HttpServletRequest request, HttpServletResponse response){
		IEngineURL engineURL = (IEngineURL)request.getAttribute(VAR_ENGINE_URL);
		if(engineURL == null){
			engineURL = engineURLBuilder.buildEngineURL(request,response);
			request.setAttribute(VAR_ENGINE_URL, engineURL);
		}
		return engineURL;
	}
	
	public String getObjectName(HttpServletRequest request){
		return request.getParameter(OBJECT_NAME_NAME);
	}
	
	public String getObjectEvent(HttpServletRequest request){
		return request.getParameter(OBJECT_EVENT_NAME);
	}
	
	public String getRelatedField(HttpServletRequest request){
		return request.getParameter(VAR_RELATED_FIELD);
	}
	
	public String getRelatedFieldValue(HttpServletRequest request){
		return request.getParameter(VAR_RELATED_FIELD_VALUE);
	}
	
	public String getRelatedNameField(HttpServletRequest request){
		return request.getParameter(VAR_RELATED_NAME_FIELD);
	}
	
	public String getOps(HttpServletRequest request){
		return request.getParameter(VAR_OPS);
	}
	
	public WebObjectManager getObjectManager(HttpServletRequest request){
		HttpSession session = request.getSession();
		synchronized(this){
			WebObjectManager om = (WebObjectManager)session.getAttribute(WebObjectManager.class.getName());
			if(om == null){
				om = new WebObjectManager();
				session.setAttribute(WebObjectManager.class.getName(),om);
			}
			return om;
		}
	}
	
	public WebObject getObject(HttpServletRequest request, HttpServletResponse response){
		String objectName = getObjectName(request);
		if(objectName == null){
			logger.info("web.no_object_name_arg::"+request.getRequestURI());
			return null;
		}
		
		WebObject thisObj = getObjectManager(request).getObject(objectName);
		request.setAttribute(VAR_THIS_OBJ, thisObj);
		return thisObj;
	}
	
/*	
	public HttpServletRequest getRootRequest(HttpServletRequest request){
		while(request instanceof HttpServletRequestWrapper){
			HttpServletRequest req = (HttpServletRequest)((HttpServletRequestWrapper)request).getRequest();
			if(req != null)
				request = req;
		}
		return request;
	}
		
	
	public String getEngineURL(HttpServletRequest request){
		//@info weblogic will change requestURI even in included jsp file
		String engineURL = (String)request.getAttribute(VAR_ENGINE_URL);
		if(engineURL != null)
			return engineURL;		
		String ctxPath = request.getContextPath();
		if(ctxPath == null)
			ctxPath = "";
		while(ctxPath.endsWith("/") || ctxPath.endsWith("\\"))
			ctxPath = ctxPath.substring(0, ctxPath.length()-1);
		
		String requestURI = request.getRequestURI();
		if(requestURI.indexOf(WEB_ENGINE_PATH) >= 0){
			int pos = requestURI.indexOf('?');
			if(pos >= 0){
				requestURI = requestURI.substring(0,pos);
			}
			return requestURI + "?";
		}
		engineURL = ctxPath + WEB_ENGINE_URL;
		if(engineURL.indexOf('?') < 0)
			engineURL += '?';
		request.setAttribute(VAR_ENGINE_URL,engineURL);
		return engineURL;
	}
	
	public String getMainURL(HttpServletRequest request,HttpServletResponse response){
		String mainURL = (String)request.getAttribute(VAR_MAIN_URL);
		if(mainURL != null)
			return mainURL;
		String url = getRootRequest(request).getRequestURI();
		if(url.indexOf('?') > 0)
			url = url.substring(0,url.indexOf('?'));
		url += '?';
		mainURL = _appendStdArgs(url,request,response);
		request.setAttribute(VAR_MAIN_URL, mainURL);
		
		getEngineURL(request);
		return mainURL;
	}
	
	public static String urlencode(String value,HttpServletResponse response){
		try{
			return URLEncoder.encode(value,response.getCharacterEncoding());
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	String _appendStdArgs(String url, HttpServletRequest request, HttpServletResponse response){
		String objectName = getObjectName(request);
		if(objectName != null)
			url += "&"+OBJECT_NAME_NAME+"="+urlencode(objectName,response);
		String relatedField = getRelatedField(request);
		if(relatedField != null && relatedField.length() > 0)
			url += "&"+VAR_RELATED_FIELD+"="+urlencode(relatedField,response);
		String relatedFieldValue = getRelatedFieldValue(request);
		if(relatedFieldValue != null && relatedFieldValue.length() > 0)
			url += "&"+VAR_RELATED_FIELD_VALUE+"="+urlencode(relatedFieldValue,response);
		String relatedNameField = getRelatedNameField(request);
		if(relatedNameField != null && relatedNameField.length() > 0)
			url += "&"+VAR_RELATED_NAME_FIELD+"="+urlencode(relatedNameField,response);
		String ops = getOps(request);
		if(ops != null && ops.length() > 0)
			url += "&"+VAR_OPS+"="+urlencode(ops,response);
		return url;
	}
	
	public String getPushURL(HttpServletRequest request,HttpServletResponse response){
		String url = getEngineURL(request);
		return _appendStdArgs(url,request,response);
	}*/
	
	public boolean shouldInvokeEvent(HttpServletRequest request){
		return !"false".equals(request.getAttribute(VAR_SHOULD_INVOKE_EVENT));
	}
	
	public WebEventResult process(HttpServletRequest request, HttpServletResponse response){
		//request.setCharacterEncoding("GBK");
		WebObject thisObj = WebEngine.getInstance().getObject(request,response);
		// init mainURL
		WebEngine.getInstance().buildEngineURL(request,response);
		
		if(thisObj != null){
			WebEventResult result = (WebEventResult)thisObj.onRequest(request,response);
			request.setAttribute(WebConstants.VAR_SHOULD_INVOKE_EVENT,"false");
			return result;
		}
		return null;
	}
	
	public WebContext getWebContext(HttpServletRequest request, HttpServletResponse response, Writer out){
		WebContext context = (WebContext)request.getAttribute(WebConstants.VAR_CONTEXT);
		if(context == null){
			context = new WebContext();
			context.setRequest(request);
			context.setResponse(response);
		}
		if(out == null){
			try{
				out = response.getWriter();
			}catch(Exception e){
				throw Exceptions.source(e);
			}
		}
		context.setOut(out);	
		return context;
	}
	
	public WebContext getWebContext(PageContext context){
		return getWebContext((HttpServletRequest)context.getRequest(),
					(HttpServletResponse)context.getResponse(),context.getOut());
	}
}