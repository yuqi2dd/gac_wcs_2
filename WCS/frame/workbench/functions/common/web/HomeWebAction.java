/*
 * Created on 200510る7ら
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.functions.common.web;

import java.io.IOException;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.ds.EnumLoader;
import workbench.core.web.WebContext;
import workbench.entities.generated.Position;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.menu.Menu;
import workbench.functions.common.services.MenuManager;
import workbench.functions.user.services.PositionHandler;
import workbench.utils.DateUtils;

/**
 * @author Administrator
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class HomeWebAction extends WebContext {
	private LoginCheckHandler lch = new LoginCheckHandler();
	
	public Object actHome(){
		HttpSession session = getHttpSession();
		
		String sessionId=(String)getHttpSession().getAttribute("sessionid");
		
		if(sessionId==null){
			//throw Exceptions.code("sessionId_is_missing");
			return forward("/base/sessionError.jsp");
		}
		

		List<?> positions =PositionHandler.getInstance().findPositionsByUser(getUserId());
		
		Position currPosition = null;
		String positionId = this.getPositionId();
		for(Iterator<?> it=positions.iterator();it.hasNext();){
			Position p = (Position)it.next();
			if(p.getPositionId().equals(positionId)){
				currPosition = p;
				break;
			}
		}
		
		Map<String, Menu> menuMap = MenuManager.getMenus(currPosition.getPositionId(), getUserId());
		
		setTransientVar("positions", positions);
		setTransientVar("position", currPosition);
		setTransientVar("menuMap", menuMap);
		
		//addede by jayce 201202301系统业务日期
		String businessDate = DateUtils.getBusinessDate("yyyy-MM-dd","0001");
		setTransientVar("businessDate", businessDate);
	
		return success();
	}
	
	public Object actSwitchPosition(){
		HttpSession session = this.getHttpSession();
		if(session != null){
			Enumeration<String> keys = session.getAttributeNames();
			for(;keys.hasMoreElements();){
				String k = keys.nextElement();
				if(k.equals("username"))
					continue;
				else if(k.equals("userLocalName"))
					continue;
				else if(k.equals("language"))
					continue;
				else if(k.equals("sessionid"))
					continue;
				else if(k.equals("logonhis"))
					continue;
				else if(k.equals("userAgentId"))
					continue;
				else if(k.equals("host")||k.equals("entId")||k.equals("loginKey")||k.equals("productId"))
					continue;
				else if(k.equals("ccbarToken")||k.equals("phoneNum"))
					continue;
				session.removeAttribute(k);
			}
		}
		//end
		
		String positionId = request("positionId").stringValue();
	
		SQL sql=SQL.begin().sql("select 1 from SM_USER_POSITION sup where sup.USER_ID=? and sup.POSITION_ID=?",this.getUserId(),positionId).end();
		List list=JdbcTemplateEx.getInstance().find(sql);
		if (list.size()>0) {
			this.getHttpSession().setAttribute("positionId", positionId);
		}else{
			throw new RuntimeException("岗位id："+positionId+"不在用户："+this.getUserId()+"权限内");
		}
		this.setTransientVar("ajaxString", "OK");
		return success();
	}
	
	public Map getPerspectiveShowName() {
		
		//ModelService service = (ModelService) this.getBean("modelService");
//		Locale locale = LocaleContextHolder.getLocale();
//		if(Locale.US.equals(locale)) {
//			return EnumLoader.getInstance().loadByName("ListEnum.xml","perspectiveListEng").getDataMap();
//		}
//		else{
//			return EnumLoader.getInstance().loadByName("ListEnum.xml","perspectiveList").getDataMap();
//		}
		String enumname = WebContextLocaleUtils.postFixLocale("perspectiveList");
		return EnumLoader.getInstance().loadByName("ListEnum.xml",enumname).getDataMap();

		/*try {
			return service.findAll("Model");
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}*/

	}
	public java.util.Map getEntityShowName()
	{
		//DataSourceMeta ds=this.getSourceMeta("Entity");
		return  DataSourceMeta.loadByName("Entity").getListableFields();
		//return ds.getListableFields();
	}
	
	public Object actChangeLanguage() {
		setTransientVar("language", getRequestValue("language"));
		return success();
	}
	
	public void actSetSessionModelId() {
		String sessionModelId=request("sessionModelId").stringValue();
		String position=""+getRequest().getSession(true).getAttribute("positionId");
		SqlBuilder sb=new SqlBuilder().sql("select 1 from SM_ROLE_POSITION srp"
				+ ",SM_ROLE_MODEL srm where srp.ROLE_ID=srm.ROLE_ID "
				+ "and srp.POSITION_ID=? and srm.model_id=? ",position,sessionModelId);
		List list=JdbcTemplateEx.getInstance().find(sb.end());
		if(list.size()>0){
			this.getRequest().getSession().setAttribute("session_model_id", sessionModelId);
		}else{
			throw new RuntimeException("模块id："+sessionModelId+"不在岗位："+position+"内");
		}
	}

	/*
    public ActionForward execute(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) throws Exception
    {
    	String sessionid=(String)request.getSession().getAttribute("sessionid");
    	if(sessionid == null || sessionid=="")
    	{
        	return mapping.findForward("nosessionfailure");
    	}
    	else
    	{
    		if(SessionManager.getSession(sessionid)== null)
    		{
    			return mapping.findForward("nosessionfailure");
    		}
    		return mapping.findForward("success");
    	}
    }*/
}
