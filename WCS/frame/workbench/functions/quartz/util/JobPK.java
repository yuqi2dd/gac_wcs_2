package workbench.functions.quartz.util;

import workbench.core.model.ds.AbstractCompositePK;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-30
 */
public class JobPK extends AbstractCompositePK{
	private static final long serialVersionUID = 6897088698191970226L;

	String jobGroup;
	String jobName;
	
	public JobPK(){}
	
	public JobPK(String jobGroup, String jobName){
		setJobGroup(jobGroup);
		setJobName(jobName);
	}
	
	public String getJobGroup() {
		return jobGroup;
	}
	
	public void setJobGroup(String jobGroup) {
		this.jobGroup = jobGroup;
	}
	
	public String getJobName() {
		return jobName;
	}
	
	public void setJobName(String jobName) {
		this.jobName = jobName;
	}	
}
