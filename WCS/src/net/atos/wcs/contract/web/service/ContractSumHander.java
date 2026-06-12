package net.atos.wcs.contract.web.service;

import java.util.List;

import net.atos.wcs.entity.cases.ContractSum;
import net.atos.wcs.entity.outsource.OutsourceCase;
import net.atos.wcs.entity.task.RuTask;
import net.atos.wcs.outsorc.OutsourceConstant;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;


public class ContractSumHander {
	private static ContractSumHander _inst;
	private static Object _obj = new Object();
	public static ContractSumHander getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new ContractSumHander();
			}
		}
		return _inst;
	}
	public List<ContractSum> getContractSumList(String caseId){
		SQL sql = SQL.begin().sql(" from ContractSum where caseId = ?",caseId).end();
		return HibernateTemplateEx.getInstance().findByHQL(sql);
	}
	public List<ContractSum> getNotAssgineContractSum(String caseId){
		SQL sql = SQL.begin().sql(" from ContractSum s where s.caseId = ? and not exists (select 1 from OutsourceCase os where os.contractNo=s.contractNo and os.status = ? )",caseId,OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING).end();
		return HibernateTemplateEx.getInstance().findByHQL(sql);
	}
	public List<OutsourceCase> getAssgineContractSum(String caseId){
		SQL sql = SQL.begin().sql(" from  OutsourceCase os where os.caseId = ? and os.status = ? )",caseId,OutsourceConstant.OUTSOURCE_STATUS_ASSIGNING).end();
		return HibernateTemplateEx.getInstance().findByHQL(sql);
	}
	public RuTask getAssgineContractTask(String caseId){
		List<OutsourceCase> l = getAssgineContractSum( caseId);
		if(l!=null&&!l.isEmpty()){
			OutsourceCase o = l.get(0);
			return (RuTask) HibernateTemplateEx.getInstance().get(RuTask.class, o.getTaskId()); 
		}
		return null;
	}
	public ContractSum getContractSumByNo(String contractNo) {
		SQL sql = SQL.begin().sql(" from ContractSum where contractNo = ?",contractNo).end();
		List list = HibernateTemplateEx.getInstance().findByHQL(sql);
		if(list!=null&&!list.isEmpty()){
			return (ContractSum)list.get(0);
		}else{
			return null;
		}
	}
	public ContractSum getContractSumById(String contractId) {
		SQL sql = SQL.begin().sql(" from ContractSum where contractId = ?",contractId).end();
		List list = HibernateTemplateEx.getInstance().findByHQL(sql);
		if(list!=null&&!list.isEmpty()){
			return (ContractSum)list.get(0);
		}else{
			return null;
		}
	}
	
}
