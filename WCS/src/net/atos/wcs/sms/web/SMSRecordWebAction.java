package net.atos.wcs.sms.web;

import java.io.Serializable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.sms.service.CCSMSService;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;

public class SMSRecordWebAction extends DaoWebAction{

	String entityName = "";
	
	CCSMSService ccSMSService;

	public String getEntityName()
	{
		return entityName;
	}

	public CCSMSService getCcSMSService() {
		return ccSMSService;
	}

	public void setCcSMSService(CCSMSService ccSMSService) {
		this.ccSMSService = ccSMSService;
	}

	public void setEntityName(String eName) {
		this.entityName = eName;
	}
	
	public Object actQuery(){
		String contractNo = request("contractNo").stringValue();
		String bpFullname = request("bpFullname").stringValue();
		String phoneNo = request("phoneNo").stringValue();
		SQL sqlData = ccSMSService.getSmsRecord(contractNo,bpFullname,phoneNo);
		this.makePager_SQL(sqlData);
		this.loadDsMeta();
		return finish();
	}
	
}
