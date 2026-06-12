package workbench.functions.user.web;


import java.util.Calendar;
import java.util.Date;

import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.User;
import workbench.functions.security.EncryptPassWord;
import workbench.functions.sys.SysParamHandler;
import workbench.functions.user.services.PWDHandler;
import workbench.functions.user.services.UserHandler;
import workbench.utils.DateUtils;
/**
 * @author OuYang Tao
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class PWDWebAction extends DaoWebAction {
	//Log logger = LogFactory.getLog(getClass());
/*    public Object actPreChangePWD(){
    	// request.setCharacterEncoding("GBK");
         String old=request("oldPWD").stripedStringValue();
         if(old==null||old.length()==0)
         	return this.forward("/workbnech/base/common/changePWD.jsp");
         String newPWD=request("newPWD1").stripedStringValue();
         String userId=(String)this.getHttpSession().getAttribute("username");
         //WorkbenchService service=(WorkbenchService)BeanLoader.getBean("workbenchService");
         
 			 if(UserHandler.checkUserPassword(userId,old))
 				{
 				  this.setTransientVar("reason","你输入的原来的密码不正确!");
 				  //return success();
 				  //return new ActionForward("/WEB-INF/jsp/struts/UserEntity/changePWDResult.jsp",false);
 				}	
 		        //UserDAO userInfoDAO=(UserDAO)this.getBean("userInfoDAO");
 		        User user_info=(User)EntityManager.get(User.class,userId);
 		        user_info.setPassword(EncryptPassWord.EncryptPwd(userId,newPWD));
 		      try
 		      {
 		    	  EntityManager.getInstance().saveOrUpdate(user_info);
 		      }
 		      catch(Exception e)
 		      {
 		    	  this.setTransientVar("reason","系统修改密码失败!");
 		    	  
 		      }
 				
 		//return new ActionForward("/WEB-INF/jsp/struts/UserEntity/changePWDResult.jsp",false);
    	return success();
    }*////////////////guiling11.12.29  
///////////////guiling11.12.29  
	
	public Object actVaildPWD(){
		String result ="0";
	    String password=request("password").stripedStringValue();
	    String userId=request("userId").stripedStringValue();
		if(UserHandler.checkPwdToHistry(userId,password))
		{ //"你输入密码与最近使用的三次密码相同!"
			result="1";
		}
		this.setTransientVar("isYes",result); 
		return success();
	}
	
   public Object actChangePWD(){

         String old=request("oldPWD").stripedStringValue();
         
         String newPWD=request("newPWD1").stripedStringValue();
         String userId=(String)this.getHttpSession().getAttribute("username");
         User user=(User)EntityManager.get(User.class,userId);
         if (userId == null)
        	 userId=request("userid").stringValue();
         //setTransientVar("username",userId);
         
 			 if(!UserHandler.checkUserPassword(userId,old))
 				{
 				  this.setTransientVar("reason","你输入的原来的密码不正确!"); 				  
 				  return success();
 				}
 			 //////guiling 11.12.30
 			 
 			 if(UserHandler.checkPwdToHistry(userId,newPWD))
				{ 
				  this.setTransientVar("reason","你输入密码与最近使用的三次密码相同!"); 
				 return success();
				}
 			 
 			 //////guiling 11.12.30
 			 else
 			 {
// 		        User user_info=(User)EntityManager.get(User.class,userId);
// 		        user_info.setPassword(EncryptPassWord.EncryptPwd(userId,newPWD));
// 		        
// 		        int pwdTime = Integer.parseInt(SysParamHandler.getInstance().getParamValue("PWD_AVAILABLE_TIME"));
// 		        Date currDate = DateUtils.getSysDate();
// 		        Calendar cal = Calendar.getInstance();
// 				cal.setTime(currDate);
// 				cal.add(Calendar.DATE, pwdTime);
// 				Date pwdDteE = cal.getTime();
// 				user_info.setPwdDteS(currDate);
// 				user_info.setPwdDteE(pwdDteE);
 				 
 				
 		        try
 		        {
 		    	 // EntityManager.getInstance().saveOrUpdate(user_info);
 		        	PWDHandler.getInstance().saveNewPassword1(user, newPWD);
 		        }
 		        catch(Exception e)
 		        {
 		    	  this.setTransientVar("reason","系统修改密码失败!");
 		    	  
 		        }
 			 }	
    	return success();
    }   
    /////////////////old code  guiling11.12.29
 /*   public Object actChangePWD(){

        String old=request("oldPWD").stripedStringValue();
        
        String newPWD=request("newPWD1").stripedStringValue();
        String reason = getRequest().getParameter("reason");
        
        String userId=(String)this.getHttpSession().getAttribute("username");
        User user=(User)EntityManager.get(User.class,userId);
        if (userId == null)
       	 userId=request("userid").stringValue();
        //setTransientVar("username",userId);
        if(reason==null||"".equals(reason)){
       	 if(!UserHandler.checkUserPassword(userId,old))
				{
				  this.setTransientVar("reason","你输入的原来的密码不正确!"); 		
				  return success();
				}	
        }
        else{
       	 if(!old.trim().equals(user.getInitPwd().trim())){
       		 this.setTransientVar("reason","你输入的原来的密码不正确!"); 		
				 return success();
       	 }
        }
        try
	        {
	    	  PWDHandler.getInstance().saveNewPassword(user, newPWD ,reason);
	        }
	        catch(Exception e)
	        {
	    	  this.setTransientVar("reason","系统修改密码失败!");
	    	  
	        }
		
	    String defaultPositionId = getRequest().getParameter("defaultPositionId");
	    if(defaultPositionId!=null&&!"".equals(defaultPositionId)){
	    	PositionHandler.getInstance().saveDefaultPoition(userId, defaultPositionId, null);
	    }
	        
   	return success();
   }
    */
    
    
    
    
    
    //////////////////////
    /*
    public ActionForward execute(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) throws Exception
    {
        request.setCharacterEncoding("GBK");
        String old=request.getParameter("oldPWD");
        if(old==null||old.length()==0)
        	return new ActionForward("/WEB-INF/jsp/struts/UserEntity/changePWD.jsp",false);
        String newPWD=request.getParameter("newPWD1");
        String sessionUserName=(String)request.getSession().getAttribute("username");
        WorkbenchService service=(WorkbenchService)this.getBean("workbenchService");
			 if(!service.checkPWD(sessionUserName,old))
				{
				  request.setAttribute("reason","你输入的原来的密码不正确!");
				  return new ActionForward("/WEB-INF/jsp/struts/UserEntity/changePWDResult.jsp",false);
				}	
		        //UserDAO userInfoDAO=(UserDAO)this.getBean("userInfoDAO");
		        User user_info=(User)EntityManager.get(User.class,sessionUserName);
		        user_info.setPassword(EncryptPassWord.EncryptPwd(sessionUserName,newPWD));
		      try
		      {
		    	  EntityManager.getInstance().saveOrUpdate(user_info);
		      }
		      catch(Exception e)
		      {
		    	  request.setAttribute("reason","系统修改密码失败!");
		    	  
		      }
				
		return new ActionForward("/WEB-INF/jsp/struts/UserEntity/changePWDResult.jsp",false);
      }   
    */
}
