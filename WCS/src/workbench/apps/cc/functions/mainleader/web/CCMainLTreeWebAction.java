/*
 * Created on 200510る8ら
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.apps.cc.functions.mainleader.web;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import workbench.apps.cc.entity.constants.CCaseConstants;
import workbench.apps.cc.functions.search.service.CCSearchCaseTaskHandler;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.web.DaoWebAction;
import workbench.entities.constants.WfConstantsImpl;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.Perspective;
import workbench.functions.common.TreeBean;
import workbench.functions.common.TreeStructure;
import workbench.functions.sys.SysParamHandler;
import workbench.utils.DateUtils;

;
/**
 * @author Administrator
 * 
 * TODO To change the template for this generated type comment go to Window -
 * Preferences - Java - Code Style - Code Templates
 */
public class CCMainLTreeWebAction extends DaoWebAction {
	//updated by mz20100914
	public static String tt_id[] = { "noPTP", "longCare", "dueCase"};

	public Object actCCMainLTree() {
		if (request("KPI").stringValue() != null) {

			String search = request("search").stringValue();
			setTransientVar("search", search);
			// Calendar cd=Calendar.getInstance();
			Calendar cd = workbench.utils.DateUtils
					.getBusinessCalendar(CCaseConstants.BUSINESS_TIME_ID);
			String today = String.valueOf(cd.get(Calendar.YEAR)) + "-"
					+ String.valueOf(cd.get(Calendar.MONTH)) + "-"
					+ String.valueOf(cd.get(Calendar.DAY_OF_MONTH));

			setTransientVar("today", today);
			setTransientVar("kpiMeta", DataSourceMeta.loadByName("KPI"));
			return success();
			// return new
			// ActionForward("/WEB-INF/jsp/struts/CCMainLeader/CCMainKPI.jsp",
			// false);
		}

		Perspective perspective = (Perspective) this.getHttpSession()
				.getAttribute("perspective");

		if (perspective == null) {
			logger.warn("no perspective");
			return forward("/index.jsp");
			// return mapping.findForward("home");
		}

		String username = (String) this.getUserId();
		HashMap nameMap = new HashMap();
		this.setPerspectiveBean(perspective, nameMap, username);

		TreeBean treeBean = perspective.getTreeBean();

		String treeNodeTarget = "";
		setTransientVar("treeBean", treeBean);

		if (perspective.getLayoutType().equalsIgnoreCase("fulllayout"))
			treeNodeTarget = "list";
		else
			treeNodeTarget = "list";

		setTransientVar("treeNodeTarget", treeNodeTarget);
		// if(canUpdateMap)
		getHttpSession().setAttribute("cc_tt_name", nameMap);
		// return new ActionForward(perspective.getTreeBeanPage(), false);*/
		return success();
	}

	public void setPerspectiveBean(Perspective perspective, Map nameMap,
			String username) {
		if (perspective == null || username == null) {
			return;
		}
		TreeBean treeBean = new TreeBean();
		TreeStructure tree = new TreeStructure(null);
		this.getCCTaskTypeList(tree, nameMap, username);
		treeBean.addTreeStructure(tree);
		perspective.setTreeBean(treeBean);
	}

	// ***************** start********************************

	public void getCCTaskTypeList(TreeStructure tree, Map nameMap,
			String username) {
		if (tree == null)
			return;
		Map map = null;

		CCSearchCaseTaskHandler cctask = CCSearchCaseTaskHandler.getInstance();

		List paras = new ArrayList();

		paras.add(username);
		paras.add(username);

		// 获得用户所属所有position，包括其子position
		List positionSet = cctask.executeSQL_Array(SQLMapService.getSQL(
				"positionSet", paras));

		try {
			// list=service.executeSQLMap(sql);

			// 获得催收队列的名字
			if (nameMap == null || nameMap.size() == 0) {

				Map tempMap = cctask.executeSQL_Map(SQLMapService.getSQL(
						"getTaskType", null), "tt_id");
				nameMap.putAll(tempMap);
			}
			HashMap hm = new HashMap();
			hm.put("positionSet", positionSet.get(0));
			
			map = cctask.executeSQL_Map(SQLMapService.getSQLClassByName(
					"Position_TT", hm), "tt_id");

			this.addValueToTree(map, tree, nameMap);

			
		} catch (Exception e) {
			e.printStackTrace();
			throw Exceptions
					.code("CCMainLeaderTreeAction.getCCTaskTypeList(String sql):error");
		}
	}

	public Object actgetCaseSum() {
		String parent = "";
		String node = "";
		StringBuffer str= new StringBuffer();
		if (null != request("parent")) {
			parent = (String) request("parent").stringValue();
			if ("null".equals(parent) || "-".equals(parent)) {
				parent = "";
			}
		}
		node = (String) request("node").stringValue();
		int result = 0;
		CCSearchCaseTaskHandler cctask = CCSearchCaseTaskHandler.getInstance();
		List paras = new ArrayList();
		String username = (String) this.getUserId();
		paras.add(username);
		paras.add(username);

		List positionSet = cctask.executeSQL_Array(SQLMapService.getSQL(
				"positionSet", paras));
		HashMap hm = new HashMap();

		hm.put("positionSet", positionSet.get(0));
		JdbcTemplateEx jdbc = cctask.getJdbcTemplateEx();
		if (!"".equals(parent)) {
			
		} else {
			hm.put("taskTypeId", node);

			result = jdbc.findInt(SQLMapService.getSQLClassByName(
					"ccTree.tasktypecount", hm));
			str = str.append(result);
			for(int i=0;i<tt_id.length;i++){
				result = getTTCount(node,tt_id[i],hm,jdbc);
				str.append(";");
				str = str.append(result);
			}
			

		}
		setTransientVar("isYes", str.toString());

		return success();
	}
	
