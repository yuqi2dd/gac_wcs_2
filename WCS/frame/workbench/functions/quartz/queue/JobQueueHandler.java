package workbench.functions.quartz.queue;

import java.sql.Timestamp;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.JobQueue;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-2-9
 */
public class JobQueueHandler extends EntityDao{
	private static final long serialVersionUID = -1863759344066473555L;
	
	String jobType;

	public JobQueueHandler(){
		setEntityClass(JobQueue.class);
	}
	
	public JobQueueHandler(String entityName){
		setEntityName(entityName);
	}
	
	public String getJobType(){
		return jobType;
	}
	
	public void setJobType(String jobType){
		this.jobType = jobType;
	}

	public static JobQueueHandler getInstance(String jobType){
		HibernateTemplateEx tpl = HibernateTemplateEx.getInstance();
		JobQueueHandler queue = new JobQueueHandler();
		queue.setHibernateTemplate(tpl);
		queue.setJobType(jobType);
		return queue;
	}
	
	public int size(){
		return count(null);
	}
	
	SQL sqlCond(boolean desc){
		SqlBuilder sb = SQL.begin();
		if(jobType != null)
			sb.sql(" o.type=? and ",jobType);
		sb.sql(" o.status =? ", new Integer(0))
		  .sql(EntityDao.orderCond("id",desc));
		return sb.end();
	}
	
	public JobQueue getFront(){
		JobQueue job = (JobQueue)findFirst(sqlCond(true));
		return job;
		
	}
	
	public JobQueue popFront(){
		JobQueue job = (JobQueue)findFirst(sqlCond(false));
		if(job == null)
			return job;
		remove(job);
		return job;
	}
	
	public JobQueue getBack(){
		JobQueue job = (JobQueue)findFirst(sqlCond(true));
		return job;
	}
	
	public JobQueue popBack(){
		JobQueue job = (JobQueue)findFirst(sqlCond(false));
		if(job == null)
			return job;
		remove(job);
		return job;
	}
	
	public void add(JobQueue job){
		if(job.getCreateTime() == null)
			job.setCreateTime(new Timestamp(System.currentTimeMillis()));
		if(jobType != null){
			if(job.getJobType() != null && !job.getJobType().equals(jobType))
				throw Exceptions.code("job.err_mistach_job_type").param(jobType).param(job.getJobType());
			job.setJobType(jobType);
		}
		saveEntity(job);
	}
	
	public void remove(JobQueue job){
		deleteEntity(job);
	}
	
	public void update(JobQueue job){
		updateEntity(job);
	}
	
	public void clear(){
		this.deleteAllEntity();
	}
}