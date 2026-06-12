/*
 * Created on 2005
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.functions.user.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.apache.commons.collections.map.ListOrderedMap;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.struts.action.ActionForward;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.db.SQL;
import workbench.core.db.SQLMapService;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.i18n.WebContextLocaleUtils;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Org;
import workbench.entities.generated.Position;
import workbench.entities.generated.Role;
import workbench.entities.generated.RoleModel;
import workbench.entities.generated.User;
import workbench.functions.common.Perspective;
import workbench.functions.common.web.ListNode;

/**
 * @author Administrator
 * 
 * TODO To change the template for this generated type comment go to Window -
 * Preferences - Java - Code Style - Code Templates
 */
public class TreeFromListWebAction extends DaoWebAction {
	
	Log logger = LogFactory.getLog(getClass());
	public Object actOrgTree(){
		
		List list = this.getAllOrg();
		
		String treeString = TreeEntry.buildTreeString(TreeEntry.convertTree(list),TreeEntry.SELECT_NONE);
		this.setTransientVar("treeString", treeString);
		//List<ListNode> nodeList = ListNode.convertOrg(list);
		//this.setTransientVar("nodeList", nodeList);
		//String TreeString=temp.ListBeanToTreeString(this.getAllOrg(),action);
		//this.setTransientVar("TreeString",TreeString);
		
		return success();
	}
	
	public Object actOrgPositonTree(){
		
		List list = this.getPosition();
		
		String treeString = TreeEntry.buildTreeString(TreeEntry.convertTree(list),TreeEntry.SELECT_NONE);
		this.setTransientVar("treeString", treeString);
		return success();
	}
	
	public Object actPositionTree(){
		ListNode temp=new ListNode();
		List list = this.getPosition();
		List<ListNode> nodeList = ListNode.convertPosition(list);
		this.setTransientVar("nodeList", nodeList);
		return success();
	}
	
   public List getPosition() {
	    
		String sqlName = WebContextLocaleUtils.postFixLocale("OrgtoPositionTree");
		String sqlstr = SQLMapService.getSQLByName(sqlName);
		
	   SQL sql = SQL.begin().sql(sqlstr).end();
	   List positionlist = JdbcTemplateEx.getInstance().find(sql);
	return positionlist;
}

	public List getAllOrg()
	{
//		Locale locale = LocaleContextHolder.getLocale();
//		if(Locale.US.equals(locale)) {
//		return EnumLoader.getInstance().loadByName("AllOrgTreeEn").getData();
//		}
//		else {
//			return EnumLoader.getInstance().loadByName("AllOrgTree").getData();
//		}
		String enumName = WebContextLocaleUtils.postFixLocale("AllOrgTree");
		return EnumLoader.getInstance().loadByName(enumName).getData();
		
	}

	/** * SuperFan ** */
	public List getSonPosition(String positionId) {

		List<String> paramList = new ArrayList<String>(1);
		HashMap<String, String> paramMap = new HashMap<String, String>();
		paramMap.put("positionId", positionId);
		String  sql = WebContextLocaleUtils.postFixLocale("sonPositionList");
		SQL allSonPosition = SQLMapService.getDynSqlByName(sql,
				paramMap, paramList);
		allSonPosition.setParams(paramList);
		List sonPositionList = JdbcTemplateEx.getInstance()
				.find(allSonPosition);
		paramList.clear();
		return sonPositionList;
	}

}
