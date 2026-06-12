package workbench.apps.cc.functions.job;

import java.util.List;
import java.util.Map;

import org.quartz.JobExecutionContext;

import workbench.apps.cc.functions.cases.services.BackUpCaseHandler;
import workbench.apps.cc.functions.system.CCSysParamHandler;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.JobTask;
/**
 * 数据迁移job
 * @author CN01350
 *
 */
public class CloseCaseJob extends JobTask
{
	public  void run(JobExecutionContext context) throws Exception{
		String CloseToCurTime = CCSysParamHandler.getSpecialInstance().getCloseToCurTime(); 
		if(CloseToCurTime==null){
			CloseToCurTime="0";
		}
		//CloseToCurTime  结案后时长

		Object[] obj ={Integer.valueOf(CloseToCurTime)};
		try{
		    BackUpCaseHandler.getInstance().backupCaseInfos1(obj);
		}catch(Exception e){
			e.printStackTrace();
		    checkIsOk();
			throw Exceptions.source(e);
		}
	    if(!checkIsOk())
	    	throw Exceptions.code("error");
	}
    public boolean checkIsOk(){
    	String sql="select * from tmp_moveLog order by endtime desc";
    	List list=JdbcTemplateEx.getInstance().queryForList(sql);
    
		if(list!=null&&list.size()>0){
		     Map map=(Map)list.get(0);
		     addMessage("the last successful table:"+map.get("TABLENAME")+"|"
		    		 +map.get("MOVETYPE").toString()+"|"+map.get("ENDTIME").toString());
		     return false;
		}
    	return true;
    }
	public  void rollBack(JobExecutionContext context) throws Exception{
		
	}
	
}
