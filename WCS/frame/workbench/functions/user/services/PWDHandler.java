package workbench.functions.user.services;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import workbench.core.ext.hibernate.EntityDao;
import workbench.core.java.util.GenericBean;
import workbench.core.model.stg.his.ModifyHistoryHandler;
import workbench.core.services.EntityManager;
import workbench.entities.constants.CaseConstants;
import workbench.entities.generated.ModifyHistory;
import workbench.entities.generated.User;
import workbench.functions.security.EncryptPassWord;
import workbench.functions.sys.SysParamHandler;
import workbench.functions.user.web.PWDWebAction;
import workbench.utils.DateUtils;

public class PWDHandler extends EntityDao{
	private List pwdCollectionList = new ArrayList();
	private List resultNumList = new ArrayList();

	public static char[] PWD_UPPER_CASE = {'A','B','C','D','E','F','G','H','I','J','K','L','M','N'
		 ,'O','P','Q','R','S','T','U','V','W','X','Y','Z'};
	public static char[] PWD_LOWER_CASE = {'a','b','c','d','e','f','g','h','i','j','k','l','m','n'
		,'o','p','q','r','s','t','u','v','w','x','y','z'};
	public static char[] PWD_INTEGER = {'0','1','2','3','4','5','6','7','8','9'};
	public static char[] PWD_SYMBOL = {'~','!','@','#','$','%','^','&','*','.','(',')',
										'[',']','{','}','<','>','?','\\','/','\'','\"',
										'-','_','+','=',':',';'};
	private static PWDHandler _instance;
	public static PWDHandler getInstance() {
		if (_instance == null) {
				_instance = new PWDHandler();
		}
		return _instance;
	}
	
	public PWDHandler(){
		super();
		initPwdCollectionList();
	}
	
	/**
	 * 生成随机密码
	 * 随机密码由大写字母、小写字母、数字三种字符中的两种和键盘字符如：!、@组成
	 * 该组成不无顺序，各类型字符串乱序
	 * @return
	 */
	public String getNewPassWord(){
		resultNumList.clear();
		String newPwd = "";
		if(pwdCollectionList!=null&&pwdCollectionList.size()!=0)
			initPwdCollectionList();
		Random random = new Random();
		for(int i = 0;i<8;i++){
			int getRandomCollectionNum = getRandomCollectionNum(i);
			char[] collection = (char[])pwdCollectionList.get(getRandomCollectionNum);
		
			//从密码集中随机取出一位字符作为密码位
			int getRandomPwdCharNum = random.nextInt(collection.length-1);
			newPwd = newPwd+collection[getRandomPwdCharNum];
		}
		return newPwd;
	}
	
