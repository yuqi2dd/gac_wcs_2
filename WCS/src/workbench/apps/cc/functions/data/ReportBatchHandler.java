package workbench.apps.cc.functions.data;

import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.ReportProcDef;
import workbench.entities.generated.ReportProcEntity;
import workbench.utils.DateUtils;

public class ReportBatchHandler extends EntityDao {
	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static ReportBatchHandler reportBatchHandler=null;
	Log logger = LogFactory.getLog(this.getClass());

	public static ReportBatchHandler getReportBatchHandler() {
		if (reportBatchHandler == null)
			reportBatchHandler = (ReportBatchHandler) BeanLoader.getBean("reportBatchHandler");
		return reportBatchHandler;
	}
	
	 public void callProc(String procedureName, Object[] parameters)
	 {
		 long a = System.currentTimeMillis();
		 this.getJdbcTemplateEx().callProc(procedureName,parameters);
		 logger.info("== procedure execute :"+ (System.currentTimeMillis()- a)+"ms");
	 } 
	 
	public List executeReportBatchByDayJob(Date bizDate,List procedures,List errorList)throws Exception {
		return this.executeReportProc(bizDate, procedures,errorList);
		}
	
	private List executeReportProc(Date bizDate,List  procedures,List errList) throws Exception{
		if(procedures==null){
			return null;
		}
		//data clean <yesday
		dataClear(bizDate);
		
		Object[] parameters = new Object[1];
		parameters[0] = bizDate;
		Throwable  t=null;
		List reportProcList=getTodayProcList(procedures);
		boolean stopBatch=false;
		for (Iterator iter = procedures.iterator(); iter.hasNext();) {
			String  procedureName = (String ) iter.next();
			logger.info("== Invoke Procedure: "+procedureName);
			//invoke the procedure
			try{
				if(canRun(bizDate,procedureName))
				    {
					 updateFlag(bizDate,procedureName,"S");
					 SingleRun(bizDate,procedureName,parameters);
				    }
			}catch(Exception e){
				if(t==null)
					t=e;
				writeToLogFile(bizDate,procedureName,procedureName+"|"+e.getMessage(),false, errList);
				if(!stopBatch){
					stopBatch=this.isStopBatch(procedureName,reportProcList);
				}
			}
		}
		if(stopBatch&&t!=null){
			throw new RuntimeException(t);
		}
		return errList;
	}
	private synchronized void writeToLogFile(Date bizDate,String procedureName,
			 String message,boolean isOkorNot,List errList){
		logger.error(message);
		if(!isOkorNot)
			{
			 if(errList==null){
				 errList=new LinkedList();
			 }
			  errList.add(procedureName);
			}
	}
	private boolean canRun(Date bizDate,String procedureName){
		String hql="select o.id from ReportProcEntity o where o.reportProcName=? and o.bizDate=? and o.result='Y'";
		SQL hqlObj=SQL.begin().sql(hql,procedureName,bizDate).end();
		List list=HibernateTemplateEx.getInstance().findByHQL(hqlObj);
		if(list!=null&&!list.isEmpty()){
			return false;
		}
		return true;
	}
	private boolean updateFlag(Date bizDate,String procedureName,String result){
		String hql="from ReportProcEntity o where o.reportProcName=? and o.bizDate=?";
		SQL hqlObj=SQL.begin().sql(hql,procedureName,bizDate).end();
		ReportProcEntity rpe=null;
		List list=HibernateTemplateEx.getInstance().findByHQL(hqlObj);
		
		if(list!=null&&!list.isEmpty()){
			rpe=(ReportProcEntity)list.get(0);
		}
		if(rpe==null){
			rpe=new ReportProcEntity();
			rpe.setBizDate(bizDate);
			rpe.setResult(result);
			rpe.setReportProcName(procedureName);
			rpe.setExecuteTime(DateUtils.getSysTimestamp());
			EntityManager.getInstance().save(rpe);
		}else{
			rpe.setResult(result);
			rpe.setExecuteTime(DateUtils.getSysTimestamp());
			EntityManager.getInstance().saveOrUpdate(rpe);
		}
		return true;
	}
	public List getTodayProcList(List procedure){
        if(procedure==null||procedure.isEmpty()){
        	return null;
        }
		SQL hqlObj=SQL.begin().sql("from ReportProcDef o where o.isvalid='Y' and o.reportProcName").in(procedure).end();
		List list=HibernateTemplateEx.getInstance().findByHQL(hqlObj);
		return list;
	}
	private void SingleRun(final Date bizDate,final String procedureName,final Object[]parameters) throws Exception{
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
			public Object doInHibernate(Session session) throws HibernateException {
				  callProc(procedureName,parameters);
				  updateFlag(bizDate,procedureName,"Y");
				return null;
			}
		});
	
	}
	private boolean isStopBatch(String procedureName,List procedureList){
		if(procedureList==null){
			return false;
		}
		Iterator it=procedureList.iterator();
		while(it.hasNext()){
			ReportProcDef prd=(ReportProcDef)it.next();
			if(procedureName.equals(prd.getReportProcName())&&prd.getErrorHandleType().equals("1")){
				//1：必须断批
				//2：继续跑批，必须在第二天做应急处理，出该报表
				//3：忽略。
				return true;
			}
		}
		return false;
	}
	private void dataClear(Date bizDate){
		Calendar cl=Calendar.getInstance();
		cl.setTime(bizDate);
		cl.add(Calendar.DATE,-1);
		SQL hqlObj=SQL.begin().sql("delete from ReportProcEntity where bizDate<?",cl.getTime()).end();
		try{
			HibernateTemplateEx.getInstance().executeUpdate(hqlObj);
		}catch(Exception e){
			logger.error(e);
		}
	}
}
