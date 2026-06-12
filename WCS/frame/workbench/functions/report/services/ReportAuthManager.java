package workbench.functions.report.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Position;
import workbench.entities.generated.ReportType;
import workbench.entities.generated.TaskType;
import workbench.entities.generated.User;
import workbench.functions.user.helper.PositionHelper;

/**
 * 
 * @author Xu Ning
 * @since 2007-3-9
 * 
 */
public class ReportAuthManager {
	/**
	 * 获取报表权限管理器
	 * 
	 * @return
	 * @author Xu Ning
	 */
	public static ReportAuthManager getInstance() {
		if (BeanLoader.containsBean(ReportAuthManager.class)) {
			return (ReportAuthManager) BeanLoader.getBean("reportAuthManager");
		} else {
			return new ReportAuthManager();
		}
	}

	/**
	 * 获取可查看的reportType
	 * 
	 * @param roleId
	 * @return
	 * @author Xu Ning
	 */
	public Map getReportTypeReadable(String role, List reportCategories) {
		Map map = new HashMap();
		int i, n = reportCategories.size();
		for (i = 0; i < n; i++) {
			String reportCategoryId = (String) reportCategories.get(i);
			if (ReportHandler.getInstance().isAllReportType(role,reportCategoryId)) {
				if (map.containsKey(reportCategoryId)) {
					map.remove(reportCategoryId);
				}
				map.put(reportCategoryId, ReportHandler.getInstance()
						.findAllReportTypeByCategory(reportCategoryId));

			} else {
				map
						.put(reportCategoryId, ReportHandler.getInstance()
								.findReportTypeByRoleAndCategory(role,
										reportCategoryId));
			}
		}
		return map;
	}
	
	public void getReportTypeReadableNew(HashMap map, String role, List reportCategories) {
		
		int i, n = reportCategories.size();
		
		for (i = 0; i < n; i++) {
			
			String reportCategoryId = (String) reportCategories.get(i);
			
			if (ReportHandler.getInstance().isAllReportType(role,reportCategoryId)) {
				
				if (map.containsKey(reportCategoryId)) {
					map.remove(reportCategoryId);
				}
				
				List list = ReportHandler.getInstance()
						.findAllReportTypeByCategory(reportCategoryId);
				map.put(reportCategoryId, list);

			} else {
				
				if (!map.containsKey(reportCategoryId)) {
					
					List list = ReportHandler.getInstance()
							.findReportTypeByRoleAndCategory(role,
									reportCategoryId);
					map.put(reportCategoryId, list);

				}
				else{
					
					HashMap mapP = generateMap((List)map.get(reportCategoryId));
					
					List list = ReportHandler.getInstance()
							.findReportTypeByRoleAndCategory(role,
									reportCategoryId);
					HashMap mapN = generateMap(list);
					
					Iterator iter =mapN.keySet().iterator();
					while(iter.hasNext()){
						String key = iter.next().toString();
						if(mapP.containsKey(key))
							continue;
						mapP.put(key,mapN.get(key));
					}

					map.remove(reportCategoryId);
					
					map.put(reportCategoryId,new ArrayList(mapP.values()));
					
				}
			}
		}
	}
	
	private HashMap generateMap(List list){
		
		HashMap map = new HashMap();
		
		Iterator iter  = list.iterator();
		while(iter.hasNext()){
			ReportType reportType = (ReportType)iter.next();
			if(reportType == null) continue;
			String reportTypeId = reportType.getReportTypeId();
			map.put(reportTypeId, reportType);
		}
		
		return map;
	}


	/**
	 * 获取添加数据权限的报表sql
	 * 
	 * @param sql
	 * @param filterField
	 * @param params
	 * @return
	 */
	public String reportAuthAppend(String sql, String filterField,
			List filterFields) {
		String appendSql = new String();
		appendSql = " t where " + filterField + " in (";
		int i, n = filterFields.size();
		for (i = 0; i < n; i++) {
			String objId = (String) filterFields.get(i);
			appendSql = appendSql + "'" + objId + "'";
			if (i != n - 1) {
				appendSql += ",";
			} else {
				appendSql += ")";
			}
		}
		return "select * from (" + sql+")" + appendSql;
	}
	
	/**
	 * 根据filterField调用相应方法，获取filterFieldList
	 * @param userId
	 * @param positionId
	 * @param filterField
	 * @return
	 */
	public List findFilterFields(String userId,String positionId,String filterField){
		List fields = new ArrayList();
		if("userId".equals(filterField)){
			this.filterFieldsByUserId(userId,positionId);
		}else if("positionId".equals(filterField)){
			this.filterFieldsByPositionId(userId,positionId);
		}else if("taskTypeId".equals(filterField)){
			this.filterFieldsByTaskTypeId(userId,positionId);
		}
		return fields;
	}
	/**
	 * 当filterField = userId时，获取该用户可查看的报表数据范围
	 * @param userId
	 * @param positionId
	 * @return
	 */
	public List filterFieldsByUserId(String userId,String positionId){
		Position position = (Position)EntityManager.get(Position.class,positionId);
		List positions = new ArrayList();
		positions.add(position);
		positions.addAll(PositionHelper.getInstance().getChildren(position));
		List users = new ArrayList();
		List userIds = new ArrayList();
		for(int i=0;i<positions.size();i++){
			Position p = (Position)positions.get(i);
			Set set = p.getUsers();
			users.addAll(set);
		}
		for(int j=0;j<users.size();j++){
			User user = (User)users.get(j);
			userIds.add(user.getUserId());
		}
		return userIds;
	}
	/**
	 * 当filterField = positionId时，获取该用户可查看的报表数据范围
	 * @param userId
	 * @param positionId
	 * @return
	 */
	
	public List filterFieldsByPositionId(String userId,String positionId){
		Position position = (Position)EntityManager.get(Position.class,positionId);
		List positions = new ArrayList();
		positions.add(position);
		positions.addAll(PositionHelper.getInstance().getChildren(position));
		List positionIds = new ArrayList();
		for(int i=0;i<positions.size();i++){
			Position p = (Position)positions.get(i);
			positionIds.add(p.getPositionId());
		}
		return positionIds;
	}
	/**
	 * 当filterField = taskTypeId时，获取该用户可查看的报表数据范围
	 * @param userId
	 * @param positionId
	 * @return
	 */

	public List filterFieldsByTaskTypeId(String userId,String positionId){
		Position position = (Position)EntityManager.get(Position.class,positionId);
		List positions = new ArrayList();
		positions.add(position);
		positions.addAll(PositionHelper.getInstance().getChildren(position));
		List taskTypes = new ArrayList();
		List taskTypeIds = new ArrayList();
		for(int i=0;i<positions.size();i++){
			Position p = (Position)positions.get(i);
			Set set = p.getTaskTypes();
			taskTypes.addAll(set);
		}
		for(int j=0;j<taskTypes.size();j++){
			TaskType tt = (TaskType)taskTypes.get(j);
			taskTypeIds.add(tt.getTaskTypeId());
		}
		
		return taskTypeIds;
	}	
}
