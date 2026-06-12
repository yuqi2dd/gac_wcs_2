package workbench.functions.quartz.job;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.orm.hibernate3.SessionFactoryUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.BeanLoader;

/**
 * @author Canonical
 */
public abstract class AbstractJob extends AbstractBasicJob{
	
	private boolean transactional = false;
	private boolean singleSession = true;
	
	private PlatformTransactionManager transactionManager = null;
	private TransactionStatus transactionStatus = null;
	
	public PlatformTransactionManager getTransactionManager()
	{
		if(transactionManager==null)
			transactionManager = (PlatformTransactionManager) getBean("transactionManager");
		return transactionManager;
	}

	public void setTransactionManager(PlatformTransactionManager transactionManager)
	{
		this.transactionManager = transactionManager;
	}
	
	public boolean isSingleSession(){
		return singleSession;
	}
	
	public void setSingleSession(boolean singleSession){
		this.singleSession = singleSession;
	}
	
	public boolean isTransactional(){
		return transactional;
	}
	
	public void setTransactional(boolean transactional){
		this.transactional = transactional;
	}
	
	public Object getBean(String beanName){
		return BeanLoader.getBean(beanName);		
	}

	protected void runInSession(final BeanWrapperImpl bw, final Runnable job){
		if(isSingleSession()){
			getJobHibernateTemplate().executeWithSession(new HibernateCallback(){
				public Object doInHibernate(Session session){
					runInTransaction(bw,job);
					return null;
				}
			},true);
		}else{
			runInTransaction(bw,job);
		}
	}
	
	protected void runInTransaction(BeanWrapperImpl bw, Runnable job){
		boolean result = false;
		
		try{
			newTransaction(job);
			
			super.doWork(bw,job);
			
			result = true;		
		}finally{
			if(result){
				commit(job,false);
			}else{
				rollback(job,false);
			}
		}		
	}
	
	protected void doWork(BeanWrapperImpl bw, Runnable job){
		runInSession(bw,job);
	}
	
	private void newTransaction(Runnable job){
		if(!isTransactional())
			return;
		TransactionDefinition definition = new DefaultTransactionDefinition(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		transactionStatus = getTransactionManager().getTransaction(definition);
		
		if(logger.isDebugEnabled())
			logger.info(buildMessage("job.begin_transaction",getJobInfo(job)));		
	}

	protected void commit(Runnable job, boolean newTrans)
	{	
		if(!isTransactional())
			return;
		if(transactionStatus != null){
			getTransactionManager().commit(transactionStatus);
			if(logger.isDebugEnabled())
				logger.info(buildMessage("job.commit_transaction",getJobInfo(job)));			
			if(newTrans)
				newTransaction(job);
		}
	}
	
	protected void rollback(Runnable job, boolean newTrans){
		if(!isTransactional())
			return;
		if(transactionStatus != null){
			if(!transactionStatus.isCompleted()){
				getTransactionManager().rollback(transactionStatus);
			}
			if(logger.isDebugEnabled())
				logger.info(buildMessage("job.rollback_transaction",getJobInfo(job)));
			if(newTrans)
				newTransaction(job);
		}
	}
	
	protected void commit(){
		commit(this,true);
	}
	
	protected void rollback(){
		rollback(this,true);
	}
	
	protected HibernateTemplateEx getJobHibernateTemplate(){
		return new HibernateTemplateEx(getSessionFactory());
	}
	
	protected SessionFactory getSessionFactory(){
		return (SessionFactory)BeanLoader.getBean(SessionFactory.class);
	}
	
	protected void flushSession(){
		Session session = SessionFactoryUtils.getSession(getSessionFactory(), false);
		if(session != null)
			session.flush();
	}
	
	protected void clearSession(){
		Session session = SessionFactoryUtils.getSession(getSessionFactory(),false);
		if(session != null)
			session.clear();
	}
}