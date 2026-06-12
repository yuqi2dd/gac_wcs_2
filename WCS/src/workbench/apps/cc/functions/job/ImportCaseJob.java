package workbench.apps.cc.functions.job;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.functions.quartz.job.AbstractJob;

/**
 * Import case from csv data file, there are customer info , semacard case info , transaction info and other 
 * unImportant infos. 
 * 
 * The csv file will be parsed and inserted to db batchly, (this should be optimized with several batches to improve performance);
 * 
 * Next, it's BatchUpdateCaseJob's duty to process the case job, 
 * 
 * @see BatchUpdateCaseJob
 * 
 * @author <a href="mailto:wangtao.pkuss@gmail.com">Wang Tao</a>
 * 2006-9-25
 */
public class ImportCaseJob extends AbstractJob
{
	
	private Log logger = LogFactory.getLog(getClass());
	static final String NEW_ACCOUNTS = "newAccountNumbers";
	static final String UPDATE_ACCOUNTS = "updateAccountNumbers";
	
	private int concurrentNum=1;
	
	public void run()
	{
//		BatchUpdateCaseJob.concurrentNum=concurrentNum;//set the init num for synchronization.
//		logger.debug("ImportCaseJob is running...");
//		//首先从数据文件导入客户信息,案件信息,关联帐户信息到数据库中
//		
//			ServiceOperationProcess p = (ServiceOperationProcess) getBean("CUSTOMER");
//			Hashtable context = new Hashtable();
//			p.execute(context);
//		
//		//导入案件
//		p = (ServiceOperationProcess) getBean("CPI1P");
//		Hashtable accountMap = new Hashtable();
//		p.execute(accountMap);
//		for (Iterator it = accountMap.keySet().iterator();it.hasNext();){
//			String key = (String) it.next();
//			List list = (List) accountMap.get(key);
//			logger.info(key);
//			for(Iterator listIt= list.iterator();listIt.hasNext();){
//				logger.info("Array: ");
//				String[] temp= (String[]) listIt.next();
//				for(int i = 0;i<temp.length;i++){
//					logger.info("param:"+temp[i]+";");
//				}
//			}
//		}
//		
//		//TODO 测试需要 暂时屏蔽
//		//更新不是很重要的case数据
//		p = (ServiceOperationProcess) getBean("CPI2P");
//		p.execute(new Hashtable());
//		//更新交易信息
//		p = (ServiceOperationProcess) getBean("CPI3P");
//		p.execute(new Hashtable());
//		
//		List newAccounts = (List) accountMap.get(NEW_ACCOUNTS);
//		List updatedAccounts = (List) accountMap.get(UPDATE_ACCOUNTS);
//		
//		TaskStatManager.getInstance();//init task statictics, 
//		
//		JobQueue jobQueue = JobQueue.getInstance(null);
//		jobQueue.clear();
//		int i = 0;
//		for(Iterator it = newAccounts.iterator();it.hasNext();)
//		{
//			i++;
//			String [] newAccount= (String[]) it.next();
//			JobInfo job = new JobInfo();
//			job.setCreaterId("system");
//			
//			String type = Integer.toString(newAccount[1].hashCode()%this.concurrentNum);
//			job.setType(type);
//			
//			logger.debug("NEW CASES");
//			job.setDescription("<create accountNumber='"+newAccount[0]+"'/>");
//			jobQueue.add(job);
//			
//		}
//		for(Iterator it = updatedAccounts.iterator();it.hasNext();)
//		{
//			i++;
//			String [] updateAccount= (String[]) it.next();
//			JobInfo job = new JobInfo();
//			job.setCreaterId("system");
//			
//			String type = Integer.toString(updateAccount[1].hashCode()%this.concurrentNum);
//			job.setType(type);
//			
//			logger.debug("UPDATE CASES");
//			job.setDescription("<update accountNumber='"+updateAccount[0]+"'/>");
//			jobQueue.add(job);
//			
//		}
//		commit();
	}
	
}
