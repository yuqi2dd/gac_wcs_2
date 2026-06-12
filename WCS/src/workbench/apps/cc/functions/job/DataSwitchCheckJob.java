/**
 * 
 */
package workbench.apps.cc.functions.job;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.quartz.JobExecutionContext;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.JobTaskInfo;
import workbench.entities.generated.JobTaskInfoId;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.quartznew.BatchJobControlUtil;
import workbench.functions.quartznew.JobTask;
import workbench.utils.DateUtils;

/**
 * @author linhai
 * 
 */
public class DataSwitchCheckJob extends JobTask {

	public String dependTaskSeq=null;
	public String jobfullNamePrefix=null;
 
	
	static Logger logger = Logger.getLogger(DataSwitchCheckJob.class);
   
	 
	
	public String getJobfullNamePrefix() {
		return jobfullNamePrefix;
	}

	public void setJobfullNamePrefix(String jobfullNamePrefix) {
		this.jobfullNamePrefix = jobfullNamePrefix;
	}

	public String getDependTaskSeq() {
		return dependTaskSeq;
	}

	public void setDependTaskSeq(String dependTaskSeq) {
		this.dependTaskSeq = dependTaskSeq;
	}

	public void run(JobExecutionContext context) throws Exception {
	    if(dependTaskSeq==null){
	      return ;
	    }
		if (!BatchJobControlUtil.beforeOpenDateCheck()) {
			addMessage("Error: Before Open Date Switch Job isn't finish.");
			throw new Exception("Error: Before Open Date Switch Job isn't finish.");
		}
		BatchJobControlUtil.updateStatus(BatchJobControlUtil.BEFORE_OPEN_DATE_JOB_RUNNING);
	   boolean result=check();
		if(!result){//the dependTask job has not complete yet in the date PreBizDate
			String message="no_such_jobTask:"+DEFAULT_JOB_GROUP+"|"+DateUtils.format(getPreBizDate(),DateUtils.DEFAULT_PATTERN)+"|"+dependTaskSeq;
			addMessage(message);
			throw Exceptions.code(message);
		}
		if(checkSelf()){
			String message="Error!this jobTask:"+this.getTaskKey()+" has been done successfully on the date:"
			+DateUtils.format(getBizDate(),DateUtils.DEFAULT_PATTERN)+"! May be the BizDate has not been changed";
			addMessage(message);
			throw Exceptions.code(message);
		}		
	}
	public boolean check(){
		  //JobTaskInfoId id=new JobTaskInfoId(DEFAULT_JOB_GROUP+"."+getJobfullNamePrefix(),getPreBizDate(),dependTaskSeq);
		  List paras=new ArrayList(4);
			paras.add(getPreBizDate());
			paras.add(dependTaskSeq);
			paras.add(DEFAULT_JOB_GROUP+"."+getJobfullNamePrefix());
			paras.add(TASK_STATUS_STOPPED);
		SQL	sql=SQL.begin().sql("select a.status from  JobTaskInfo a where a.id.bizDate=? and a.id.taskKey= ? " +
				"and a.id.jobFullName=? and a.status=?").end();
	 sql.setParams(paras);
	    List list= HibernateTemplateEx.getInstance().findByHQL(sql);
	    if(list==null||list.size()==0){
	    	return false;
	    }
	    return true;
	}

	public boolean checkSelf(){
	    List paras=new ArrayList(4);
		paras.add(getBizDate());
		paras.add(getTaskKey());
		paras.add(getJobFullName());
		paras.add(TASK_STATUS_STOPPED);
		SQL	selfSql=SQL.begin().sql("select a.status from  JobTaskInfo a where a.id.bizDate=? and a.id.taskKey= ?  " +
				" and a.id.jobFullName=? and a.status=?").end();
	    selfSql.setParams(paras);
		List list= HibernateTemplateEx.getInstance().findByHQL(selfSql);
	    if(list==null||list.size()==0){
	    	return false;
	    }
	    
	    return true;
	}

	/* (non-Javadoc)
	 * @see workbench.functions.quartznew.JobTask#rollBack(org.quartz.JobExecutionContext)
	 */
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub

	}

	
	 
}
