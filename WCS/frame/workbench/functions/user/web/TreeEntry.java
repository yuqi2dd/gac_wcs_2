package workbench.functions.user.web;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.cases.CaseSumNew;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.MyCase;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.functions.common.web.ListNode;

public class TreeEntry {

	public static String SELECT_NONE = "0";
	public static String SELECT_USER_SINGLE = "USER_S";
	public static String SELECT_USER_MULTI = "USER_M";
	public static String SELECT_GROUP_SINGLE = "GROUP_S";
	public static String SELECT_GROUP_MULTI = "GROUP_M";
	
	public static String TYPE_GROUP = "GROUP";
	public static String TYPE_USER = "USER";
	
	private String id;
	private String nameCn;
	private String nameEn;
	private String parentId;
	private String type;
	//private Map subTreeMap;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getNameCn() {
		return nameCn;
	}
	public void setNameCn(String nameCn) {
		this.nameCn = nameCn;
	}
	public String getNameEn() {
		return nameEn;
	}
	public void setNameEn(String nameEn) {
		this.nameEn = nameEn;
	}
	public String getParentId() {
		return parentId;
	}
	public void setParentId(String parentId) {
		this.parentId = parentId;
	}
	
	/*public Map getSubTreeMap() {
		return subTreeMap;
	}
	public void setSubTreeMap(Map subTreeMap) {
		this.subTreeMap = subTreeMap;
	}
	*/
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	/**
	 * 构造纯岗位树形结构
	 * @param list
	 * @return
	 */
	public static Map<String,List<TreeEntry>> convertTree(List list){
		Map<String,List<TreeEntry>> tree = new LinkedHashMap<String, List<TreeEntry>>();
		
		for(Iterator it=list.iterator();it.hasNext();){
			Map m = (Map)it.next();
			String id = (String)m.get("id");
			String pId = (String)m.get("parentId");
			String name = (String)m.get("name");
			
			if(id.equals(pId)){
				pId = "0";
			}
			TreeEntry treeEntry = new TreeEntry();
			treeEntry.setId(id);
			treeEntry.setNameCn(name);
			treeEntry.setParentId(pId);
			treeEntry.setType(TreeEntry.TYPE_GROUP);
			
			if(!tree.containsKey(pId)){
				List<TreeEntry> treeList = new LinkedList<TreeEntry>();
				tree.put(pId, treeList);
			}
			List<TreeEntry> treeList = tree.get(pId);
			treeList.add(treeEntry);
		}
		return tree;
	}
	/**
	 * 岗位、用户两级tree
	 * @param list
	 * @return
	 */
	public static Map<String,List<TreeEntry>> convertPositionUserTree(List list,boolean buildUser){
		Map<String,List<TreeEntry>> tree = new LinkedHashMap<String, List<TreeEntry>>();
						
		for(Iterator it=list.iterator();it.hasNext();){
			Position position = (Position)it.next();
			String positionId = position.getPositionId();
			
			String name = position.getPositionDescI18N();
			
			String pId = "0";
			
			TreeEntry treeEntry = new TreeEntry();
			treeEntry.setId(positionId);
			treeEntry.setNameCn(name);
			treeEntry.setParentId(pId);
			treeEntry.setType(TreeEntry.TYPE_GROUP);
			
			if(!tree.containsKey(pId)){
				List<TreeEntry> treeList = new LinkedList<TreeEntry>();
				tree.put(pId, treeList);
			}
			List<TreeEntry> treeList = tree.get(pId);
			treeList.add(treeEntry);
			
			//user
			if(buildUser){
				SQL sql = SQL.begin().sql("select u from User u where exists(select 1 from UserPosition up where up.id.userId=u.userId and up.id.positionId=?)",positionId).end();
				List userList = HibernateTemplateEx.getInstance().findByHQL(sql);
				
				for(Iterator it2= userList.iterator();it2.hasNext();){
					User u = (User)it2.next();
					TreeEntry tEntry = new TreeEntry();
					tEntry.setId(u.getUserId());
					tEntry.setNameCn(u.getUserNameI18N());
					tEntry.setParentId(positionId);
					tEntry.setType(TreeEntry.TYPE_USER);
					
					if(!tree.containsKey(positionId)){
						List<TreeEntry> trList = new LinkedList<TreeEntry>();
						tree.put(positionId, trList);
					}
					List<TreeEntry> trList = tree.get(positionId);
					trList.add(tEntry);
				}
			}
		}
		return tree;
	}
	
	public static String buildTreeString(Map<String,List<TreeEntry>> tree,String selectType){
		
		String rootId = "0";
		TreeCount treeCount = new TreeCount();
//		return treeString(tree,rootId,treeCount,selectType);
		return treeStringEasyUI(tree,rootId,treeCount,selectType,"N");
		
	}
	
	private static String treeStringEasyUI(Map<String,List<TreeEntry>> tree,String pId,TreeCount treeCount,String selectType,String isChild){
		StringBuffer sb = new StringBuffer();
		if(tree == null ||tree.size() == 0)
			return sb.toString();
		List<TreeEntry> treeList = tree.remove(pId);
		if(treeList !=null){
			int ulIdx = treeCount.getCount();
			if("Y".equals(isChild)){
				sb.append("<ul>");
			}else{
				sb.append("<ul class='easyui-tree'>");
			}
			
			int j =0;
			for(Iterator<TreeEntry> it=treeList.iterator();it.hasNext();){
				
				TreeEntry treeEntry = it.next();
				sb.append("<li>");
				//System.out.println("index:" + treeCount.getCount() +" of "+ pId);
				
				String selInput = "";
				if(selectType.indexOf(treeEntry.getType())>-1){
					// group multi
					if(selectType.equals(TreeEntry.SELECT_GROUP_MULTI) || selectType.equals(TreeEntry.SELECT_USER_MULTI)){
						selInput = "<input type='checkbox' name='chkTree' pvalue='"+treeEntry.getParentId()+"' value='"+treeEntry.getId()+"'/>";
					}else if(selectType.equals(TreeEntry.SELECT_GROUP_SINGLE) || selectType.equals(TreeEntry.SELECT_USER_SINGLE)){
						selInput = "<input type='radio' name='chkTree' pvalue='"+treeEntry.getParentId()+"' value='"+treeEntry.getId()+"'/>";
					}
				}
				List<TreeEntry> subU = tree.get(treeEntry.id);
				
				if(subU== null || subU.size() == 0){
					sb.append("<span><a href=\"javascript:treeClick('"+treeEntry.getId()+"')\">"+treeEntry.getNameCn()+"</a></span>");
					//sb.append(selInput);
					//sb.append("<a href=\"javascript:treeClick('"+treeEntry.getId()+"')\">"+treeEntry.getNameCn()+"</a>");
				}else{
					sb.append("<span><a href=\"javascript:treeClick('"+treeEntry.getId()+"')\">"+treeEntry.getNameCn()+"</a></span>");
					//sb.append("<span id='treeIcon_"+(treeCount.getCount())+(j)+"'><a href='javascript:void()'>&nbsp;</a></span>");
					//sb.append(selInput);
					//sb.append("<a href=\"javascript:treeClick('"+treeEntry.getId()+"')\">"+treeEntry.getNameCn()+"</a>");
					String subString = treeStringEasyUI(tree,treeEntry.id,treeCount,selectType,"Y");
					sb.append(subString);
				}
				
				j++;
				sb.append("</li>");
				treeCount.add();
			}
			sb.append("</ul>");
			
		}
		return sb.toString();
	}
	
	private static String treeString(Map<String,List<TreeEntry>> tree,String pId,TreeCount treeCount,String selectType){
		
		StringBuffer sb = new StringBuffer();
		if(tree == null ||tree.size() == 0)
			return sb.toString();
		
		List<TreeEntry> treeList = tree.remove(pId);
		if(treeList !=null){
			int ulIdx = treeCount.getCount();
			sb.append("<ul class='treeUL' id='treeUL_"+treeCount.getCount()+"'>");
			int j =0;
			for(Iterator<TreeEntry> it=treeList.iterator();it.hasNext();){
				
				TreeEntry treeEntry = it.next();
				sb.append("<li class='treeLI'>");
				//System.out.println("index:" + treeCount.getCount() +" of "+ pId);
				
				String selInput = "";
				if(selectType.indexOf(treeEntry.getType())>-1){
					// group multi
					if(selectType.equals(TreeEntry.SELECT_GROUP_MULTI) || selectType.equals(TreeEntry.SELECT_USER_MULTI)){
						selInput = "<input type='checkbox' name='chkTree' pvalue='"+treeEntry.getParentId()+"' value='"+treeEntry.getId()+"'/>";
					}else if(selectType.equals(TreeEntry.SELECT_GROUP_SINGLE) || selectType.equals(TreeEntry.SELECT_USER_SINGLE)){
						selInput = "<input type='radio' name='chkTree' pvalue='"+treeEntry.getParentId()+"' value='"+treeEntry.getId()+"'/>";
					}
				}
				List<TreeEntry> subU = tree.get(treeEntry.id);
				
				if(subU== null || subU.size() == 0){
					sb.append("<span id='treeIcon_"+(treeCount.getCount())+(j)+"' class='treeIconNo'>&nbsp;</span>");
					sb.append(selInput);
					sb.append("<a class='treeText' href=\"javascript:treeClick('"+treeEntry.getId()+"')\">"+treeEntry.getNameCn()+"</a>");
				}else{
					sb.append("<span id='treeIcon_"+(treeCount.getCount())+(j)+"' class='treeIcon'><a class='aIcon' href='javascript:void()' onclick='cTree.exp("+(treeCount.getCount())+","+j+")'>&nbsp;</a></span>");
					sb.append(selInput);
					sb.append("<a class='treeText' href=\"javascript:treeClick('"+treeEntry.getId()+"')\">"+treeEntry.getNameCn()+"</a>");
					String subString = treeString(tree,treeEntry.id,treeCount,selectType);
					sb.append(subString);
				}
				
				j++;
				sb.append("</li>");
				treeCount.add();
			}
			sb.append("</ul>");
			
		}
		
		return sb.toString();
	}
	
	private static class TreeCount {

		private int count;

		public TreeCount(){
			this.count = 0;
		}
		public int getCount() {
			return count;
		}

		public void setCount(int count) {
			this.count = count;
		}
		
		public void add(){
			this.count = this.count +1;
		}

	}
}
