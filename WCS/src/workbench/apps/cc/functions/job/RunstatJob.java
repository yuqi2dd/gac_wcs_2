package workbench.apps.cc.functions.job;

import java.io.File;

import org.quartz.JobExecutionContext;

import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.functions.quartznew.JobTask;
import workbench.utils.RunCommand;
/**
 * Êý¾ÝÇ¨ÒÆjob
 * @author CN01350
 *
 */
public class RunstatJob extends JobTask
{
    public  String procName="RUNSTATSPROC";

	private final String ALL_OS="ALL";
	private final String UNIX_OS="UNIX";
	private final String WINDOW_OS="WINDOW";
	private String commandStr=null;
	private String resultCheckFileName=null;
	private int expireTime=0;
	public  String runMethod=null;
	public String getRunMethod() {
		if(runMethod==null){
			runMethod=ALL_OS;
		}
		return runMethod;
	}
	public void setRunMethod(String runMethod) {
		this.runMethod = runMethod;
	}
	public String getProcName() {
		return procName;
	}
	public void setProcName(String procName) {
		this.procName = procName;
	}
	public void fileClear() throws Exception{
		if(this.getResultCheckFileName()==null)
			return ;
		try{
			File file=new File(this.getResultCheckFileName());
			if(file.exists())
				{
				  file.delete();
				}
		}catch(Exception e){
			e.printStackTrace();
			throw e;
		}
	}
	public  void run(JobExecutionContext context) throws Exception{
		
		fileClear();
		
		String method=this.getRunMethod().toUpperCase();
		
		if(method.equals(ALL_OS)){
			  JdbcTemplateEx.getInstance().callProc(procName,null);
		}else if(method.equals(WINDOW_OS)){
			if(getCommandStr()!=null)
		    {
				
				String exitValue=RunCommand.runWindow(getCommandStr());
		   
			   if(exitValue!=null&&exitValue.length()>0){
				   addMessage(exitValue);
				   throw new RuntimeException(exitValue);
			  }
		    }
			int exT=getExpireTime();
			while(!checkResult()&&exT>0){
				Thread.sleep(60000L);
				exT--;
			}
		}
		else if(method.equals(UNIX_OS)){
			if(getCommandStr()!=null)
			{
				RunCommand.runUnix(getCommandStr());
				int exT=getExpireTime();
				while(!checkResult()&&exT>0){
					Thread.sleep(60000L);
					exT--;
				}
			}
		}
	  
	}
	public  void rollBack(JobExecutionContext context) throws Exception{
		
	}
	public String getCommandStr() {
		return commandStr;
	}
	public void setCommandStr(String commandStr) {
		this.commandStr = commandStr;
	}
	public String getResultCheckFileName() {
		return resultCheckFileName;
	}
	public void setResultCheckFileName(String resultCheckFileName) {
		this.resultCheckFileName = resultCheckFileName;
	}
	public boolean checkResult(){
		if(this.getResultCheckFileName()==null)
			return true;
		try{
			File file=new File(this.getResultCheckFileName());
			if(file.exists())
				{
				  file.delete();
				  return true;
				}
		}catch(Exception e){
			e.printStackTrace();
		}
		return false;
	}
	public int getExpireTime() {
		return expireTime;
	}
	public void setExpireTime(int expireTime) {
		this.expireTime = expireTime;
	}
	
}
