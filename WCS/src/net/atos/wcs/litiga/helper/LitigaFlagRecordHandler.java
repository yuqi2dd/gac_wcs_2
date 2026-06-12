package net.atos.wcs.litiga.helper;

import java.util.Date;

import org.apache.commons.lang.StringUtils;

import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.utils.DateUtils;
import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.litiga.BDLitigaRecord;

public class LitigaFlagRecordHandler {
	
	private static LitigaFlagRecordHandler _inst;
	private static Object _obj = new Object();
	
	public static LitigaFlagRecordHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new LitigaFlagRecordHandler();
			}
		}
		return _inst;
	}
	
	public void saveLitigaRecord(CaseSumNew csn, String litigaFlag, String userId) {
		if (litigaFlag != null && !"".equals(litigaFlag)) {
			BDLitigaRecord record = new BDLitigaRecord();
			record.setCaseId(csn.getCaseId());
			record.setContractId(csn.getContractId().toString());
			record.setUserId(userId);
			record.setCreateDate(DateUtils.getBusinessDate("0001"));
			record.setLitFlag(litigaFlag);
			HibernateTemplateEx.getInstance().save(record);
		}
	}
	
	public void batchLitigaRecord(CaseSumNew csn, String userId) {
		BDLitigaRecord record = new BDLitigaRecord();
		record.setCaseId(csn.getCaseId());
		record.setContractId(csn.getContractId().toString());
		record.setUserId(userId);
		record.setCreateDate(DateUtils.getBusinessDate("0001"));
		record.setLitFlag(csn.getOdLBFlag());
		HibernateTemplateEx.getInstance().save(record);
	}
}
