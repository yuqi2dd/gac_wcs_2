package workbench.utils;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;

/**
 * 权限判断类
 * @author Administrator
 *
 */
@SuppressWarnings("unchecked")
public class ValidateAuthorization {
	private static Logger logger = Logger.getLogger(ValidateAuthorization.class);
	
	//公共页面
	private static Map publicUrl=new HashMap<String, String>(); 
	static{//初始化公共页面
		publicUrl.put("quietLogon.jsp"+"Login"+"QuietLogon","Y");
		publicUrl.put("home.jsp"+"Home"+"Home","Y");
		publicUrl.put("info.jsp"+"Notice"+"Show","Y");
		publicUrl.put("base/notice/noticeview.jsp"+"Notice"+"ViewDetailPub","Y");
		publicUrl.put("base/notice/noticeviewpub.jsp"+"Notice"+"ViewDetailPub","Y");
		publicUrl.put("base/message/receivemessage/receivemessagelist.jsp"+"Message"+"QueryReceive","Y");
		publicUrl.put("base/message/sendmessage/sendmessagelist.jsp"+"Message"+"QuerySend","Y");
		publicUrl.put("base/message/sendmessage/sendmessagenews.jsp"+"Message"+"PreAdd","Y");
		publicUrl.put("base/message/sendmessage/sendmessagelist.jsp"+"Message"+"Add","Y");
		publicUrl.put("base/message/sendmessage/sendmessageview.jsp"+"Message"+"ViewDetail","Y");
		publicUrl.put("base/message/sendmessage/sendmessageview.jsp"+"Message"+"ReplyAdd","Y");
		publicUrl.put("base/message/sendmessage/sendmessageview.jsp"+"Message"+"RemoveReply","Y");
		publicUrl.put("base/message/receivemessage/receivemessagelist.jsp"+"Message"+"QueryReceive","Y");
		publicUrl.put("base/message/sendmessage/sendmessagelist.jsp"+"Message"+"RemoveSend","Y");
		publicUrl.put("base/message/receivemessage/receivemessageview.jsp"+"Message"+"ViewDetail","Y");
		publicUrl.put("base/message/receivemessage/receivemessageview.jsp"+"Message"+"ReplyAdd","Y");
		publicUrl.put("base/message/receivemessage/receivemessageview.jsp"+"Message"+"RemoveReply","Y");
		publicUrl.put("base/message/receivemessage/receivemessagelist.jsp"+"Message"+"RemoveReceiv","Y");
		publicUrl.put("personalinfo.jsp"+"User"+"PersonalDetail","Y");
		publicUrl.put("noticePwd.jsp"+"User"+"PersonalDetail","Y");
		publicUrl.put("changePwd.jsp"+"Home"+"Home","Y");
		publicUrl.put("base/ajaxpage.jsp"+"User"+"CheckHistoryPaw","Y");
		publicUrl.put("base/ajaxpage.jsp"+"Message"+"QueryNewMessage","Y");
		publicUrl.put("base/ajax.jsp"+"Message"+"QueryNewMessage","Y");
		publicUrl.put("personalinfo.jsp"+"User"+"ExpiredPawChange","Y");
		publicUrl.put("base/ajax.jsp"+"Home"+"SwitchPosition","Y");
		publicUrl.put("base/ajaxpage.jsp"+"Home"+"SwitchPosition","Y");
		publicUrl.put("base/ajaxpage.jsp"+"Home"+"SetSessionModelId","Y");
		publicUrl.put("base/ajaxpage.jsp"+"Logout"+"LogOut","Y");
	}
	
	/**
	 * 判断用户当前岗位有无访问该url权限
	 * @param request
	 * @param response
	 * @throws IOException
	 */
	public static void validate(HttpServletRequest request,HttpServletResponse response) throws IOException{
		
		//获取请求的页面
		String url=request.getRequestURI().replace("//", "/").replace(request.getContextPath()+"/", "");
		//获取请求的类
		String action=request.getParameter("objectName");
		//获取请求方法
		String method=request.getParameter("objectEvent");
		
		//部分类和方法不判断权限
		String key=url
				+(null==action?"":action)
				+(null==method?"":method);
		if("".equals(url)||null==url
				||"base/error.jsp".equals(url)
				||"base/UnderConstruction.jsp".equals(url)
				||"index.jsp".equals(url)
				||"base/sessionError.jsp".equals(url)
				||"base/ajax.jsp".equals(url)
				){
			return;
		}else if(publicUrl.get(key)!=null&&"Y".equals(publicUrl.get(key))){
			return;
		}
		
		//查看权限控制开关是否打开
		SQL auSql=SQL.begin().sql("select PARAM_VALUE from SM_SYSTEM_PARAM where PARAM_NAME='authorization_gate' ").end();
		Map<String, String> PARAM_VALUE=JdbcTemplateEx.getInstance().findFirst(auSql);
		//开关为空或者关闭
		if(PARAM_VALUE==null||"N".equals(PARAM_VALUE.get("PARAM_VALUE"))){
			return;
		}
		
		//获取当前岗位
		String position=""+request.getSession(true).getAttribute("positionId");
		if ("null".equals(position)) {
			response.getWriter().print("当前岗位不可为空，请选择岗位");
			throw new RuntimeException("当前岗位不可为空，请选择岗位");
		}
		
		String session_model_id=""+request.getSession(true).getAttribute("session_model_id");
		if ("null".equals(session_model_id)) {
			response.getWriter().print("当前模块不可为空，请选择模块");
			throw new RuntimeException("当前模块不可为空，请选择模块");
		}
		
		//查询岗位是否可以访问对应方法
		SqlBuilder sb=new SqlBuilder().sql("select 1 from MODEL_ACTION_RELATION mar where "
				+ " mar.MODEL_ID=? and mar.JSP=? ",session_model_id,url);
		if(null!=action){
			sb.sql(" and mar.ACTION=? ",action);
		}else{
			sb.sql(" and mar.ACTION is null ");
		}
		
		if(null!=method){
			sb.sql(" and mar.METHOD=? ",method);
		}else{
			sb.sql(" and mar.METHOD is null ");
		}
		
		//SQL s1=new SqlBuilder().sql(sb.end()).sql(" and mar.IS_CASE_TASK='N'").end();
		SQL s1=sb.end();
		List<Map<String,String>> li=JdbcTemplateEx.getInstance().find(s1);
		
		if(li.size()>0){
			return;
		}
		
		SQL sqlmodelname=SQL.begin().sql("select model_name from sm_model where model_id=?",session_model_id).end();
		Map<String,String> modelIdNameMap=JdbcTemplateEx.getInstance().findFirst(sqlmodelname);
		String modelIdName=modelIdNameMap==null?null:modelIdNameMap.get("model_name");
		String userId=""+request.getSession(true).getAttribute("username");
		String loginfo="用户："+userId+"在进行越权操作，模块："+modelIdName+",页面:"+url+",类："+action+",方法："+method;
		//没有权限，抛出错误
		response.getWriter().print("<b><font color='#FF0000'>禁止越权操作,请切换相应权限的模块或岗位</font></b>");
		response.getWriter().print("<br/>");
		response.getWriter().print(loginfo);
		logger.info(loginfo);
		throw new RuntimeException(loginfo);
		
	}
	
}
