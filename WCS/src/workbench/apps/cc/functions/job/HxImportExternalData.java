package workbench.apps.cc.functions.job;

import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.quartz.JobExecutionContext;

import workbench.apps.cc.functions.bulk.ServiceOperationProcess;
import workbench.core.services.BeanLoader;
import workbench.functions.quartznew.JobTask;

public class HxImportExternalData extends JobTask {
	
	private Log logger = LogFactory.getLog(getClass());
	private int concurrentNum=1;
	static final String NEW_HX_EXTERNAL_ACCOUNTS = "newHxData";
	
	public void run(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		//BatchUpdateCaseJob.concurrentNum=concurrentNum;//set the init num for synchronization.
		logger.debug("HXExternalImportCaseJob is running...");
		
		ServiceOperationProcess p = (ServiceOperationProcess) BeanLoader.getBean("HXExternalData");
		
		Hashtable hashtb = new Hashtable();
		p.execute(hashtb);
		
		///
		//导入核销账户数据
		Hashtable accountMap = new Hashtable();
		p.execute(accountMap);
		for (Iterator it = accountMap.keySet().iterator();it.hasNext();){
			String key = (String) it.next();
			List list = (List) accountMap.get(key);
			logger.info(key);
			for(Iterator listIt= list.iterator();listIt.hasNext();){
				logger.info("Array: ");
				String[] temp= (String[]) listIt.next();
				for(int i = 0;i<temp.length;i++){
					logger.info("param:"+temp[i]+";");
				}
			}
		}
		
	}
	public void rollBack(JobExecutionContext context) throws Exception {
		// TODO Auto-generated method stub
		
	}

}
