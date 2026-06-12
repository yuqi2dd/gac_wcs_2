package workbench.core.web.struts;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;

import workbench.core.web.IWebflow;
import workbench.core.web.WebConstants;
import workbench.core.web.WebEngine;
import workbench.core.web.WebEventResult;
import workbench.core.web.WebObject;
import workbench.exceptions.global.exceptions.Exceptions;

public class WebEngineAction extends Action{

	public ActionForward execute(ActionMapping arg0, ActionForm arg1, HttpServletRequest request, HttpServletResponse response) throws Exception {
		//request.setCharacterEncoding("GBK");
		WebObject thisObj = WebEngine.getInstance().getObject(request,response);
		// init mainURL
		WebEngine.getInstance().buildEngineURL(request,response);
		
		if(thisObj != null){
			WebEventResult result = (WebEventResult)thisObj.onRequest(request,response);
			request.setAttribute(WebConstants.VAR_SHOULD_INVOKE_EVENT,"false");
			if(result != null){
				if(result.getDispatchMethod().equals(IWebflow.DISPATCH_METHOD_FORWARD)){
				   return new ActionForward(result.getUrl());				
				}else if(result.getDispatchMethod().equals(IWebflow.DISPATCH_METHOD_REDIRECT)){
				   return new ActionForward(result.getUrl(),true);		
				}else{
					throw workbench.exceptions.global.exceptions.Exceptions.code("web.err_unknown_web_result").param(result);
				}
			}else{
				return new ActionForward("/blank.html");
			}
		}else{
			throw Exceptions.code("web.err_no_object");
		}
	}

}