	/**
	 * 将密码类型集整合到List中
	 * @return
	 */
	private void initPwdCollectionList(){
		pwdCollectionList.add(PWD_UPPER_CASE);
		pwdCollectionList.add(PWD_LOWER_CASE);
		pwdCollectionList.add(PWD_INTEGER);
		pwdCollectionList.add(PWD_SYMBOL);
	}
	/**
	 * 随机取密码类型（目前包含四种：数字、大写字母、小写字母、特殊符号）中的一种密码集作为随机密码生成标准、并且最终的密码集种类为3种
	 * @param pwdNum 8位随机密码中待生成的第X位
	 * @return 生成随机密码位
	 */
	public int getRandomCollectionNum(int pwdNum){
		Random random = new Random();
		if(pwdNum<3){
			if(pwdNum==0){
				while(true){
					if(resultNumList.size()==3)
						break;
					Integer resultNum = new Integer(random.nextInt(4));
					if(resultNumList.size()==2&&!resultNumList.contains(new Integer(3))){
						resultNumList.add(new Integer(3));//每段随机密码都需包含特殊符号
						continue;
					}
					if(resultNumList.contains(resultNum))
						continue;
					else
						resultNumList.add(resultNum);
				}
		    }
			Integer returnValue = (Integer)resultNumList.get(pwdNum);
			return returnValue.intValue();
		}
		else{
			int randomNum = random.nextInt(3);
			Integer returnValue = (Integer)resultNumList.get(randomNum);
			return returnValue.intValue();
		}
	}
	
//	/**
//	 * 取新增/重置密码后的用户列表
//	 * @return
//	 */
//	public List getAllInitUser(){
//		SQL sql = SQL.begin().sql("from User where initPwd is not null and initPwd!=''").end();
//		List list = HibernateTemplateEx.getInstance().findByHQL(sql);
//		return list;
//	}
	/**
	 * 重置用户密码
	 * @param userId
	 */
	public void resetUserPwd(String userId, String actionUser, PWDWebAction action){
		Object object = EntityManager.get(User.class, userId);
		if(object!=null){
			User user = (User)object;
			
			// modify by Roger @2011-03-23 start
			// 增加了密码重置的流水日志记录
			Map vars = new HashMap();
			vars.put("initPwd", getNewPassWord());
			GenericBean bean = action.wrapBean(user);
//			action.logRecord(CaseConstants.OPERATION_MODIFY_FIELD,
//	        		getEntityName(),action.getEntityDao().getEntityClass().getName(),actionUser,bean,userId,logValue);
			logRecord("********","********",getEntityName(),userId,"initPwd",CaseConstants.OPERATION_MODIFY_FIELD,actionUser);// Colin added this to avoid to log real password , 2011/3/29
			bean.setPropertyValues(vars);
			
			// user.setInitPwd(getNewPassWord());
			// modify by Roger @2011-03-23 end
			
//			user.setHaltCode("Y");
//			user.setHaltReason("SH");
//			user.setHaltDate(DateUtils.getBusinessDate("0001"));
			
			EntityManager.getInstance().saveOrUpdate(user);
		}
	}
	
	public void logRecord(String oldValue,String newValue,String entityName,String pkValue,String fieldName,String operator,String userId){
		ModifyHistoryHandler mhl = ModifyHistoryHandler.getInstance();
		ModifyHistory record = new ModifyHistory();
		record.setEntityId(pkValue);
		record.setEntityType(entityName);
		record.setFieldName(fieldName);
		record.setNewValue(newValue);
		record.setOldValue(oldValue);
		//CaseConstants.OPERATION_MODIFY_FIELD:
		record.setOperation(operator);
		record.setUpdaterId(userId);
		record.setUpdateDate(DateUtils.getSysTimestamp());
		mhl.addModifyHistory(record);
	}
	
	
	///////////////////////////guiling11.12.30
	public void saveNewPassword1(User user,String newPWD) throws Exception{
		    String userId = user.getUserId();
		    String newPwd=EncryptPassWord.EncryptPwd(userId,newPWD);
		    user.setPassword(newPwd);
	        int pwdTime = Integer.parseInt(SysParamHandler.getInstance().getParamValue("PWD_AVAILABLE_TIME"));
	        Date currDate = DateUtils.getSysDate();
	        Calendar cal = Calendar.getInstance();
			cal.setTime(currDate);
			cal.add(Calendar.DATE, pwdTime);
			Date pwdDteE = cal.getTime();
			user.setPwdDteS(currDate);
			user.setPwdDteE(pwdDteE);
			String hisP2=user.getHistryPWD2();
			String hisP3=user.getHistryPWD3();
			user.setHistryPWD1(hisP2);
			user.setHistryPWD2(hisP3);
			user.setHistryPWD3(newPwd);
			try
	        {
	    	  EntityManager.getInstance().saveOrUpdate(user);
	        }
	        catch(Exception e)
	        {
	    	  throw new Exception();
	    	  
	        }
	
	}

	
	/////////////
	public static void main(String[] args){
		PWDHandler handler = new PWDHandler();
		for(int i=0;i<100;i++){
			String pwd = handler.getNewPassWord();
			System.out.println("Passoword is :"+pwd);
		}
	}
}
