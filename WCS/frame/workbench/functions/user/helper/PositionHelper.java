package workbench.functions.user.helper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.ActionType;
import workbench.entities.generated.Org;
import workbench.entities.generated.Position;
import workbench.entities.generated.TaskType;
import workbench.entities.generated.User;

/**
 * 
 * @author cn01399 用来处理与position相关的权限问题
 * 
 */
public class PositionHelper {

	private static PositionHelper helper = new PositionHelper();
	
	private List<Position> postionlist;
	private List list;

	private PositionHelper() {
	}

	public static PositionHelper getInstance() {
		return helper;
	}

	/**
	 * Sorts the position list according to the order induced by the specified
	 * comparator.
	 * 
	 * @param userId
	 * @param comparator
	 * @return
	 */
	public List getPositions(String userId, Comparator comparator) {
		List list = getPositions(userId);
		Collections.sort(list, comparator);
		return list;
	}

	/**
	 * get position list
	 * 
	 * @param userId
	 * @return
	 */
	public List getPositions(String userId) {
		HashSet set = new HashSet();
		User user = (User) EntityManager.get(User.class, userId);
		Set positionSet = user.getPositions();

		Iterator it = positionSet.iterator();
		while (it.hasNext()) {
			Position position = (Position) it.next();
			set.add(position);
			addPositions(set, position);
		}
		return new ArrayList(set);
	}

	/**
	 * get recursive children position list
	 * 
	 * @param set
	 * @param position
	 */
	private void addPositions(HashSet set, Position position) {
		for (Iterator iter = position.getChildrenPositions().iterator(); iter
				.hasNext();) {
			Position childPosition = (Position) iter.next();
			if (childPosition.getPositionId().equals(position.getPositionId()))
				continue;
			set.add(childPosition);
			addPositions(set, childPosition);
		}
	}

	/**
	 * recursive children position list
	 * 
	 * @param position
	 * @return
	 */

	public List getChildren(Position position) {
		List list = new ArrayList();
		Set children = position.getChildrenPositions();
		Iterator it = children.iterator();
		while (it.hasNext()) {
			Position child = (Position) it.next();
			if (child.getPositionId() != position.getPositionId()) {
				list.add(child);
				addChildren(list, child);
			}  
		}
		return list;
	}

	private void addChildren(List list, Position position) {
		for (Iterator iter = position.getChildrenPositions().iterator(); iter
				.hasNext();) {
			Position childPosition = (Position) iter.next();
			list.add(childPosition);
			addChildren(list, childPosition);
		}
	}

	/**
	 * recursive get parent position list
	 * 
	 */

	public List getParentPositions(Position position) {
		LinkedList list = new LinkedList();
		Position parent = position.getParentPosition();
		if (!parent.getPositionId().equals(position.getPositionId())) {
			list.add(parent);
			getParentList(list, parent);
		}
		return list;
	}

	private void getParentList(LinkedList list, Position parent) {
		if (!parent.getParentPosition().getPositionId().equals(
				parent.getPositionId())) {
			Position tmp = parent.getParentPosition();
			list.addLast(tmp);
			getParentList(list, tmp);
		}
	}
	
	public List getParentPositionsNew(Position position,int level) {
		LinkedList list = new LinkedList();
		Position parent = position.getParentPosition();
		if (!parent.getPositionId().equals(position.getPositionId())) {
			list.add(parent);
			getParentListNew(list, parent,--level);
		}
		return list;
	}
	private void getParentListNew(LinkedList list, Position parent,int level) {
		if(level!=0){
			if (!parent.getParentPosition().getPositionId().equals(
					parent.getPositionId())) {
				Position tmp = parent.getParentPosition();
				list.addLast(tmp);
				getParentListNew(list, tmp,--level);
			}
		}
	}	

	public List getTaskTypes(List positionList, Comparator comparator) {
		List list = getTaskTypes(positionList);
		Collections.sort(list, comparator);
		return list;
	}

	public List getTaskTypes(List positionList) {
		Set taskTypes = new HashSet();
		for (Iterator iter = positionList.iterator(); iter.hasNext();) {
			Position position = (Position) iter.next();
			taskTypes.addAll(position.getTaskTypes());
		}
		return new ArrayList(taskTypes);
	}

	/**
	 * get positions with same taskType
	 * 
	 * @param positions
	 * @param taskTypeId
	 * @return
	 */
	public List getPositionsByTaskType(List positions, String taskTypeId) {
		List list = new ArrayList();
		Iterator it = positions.iterator();
		while (it.hasNext()) {
			Position position = (Position) it.next();
			Set taskTypes = position.getTaskTypes();
			Iterator itt = taskTypes.iterator();
			while (itt.hasNext()) {
				TaskType taskType = (TaskType) itt.next();
				if (taskTypeId.equals(taskType.getTaskTypeId())) {
					list.add(position);
					break;
				}
			}
		}
		return list;
	}

	/**
	 * 获取该岗位及其全部子岗位对应的role
	 * 
	 * @param positionId
	 * @return
	 */
	public Set findRoleAuth(String positionId) {
		Position p = (Position) EntityManager.get(Position.class, positionId);
		List positions = new ArrayList();
		positions.add(p);
		positions.addAll(PositionHelper.getInstance().getChildren(p));
		Set roles = new HashSet();
		Iterator it = positions.iterator();
		while (it.hasNext()) {
			Position position = (Position) it.next();
			roles.addAll(position.getRoles());
		}
		return roles;
	}
	
	public boolean isPermitted(String userId, String actionTypeId)
	{
	   User user = (User) EntityManager.get(User.class, userId);
	   String userMLId=user.getMlId();
	   if(userMLId==null)
		   return false;
	   ActionType action = (ActionType) EntityManager.get(ActionType.class, actionTypeId);
	   String actMLId=action.getMlId();
	   if(actMLId==null)
		   return true;
	   return Integer.parseInt(userMLId)<=Integer.parseInt(actMLId);
	}

	public List<Position> getAllChild(Position postion){
		String sqlStr = "SELECT * FROM SM_POSITION smp WHERE SMP.POSITION_ID!=SMP.PARENT_POSITION_ID";
		SQL sql = SQL.begin().sql(sqlStr).end();
		list = JdbcTemplateEx.getInstance().find(sql);
		postionlist = new ArrayList<Position>();
		postionlist.add(postion);
		listNode(postion);
		return postionlist;
	}
	
	private void listNode(Position root){
		List<Position> children = GetChild(root);
		if(!children.isEmpty()){
			for(Position position:children){
				postionlist.add(position);
				listNode(position);
			}
		}
	}
	
	private List<Position> GetChild(Position node){
		List<Position> lp = new ArrayList<Position>();
		if(list!=null && list.size()>0){
			for (int i = 0; i < list.size(); i++) {
				Map map = (Map) list.get(i);
				String postionId = map.get("POSITION_ID")+"";
				String PARENT_POSITION_ID = map.get("PARENT_POSITION_ID")+"";
				String POSITION_NAME = map.get("POSITION_NAME")+"";
				if(node.getPositionId().equals(PARENT_POSITION_ID)){
					Position p = new Position();
					p.setPositionId(postionId);
					p.setPositionName(POSITION_NAME);
					lp.add(p);
				}
			}
		}
		return lp;
	}
}
