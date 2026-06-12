package net.atos.wcs.proc.web;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.proc.NodeDef;
import net.atos.wcs.entity.proc.ProcessDef;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;

public class ProcessWebAction extends DaoWebAction{

	public Object actQuery(){
		SQL sql = SQL.begin().sql("select o from ProcessDef o").end();
		List procList = HibernateTemplateEx.getInstance().findByHQL(sql);
		this.setTransientVar("procList", procList);
		Map nodeSize = new HashMap();
		
		for(Iterator it=procList.iterator();it.hasNext();){
			ProcessDef proc = (ProcessDef)it.next();
			nodeSize.put(proc.getProcDefKey(),proc.getNodeList().size());
		}
		this.setTransientVar("nodeSize", nodeSize);
		
		return success();
	}
	
	public Object actPrivilege(){
		String nodeKey = this.request("nodeDefKey").stringValue();
		String nodePrivilege = this.request("nodePrivilege").stringValue();
		NodeDef nodeDef = (NodeDef)HibernateTemplateEx.getInstance().get(NodeDef.class, nodeKey);
		nodeDef.setNodePrivilege(nodePrivilege);
		HibernateTemplateEx.getInstance().update(nodeDef);
		HibernateTemplateEx.getInstance().flush();
		return this.actQuery();		
	}
	
	public Object actQueryInst(){
		
		return success();
	}
}
