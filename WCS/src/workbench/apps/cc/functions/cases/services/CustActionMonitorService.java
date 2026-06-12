package workbench.apps.cc.functions.cases.services;

import workbench.entities.constants.CaseConstants;
@Deprecated
public class CustActionMonitorService implements 
//ICustActionMonitorService,
		CaseConstants {/*// ,Comparator{

	static Log logger = LogFactory.getLog(CustActionMonitorService.class);

	public static final Hashtable cacheMap = new Hashtable();

	// private static CustActionMonitorService service = null;

	private static String cacheDate = null;

	private static long cacheEndDate = 0L;

	private SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");

	private Map caseTypeIdMap = new HashMap();

	private WfConstantsImpl wfImpl = null;

	public CustActionMonitorService() {
		// reload(caseTypeId);
	}

	public Map getCaseTypeIdMap() {
		return caseTypeIdMap;
	}

	public void setCaseTypeIdMap(Map caseTypeId) {
		this.caseTypeIdMap = caseTypeId;
	}

	private long getEndTime(String cacheDateStr) {
		try {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(format.parse(cacheDateStr));
			calendar.add(Calendar.DATE, 1);
			return calendar.getTime().getTime();
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException(e);
		}
	}

	public synchronized void reload(String caseTypeId) {

		try {
			cacheDate = DateUtils.getBusinessDate("yyyyMMdd", caseTypeId);

			cacheEndDate = getEndTime(cacheDate);

			cacheMap.clear();
			SQL hql = SQL
					.begin()
					.sql(
							"from CustomActionRemind a where a.remindStatus = 'Y' and a.remindTime<=?",
							DateUtils.getBusinessDate(caseTypeId)).end();

			List list = HibernateTemplateEx.getInstance().findByHQL(hql);
			// HibernateTemplateEx.getInstance()
			// .find("from CustomActionRemind a where a.remindStatus = 'Y'");

			CustomActionRemind actionRemind = null;

			for (Iterator iter = list.iterator(); iter.hasNext();) {
				actionRemind = (CustomActionRemind) iter.next();
				if (actionRemind.getRemindTime().getTime() <= cacheEndDate)
					cacheMap.put(actionRemind.getTaskId(), actionRemind);
			}

			logger.info("-= CustActionMonitorService reload: "
					+ cacheMap.size() + " =-");

		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e);
			throw new RuntimeException(e);
		}

	}

	private CustAction getCustAction(String actionId) {
		return (CustAction) EntityManager.get(CustAction.class, actionId);
	}

	private Action getAction(String actionId) {
		return (Action) EntityManager.get(Action.class, actionId);
	}

	private synchronized void removeActionRemind(CustomActionRemind actionRemind) {
		cacheMap.remove(actionRemind.getTaskId());
		if ("N".compareTo(actionRemind.getRemindStatus()) == 0
				&& "N".compareTo(actionRemind.getPtpStatus()) == 0)
			EntityManager.getInstance().delete(actionRemind);
		else
			EntityManager.getInstance().saveOrUpdate(actionRemind);

	}

	private synchronized void overrideAndRemove(CustAction CustAction,
			CustomActionRemind actionRemind, String result, String caseTypeId) {

		// if(actionRemind.getRate().intValue()<=0)
		cacheMap.remove(actionRemind.getTaskId());
		EntityManager.getInstance().delete(actionRemind);

		if (CaseConstants.ACTION_FINISH_FLAG_TRUE.equals(CustAction.getAction()
				.getIsfinished()))
			return;
		Action action = CustAction.getAction();
		action.setCloseDatetime(DateUtils.getBusinessTimestamp(caseTypeId));
		action.setIsfinished(CaseConstants.ACTION_FINISH_FLAG_TRUE);
		action.setActionResult(result);

		EntityManager.getInstance().saveOrUpdate(CustAction);

	}

	private synchronized void override(CustAction CustAction,
			CustomActionRemind actionRemind, String result) {

		actionRemind.setRemindStatus("N");

		EntityManager.getInstance().saveOrUpdate(actionRemind);

		cacheMap.remove(actionRemind.getTaskId());

	}

	private synchronized void removeItem(CustomActionRemind item) {
		cacheMap.remove(item.getTaskId());
		EntityManager.getInstance().delete(item);
	}

	public synchronized void finishMonitor(String caseTypeId) {

		if (!DateUtils.getBusinessDate("yyyyMMdd", caseTypeId)
				.equals(cacheDate))
			reload(caseTypeId);

		long businessDate = DateUtils.getBusinessTimestamp(caseTypeId)
				.getTime();
		// logger.error("processed:"+count);
		ArrayList list = new ArrayList();

		Iterator it = (new LinkedList(cacheMap.values())).iterator();// TODO
		int count = 0;
		while (it.hasNext()) {
			CustomActionRemind item = (CustomActionRemind) it.next();
			if (item.getRemindTime().getTime() <= businessDate
					&& !"N".equals(item.getRemindStatus()))
				list.add(item);
			else if (item.getRemindStatus().compareTo("N") == 0
					&& item.getPtpStatus().compareTo("N") == 0) {
				// 已经提醒过而且结果已经检查过了

				removeItem(item);
			}
		}
		if (++count % 100 == 0) {
			logger.info("processed:" + count);
			HibernateTemplateEx.getInstance().getCurrentSession().flush();
		}
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			if (++count % 100 == 0) {
				logger.error("processed:" + count);
				HibernateTemplateEx.getInstance().getCurrentSession().flush();
			}
			CustomActionRemind item = (CustomActionRemind) iter.next();

			Task task = (Task) EntityManager.get(Task.class, item.getTaskId());
			if (task == null) {
				removeItem(item);
				continue;
			}
			if (WfConstantsImpl.getInstance().getStatusIdTaskApprove().equals(
					task.getStatusId())) {
				item.setRemindStatus("N");
			}

			if ("N".compareTo(item.getRemindStatus()) != 0
					&& WfConstantsImpl.getInstance().getStatusMonitor().equals(
							task.getStatusId())) {
				if (task.getTaskFinishedDate() != null) {
					item.setRemindStatus("N");
				} else {

					UpdateTaskStatusHandler.updateMonitorTaskToPending(task,
							getWfImpl().getStatusMonitor(), getWfImpl()
									.getPendingTaskStatus());

					item.setRemindStatus("N");
				}

			} else if (!WfConstantsImpl.getInstance().getStatusMonitor()
					.equals(task.getStatusId())) {
				item.setRemindStatus("N");
			}

			CustAction action = getCustAction(item.getActionId());

			if (action != null
					&& (action.getCommitDate() == null || action
							.getCommitAmount() == null)) {
				// 置非PTP行动（即不带承诺金额）结果
				this.setActionResult(this.getAction(item.getActionId()),
						CCaseConstants.BUSINESS_TIME_ID, null);
				// 去除行动提醒记录
				this.removeActionRemind(item);
			} else
				this.removeActionRemind(item);
		}
	}
	@Deprecated
	public synchronized void finishMonitor(String caseTypeId) {

	if (!DateUtils.getBusinessDate("yyyyMMdd", caseTypeId)
			.equals(cacheDate))
		reload(caseTypeId);

	long businessDate = DateUtils.getBusinessTimestamp(caseTypeId)
			.getTime();
	
	LinkedList list = new LinkedList();

	Iterator it = (new LinkedList(cacheMap.values())).iterator();// TODO
	int count = 0;
	while (it.hasNext()) {
		CustomActionRemind item = (CustomActionRemind) it.next();
		if (item.getRemindTime().getTime() <= businessDate
				&& !"N".equals(item.getRemindStatus())){
			list.add(item);
			if (list.size()>=100) {
				batchMonitor(list);
				list.clear();
				logger.info("done:100");
			}
		}
		else if (item.getRemindStatus().compareTo("N") == 0
				&& item.getPtpStatus().compareTo("N") == 0) {
			// 已经提醒过而且结果已经检查过了
			if (++count % 100 == 0) {
				HibernateTemplateEx.getInstance().getCurrentSession().flush();
			}
			removeItem(item);
		}
	}
	if(list.size()>0){
		batchMonitor(list);
		list.clear();
	}
	
}
	@Deprecated
	private void batchMonitor(final List list) {
		HibernateTemplateEx.getInstance().runInTransaction(
				new HibernateRunnable() {
					public Object doInHibernate(Session session)
							throws HibernateException {
						for (Iterator iter = list.iterator(); iter.hasNext();) {
							CustomActionRemind item = (CustomActionRemind) iter
									.next();

							Task task = (Task) EntityManager.get(Task.class,
									item.getTaskId());
							if (task == null) {
								removeItem(item);
								continue;
							}
							if (WfConstantsImpl.getInstance()
									.getStatusIdTaskApprove().equals(
											task.getStatusId())) {
								item.setRemindStatus("N");
							}

							if ("N".compareTo(item.getRemindStatus()) != 0
									&& WfConstantsImpl.getInstance()
											.getStatusMonitor().equals(
													task.getStatusId())) {
								if (task.getTaskFinishedDate() != null) {
									item.setRemindStatus("N");
								} else {

									UpdateTaskStatusHandler
											.updateMonitorTaskToPending(
													task,
													getWfImpl()
															.getStatusMonitor(),
													getWfImpl()
															.getPendingTaskStatus());

									item.setRemindStatus("N");
								}

							} else if (!WfConstantsImpl.getInstance()
									.getStatusMonitor().equals(
											task.getStatusId())) {
								item.setRemindStatus("N");
							}

							CustAction action = getCustAction(item
									.getActionId());

							if (action != null
									&& (action.getCommitDate() == null || action
											.getCommitAmount() == null)) {
								// 置非PTP行动（即不带承诺金额）结果
								setActionResult(getAction(item.getActionId()),
										CCaseConstants.BUSINESS_TIME_ID, null);
								// 去除行动提醒记录
								removeActionRemind(item);
							} else
								removeActionRemind(item);
						}

						return null;
					}
				});
		HibernateTemplateEx.getInstance().getCurrentSession().flush();
	}

	public void batchUpdateTask(final List taskList) {

		HibernateTemplateEx.getInstance().runInTransaction(
				new HibernateRunnable() {
					public Object doInHibernate(Session session)
							throws HibernateException {
						Iterator it = taskList.iterator();
						while (it.hasNext()) {
							Task task = (Task) it.next();
							UpdateTaskStatusHandler.updateMonitorTaskToPending(
									task, getWfImpl().getStatusMonitor(),
									getWfImpl().getPendingTaskStatus());

						}

						return null;
					}
				});
		HibernateTemplateEx.getInstance().getCurrentSession().flush();
	}

	public synchronized void remind(CustAction cAction,
			CustomActionRemind actionRemind, String caseTypeId) {

		if (!DateUtils.getBusinessDate("yyyyMMdd", caseTypeId)
				.equals(cacheDate))
			reload(caseTypeId);

		List list = HibernateTemplateEx.getInstance().find(
				"from CustomActionRemind a where a.taskId = '"
						+ actionRemind.getTaskId() + "'");

		for (Iterator iter = list.iterator(); iter.hasNext();) {
			CustomActionRemind CustomActionRemind = (CustomActionRemind) iter
					.next();
			overrideAndRemove(getCustAction(CustomActionRemind.getActionId()),
					CustomActionRemind, ACTION_RESULT_OVERRIDED, caseTypeId);
		}

		EntityManager.getInstance().save(actionRemind);

		if (actionRemind.getRemindTime().getTime() <= cacheEndDate)
			cacheMap.put(actionRemind.getTaskId(), actionRemind);

	}

	public WfConstantsImpl getWfImpl() {
		if (wfImpl == null) {
			wfImpl = WfConstantsImpl.getInstance();
		}
		return wfImpl;
	}

	public void setWfImpl(WfConstantsImpl wfImpl) {
		this.wfImpl = wfImpl;
	}

	public synchronized void satisfy(MyCase cCase) {

		List list = getMonitorList(cCase.getCaseId());

		if (list.size() > 0)
			logger.equals("CustomActionRemind Duplicate! caseId:"
					+ cCase.getCaseId().trim());

		for (Iterator iter = list.iterator(); iter.hasNext();) {
			CustomActionRemind customActionRemind = (CustomActionRemind) iter
					.next();
			// set the action result to 'SATISFY' and set the Action closetime
			// to current business time
			setActionResult(getAction(customActionRemind.getActionId()), cCase
					.getCaseTypeId(), CaseConstants.ACTION_RESULT_SATISFY);
			customActionRemind.setPtpStatus("N");
			// overrideAndRemove(getCustAction(CustomActionRemind.getActionId()),
			// CustomActionRemind,
			// CaseConstants.ACTION_RESULT_SATISFY,cCase.getCaseTypeId());
		}
	}

	private void setActionResult(Action act, String caseTypeId,
			String actionResult) {
		act.setActionResult(actionResult);
		act.setCloseDatetime(DateUtils.getBusinessTimestamp(caseTypeId));
		act.setIsfinished(CCaseConstants.ACTION_FINISH_FLAG_TRUE);
		EntityManager.getInstance().saveOrUpdate(act);
	}

	// public synchronized void satisfyInstallment(MyCase cCase){
	//		
	// List list = getMonitorList(cCase.getCaseId());
	//		
	// if(list.size() > 0)
	// logger.equals("CustomActionRemind Duplicate! caseId:" +
	// cCase.getCaseId().trim());
	//		
	// for (Iterator iter = list.iterator(); iter.hasNext();) {
	// CustomActionRemind CustomActionRemind = (CustomActionRemind) iter.next();
	// overrideAndRemove(getCustAction(CustomActionRemind.getActionId()),
	// CustomActionRemind,
	// CaseConstants.ACTION_RESULT_SATISFY,cCase.getCaseTypeId());
	//		   
	// }
	// }

	public synchronized void broken(CustomActionRemind car, String caseTypeId) {
		this.setActionResult(this.getAction(car.getActionId()), caseTypeId,
				CaseConstants.ACTION_RESULT_BROKEN);
		// overrideAndRemove(getCustAction(CustomActionRemind.getActionId()),
		// CustomActionRemind, CaseConstants.ACTION_RESULT_BROKEN,caseTypeId);

	}

	private List getMonitorList(String caseId) {
		List list = TaskHandler.getInstance().getHibernateTemplateEx().find(
				"from CustomActionRemind p where p.caseId = '" + caseId + "'");
		return list;
	}

	public int compare(Object o1, Object o2) {
		Date date1 = ((Task) o1).getTaskNotifyDate();
		Date date2 = ((Task) o2).getTaskNotifyDate();
		return date1.compareTo(date2);
	}

	public static void toBeDel(String[] args) {
		System.out.println(new Timestamp(1120924800000L));
	}
    public void dataClean(){
    	SQL hql=new SQL("delete from CustomActionRemind where remindStatus = 'N' and ptpStatus = 'N'");
    	HibernateTemplateEx.getInstance().executeUpdate(hql);
    }
	
	 * public synchronized void sysTransmit(Case cCase){ transmit(cCase,
	 * CCaseConstants.ACTION_RESULT_SYSFORWARD); }
	 * 
	 * public synchronized void manTransmit(Case cCase){ transmit(cCase,
	 * CCaseConstants.ACTION_RESULT_MANFORWARD); }
	 * 
	 * private void transmit(Case cCase, String result){
	 * 
	 * List list = getMonitorList(cCase.getCaseId());
	 * 
	 * if(list.size() > 0) logger.equals("CustomActionRemind Duplicate! caseId:" +
	 * cCase.getCaseId().trim());
	 * 
	 * for (Iterator iter = list.iterator(); iter.hasNext();) {
	 * CustomActionRemind CustomActionRemind = (CustomActionRemind) iter.next();
	 * CustAction CustAction = (CustAction) EntityManager.get(CustAction.class,
	 * CustomActionRemind.getActionId());
	 * 
	 * if(CaseConstants.ACTION_FINISH_FLAG_TRUE.equals(CustAction.getIsFinished()))
	 * continue;
	 * 
	 * CustAction.setResult(result);
	 * CustAction.setCloseDatetime(DateUtils.getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID));
	 * CustAction.setIsFinished(CCaseConstants.ACTION_FINISH_FLAG_TRUE);
	 * 
	 * EntityManager.getInstance().save(CustAction);
	 * 
	 * EntityManager.getInstance().delete(CustomActionRemind); }
	 *  }
	 

*/}
