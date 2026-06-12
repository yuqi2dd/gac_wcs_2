package net.atos.wcs.proc.web;

import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.proc.ProcessDef;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.User;

public class ProcessInstWebAction extends DaoWebAction{

	public Object actQuery(){
		//super.actQuery();
		String currUser = this.getUserId();
		String positionId = this.getPositionId();
		SQL sql =  SQL.begin().sql("select o from WfProcInst o where o.procDefKey != ? and o.procDefKey != ? and o.currentUser = ? and o.currentPosition = ?",ProcConstraint.OUTSOURCE_DEFER,ProcConstraint.LITIGA_DEFER,currUser,positionId)
			.sql(" and o.status=?",ProcConstraint.PROC_ALIVE).end();
		makePager(sql);
		syncItemPos();
		this.getInfo(false);
		return success();
	}

	public Object actImportQuery(){
		SQL sql =  SQL.begin().sql("select o from WfProcInst o where o.currentUser = ? and o.currentPosition = ?","SYSTEM","SYSTEM")
				.sql(" and o.status=?",ProcConstraint.PROC_ALIVE).end();
		makePager(sql);
		syncItemPos();
		this.getInfo(true);
		return success();
	}


	public Object actPageMoveNext() {
		this.getInfo(false);
		return super.actPageMoveNext();
	}

	public Object actPageMovePrev() {
		this.getInfo(false);
		return super.actPageMovePrev();
	}

	private void getInfo(boolean isImport){
		if(isImport){
			this.dealImport();
		}else{
			WfProcInst inst = (WfProcInst)this.getPager().getViewer().getOne(1);
			if(inst!=null && "SYSTEM".equals(inst.getCurrentUser())){
				this.dealImport();
			}
		}
		Map<String, ProcessDef> procDefMap = ProcessRuntimeService.getInstance().getProcDefMap();
		this.setTransientVar("procDefMap", procDefMap);
	}

	private void dealImport(){
		this.setTransientVar("isImport","Y");
		List<User> userList = HibernateTemplateEx.getInstance().find("from User where userId in (select distinct applyMan from WfProcInst where currentUser = 'SYSTEM') order by userNameCn");
		this.setTransientVar("applyManList", userList);
	}
}
