package workbench.functions.rule.utils;

import workbench.functions.channel.services.IChannelBatchInfo;


public interface RuleHelperInterface {
	
/*	public static ActionTypeScheduleHelper getActionTypeScheduleHelper(String className){
		   try
		   { 
			Class clazz=Class.forName(className);
		    Class[] clazzs=new Class[1];
		    clazzs[0]=String.class;
		    Method md=clazz.getMethod(RuleConstants.calcActionTimesMethodName,clazzs);
		    Object et=clazz.newInstance();
		    return (ActionTypeScheduleHelper)md.invoke(et,new Object[]{CaseConstants.ACTION_TYPE_ID_SMS});
		    }
		   catch(Exception e){
			   e.printStackTrace();
			 //  logger.info("error");
			   return null;
		   }  		   
	   }
	*/
	public void calcActionTimes(IChannelBatchInfo batchInfo);
//	public IActionTypeScheduleHelper calcActionTimes(String actionTypeId);

}
