package workbench.functions.common.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.map.ListOrderedMap;

import workbench.core.model.ds.DataSourceMetaLoader;
import workbench.functions.common.ListBean;
import workbench.functions.common.Perspective;
import workbench.utils.ResourceBundleUtil;

public class ListNode {
	public String orgID;
	public String positionID;
	public String parentID;
	public String name;
	public boolean hasChild;
	public boolean isChecked;
	public int nodenumber;
	public String action;
	public boolean lastNode;

	public ListNode() {
		hasChild = false;
		isChecked = false;
		orgID = "";
		positionID= "";
		parentID = "";
		name = "";
		nodenumber = 0;
		action = "#";
	}
	
	public String getOrgID() {
		return orgID;
	}

	public void setOrgID(String orgID) {
		this.orgID = orgID;
	}

	public String getPositionID() {
		return positionID;
	}

	public void setPositionID(String positionID) {
		this.positionID = positionID;
	}

	public String getParentID() {
		return parentID;
	}

	public void setParentID(String parentID) {
		this.parentID = parentID;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public boolean isHasChild() {
		return hasChild;
	}

	public void setHasChild(boolean hasChild) {
		this.hasChild = hasChild;
	}

	public boolean isChecked() {
		return isChecked;
	}

	public void setChecked(boolean isChecked) {
		this.isChecked = isChecked;
	}

	public int getNodenumber() {
		return nodenumber;
	}

	public void setNodenumber(int nodenumber) {
		this.nodenumber = nodenumber;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}
	
	public boolean isLastNode() {
		return lastNode;
	}

	public void setLastNode(boolean lastNode) {
		this.lastNode = lastNode;
	}

	public static List<ListNode> convertOrg(List list){
		List<ListNode> nodeList = new LinkedList<ListNode>();
		Map<String, Integer> childCountMap = new HashMap<String, Integer>();
		for(Iterator it=list.iterator();it.hasNext();){
			Map m = (Map)it.next();
			String orgId = (String)m.get("orgId");
			String parentId = (String)m.get("parentId");
			if(orgId.equals(parentId))
				continue;
			if(childCountMap.containsKey(parentId)){
				Integer count = childCountMap.get(parentId);
				childCountMap.put(parentId, count +1);
			}else{
				childCountMap.put(parentId, 1);
			}
		}
		
		for(Iterator it=list.iterator();it.hasNext();){
			Map m = (Map)it.next();
			String orgId = (String)m.get("orgId");
			String parentId = (String)m.get("parentId");
			String name = (String)m.get("name");
			
			ListNode node = new ListNode();
			node.setParentID(parentId);
			if(orgId.equals(parentId))
				node.setParentID("0");
			node.setName(name);
			Integer childCount = childCountMap.get(orgId);
			node.setHasChild((childCount!=null &&childCount>0)?true:false);
			node.setOrgID(orgId);
			
			node.setLastNode(false);
			if(!it.hasNext())
				node.setLastNode(true);
			
			nodeList.add(node);
		}
		return nodeList;
	}
	
	public static List<ListNode> convertPosition(List list){
		List<ListNode> nodeList = new LinkedList<ListNode>();
		Map<String, Integer> childCountMap = new HashMap<String, Integer>();
		for(Iterator it=list.iterator();it.hasNext();){
			Map m = (Map)it.next();
			String positionId = (String)m.get("positionId");
			String parentId = (String)m.get("parentId");
			if(positionId.equals(parentId))
				continue;
			if(childCountMap.containsKey(parentId)){
				Integer count = childCountMap.get(parentId);
				childCountMap.put(parentId, count +1);
			}else{
				childCountMap.put(parentId, 1);
			}
		}
		
		for(Iterator it=list.iterator();it.hasNext();){
			Map m = (Map)it.next();
			String positionId = (String)m.get("positionId");
			String parentId = (String)m.get("parentId");
			String name = (String)m.get("name");
			
			ListNode node = new ListNode();
			node.setParentID(parentId);
			if(positionId.equals(parentId))
				node.setParentID("0");
			node.setName(name);
			Integer childCount = childCountMap.get(positionId);
			node.setHasChild((childCount!=null &&childCount>0)?true:false);
			node.setPositionID(positionId);
			
			node.setLastNode(false);
			if(!it.hasNext())
				node.setLastNode(true);
			
			nodeList.add(node);
		}
		return nodeList;
	}
	
	
	public String ListBeanToTreeString(ListBean listbean,
			Perspective perspective) {

		// 获得数据

		List data = null;
		data = listbean.getAllData();
		Iterator iter = data.iterator();
		ListNode[] listnode = new ListNode[data.size() + 1];
		listnode[0] = new ListNode("Root", "", "");
		listnode[0].action = "";
		// listnode[0]=new ListNode("00000000","","广东发展银行总行");
		// listnode[0].action="rolecontent.do?mode=view&operation=open&entityClassName=Org&entityId=00000000";
		int i = 1;
		while (iter.hasNext()) {
			String[] result = (String[]) iter.next();
			if (result.length < 6) {
				return "[\"\",\"\"]";
			}
			listnode[i] = new ListNode(result[2], result[6], result[3]);
			// System.out.println("length is "+result[0].length());
			// System.out.println("length is "+result[2]);
			listnode[i].action = "web_engine.do?objectName=Org&orgID="
					+ result[0] + "&objectEvent=ViewDetail";
			i++;
		}
		if (i > 1) {
			// 如果机构表中没有数据
			addChildAndNumbers(listnode);
			String treeString = new String("");
			String result = null;
			result = this.getTreeString(listnode, treeString);
			return result;
		} else {
			return "[\"\",\"\"]";
		}

	}

	public String ListBeanToTreeString(ListBean listbean, String action) {

		// 获得数据

		List data = null;
		data = listbean.getAllData();
		Iterator iter = data.iterator();
		ListNode[] listnode = new ListNode[data.size() + 1];
		listnode[0] = new ListNode("Root", "", "");
		listnode[0].action = "";
		// listnode[0]=new ListNode("00000000","","广东发展银行总行");
		// listnode[0].action="rolecontent.do?mode=view&operation=open&entityClassName=Org&entityId=00000000";
		int i = 1;
		if (action == null || action.length() == 0) {
			action = "web_engine";
		}
		while (iter.hasNext()) {
			String[] result = (String[]) iter.next();
			if (result.length < 6) {
				return "[\"\",\"\"]";
			}
			listnode[i] = new ListNode(result[2], result[6], result[3]);
			// System.out.println("length is "+result[0].length());
			// System.out.println("length is "+result[2]);

			listnode[i].action = "web_engine.do?objectName=Org&orgID="
					+ result[0] + "&objectEvent=ViewDetail";
			i++;
		}
		if (i > 1) {
			// 如果机构表中没有数据
			addChildAndNumbers(listnode);
			String treeString = new String("");
			String result = null;
			result = this.getTreeString(listnode, treeString);
			return result;
		} else {
			return "[\"\",\"\"]";
		}

	}

	public String ListBeanToTreeString(List data, String action) {

		// 获得数据

		// List data=null;
		// data=listbean.getAllData();
		Iterator iter = data.iterator();
		ListNode[] listnode = new ListNode[data.size() + 1];
		listnode[0] = new ListNode("Root", "", "");
		listnode[0].action = "";
		String parentId;
		// listnode[0]=new ListNode("00000000","","广东发展银行总行");
		// listnode[0].action="rolecontent.do?mode=view&operation=open&entityClassName=Org&entityId=00000000";
		int i = 1;
		if (action == null || action.length() == 0) {
			action = "web_engine";
		}
		while (iter.hasNext()) {
			// String[] result=(String[])iter.next();
			ListOrderedMap list = (ListOrderedMap) iter.next();
			Map result = (Map) list;
			if (result.size() <= 0) {
				return "[\"\",\"\"]";
			}
			// listnode[i]=new ListNode(result[2],result[6],result[3]);
			if (result.get("orgId".toString()).equals(
					result.get("parentId").toString())) {
				parentId = "Root";
			} else
				parentId = result.get("parentId").toString();

			listnode[i] = new ListNode(result.get("orgId").toString(),
					parentId, (String) result.get("name"));
			// System.out.println("length is "+result[0].length());
			// System.out.println("length is "+result[2]);

			listnode[i].action = "/workbench/web_engine.do?objectName=Org&orgId="
					+ result.get("orgId").toString()
					+ "&objectEvent=ViewDetail";
			i++;
		}
		if (i > 1) {
			// 如果机构表中没有数据
			addChildAndNumbers(listnode);
			String treeString = new String("");
			String result = null;
			result = this.getTreeString(listnode, treeString);
			return result;
		} else {
			return "[\"\",\"\"]";
		}

	}

	public ListNode(String orgid, String parentid, String name) {
		this.orgID = orgid;
		this.parentID = parentid;
		this.name = name;
		this.hasChild = false;
		this.isChecked = false;
		nodenumber = 0;
	}

	public ListNode(String orgid, String parentid, String name, boolean hasChild) {
		this.orgID = orgid;
		this.parentID = parentid;
		this.name = name;
		this.hasChild = hasChild;
		this.isChecked = false;
		nodenumber = 0;
	}

	public String getTreeString(List data, String result) {
		ListNode temp = null;
		if (data.isEmpty()) {
			return result;
		}
		for (int i = 0; i < data.size(); i++) {
			temp = (ListNode) data.get(i);
			if (!temp.isChecked) {
				result = result + this.DFS(data, temp);

				// System.out.println("当前result is: "+result);
			}
		}
		return result;
	}

	public String DFS(List data, ListNode startnode) {
		String result = new String("");
		if (!startnode.isChecked) {
			// System.out.println("访问 "+startnode.name);
			if (startnode.hasChild)
				result = result + "[\"" + startnode.name + "\",\"do\",";
			else
				result = result + "[\"" + startnode.name + "\",\"do\"]";
			startnode.isChecked = true;
			for (int i = 0; i < startnode.nodenumber; i++) {
				ListNode nextnode = getNext(startnode, data);
				if (i != 0 && nextnode != null)
					result = result + ",";
				if (nextnode != null)
					result = result + DFS(data, nextnode);

			}
			if (startnode.hasChild)
				result = result + "]";
		}
		return result;
	}

	public ListNode getNext(ListNode node, List data) {
		Iterator iterator = data.iterator();
		ListNode compnode = null;
		while (iterator.hasNext()) {
			compnode = (ListNode) iterator.next();
			if (!compnode.isChecked && compnode.parentID.equals(node.orgID)) {
				return compnode;
			}
		}
		return null;
	}

	// 给ListNode节点加上孩子标记和直接孩子个数
	public void addChildAndNumber(ListNode[] listnode, ListNode node) {
		// System.out.println(""+node.orgID+"正在加孩子标记和直接孩子个数:");

		int nodenumbers = 0;
		for (int i = 1; i < listnode.length; i++) {
			// System.out.println(listnode[i].orgID);

			if (listnode[i].parentID.equals(node.orgID)) {
				// System.err.println("yes child="+listnode[i].orgID);
				nodenumbers++;
			}
		}
		if (nodenumbers != 0) {
			node.hasChild = true;
			node.nodenumber = nodenumbers;
		}
	}

	// /给Listnode数组中的各个ListNode节点加上孩子标记和直接孩子个数
	public void addChildAndNumbers(ListNode[] listnode) {
		for (int i = 0; i < listnode.length; i++) {
			addChildAndNumber(listnode, listnode[i]);
		}
	}

	//
	public ListNode getNext(ListNode node, ListNode[] data) {
		int length = data.length;
		for (int i = 0; i < length; i++) {

			if (!data[i].isChecked && data[i].parentID.equals(node.orgID)) {

				return data[i];
			}
		}
		return null;
	}

	public String getTreeString(ListNode[] data, String result) {

		int len = data.length;

		for (int i = 0; i < len; i++) {

			if (!data[i].isChecked) {
				result = result + this.DFSList(data, data[i]);

				// System.out.println("当前result is: "+result);
			}
		}
		return result;
	}

	public String DFSList(ListNode[] data, ListNode startnode) {
		String result = new String("");
		if (!startnode.isChecked) {
			// System.out.println("访问 "+startnode.name);
			if (startnode.hasChild)
				result = result + "[\"" + startnode.name + "\",\""
						+ startnode.action + "\",";
			else
				result = result + "[\"" + startnode.name + "\",\""
						+ startnode.action + "\"]";
			startnode.isChecked = true;
			for (int i = 0; i < startnode.nodenumber; i++) {
				ListNode nextnode = getNext(startnode, data);
				if (i != 0 && nextnode != null)
					result = result + ",";
				if (nextnode != null)
					result = result + DFSList(data, nextnode);

			}
			if (startnode.hasChild)
				result = result + "]";
		}
		return result;
	}

	public String PositionTreeString(List userPosition, String action,
			String orgId) {
		// TODO Auto-generated method stub
		Iterator iter = userPosition.iterator();
		// ListNode[] listnode=new ListNode[data.size()+1];
		// listnode[0]=new ListNode("Root","","");
		// listnode[0].action="";
		ListNode node = new ListNode("Root", "", "");
		node.action = "/workbench/web_engine.do?objectName=Position&objectEvent=PreAdd&relatedField=org&relatedFieldValue="
				+ orgId + "&org=" + orgId;
		List nodeList = new ArrayList();
		nodeList.add(node);
		String parentId;
		if (action == null || action.length() == 0) {
			action = "web_engine";
		}
		while (iter.hasNext()) {
			ListOrderedMap list = (ListOrderedMap) iter.next();
			Map result = (Map) list;
			if (result.size() <= 0) {
				return "[\"\",\"\"]";
			}
			if (result.get("positionId".toString()).equals(
					result.get("parentId").toString())) {
				parentId = "Root";
			} else
				parentId = "p" + result.get("parentId").toString();

			node = new ListNode("p" + result.get("positionId").toString(),
					parentId, (String)result.get("name"));

			node.action = "/workbench/web_engine.do?objectName=Position&positionId="
					+ result.get("positionId").toString()
					+ "&objectEvent=ViewDetail&org=" + orgId;
			nodeList.add(node);
		}
		ListNode[] listnode = new ListNode[nodeList.size()];
		int i = 0;
		for (Iterator iterator = nodeList.iterator(); iterator.hasNext();) {
			ListNode element = (ListNode) iterator.next();
			listnode[i] = new ListNode(element.orgID, element.parentID,
					element.name);
			listnode[i].action = element.action;
			i++;
		}
		if (i >= 1) {
			// 如果机构表中没有数据
			addChildAndNumbers(listnode);
			String treeString = new String("");
			String result = null;
			result = this.getTreeString(listnode, treeString);
			return result;
		} else {
			return "[\"\",\"\"]";
		}
	}

	public String SonPositionTreeString(List data, String action,
			String positionId, boolean MLID_RIGHT) {
		// TODO Auto-generated method stub
		Iterator iter = data.iterator();
		// ListNode[] listnode=new ListNode[data.size()+1];
		// listnode[0]=new ListNode("Root","","");
		// listnode[0].action="";

		String viewPositionPerfomance = ResourceBundleUtil.getString("viewPositionPerfomance");
		ListNode node = new ListNode("Root", "", viewPositionPerfomance);
		node.action = "";
		List nodeList = new ArrayList();
		nodeList.add(node);
		String parentId;
		// ListNode positionNode = new ListNode("","Root","下辖岗位");
		if (action == null || action.length() == 0) {
			action = "web_engine";
		}
        /*
		if (MLID_RIGHT) {
			while (iter.hasNext()) {
				ListOrderedMap list = (ListOrderedMap) iter.next();
				Map result = (Map) list;
				if (result.size() <= 0) {
					return "[\"\",\"\"]";
				}
				if (result.get("parentId").toString().equals(
						positionId.toString())) {
					parentId = "Root";
				} else {
					parentId = "p" + result.get("parentId").toString();
				}
                if(!result.get("positionId").toString().equals(positionId.toString())) {
				node = new ListNode("p" + result.get("positionId").toString(),
						parentId, result.get("name").toString());
				node.action = "";
				nodeList.add(node);
                }
			}
		} else {
			while (iter.hasNext()) {
				ListOrderedMap list = (ListOrderedMap) iter.next();
				Map result = (Map) list;
				if (result.size() <= 0) {
					return "[\"\",\"\"]";
				}

				if (result.get("positionId".toString()).equals(
						positionId.toString())) {
					parentId = "Root";
				} else {
					parentId = "p" + result.get("parentId").toString();
				}

				node = new ListNode("p" + result.get("positionId").toString(),
						parentId, result.get("name").toString());

				node.action = "";
				nodeList.add(node);
			}
		}
		*/
		while (iter.hasNext()) {
			ListOrderedMap list = (ListOrderedMap) iter.next();
			Map result = (Map) list;
			if (result.size() <= 0) {
				return "[\"\",\"\"]";
			}
			
			if (MLID_RIGHT && result.get("parentId").toString().equals(
					positionId.toString())) {
				parentId = "Root";
			} 
			else if(!MLID_RIGHT && result.get("positionId".toString()).equals(
					positionId.toString())){
				parentId = "Root";
			}
			else {
				parentId = "p" + result.get("parentId").toString();
			}
			
            if(MLID_RIGHT && result.get("positionId").toString().equals(positionId.toString())) {
            	//不存放父亲节点
            }
            else {
			node = new ListNode("p" + result.get("positionId").toString(),
					parentId, result.get("name").toString());
			node.action = "/workbench/collection/cases/realEfficiency/groupKpiInfor.jsp?objectName=PositionRealEfficiency&objectEvent=GetKPIInfor&positionId=" + result.get("positionId");
			nodeList.add(node);
            }
		}
		
		ListNode[] listnode = new ListNode[nodeList.size()];
		int i = 0;
		for (Iterator iterator = nodeList.iterator(); iterator.hasNext();) {
			ListNode element = (ListNode) iterator.next();
			listnode[i] = new ListNode(element.orgID, element.parentID,
					element.name);
			listnode[i].action = element.action;
			i++;
		}
		if (i >= 1) {
			// 如果机构表中没有数据
			addChildAndNumbers(listnode);
			String treeString = new String("");
			String result = null;
			result = this.getTreeString(listnode, treeString);
			return result;
		} else {
			return "[\"\",\"\"]";
		}

	}

	public String ListBeanToOPTreeString(List data, String action) {
		// TODO Auto-generated method stub
		Iterator iter = data.iterator();
		ListNode[] listnode = new ListNode[data.size() + 1];
		listnode[0] = new ListNode("Root", "", "");
		listnode[0].action = "";
		String parentId;
		int i = 1;
		if (action == null || action.length() == 0) {
			action = "web_engine";
		}
		while (iter.hasNext()) {
			ListOrderedMap list = (ListOrderedMap) iter.next();
			Map result = (Map) list;
			if (result.size() <= 0) {
				return "[\"\",\"\"]";
			}
			if (result.get("orgId".toString()).equals(
					result.get("parentId").toString())) {
				parentId = "Root";
			} else
				parentId = result.get("parentId").toString();

			listnode[i] = new ListNode(result.get("orgId").toString(),
					parentId, result.get("name").toString());

			listnode[i].action = "/workbench/base/general/user/uptree_manage.jsp?&org="
					+ result.get("orgId").toString();
			i++;
		}
		if (i >= 1) {
			// 如果机构表中没有数据
			addChildAndNumbers(listnode);
			String treeString = new String("");
			String result = null;
			result = this.getTreeString(listnode, treeString);
			return result;
		} else {
			return "[\"\",\"\"]";
		}
	}

	public String ListBeanToUserTreeString(List data, String action) {
		// TODO Auto-generated method stub
		Iterator iter = data.iterator();
		ListNode[] listnode = new ListNode[data.size() + 1];
		listnode[0] = new ListNode("Root", "", "");
		listnode[0].action = "";
		String parentId;
		int i = 1;
		if (action == null || action.length() == 0) {
			action = "web_engine";
		}
		while (iter.hasNext()) {
			ListOrderedMap list = (ListOrderedMap) iter.next();
			Map result = (Map) list;
			if (result.size() <= 0) {
				return "[\"\",\"\"]";
			}
			if (result.get("orgId".toString()).equals(
					result.get("parentId").toString())) {
				parentId = "Root";
			} else
				parentId = result.get("parentId").toString();

			listnode[i] = new ListNode(result.get("orgId").toString(),
					parentId, result.get("name").toString());

			listnode[i].action = "/workbench/web_engine.do?objectName=Org&objectEvent=ViewRelation&relation=userinfos&orgId="
					+ result.get("orgId").toString();
			i++;
		}
		if (i >= 1) {
			// 如果机构表中没有数据
			addChildAndNumbers(listnode);
			String treeString = new String("");
			String result = null;
			result = this.getTreeString(listnode, treeString);
			return result;
		} else {
			return "[\"\",\"\"]";
		}

	}

}
