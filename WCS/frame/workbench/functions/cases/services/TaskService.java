package workbench.functions.cases.services;

public class TaskService 
{
	/*
	private static final int TASK_NAME_INDEX = 0;

	private static final int TASK_TYPE_NAME_INDEX = 2;

	private static final Map TABLE_NAME_ALIAS_MAP = new HashMap();

	static
	{
		TABLE_NAME_ALIAS_MAP.put("CM_TASK", "task");
		TABLE_NAME_ALIAS_MAP.put("CM_CASE", "c");
		TABLE_NAME_ALIAS_MAP.put("CM_COLLECTION_CASE", "cc");
		TABLE_NAME_ALIAS_MAP.put("CT_TASK_TYPE", "tasktype");
	}

	
	
	public List find(String entityClassName, SearchCriteria criteria)
			
	{
		try
		{
			HibernateCriteriaGenerator generator = new HibernateCriteriaGenerator(
					getBusinessModelManager().getEntityClass(entityClassName));
			DetachedCriteria dc = generator.generateCriteria(criteria,
					getSupportedRelations());

			List results = new ArrayList();
			List tasks = taskDAO.find(entityClassName, dc);

			// ==================
			String[] returnFields = criteria.getResultProperties();

			for (Iterator it = tasks.iterator(); it.hasNext();)
			{
				Task task = (Task) it.next();
				String[] result = new String[returnFields.length];
				for (int i = 0; i < returnFields.length; i++)
				{
					// result[i] = getResultValue(task,returnFields[i]);
					Object property = PropertyUtils.getProperty(task,
							returnFields[i]);
					result[i] = property == null ? "--" : property.toString();
				}

				results.add(result);
			}

			return results;
		} catch (Exception e)
		{
			e.printStackTrace();
			throw new OperationExecutionException(e.getMessage(), e);
		}
	}

	
	public List findCasesByTaskType(String taskTypeId, String userId)
	{
		return taskDAO.findByNamedQuery("findTaskByTaskType", new String[] {
				taskTypeId, userId });
	}

	public SQL listActiveTasks(String taskTypeId, String userId, String hidden,
			String[] statusID)
	{
		String conditionHidden  = " AND hidden = ? ";//The ")" is important
		TaskType taskType = (TaskType) getBusinessModelManager()
				.getEntityInstance("TaskType", taskTypeId);
		String orderBy = parseSortTemplate(taskType.getSortTemplate()
				.getDocument());
		SQLMapService ss=(SQLMapService)BeanLoader.getBean("sqlMapService");
		SQL sql = null;
		if(statusID.length==1 )//&& 
				//statusID[0].equals(CaseConstants.STATUS_ID_TASK_PENDING))
		{
			//if("GROUP".equalsIgnoreCase(taskType.getAssignMethod()))
			//{
			//	sql = ss.getSQL("listGroupPendingTasks",Arrays.asList(new String[]{taskTypeId, userId}));
			//	if (hidden != null)
			//	{
			//		sql.extend().sql(conditionHidden, hidden);
			//	}
			//	sql = sql.extend().sql(orderBy).end();
			//}else
			//{
			//	sql = ss.getSQL("listUserPendingTasks",Arrays.asList(new String[]{taskTypeId, userId}));
			//	if (hidden != null)
			//	{
			//		sql.extend().sql(conditionHidden, hidden);
			//	}
			//	sql = sql.extend().sql(orderBy).end();
			//}
		}
		else
		{
			if("GROUP".equalsIgnoreCase(taskType.getAssignMethod()))
			{
				
				sql = ss.getSQL("listGroupActiveTasks",Arrays.asList(new String[]{taskTypeId, userId}));
				if (hidden != null)
				{
					sql.extend().sql(conditionHidden, hidden);
				}
				sql = sql.extend().sql(orderBy).end();
			}else
			{
				sql = ss.getSQL("listUserActiveTasks",Arrays.asList(new String[]{taskTypeId, userId}));
				if (hidden != null)
				{
					sql.extend().sql(conditionHidden, hidden);
				}
				sql = sql.extend().sql(orderBy).end();
			
			}
		}
		return sql;
	}
	

	public List findActiveTasksAsStringArray(String taskTypeId, String userId,
			String hidden, String[] statusId)
	{
		long a = System.currentTimeMillis();
		SQL sql = listActiveTasks(taskTypeId, userId, hidden, statusId);
		logger.debug("[listActiveTasks]Elapsed Time:"
				+ (System.currentTimeMillis() - a));
		List list = (List) taskDAO.getJdbcTemplate().queryPart(sql,new PageExtractor(1,2));//只取两条
		logger.debug("[findActiveTasksAsStringArray]Elapsed Time[part1]:"
				+ (System.currentTimeMillis() - a));
		List stringArrayList = new ArrayList();
		if(list!=null)
		{
			for (int i = 0; i < list.size(); i++)
			{
				Map map = (Map) list.get(i);
				Set set = map.entrySet();
				String columnValues[] = new String[set.size()];
				int index = 0;
				for (Iterator it = set.iterator(); it.hasNext();)
				{
					columnValues[index] = ((Entry) it.next()).getValue() + "";
					index++;
				}
				stringArrayList.add(columnValues);
			}
		}
		logger.debug("[findActiveTasksAsStringArray]Elapsed Time:"
				+ (System.currentTimeMillis() - a));
		return stringArrayList;
	}

	static String parseSortTemplate(String xml)
	{
		// TODO Auto-generated method stub
		Map map = new HashMap();
		StringBuffer buffer = new StringBuffer();
		try
		{
			Document doc = DocumentHelper.parseText(xml);
			Element orderBy = doc.getRootElement();
			List list = orderBy.elements("table");
			for (Iterator it = list.iterator(); it.hasNext();)
			{
				Element table = (Element) it.next();
				String tableName = table.attributeValue("name");
				String tableAlias = (String) TABLE_NAME_ALIAS_MAP
						.get(tableName);
				List temp = table.elements("field");
				for (Iterator itb = temp.iterator(); itb.hasNext();)
				{
					Element field = (Element) itb.next();
					String name = field.attributeValue("name");
					String asc = field.attributeValue("asc");
					asc = "false".equals(asc) ? " desc" : "";
					buffer.setLength(0);// clear
					buffer.append(tableAlias).append(".").append(name).append(
							asc);
					String seqStr = field.attributeValue("sequence");
					Integer sequence = Integer.valueOf(seqStr);
					map.put(sequence, buffer.toString());
				}
			}
			buffer.setLength(0);
			for (int i = 1; i <= map.size(); i++)
			{
				String fragment = (String) map.get(new Integer(i));
				buffer.append(fragment).append(",");
			}
		} catch (DocumentException e)
		{
			e.printStackTrace();
		}
		return "order by " + buffer.substring(0, buffer.length() - 1);
	}*/

