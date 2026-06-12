package net.atos.wcs.proc.web;

import net.atos.wcs.entity.proc.ProcessDef;
import net.atos.wcs.entity.proc.WfProcInst;
import net.atos.wcs.proc.ProcConstraint;
import net.atos.wcs.proc.service.ProcessRuntimeService;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.User;

import java.util.List;
import java.util.Map;

public class ProcessInstDeferWebAction extends DaoWebAction{

	public Object actOutDeferQuery(){
		//super.actQuery();
		String currUser = this.getUserId();
		String positionId = this.getPositionId();
		SQL sql =  SQL.begin().sql("select o,c.placDate from WfProcInst o,OutsourceCase c where o.caseId=c.caseId and o.procDefKey = ? and o.currentUser = ? and o.currentPosition = ?",ProcConstraint.OUTSOURCE_DEFER, currUser,positionId)
				.sql(" and o.status=?",ProcConstraint.PROC_ALIVE).end();

		makePager(sql);
		syncItemPos();
		this.getInfo();

		return success();
	}

	public Object actLitiDeferQuery(){
		//super.actQuery();
		String currUser = this.getUserId();
		String positionId = this.getPositionId();
		SQL sql =  SQL.begin().sql("select o,c.placDate from WfProcInst o,LitigaCase c where o.caseId=c.caseId and o.procDefKey = ? and o.currentUser = ? and o.currentPosition = ?",ProcConstraint.LITIGA_DEFER, currUser,positionId)
				.sql(" and o.status=?",ProcConstraint.PROC_ALIVE).end();

		makePager(sql);
		syncItemPos();
		this.getInfo();

		return success();
	}

	public Object actPageMoveNext() {
		this.getInfo();
		return super.actPageMoveNext();
	}

	public Object actPageMovePrev() {
		this.getInfo();
		return super.actPageMovePrev();
	}

	private void getInfo(){
		Map<String, ProcessDef> procDefMap = ProcessRuntimeService.getInstance().getProcDefMap();
		this.setTransientVar("procDefMap", procDefMap);
	}
}