	private int getTTCount(String taskTypeId,String node,HashMap hm,JdbcTemplateEx jdbc){
		int result = 0;
		SysParamHandler sp = SysParamHandler.getInstance();
		hm.put("taskTypeId", taskTypeId);
		if (node.equals("highRisk")) {
			hm.put("highRisk", Integer.valueOf(sp.getParamValue(
					"CASE_HIGH_RISK", node)));
			
		}
		if (node.equals("longCare")) {
			Calendar today = DateUtils
					.getBusinessCalendar(CCaseConstants.BUSINESS_TIME_ID);
			today.set(Calendar.SECOND, 0);
			today.set(Calendar.MINUTE, 0);
			today.set(Calendar.HOUR, 0);
			int dateDiff = Integer.valueOf(
					sp.getParamValue("CASE_LONG_CARE", node)).intValue();
			today.add(Calendar.DATE, -dateDiff);
			hm.put("longCareTime", new Timestamp(today.getTimeInMillis()));
		}
		if(node.equals("noPTP")){
			hm.put("custActionType", WfConstantsImpl.getInstance().getActionTypeCustom());
			
		}
		if(node.equals("dueCase")){
			 hm.put("currentTime", DateUtils
			 .getBusinessTimestamp(CCaseConstants.BUSINESS_TIME_ID));
		}
		result = jdbc.findInt(SQLMapService.getSQLClassByName("ccTree.count." + node, hm));
		return result;
	}

	public TreeStructure mergeMap(Map keyMap, HashMap oldMap) {
		TreeStructure tree = new TreeStructure(null);
		String value = null;
		String keyStr = null;
		String treeNode = null;
		Set keys = null;
		if (keyMap != null) {
			keys = keyMap.keySet();

			Iterator iter = null;
			if (keys != null) {
				iter = keys.iterator();
				while (iter.hasNext()) {
					keyStr = (String) iter.next();
					value = keyMap.get(keyStr).toString();
					treeNode = keyStr + value;
					tree.addNode(treeNode, "", 1);// 把第一层加入了
				}
			}
		}
		if (oldMap != null) {
			keys = keyMap.keySet();

			Iterator iter = null;
			if (keys != null) {
				iter = keys.iterator();
				while (iter.hasNext()) {
					keyStr = (String) iter.next();
					value = keyMap.get(keyStr).toString();
					treeNode = keyStr + value;
					tree.addNode(treeNode, "", 1);// 把第一层加入了
				}
			}

		}
		return tree;
	}

	public void addMapToTree(TreeStructure tree, Map oldMap, int level,
			Map nameMap, String nodeType) {

		String value = null;
		String keyStr = null;
		Collection keys = null;
		String showName = null;
		if (oldMap == null) {
			return;
		}
		if (tree == null)
			tree = new TreeStructure(null);
		keys = oldMap.values();// 读出所有的记录

		Iterator iter = null;
		Map itemMap = null;
		Map temp = null;
		if (keys != null) {
			iter = keys.iterator();
			while (iter.hasNext()) {

				itemMap = (Map) iter.next();// 取得一条记录
				if (itemMap == null)
					continue;
				keyStr = itemMap.get("tt_id").toString();// 获得键值（队列ID）
				value = itemMap.get("caseNum").toString();// 获得caseNum值（case案件数）
				temp = (Map) nameMap.get(keyStr);

				showName = (String) temp.get("showName");

				if (level == 1) {
					tree.addNode(keyStr, "", 1);
					String showRealName = showName + "(" + value + ")";
					temp.put("compoundName", showRealName);
				} else {
					tree.addNode(nodeType, keyStr, 1);

					temp.put(nodeType, value);
				}

			}
		}
	}

	public void addValueToTree(Map oldMap, TreeStructure tree, Map nameMap) {

		String keyStr = null;
		Collection keys = null;

		if (oldMap == null) {
			return;
		}
		if (tree == null)
			tree = new TreeStructure(null);
		keys = oldMap.values();// 读出所有的记录

		Map itemMap = null;

		if (keys != null) {
			for (Iterator it = keys.iterator(); it.hasNext();) {
				itemMap = (Map) it.next();
				if (itemMap == null)
					continue;
				keyStr = itemMap.get("tt_id").toString();// 获得键值（队列ID）

				addItemToTree(tree, nameMap, 1, keyStr, null);
				for (int i = 0; i < tt_id.length; i++) {
					// keyStr = tt_id[i];// 获得键值（队列ID）
					addItemToTree(tree, nameMap, 2, keyStr, tt_id[i]);
				}
			}

		}
	}

	private void addItemToTree(TreeStructure tree, Map nameMap, int level,
			String keyStr, String nodeType) {
		Map temp = (Map) nameMap.get(keyStr);

		String showName = (String) temp.get("showName");

		if (level == 1) {
			tree.addNode(keyStr, "", 1);
			String showRealName = showName;
			temp.put("compoundName", showRealName);
		} else {
			tree.addNode(nodeType, keyStr, 1);

			temp.put(nodeType, "-");
		}
	}

	public static void toBeDel(String args[]) {
		String n = "";
		String b = "A";
		System.out.println();

	}

	// ***************** end********************************

}