	/**
	 * 得到某一岗位下所有的任务类型 再分别得到每个任务类型下属于该用户或该用户所在组的任务数汇总 任务数汇总包括
	 * 1.pending,processing和monitoring的任务总数 2.pending的任务总数
	 * 
	 * @param userId -
	 *            用户id
	 * @param positionId -
	 *            岗位id
	 * 
	 * @return map(<TaskTypeId>,<Object[]{taskTypeId,taskTypeName(), 三种任务总和,
	 *         pending任务总和,taskTypeAssignMethod()}>);
	 */
	/*
	public Map getActiveTaskCount(String userId, String positionId)
	{
		long a = System.currentTimeMillis();
		// List taskTypes = taskDAO.findByNamedQuery("findTaskTypeByPosition",
		// new String[] { positionId });
		Position position = (Position) getBusinessModelManager()
				.getEntityInstance("Position", positionId);
		List at = new ArrayList();

		Map dataMap = new HashMap();
		for (Iterator it = position.getTaskTypes().iterator(); it.hasNext();)
		{
			// Object[] oo = (Object[]) it.next();
			TaskType taskType = (TaskType) it.next();
			Object[] data = new Object[] { taskType.getTaskTypeID(),
					taskType.getName(), new Integer(0), new Integer(0),
					taskType.getAssignMethod() };
			dataMap.put(taskType.getTaskTypeID(), data);
			if (taskType.getAssignMethod().equals("GROUP"))
				at.add(taskType);
		}

		List taskCounts = taskDAO.getTaskCounts(userId, positionId, at);

		// List pendingTaskCounts = taskDAO.findByNamedQuery(
		// "findPendingTaskCountByTaskType", new String[] { userId });

		for (int i = 0; i < taskCounts.size(); i++)
		{
			Object[] data = (Object[]) taskCounts.get(i);
			if (dataMap.containsKey(data[0]))
			{
				Object[] ooo = (Object[]) dataMap.get(data[0]);
				ooo[2] = data[1];
				ooo[3] = data[2];
			}
		}
		logger.debug("[getActiveTaskCount]eclapsd time:" + (System.currentTimeMillis() - a));
		return dataMap;
	}

	public List findByCustomerAndTaskType(String customerId, TaskType taskType)
	{
		long a = System.currentTimeMillis();
		SQL sql = SQL
				.begin()
				.sql("select task.TASK_ID as taskId, task.TASK_TYPE_ID as taskTypeId ")
				.sql("from CM_TASK task, CM_COLLECTION_CASE cc ").sql(
						"where task.CASE_ID=cc.CASE_ID and (task.STATUS_ID ")
				//.in(CaseConstants.ACTIVE_TASK_STATUS_LIST)
				.sql(") and cc.CUSTOMER_ID=? ", customerId)
				.end();

		List temp = taskDAO.findBySQL(sql.getText(), sql.getParamsArray());
		Set types = new HashSet();
		//if (taskType.getParent() != null)
		//{
		//	types.addAll(findSubTaskTypes(taskType.getParent()));
		//} else
		//{
		//	types.add(taskType.getTaskTypeID());
		//}
		List tasks = new ArrayList();
		for (int i = 0; i < temp.size(); i++)
		{
			Map map = (Map) temp.get(i);
			if (types.contains(map.get("taskTypeId")))
				tasks.add(map.get("taskId"));
		}
		logger.debug("[findByCustomerAndTaskType]Elapsed Time:"
				+ (System.currentTimeMillis() - a));
		return tasks;

	}

	private List findSubTaskTypes(TaskType parent)
	{
		String ql = "select type.id from TaskType type where type.parent=?";
		return taskDAO.findByHQL(ql, parent);
	}

	public List findByCustomerAndTaskType(String customerId, String taskTypeId)
	{
		try
		{
			TaskType taskType = (TaskType) getBusinessModelManager()
					.getEntityInstance("TaskType", taskTypeId);
			return findByCustomerAndTaskType(customerId, taskType);
		} catch (Exception e)
		{
			// TODO: handle exception
			e.printStackTrace();
			return new ArrayList();
		}
	}

	public int getMyPendingTaskCount(String userId)
	{return 0;}

	public void closeTask(Task task)
	{
		// 委外特殊处理
		closeAgentTask(task);
		// 更新action
		Set actions = task.getActions();
		for (Iterator it = actions.iterator(); it.hasNext();)
		{
			Action action = (Action) it.next();
			if (action.getResult() == null || action.getResult().length() == 0)
			{
				action.setResult(CaseConstants.ACTION_RESULT_SYSTEM_FORWARD);
			}
		}
		// 删除批处理任务
	//	MonitorManager.getInstance().removeTaskJob(task.getMyCase().getId(),
		//		task.getId());
		// 关闭task
		// Update and save the change of status here
		//UpdateStatusUtil.updateTaskStatus(task,
		//		CaseConstants.STATUS_ID_TASK_SYS_FORWARD);
	}

	public int closeTaskIfUnMatch()
	{
		int count = 0;
		//Set tasks = cc.getTasks();
		//List copyTasks = new ArrayList(tasks);
		//for (Iterator itb = copyTasks.iterator(); itb.hasNext();)
		//{
		//	Task task = (Task) itb.next();
			//if (task.isActiveTask() && (!task.getTaskType().equals(type)))
			//{
			//	closeTask(task);
			//	count++;
			//}
		//}
		//logger.debug(count + " tasks have been closed.");
		return count;
	}

	public void hideTasksOfLowerRisk()//CollectionCase cc, TaskType type)
	{
		// 得到将同一customer同一tasktype下的case
		// 比较它们的风险等级,将所有风险较低的case的task设为隐藏
		// 如果某一task还处于锁定状态,解锁,发消息通知锁定人
		//CollectionCaseService ccService = (CollectionCaseService) BeanLoader
		//		.getBean(CollectionCaseService.class);
		//String customerId = cc.getCustomer().getId();
		// the cases have been ordered by risk
		//List all = ccService.findByCustomerAndTaskType(customerId, type
		//		.getTaskTypeID());
		// all.put(cc.getCaseID(),cc);
		//List activeTasks = ccService.findActiveTasks(all);
		
		
	//	CollectionCase highest = cc;
		//if(!all.isEmpty())
		//	highest = (CollectionCase) all.iterator().next();
		//if (highest.getRuleRiskValue() < cc.getRuleRiskValue())
		//	highest = cc;
		//logger.debug("Highest CC:" + highest.getCaseID() + " ruleRisk:"
		//		+ highest.getRuleScorecardValue());
		//for (int j = 0; j < activeTasks.size(); j++)
		//{
		//	Task task = (Task) activeTasks.get(j);
		//	if (!task.getMyCase().equals(highest))
			//{
		//		if (task.getLock() == Task.LOCKED_TRUE)
		//		{
		//			task.setLock(Task.LOCKED_FALSE);
		//		}
		//		logger.debug("set task [" + task.getTaskID() + "] to hidden");
		//		task.setHidden("Y");
		//		this.set(task);
		//	}
		//}
	}

	public List findTasksByUserAndPosition(String userId, String positionId,
			boolean isPending)
	{
		return taskDAO
				.findTasksByUserAndPosition(userId, positionId, isPending);
	}



	public void closeAgentTask(Task task)
	{
		AgentService agentService = (AgentService) BeanLoader
				.getBean(AgentService.class);
		if (agentService.isAgentCollection(task.getTaskType()))
		{
			agentService.withdraw(task);
		}
	}




	public List findAllActiveTasks()
	{
		return taskDAO.findAllActiveTasks();// caution, this may cause a great
											// amount of data loaded to memory ,
	}

	public List findOverDueActiveTasks()
	{
		return taskDAO.findOverDueActiveTasks(this.getCurrentDay());
	}

	
	public Timestamp getCurrentDay()
	{
		Calendar cal = Calendar.getInstance();
		cal.setTime(new Date());
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		Date begin = cal.getTime();
		cal.add(Calendar.DATE, 1);
		Date end = cal.getTime();
		return new Timestamp(begin.getTime());
	}

	public void handleOverDueTask(Task task)
	{

		handleOverDueAgentTask(task);
	}

	private void handleOverDueAgentTask(Task task)
	{
		AgentService agentService = (AgentService) BeanLoader
				.getBean(AgentService.class);
		if (agentService.isAgentCollection(task.getTaskType()))
		{
			agentService.doWFOverDueWithdraw(task);
		}
	}

	public Task eagerFetchTask(String taskId)
	{
		String ql = " from Task task join fetch task.myCase join fetch task.myCase.customer where task.id = ?";
		List result = taskDAO.findByHQL(ql, taskId);
		if (result.size() > 0)
			return (Task) result.get(0);
		return null;
	}
*/
}
