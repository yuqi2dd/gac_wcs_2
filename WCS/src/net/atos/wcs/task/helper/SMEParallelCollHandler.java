package net.atos.wcs.task.helper;

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.collectioncode.CollectionCode;
import net.atos.wcs.entity.collectioncode.SysCollection;
import net.atos.wcs.entity.litiga.LitigaCase;
import net.atos.wcs.entity.litiga.LitigaCaseHs;
import net.atos.wcs.entity.parallelRecords.ParallelRecords;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.entity.task.TaskCategory;
import net.atos.wcs.outsorc.OutsourceConstant;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import net.atos.wcs.task.assign.AssignResult;
import net.atos.wcs.task.assign.TaskAssignDepressedMananger;
import net.atos.wcs.task.runtime.TaskEngineFactory;

import org.apache.commons.collections.map.ListOrderedMap;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class SMEParallelCollHandler extends EntityDao {
	private static SMEParallelCollHandler _inst;
	private static Object _obj = new Object();
	
	public static SMEParallelCollHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new SMEParallelCollHandler();
			}
		}
		return _inst;
	}
	
	public void doApprove(final String procInstId, final String currUserId,
			final String positionId,final String comments){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				ProcessRuntimeService.getInstance().approve(procInstId, currUserId, comments,positionId);
				HibernateTemplateEx hibernateTemplateEx = HibernateTemplateEx.getInstance();
				WfProcInst procInst=(WfProcInst)hibernateTemplateEx.get(WfProcInst.class, procInstId);
				final String caseId = procInst.getCaseId();
				//根据caseid和procInstId查询并行催收记录
				SQL hql = SQL.begin().sql("from ParallelRecords where caseId=?",caseId)
						.sql(" and procInstId=?",procInstId).end();
				final ParallelRecords parallelRecord = (ParallelRecords)HibernateTemplateEx.getInstance().findOneByHql(hql);
				String taskCategoryId = parallelRecord.getNewCategoryId();
				String userId = parallelRecord.getNewUserId();
				
				final TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
				if(taskCategory.getAssignMethod().equals("GROUP")){
					userId = null;
				}
				final String toUserId = userId;
				HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
					public Object doInHibernate(Session session) throws HibernateException {
						TaskEngineFactory.createNewCaseTask(caseId, currUserId, taskCategory, parallelRecord.getNewPositionId(), toUserId);
						return null;
					}
				});
				return null;
			}
		});
	}
	
	public void doBatchApprove(final String caseId, final String procInstId, final String currUserId,
			final String positionId,final String comments){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				ProcessRuntimeService.getInstance().approve(procInstId, currUserId, comments,positionId);
				//根据caseid和procInstId查询并行催收记录
				SQL hql = SQL.begin().sql("from ParallelRecords where caseId=?",caseId)
						.sql(" and procInstId=?",procInstId).end();
				ParallelRecords parallelRecord = (ParallelRecords)HibernateTemplateEx.getInstance().findOneByHql(hql);
				String taskCategoryId = parallelRecord.getNewCategoryId();
				String userId = parallelRecord.getNewUserId();
				
				final TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
				if(taskCategory.getAssignMethod().equals("GROUP")){
					userId = null;
				}
				final String toUserId = userId;
				HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
					public Object doInHibernate(Session session) throws HibernateException {
						TaskEngineFactory.createNewCaseTask(caseId, currUserId, taskCategory, positionId, toUserId);
						return null;
					}
				});
				return null;
			}
		});
	}
	
	public boolean doSMEBatchApprove(final String caseId, final String procInstId, final String currUserId,
			final String positionId,final String comments){
		return (Boolean) HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				ProcessRuntimeService.getInstance().approve(procInstId, currUserId, comments,positionId);
				//根据caseid和procInstId查询并行催收记录
				SQL hql = SQL.begin().sql("from ParallelRecords where caseId=?",caseId)
						.sql(" and procInstId=?",procInstId).end();
				ParallelRecords parallelRecord = (ParallelRecords)HibernateTemplateEx.getInstance().findOneByHql(hql);
				String taskCategoryId = parallelRecord.getNewCategoryId();
				String userId = parallelRecord.getNewUserId();
				final String toPositionId = parallelRecord.getNewPositionId();
				
				final TaskCategory taskCategory = (TaskCategory)HibernateTemplateEx.getInstance().get(TaskCategory.class, taskCategoryId);
				if(taskCategory.getAssignMethod().equals("GROUP")){
					userId = null;
				}
				final String toUserId = userId;
				return HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
					public Object doInHibernate(Session session) throws HibernateException {
						TaskEngineFactory.createNewCaseTask(caseId, currUserId, taskCategory, toPositionId, toUserId);
						return true;
					}
				});
			}
		});
	}
}
