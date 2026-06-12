package net.atos.wcs.agentcommission.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.contract.web.service.ContractSumHander;
import net.atos.wcs.entity.agentcommission.AgentApplyMap;
import net.atos.wcs.entity.agentcommission.AgentCommissionAdjust;
import net.atos.wcs.entity.agentcommission.AgentCommissionApply;
import net.atos.wcs.entity.agentcommission.AgentCommissionFee;
import net.atos.wcs.entity.agentcommission.AgentCommissionInfo;
import net.atos.wcs.entity.cases.ContractSum;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.Message;
import workbench.entities.generated.User;
import workbench.functions.message.MessageManager;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

public class AgentCommissionFeeHandler extends EntityDao {
	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private static AgentCommissionFeeHandler _inst = null;
	private static Object _obj = new Object();
	
	public static AgentCommissionFeeHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new AgentCommissionFeeHandler();
			}
		}
		return _inst;
	}

	/**
	 * 外包公司查询名下的佣金记录
	 * @param positionId
	 * @param contractNo
	 * @param settleDate
	 * @param settleState
	 * @return
	 */
	public SQL getQueryCommissionSQL( String positionId,
			String contractNo, String settleDate,String settleState) {
		SqlBuilder sb = SQL.begin();
		
		sb.sql("select fee.id,a.agent_name,info.contract_no,fee.plac_type,info.assign_overdue_dd,to_char(info.plac_date,'YYYY-MM-DD') plac_date,to_char(fee.payment_date,'YYYY-MM-DD') payment_date,to_char(fee.settle_date,'YYYY-MM-DD') settle_date,fee.payment_amt,fee.settle_days,fee.commission_rate,fee.commission,fee.settle_state,fee.adjust_state,fee.settle_type from PM_AGENT_COMMISSION_info info left join PM_AGENT_COMMISSION_FEE fee on info.id= fee.agent_commission_id left join BD_AGENT_INFOMATION a on  fee.agent_code =a.agent_id  " 
				+"where fee.state ='T' and a.position_id= ? " ,positionId);
		if(contractNo!=null&&!"".equals(contractNo)){
			sb.sql(" and info.contract_no = ?" ,contractNo);
		}
		if(settleDate!=null&&!"".equals(settleDate)){
			sb.sql(" and to_char(fee.settle_date,'YYYY-MM') = ? " ,settleDate);
		}
		
		if(settleState!=null&&!"".equals(settleState)){
			if(!"T".equals(settleState)){
				sb.sql(" and fee.settle_state = ? " ,settleState);
			}else{
				sb.sql(" and fee.adjust_state = 'P' " );
			}
		}
		sb.sql(" order by fee.settle_state");
		return sb.end();
	}

	/**
	 * 外包公司佣金申请页面
	 * @param apply
	 * @param positionId
	 * @param settleDate
	 */
	public void initApply(AgentCommissionApply apply,String positionId,String settleDate) {
		SQL sql = SQL.begin().sql("select  fee.agent_code,a.agent_name,fee.commission  from PM_AGENT_COMMISSION_info info left join PM_AGENT_COMMISSION_FEE fee on info.id= fee.agent_commission_id left join BD_AGENT_INFOMATION a on fee.agent_code =a.agent_id " 
				+"where fee.state ='T' and fee.settle_state = 'N' and a.position_id= ? " ,positionId).sql(" and to_char(fee.settle_date,'YYYY-MM') = ? " ,settleDate).end();
		List list = JdbcTemplateEx.getInstance().find(sql);
 		if(list!=null&&list.size()>0){
 			apply.setSettlementMonth(settleDate);
 			apply.setSettlementCount(list.size());
 			int i=0;
 			BigDecimal  commission = new BigDecimal(0);
 			for (Object object : list) {
 				Map o =(Map)object;
 				if(i==0){
 					apply.setAgentCode((String)o.get("agent_code"));
 					apply.setAgentName((String)o.get("agent_name"));
 					i++;
 				}
 				BigDecimal fee =o.get("commission")==null?new BigDecimal(0):(BigDecimal)o.get("commission");
 				commission = commission.add(fee)  ;
 				
			}
 			apply.setCommission(commission);
 			apply.setApplyState("P");
 		}
	}

	/**
	 * 外包公司佣金申请
	 * @param apply
	 */
	public void Apply(final AgentCommissionApply apply) {
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				Object o =HibernateTemplateEx.getInstance().save(apply);
				SQL update = SQL.begin().sql("update PM_AGENT_COMMISSION_FEE fee set fee.settle_state ='P',fee.APPLY_ID = '"+o.toString()+"' ")
						.sql("where fee.state ='T' and fee.settle_state = 'N' and to_char(fee.settle_date ,'YYYY-MM')= ? ",apply.getSettlementMonth())
						.sql(" and fee.agent_code= ? ", apply.getAgentCode()).end();
				
				SQL insertS = SQL.begin().sql("insert into PM_AGENT_APPLY_MAP(id ,fee_id,apply_id) select sys_guid(),id,'"+o.toString()+"' from PM_AGENT_COMMISSION_FEE fee")
						.sql(" where fee.state ='T' and fee.settle_state = 'N' and to_char(fee.settle_date ,'YYYY-MM')= ? ",apply.getSettlementMonth())
						.sql(" and fee.agent_code= ? ", apply.getAgentCode()).end();
				JdbcTemplateEx.getInstance().update(insertS);
				JdbcTemplateEx.getInstance().update(update);
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
				return null;
			}
		});
	}

	/**
	 * 外包公司岗位下该计算周期的佣金是否已经计算或是计算申请当月的佣金
	 * @param positionId
	 * @param settleDate
	 */
	public String getApplyFlag(String positionId,String settleDate) {
		String flag ="F";
		
		if(settleDate!=null&&!settleDate.equals("")){
			String bus =DateUtils.getBusinessDate("yyyy-MM", "0001");
			if(bus.equals(settleDate)){
				flag ="O";
				return flag;
			}
			SQL sql = SQL.begin().sql("select count(1) from pm_agent_commission_fee fee left join BD_AGENT_INFOMATION a on  fee.agent_code =a.agent_id where  fee.adjust_state ='P' and to_char(fee.settle_date,'YYYY-MM') = ? and a.position_id = ? ",settleDate,positionId).end();
			int i =JdbcTemplateEx.getInstance().findInt(sql);
			if(i!=0){
				flag="A";
				return flag;
			}
			sql = SQL.begin().sql("select count(1) from pm_agent_commission_apply apply left join BD_AGENT_INFOMATION a on apply.agent_code =a.agent_id  where (apply.apply_state !='N' )and apply.settlement_month = ? and a.position_id = ? ",settleDate,positionId).end();
			i =JdbcTemplateEx.getInstance().findInt(sql);
			if(i==0){
				flag="T";
				return flag;
			}
		}
		return flag;
	}

	/**
	 * 外包公司查询已经发起的佣金结算申请
	 * @param positionId
	 * @param settleDate1
	 * @param settleDate2
	 * @param applyState
	 * @return
	 */
	public SQL getQueryApplyPositionIdBySQL(String positionId, String settleDate1,String settleDate2,
			String applyState) {
		SqlBuilder sb = SQL.begin();
		sb.sql("select id,apply.agent_name,agent_code,settlement_month,settlement_count,commission,to_char(apply_date,'YYYY-MM-DD') apply_date,apply_state,applyer,apply.approval_Memo from pm_agent_commission_apply apply left join BD_AGENT_INFOMATION a on apply.agent_code =a.agent_id  where a.position_id =  ? " ,positionId);
		if(settleDate1!=null&&!"".equals(settleDate1)){
			sb.sql(" and   apply.settlement_month >= ? " ,settleDate1);
		}
		if(settleDate2!=null&&!"".equals(settleDate2)){
			sb.sql(" and   apply.settlement_month <= ? " ,settleDate2);
		}
		if(applyState!=null&&!"".equals(applyState)){
			sb.sql(" and   apply.apply_State = ?" ,applyState);
		}
		sb.sql(" order by agent_code,apply_date ");
		return sb.end();
	}

	public AgentCommissionApply getAgentCommissionApplyById(String id) {
		AgentCommissionApply apply =null;
		if(id!=null&&!id.equals("")){
			apply =(AgentCommissionApply) HibernateTemplateEx.getInstance().get(AgentCommissionApply.class, id);
		}
		return apply;
	}

	/**
	 * 专员、外包公司根据ID查询申请以及明细
	 * @param id
	 * @return
	 */
	public List getCommissionListByApply(String id) {
		List result = null;
		if(!StringUtils.isNullOrEmpty(id)){
			SQL sql =SQL.begin().sql("select fee.id,a.agent_name,info.contract_no,fee.plac_type,info.assign_overdue_dd,to_char(info.plac_date,'YYYY-MM-DD') plac_date,to_char(fee.payment_date,'YYYY-MM-DD') payment_date,to_char(fee.settle_date,'YYYY-MM-DD') settle_date,fee.payment_amt,fee.settle_days,fee.commission_rate,fee.commission,fee.settle_state,fee.curr_user，fee.adjust_state from PM_AGENT_COMMISSION_info info left join PM_AGENT_COMMISSION_FEE fee on info.id= fee.agent_commission_id left join PM_AGENT_APPLY_MAP m on fee.id =m.fee_id left join BD_AGENT_INFOMATION a on fee.agent_code =a.agent_id  ") 
			.sql("where m.state = 'Y' and m.apply_id =  ? " ,id).end();
			//.sql(" and to_char(fee.settle_date,'YYYY-MM') = ? " ,settlementMonth).end();
			result = JdbcTemplateEx.getInstance().find(sql);
	 		
		}
		return result;
	}

	/**
	 * 申请查询
	 * @param settleDate1
	 * @param settleDate2
	 * @param applyState
	 * @param agentCode
	 * @return
	 */
	public SQL getQueryApplySQL(String settleDate1,
			String settleDate2, String applyState, String agentCode) {
		SqlBuilder sb = SQL.begin();
		sb.sql("select id,agent_name,agent_code,settlement_month,settlement_count,commission,to_char(apply_date,'YYYY-MM-DD') apply_date,apply_state,applyer,apply.approval_Memo from pm_agent_commission_apply apply where 1>0 "  );
		if(settleDate1!=null&&!"".equals(settleDate1)){
			sb.sql(" and   apply.settlement_month >= ? " ,settleDate1);
		}
		if(settleDate2!=null&&!"".equals(settleDate2)){
			sb.sql(" and   apply.settlement_month <= ? " ,settleDate2);
		}
		if(applyState!=null&&!"".equals(applyState)){
			sb.sql(" and   apply.apply_State = ?" ,applyState);
		}
		if(agentCode!=null&&!"".equals(agentCode)){
			sb.sql(" and   apply.agent_Code = ?" ,agentCode);
		}
		sb.sql(" order by apply_date desc ");
		return sb.end();
	}

	/**
	 * 更新申请
	 * @param apply
	 * @param applyState
	 */
	public void updateApply(final AgentCommissionApply apply,final String applyState) {
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				
				SQL update = SQL.begin().sql("update PM_AGENT_COMMISSION_FEE fee set fee.settle_state = '"+applyState+"'  ")
						.sql(" where exists (select 1 from PM_AGENT_Apply_Map m where m.fee_id = fee.id and m.state ='Y' and m.apply_id = ? )",apply.getId()).end();
						//.sql(" and fee.agent_code= ? " ,apply.getAgentCode()).end();
				
				HibernateTemplateEx.getInstance().update(apply);
				JdbcTemplateEx.getInstance().update(update);
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
				return null;
			}
		});
	}

	public void rejectApply(String applyId,String userId,String approvalMemo){
		String applyState="N";
		AgentCommissionApply apply = (AgentCommissionApply) HibernateTemplateEx.getInstance().get(AgentCommissionApply.class, applyId);
		if(apply.getApplyState().equals("P")||apply.getApplyState().equals("C")){
			apply.setApprovalMemo(approvalMemo);
			apply.setApprover(userId);
			apply.setApproveDate(DateUtils.getBusinessDate("0001"));
			apply.setApplyState(applyState);
			apply.setId(applyId);
			AgentCommissionFeeHandler.getInstance().updateApply(apply,applyState);
		}
	}
	public void  updateApplySum(String applyId){
		AgentCommissionApply apply = (AgentCommissionApply) HibernateTemplateEx.getInstance().get(AgentCommissionApply.class,applyId);
		SQL sql  = SQL.begin().sql("select count(1) nmcount,sum(commission) commission  from"
				+ "("
				+ "select fee.* from pm_agent_commission_fee fee  left join PM_AGENT_Apply_Map m on m.fee_id =  fee.id where m.state = 'Y'  and m.apply_id = ? "
				+ ")group by apply_id  ",applyId).end();
		Map m =JdbcTemplateEx.getInstance().findFirst(sql);
		if(m!=null){
			apply.setCommission(m.get("commission")==null?BigDecimal.ZERO:(BigDecimal)m.get("commission"));
			apply.setSettlementCount(m.get("nmcount")==null?0:((BigDecimal)m.get("nmcount")).intValue());
		}
		HibernateTemplateEx.getInstance().update(apply);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		
	}
	public List getPositionList() {
		List result = null;
		SQL sql = SQL.begin().sql("select p.agent_id agentCode,p.agent_name agentName from BD_AGENT_INFOMATION p where p.agent_type in('OCA','ORA') order by nlssort(p.agent_name,'NLS_SORT=SCHINESE_PINYIN_M')").end();
		result = JdbcTemplateEx.getInstance().find(sql);
		return result;
	}

	public List getPositionList(String positionId, String userId) {
		List result = null;
		SqlBuilder sql = SQL.begin().sql("select p.agent_id agentCode,p.agent_name agentName from BD_AGENT_INFOMATION p where p.agent_type in('OCA','ORA') ");
		if(!this.checkPosition(positionId)){
			sql.sql(" and exists (select 1 from PM_AGENT_COMMISSION_FEE fee where fee.state ='T' and fee.curr_user = ? and fee.settle_state = 'P' and fee.agent_Code = p.agent_id) " ,userId);
		}else{
			sql.sql(" and exists (select 1 from PM_AGENT_COMMISSION_FEE fee where  fee.state ='T' and fee.agent_Code = p.agent_id) " );
		}
		sql.sql(" order by nlssort(p.agent_name,'NLS_SORT=SCHINESE_PINYIN_M') ");
		result = JdbcTemplateEx.getInstance().find(sql.end());
		return result;
	}
	/**
	 * 外包专员查看自己负责案件的佣金信息、佣金结算专员可以查看到所有区域的佣金信息
	 * 只能查看到外包公司已经申请的费用
	 * @param positionId	
	 * @param contractNo
	 * @param settleState
	 * @return
	 */
	public SQL getQueryAdjustSQL(String positionId, String userId,String agentCode,String contractNo,String settleState, String settleDate1,String settleDate2 ) {
	SqlBuilder sb = SQL.begin();
		
		sb.sql("select fee.id,a.agent_name,info.contract_no,fee.plac_type,info.assign_overdue_dd,to_char(info.plac_date,'YYYY-MM-DD') plac_date,to_char(fee.payment_date,'YYYY-MM-DD') payment_date,to_char(fee.settle_date,'YYYY-MM-DD') settle_date,fee.payment_amt,fee.settle_days,fee.commission_rate,fee.commission,fee.settle_state,fee.settle_type,fee.adjust_state from PM_AGENT_COMMISSION_info info left join PM_AGENT_COMMISSION_FEE fee on info.id= fee.agent_commission_id left join BD_AGENT_INFOMATION a on fee.agent_code =a.agent_id " 
				+"where fee.state ='T' ");
		if(agentCode!=null&&!"".equals(agentCode)){
			sb.sql(" and fee.agent_Code = ?" ,agentCode);
		}
		if(contractNo!=null&&!"".equals(contractNo)){
			sb.sql(" and info.contract_no = ? " ,contractNo);
		}
		if(!this.checkPosition(positionId)){
			sb.sql(" and fee.curr_user = ?  and fee.settle_state = 'P' " ,userId);
		}
		if(settleDate1!=null&&!"".equals(settleDate1)){
			sb.sql(" and to_char(fee.settle_date,'YYYY-MM-DD')  >= ? " ,settleDate1);
		}
		if(settleDate2!=null&&!"".equals(settleDate2)){
			sb.sql(" and  to_char(fee.settle_date,'YYYY-MM-DD')  <= ? " ,settleDate2);
		}
		if(settleState!=null&&!"".equals(settleState)){
			if(!"T".equals(settleState)){
				sb.sql(" and fee.settle_state = ? " ,settleState);
			}else{
				sb.sql(" and fee.adjust_state = 'P' " );
			}
		}

		sb.sql(" order by a.agent_name,fee.settle_state ");
		return sb.end();
	}

	/**
	 * 
	 * @param positionId
	 * @return
	 */
	public boolean checkPosition(String positionId) {
		boolean result =false;
		SQL sql = SQL.begin().sql("select para.param_value from SM_SYSTEM_PARAM para where para.param_name ='SETTLEMENT_POSITION'").end();
		Map m = JdbcTemplateEx.getInstance().findFirst(sql);
		if(m!=null&&m.get("param_value")!=null){
			String p =(String) m.get("param_value");
			if(p.contains(positionId)){
				result= true;
			}
		}
		return result;
	}

	/**
	 * 
	 * @param applyId
	 * @param adjustType
	 * @return
	 */
	public AgentCommissionAdjust initAdjust(String applyId, String adjustType) {
		AgentCommissionAdjust adjust =null;
		if(applyId!=null&&!"".equals(applyId)&&adjustType!=null&&!"".equals(adjustType)){
			adjust = new AgentCommissionAdjust();
			adjust.setApplyId(applyId);
			adjust.setAdjustType(adjustType);
			AgentCommissionFee fee =(AgentCommissionFee) HibernateTemplateEx.getInstance().get(AgentCommissionFee.class, applyId);
		    adjust.setAdjustAgentCode(fee.getAgentCode());
		    adjust.setAdjustAmt(fee.getPaymentAmt());
		    adjust.setAdjustCommission(fee.getCommission());
		    adjust.setAdjustRate(fee.getCommissionRate());
		    adjust.setAdjustDate(DateUtils.getBusinessDate("0001"));
		    adjust.setAdjustPaymentDate(fee.getPaymentDate());
		    adjust.setFeeApplyId(fee.getApplyId());
		}
		return adjust;
	}

	/**
	 * 申请调整
	 * 点击“调整”，填写调整申请。该申请可以对原有佣金的外包公司、费率进行调整。对于调整类的佣金，审批通过系统重新计算后，会将原有记录标识为无效，系统将采用新的佣金记录
	 * 点击“新增”，填写新的佣金计算申请
	 * @param adjust
	 */
	public void adjust(final AgentCommissionAdjust adjust) {
		String id = adjust.getApplyId();
		final AgentCommissionFee fee =(AgentCommissionFee) HibernateTemplateEx.getInstance().get(AgentCommissionFee.class, id);
		fee.setAdjustState("P");
		final AgentCommissionFee adjustFee = new AgentCommissionFee();
		adjustFee.setAgentCommissionId(fee.getAgentCommissionId());
		adjustFee.setRelId(fee.getRelId());
		adjustFee.setSettleDate(fee.getSettleDate());
		adjustFee.setSettleDays(fee.getSettleDays());
		adjustFee.setSettleType("T");
		adjustFee.setSettleState(adjust.getAdjustAgentCode().equals(fee.getAgentCode())?fee.getSettleState():"N");
		adjustFee.setAgentCode(adjust.getAdjustAgentCode());
		adjustFee.setCommission(adjust.getAdjustCommission());
		adjustFee.setCommissionRate(adjust.getAdjustRate());
		adjustFee.setPaymentAmt(adjust.getAdjustAmt());
		adjustFee.setPaymentDate(adjust.getAdjustPaymentDate());
		adjustFee.setAdjustState("P");
		adjustFee.setState("Q");
		adjustFee.setCurrUser(fee.getCurrUser());
		adjustFee.setPlacType(fee.getPlacType());
		adjustFee.setApplyId(fee.getApplyId());
		if( fee.getAgentCommissionId()!= null){
			AgentCommissionInfo info = (AgentCommissionInfo)HibernateTemplateEx.getInstance().get(AgentCommissionInfo.class, fee.getAgentCommissionId());
			adjust.setContractNo(info==null?"":info.getContractNo());
		}
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				String adjustId =(String) HibernateTemplateEx.getInstance().save(adjustFee);
				adjust.setAdjustId(adjustId);
				adjust.setFeeApplyId(fee.getApplyId());
				HibernateTemplateEx.getInstance().save(adjust);
				HibernateTemplateEx.getInstance().update(fee);
				//sendMessgeManage(adjust);
				HibernateTemplateEx.getInstance().flush();
				HibernateTemplateEx.getInstance().clear();
				return null;
			}

			
		});
		
				
	}
	
	public void sendMessgeManage(AgentCommissionAdjust adjust,String baseUrl) {
		SQL paramSql = SQL.begin().sql("select  ssp.param_value from sm_system_param ssp where ssp.param_name ='MSG_FEE_ADJUST_POSIT' ").end();
		List paramList = JdbcTemplateEx.getInstance().find(paramSql);
		String msgPositions = "";
		if(paramList!=null&&paramList.size()>0){
			Map map=(Map) paramList.get(0);
			msgPositions=map.get("param_value")==null?null:(String)map.get("param_value");
		}
		if(!StringUtils.isNullOrEmpty(msgPositions) ){
			Set<String> uniqueReceiverIds = new HashSet<String>();
			String[]positions  = msgPositions.split(",");
			for (String position : positions) {
				SQL userSql = SQL.begin().sql("select USER_ID from SM_USER_POSITION where POSITION_ID = ? ",position).end();
				List<Map> userIds =JdbcTemplateEx.getInstance().find(userSql);
				for(Map receiverId : userIds){
					uniqueReceiverIds.add(receiverId.get("USER_ID").toString());
				}
			}
			if(!uniqueReceiverIds.isEmpty()){
				ContractSum sum = ContractSumHander.getInstance().getContractSumByNo(adjust.getContractNo());
				User user = (User) HibernateTemplateEx.getInstance().get(User.class, "SYSTEM");
				Message m = new Message();
				m.setMessageTitle("外包服务费用调整/增加申请提醒");
				m.setSender(user);
				String url = baseUrl+"/collection/agentcommission/adjustapprove.jsp?objectName=AgentCommissionFee&objectEvent=ViewAdjustApply&id="+adjust.getId();
				m.setMessageBody("您好，用户："+adjust.getAdjuster()+"申请调整/增加"+sum.getRegionCde()+"合同"+adjust.getContractNo()+sum.getBusinessPartnerName()+"的服务费，请尽快处理，谢谢！<a href='"+url+"' >处理</a>");
				m.setCreateTime(DateUtils.getSysTimestamp());
			//adjust.g
				MessageManager.getInstance().insertMessage("SYSTEM", uniqueReceiverIds,m);
			}
		}
		
	}
	/**
	 * 调整人查看调整列表
	 * @param userId
	 * @param adjustState
	 * @param adjustDate1
	 * @param adjustDate2
	 * @return
	 */
	public SQL actQueryAdjustApply(String userId, String adjustState, String adjustDate1, String adjustDate2, String contractNo, String agentId) {
		SqlBuilder sb = SQL.begin();
		sb.sql("select * from PM_AGENT_COMMISSION_ADJUST a where a.adjuster = ? " ,userId);
		if(adjustState!=null&&!"".equals(adjustState)){
			sb.sql(" and a.adjust_State = ? " ,adjustState);
		}
		if(adjustDate1!=null&&!"".equals(adjustDate1)){
			sb.sql(" and to_char(a.adjust_Date,'YYYY-MM-DD') >= ? " ,adjustDate1);
		}
		if(adjustDate2!=null&&!"".equals(adjustDate2)){
			sb.sql(" and to_char(a.adjust_Date,'YYYY-MM-DD') <= ? " ,adjustDate2);
		}
		if(contractNo!=null&&!"".equals(contractNo)){
			sb.sql(" and contract_no like ? " ,"%"+contractNo+"%");
		}
		if(agentId!=null&&!"".equals(agentId)){
			sb.sql(" and a.adjust_agent_code = ? " ,agentId);
		}
		sb.sql(" order by a.adjust_Date desc ");
		
		return sb.end();
	}

	public SQL actQueryAdjustApply(String adjustState, String adjustDate1, String adjustDate2, String contractNo, String agentId) {
		SqlBuilder sb = SQL.begin();
		sb.sql("select * from PM_AGENT_COMMISSION_ADJUST a where 1>0 ");
		if(adjustState!=null&&!"".equals(adjustState)){
			sb.sql(" and a.adjust_State = ? " ,adjustState);
		}
		if(adjustDate1!=null&&!"".equals(adjustDate1)){
			sb.sql(" and to_char(a.adjust_Date,'YYYY-MM-DD') >= ? " ,adjustDate1);
		}
		if(adjustDate2!=null&&!"".equals(adjustDate2)){
			sb.sql(" and to_char(a.adjust_Date,'YYYY-MM-DD') <= ? " ,adjustDate2);
		}
		if(contractNo!=null&&!"".equals(contractNo)){
			sb.sql(" and contract_no like ? " ,"%"+contractNo+"%");
		}
		if(agentId!=null&&!"".equals(agentId)){
			sb.sql(" and a.adjust_agent_code = ? " ,agentId);
		}
		sb.sql(" order by a.adjust_Date desc ");
		
		return sb.end();
	}

	public AgentCommissionAdjust getAgentCommissionAdjustById(String id) {
		AgentCommissionAdjust a = null;
		if(id!=null&&!"".equals(id)){
			a = (AgentCommissionAdjust) HibernateTemplateEx.getInstance().get(AgentCommissionAdjust.class, id);
		}
		return a;
	}

	public Map getAgentCommissionFeeById(String id) {
		Map fee = null;
		if(id!=null&&!"".equals(id)){
			SQL sql = SQL.begin().sql("select fee.id,a.agent_name,info.contract_no,fee.plac_type,info.assign_overdue_dd,to_char(info.plac_date,'YYYY-MM-DD') plac_date,to_char(fee.payment_date,'YYYY-MM-DD') payment_date,to_char(fee.settle_date,'YYYY-MM-DD') settle_date,fee.payment_amt,fee.settle_days,fee.commission_rate,fee.commission,fee.settle_state from PM_AGENT_COMMISSION_info info left join PM_AGENT_COMMISSION_FEE fee on info.id= fee.agent_commission_id left join BD_AGENT_INFOMATION a on  fee.agent_code =a.agent_id  " 
					+"where fee.id = ? " ,id).end();
			
			fee =JdbcTemplateEx.getInstance().findFirst(sql);
		}
		return fee;
	}

	/**
	 * 调整审批复核
	 * 点击“调整”，填写调整申请。该申请可以对原有佣金的外包公司、费率进行调整。对于调整类的佣金，审批通过系统重新计算后，会将原有记录标识为无效，系统将采用新的佣金记录
	 * 点击“新增”，填写新的佣金计算申请
	
	 * @param adjustApply
	 * @param userId
	 */
	public void adjustApprove(final AgentCommissionAdjust adjustApply, final String userId) {
		if(adjustApply!=null){
			adjustApply.setApprover(userId);
			adjustApply.setApproveDate(DateUtils.getBusinessDate("0001"));
			adjustApply.setAdjustState("T");
			final AgentCommissionFee applyFee =(AgentCommissionFee) HibernateTemplateEx.getInstance().get(AgentCommissionFee.class, adjustApply.getApplyId());
			final AgentCommissionFee adjustFee =(AgentCommissionFee) HibernateTemplateEx.getInstance().get(AgentCommissionFee.class, adjustApply.getAdjustId());
			if(applyFee!=null&&adjustFee!=null){
				final String adjustType =adjustApply.getAdjustType();
				if(adjustType!=null&&!"".equals(adjustType)){
					//申请类型为调整，费用设置为无效
					if(adjustType.equals("T")){
						applyFee.setState("Q");//
						applyFee.setAdjustState("Y");//调整完成并归档
						
					}else{
						applyFee.setAdjustState("N");
						applyFee.setSettleState("N");
					}
					//调整后的费用设置为有效,调整状态设置为N
					//调整或新增的佣金记录在室经理审批后全部记录返回外包公司，若调整了外包公司，则原来的跟调整后的外包公司的所有记录都要返回给外包公司重新申请。 2017-06
					adjustFee.setState("T");
					adjustFee.setAdjustState("N");
					adjustFee.setSettleState("N");
					HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
						public Object doInHibernate(Session session) throws HibernateException {
							AgentApplyMap m =  null;
							if(!StringUtils.isNullOrEmpty(adjustType)){
								if(!StringUtils.isNullOrEmpty(applyFee.getApplyId())){
									rejectApply(applyFee.getApplyId(), "SYSTEM", "费用调整，系统自动拒绝申请，外包公司需要重新申请，");
								}
								if(!applyFee.getAgentCode().equals(adjustFee.getAgentCode())){
									SQL sql = SQL.begin().sql("select a.id from AgentCommissionApply a where (a.applyState ='P' or a.applyState ='C' ) and  a.agentCode = ? ",adjustFee.getAgentCode())
											             .sql(" and a.settlementMonth = ? ",DateUtils.format(adjustFee.getSettleDate(), "yyyy-MM")).end();
								
									List l = HibernateTemplateEx.getInstance().findByHQL(sql);
									if(l!=null&&!l.isEmpty()){
										rejectApply(l.get(0).toString(), "SYSTEM", "费用调整，系统自动拒绝申请。外包公司需要重新申请。");
									}
								}
							}
							HibernateTemplateEx.getInstance().update(applyFee);
							HibernateTemplateEx.getInstance().update(adjustFee);
							HibernateTemplateEx.getInstance().update(adjustApply);
//							if(m!=null){
//								m.setFeeId(adjustFee.getId());
//								
//								HibernateTemplateEx.getInstance().saveOrUpdate(m);
//							}
							HibernateTemplateEx.getInstance().flush();
							HibernateTemplateEx.getInstance().clear();
//							updateApplySum(adjustApply.getFeeApplyId());
							
							return null;
						}
					});
				}
			}
		}
		
	}

	/**
	 * 调整审批拒绝
	
	 * @param adjustApply
	 * @param userId
	 */
	public void adjustReject(final AgentCommissionAdjust adjustApply, String userId) {
		if(adjustApply!=null){
			adjustApply.setApprover(userId);
			adjustApply.setApproveDate(DateUtils.getBusinessDate("0001"));
			adjustApply.setAdjustState("N");
			final AgentCommissionFee applyFee =(AgentCommissionFee) HibernateTemplateEx.getInstance().get(AgentCommissionFee.class, adjustApply.getApplyId());
			final AgentCommissionFee adjustFee =(AgentCommissionFee) HibernateTemplateEx.getInstance().get(AgentCommissionFee.class, adjustApply.getAdjustId());
			if(applyFee!=null&&adjustFee!=null){
				applyFee.setAdjustState("N");
				adjustFee.setAdjustState("Y");//调整完成并归档
				HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
					public Object doInHibernate(Session session) throws HibernateException {
					
						HibernateTemplateEx.getInstance().update(applyFee);
						HibernateTemplateEx.getInstance().update(adjustFee);
						HibernateTemplateEx.getInstance().update(adjustApply);
						HibernateTemplateEx.getInstance().flush();
						HibernateTemplateEx.getInstance().clear();
						return null;
					}
				});
			}
		}
	}

	/**
	 * 根据caseId和taskId查找派案
	 * @param caseId
	 * @param taskId
	 * @return
	 */
	public AgentCommissionInfo getAgentCommissionInfo(String caseId,
			String taskId) {
		AgentCommissionInfo info =null;
		if(caseId!=null&&!"".equals(caseId)&&taskId!=null&&!"".equals(taskId)){
			SQL sql = SQL.begin().sql(" from AgentCommissionInfo info where info.caseId =? and info.taskId =?",caseId,taskId).end();
			List l =HibernateTemplateEx.getInstance().findByHQL(sql);
			if(l!=null&&l.size()>0){
				info = (AgentCommissionInfo) l.get(0);
			}
		}
		return info;
	}

	/**
	 * 
	 * @param type
	 * @param agentCode
	 * @param contractNo
	 * @param settleDate
	 * @param settleState
	 * @return
	 */
	public List getExportCommissionFee(String userId, String positionId,
			String type, String agentCode, String contractNo,
			String settleDate,String settleDate1,String settleDate2, String settleState) {
		List result = new ArrayList();
		SqlBuilder sb = SQL.begin();
		if(type!=null&&!"".equals(type)){
			if(type.equals("1")){
				sb.sql("select fee.id, to_char(info.plac_date, 'YYYY-MM-DD') plac_date, casesum.region_cde,casesum.state_nme,casesum.city_nme, info.contract_no,info.plac_amount,");
				sb.sql(" fee.payment_amt,to_char(fee.payment_date, 'YYYY-MM-DD') payment_date, to_char(fee.payment_date, 'YYYY-MM-DD') car_Date,case when fee.settle_type ='C' then 'Y' else 'N' end  as car_Flag,  info.assign_overdue_dd,");
				sb.sql(" case when info.assign_overdue_dd>=0 and info.assign_overdue_dd<=90 then '0至90' when info.assign_overdue_dd>=91 and info.assign_overdue_dd<=180 then '91至180'  when info.assign_overdue_dd>=181  then '超过180'  end as overdue_region,");
				sb.sql(" case when fee.plac_type ='C' then '外包收车'  when fee.plac_type ='A' then '外包收全款' when fee.plac_type ='O' then '外包收逾期款' end as plac_type,");
				sb.sql(" case when Fee.settle_state = 'N' and Fee.adjust_state ='N' then '未结算' when Fee.adjust_state = 'P' then '申请调整' when Fee.adjust_state = 'Y' then '调整作废' when Fee.settle_state = 'P' and Fee.adjust_state = 'N' then '申请结算'  when Fee.settle_state = 'Y' then '已归档' when Fee.settle_state ='C'  then '已复核'  end as  settle_state,");
				sb.sql(" fee.settle_days, fee.commission_rate, fee.commission ,  a.agent_name, info.assign_person ");
				sb.sql(" from PM_AGENT_COMMISSION_info info  left join PM_AGENT_COMMISSION_FEE fee on info.id = fee.agent_commission_id");
				sb.sql(" left join pm_outsource_case poc on poc.case_id = info.case_id and poc.contract_no = info.contract_no ");
				sb.sql(" left join cm_case_sum casesum on casesum.case_id = info.case_id left join BD_AGENT_INFOMATION a on fee.agent_code = a.agent_id where fee.state ='T' ");
				sb.sql(" and a.position_id= ? " ,positionId);
				
			}else if(type.equals("2")){
				sb.sql("select fee.id, to_char(info.plac_date, 'YYYY-MM-DD') plac_date, casesum.region_cde,casesum.state_nme,casesum.city_nme, info.contract_no,info.plac_amount,");
				sb.sql(" fee.payment_amt,to_char(fee.payment_date, 'YYYY-MM-DD') payment_date, to_char(fee.payment_date, 'YYYY-MM-DD') car_Date,case when fee.settle_type ='C' then 'Y' else 'N' end  as car_Flag,  info.assign_overdue_dd,");
				sb.sql(" case when info.assign_overdue_dd>=0 and info.assign_overdue_dd<=90 then '0至90' when info.assign_overdue_dd>=91 and info.assign_overdue_dd<=180 then '91至180'  when info.assign_overdue_dd>=181  then '超过180'  end as overdue_region,");
				sb.sql(" case when fee.plac_type ='C' then '外包收车'  when fee.plac_type ='A' then '外包收全款' when fee.plac_type ='O' then '外包收逾期款' end as plac_type,");
				sb.sql(" case when Fee.settle_state = 'N' and Fee.adjust_state ='N' then '未结算' when Fee.adjust_state = 'P' then '申请调整' when Fee.adjust_state = 'Y' then '调整作废' when Fee.settle_state = 'P' and Fee.adjust_state = 'N' then '申请结算'  when Fee.settle_state = 'Y' then '已归档' when Fee.settle_state ='C'  then '已复核'  end as  settle_state,");
				sb.sql(" fee.curr_user, fee.settle_days, fee.commission_rate, fee.commission ,  a.agent_name, info.assign_person ,");
				sb.sql(" case when writeoff.cmswriteoffdate is null then 'N' when trunc(writeoff.cmswriteoffdate)-trunc(fee.payment_date) <=0 then 'Y' else 'N' end as  writeoffstatus,");
				sb.sql(" casesum.lost_contact_flag, casesum.write_off_flag,lc.LOAN_CLASSIFICATION_DSC, tc.task_category_name_cn , info.assign_person, his.curr_overdue_dd, his.od_pricipal_amt,his.od_interest_amt, his.od_penalty_amt,his.curr_fee_amt,his.et_chg_amt");
				sb.sql(" from PM_AGENT_COMMISSION_info info  left join PM_AGENT_COMMISSION_FEE fee on info.id = fee.agent_commission_id");
				sb.sql(" left join pm_outsource_case poc on poc.case_id = info.case_id and poc.contract_no = info.contract_no ");
				sb.sql(" left join cm_case_sum casesum on casesum.case_id = info.case_id left join BD_AGENT_INFOMATION a on fee.agent_code = a.agent_id  ");
				sb.sql(" left join BD_WRITEOFFS writeoff on writeoff.case_id = info.case_id ");
				sb.sql(" left join PM_AGENT_COMMISSION_CASEHIS his on his.case_id = info.case_id and his.create_date = trunc( fee.payment_date,'DD') left join th_task_category tc on tc.task_category_id = info.task_category_id LEFT JOIN CONTRACT ct ON casesum.CONTRACT_ID=CT.CONTRACT_ID  LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE=LC.LOAN_CLASSIFICATION_CDE");
				sb.sql(" where fee.state ='T' ");
				if(agentCode!=null&&!"".equals(agentCode)){
					sb.sql(" and   fee.agent_Code = ?" ,agentCode);
				}
				if(!this.checkPosition(positionId)){
					sb.sql(" and fee.curr_user = ? " ,userId);
				}
				if(settleDate1!=null&&!"".equals(settleDate1)){
					sb.sql(" and to_char(fee.settle_date,'YYYY-MM-DD')  >= ? " ,settleDate1);
				}
				if(settleDate2!=null&&!"".equals(settleDate2)){
					sb.sql(" and  to_char(fee.settle_date,'YYYY-MM-DD')  <= ? " ,settleDate2);
				}
			}
			if(contractNo!=null&&!"".equals(contractNo)){
				sb.sql(" and info.contract_no = ?" ,contractNo);
			}
			if(settleState!=null&&!"".equals(settleState)){
				if(!"T".equals(settleState)){
					sb.sql(" and fee.settle_state = ? " ,settleState);
				}else{
					sb.sql(" and fee.adjust_state = 'P' " );
				}
			}
			if(settleDate!=null&&!"".equals(settleDate)){
				sb.sql(" and to_char(fee.settle_date,'YYYY-MM') = ? " ,settleDate);
			}
			sb.sql(" order by fee.agent_code,fee.settle_date ");
			
			result = JdbcTemplateEx.getInstance().find(sb.end());
		}
		return result;
	}

	/**
	 * 
	 * @param type
	 * @param exportList
	 * @return
	 */
	public  HSSFWorkbook  ParaseToXLS(String type,List exportList){
		HSSFWorkbook wb = new HSSFWorkbook();
		try {
			if(type!=null&&!type.equals("")){
				HSSFSheet sheet = wb.createSheet("回款报表");  
				 
				HSSFRow row = sheet.createRow((int) 0);  
			       
				HSSFCellStyle style = wb.createCellStyle();  
		        style.setAlignment(HSSFCellStyle.ALIGN_CENTER); // 创建一个居中格式  
		        HSSFCell cell = row.createCell(0);
		        cell.setCellValue("序号");  
		        cell.setCellStyle(style);  
		        cell = row.createCell(  1);  
		        cell.setCellValue("委案日期");
		        cell.setCellStyle(style); 
//		        cell = row.createCell(2);
//		        cell.setCellValue("退案日期");
//		        cell.setCellStyle(style);
		        cell = row.createCell(2);
		        cell.setCellValue("区域");  
		        cell.setCellStyle(style);  
		        cell = row.createCell(3);
		        cell.setCellValue("省份");  
		        cell.setCellStyle(style);
		        cell = row.createCell(4);
		        cell.setCellValue("城市");  
		        cell.setCellStyle(style);
//		        cell = row.createCell(6);
//		        cell.setCellValue("客户姓名");
//		        cell.setCellStyle(style);
		        cell = row.createCell(5);
		        cell.setCellValue("合同号");  
		        cell.setCellStyle(style);
//		        cell = row.createCell(8);
//		        cell.setCellValue("外包金额");
//		        cell.setCellStyle(style);
		        cell = row.createCell(6);
		        cell.setCellValue("收款金额");  
		        cell.setCellStyle(style);
		        cell = row.createCell(7);
		        cell.setCellValue("收款日期");  
		        cell.setCellStyle(style);
		        cell = row.createCell(8);
		        cell.setCellValue("收车日期");  
		        cell.setCellStyle(style);
		        cell = row.createCell(9);
		        cell.setCellValue("收车标识");  
		        cell.setCellStyle(style);
		        cell = row.createCell(10);
		        cell.setCellValue("派案时逾期天数");  
		        cell.setCellStyle(style);
//		        cell = row.createCell(14);
//		        cell.setCellValue("逾期区间");
//		        cell.setCellStyle(style);
		        cell = row.createCell(11);
		        cell.setCellValue("收款/收车所需天数");  
		        cell.setCellStyle(style);
//		        cell = row.createCell(16);
//		        cell.setCellValue("委托事项");
//		        cell.setCellStyle(style);
		        cell = row.createCell(12);
		        cell.setCellValue("服务费率");  
		        cell.setCellStyle(style);
		        cell = row.createCell(13);
		        cell.setCellValue("服务费");  
		        cell.setCellStyle(style);
		        cell = row.createCell(14);
		        cell.setCellValue("外包公司名称");  
		        cell.setCellStyle(style);
		        cell = row.createCell(15);
		        cell.setCellValue("派单人姓名");  
		        cell.setCellStyle(style);
		        cell = row.createCell(16);
		        cell.setCellValue("结算状态");  
		        cell.setCellStyle(style);
				if(type.equals("2")){
					 cell = row.createCell(17);
				     cell.setCellValue("失联标识");  
				     cell.setCellStyle(style);
				     cell = row.createCell(18);
				     cell.setCellValue("核销标识");  
				     cell.setCellStyle(style);
				     cell = row.createCell(19);
				     cell.setCellValue("五级分类");  
				     cell.setCellStyle(style);
				     cell = row.createCell(20);
				     cell.setCellValue("队列");  
				     cell.setCellStyle(style);
				     cell = row.createCell(21);
				     cell.setCellValue("回款/收车当天的逾期天数");  
				     cell.setCellStyle(style);
				     cell = row.createCell(22);
				     cell.setCellValue("回款当天尚欠的本金");  
				     cell.setCellStyle(style);
				     cell = row.createCell(23);
				     cell.setCellValue("回款当天尚欠的利息");  
				     cell.setCellStyle(style);
				     cell = row.createCell(24);
				     cell.setCellValue("回款当天尚欠的罚息");  
				     cell.setCellStyle(style);
				     cell = row.createCell(25);
				     cell.setCellValue("回款当天尚欠的费用");  
				     cell.setCellStyle(style);
				     cell = row.createCell(26);
				     cell.setCellValue("回款当天的ET金额");  
				     cell.setCellStyle(style);
				     cell = row.createCell(27);
				     cell.setCellValue("入账当天是否已核销");  
				     cell.setCellStyle(style);
				     cell = row.createCell(28);
				     cell.setCellValue("复核人");
				     cell.setCellStyle(style);
				}
				//writeoffstatus
				 
				for (int i = 0; i < exportList.size(); i++)  {  
					 row = sheet.createRow((int) i + 1);  
			            // 第四步，创建单元格，并设置值  
					 Map r = (Map)exportList.get(i);
					 cell = row.createCell(0);
					 cell.setCellValue(i+1);  
					 cell.setCellStyle(style);  
					 cell = row.createCell(  1);  
					 cell.setCellValue(r.get("plac_date")==null?"":r.get("plac_date")+"");  
					 cell.setCellStyle(style);  
//					 cell = row.createCell(2);
//					 cell.setCellValue(r.get("close_time")==null?"":r.get("close_time")+"");
//				     cell.setCellStyle(style);
					 cell = row.createCell(  2);
					 cell.setCellValue(r.get("region_cde")==null?"":r.get("region_cde")+"");  
				     cell.setCellStyle(style);  
					 cell = row.createCell( 3);
					 cell.setCellValue(r.get("state_nme")==null?"":r.get("state_nme")+"");  
				     cell.setCellStyle(style);  
					 cell = row.createCell( 4);
					 cell.setCellValue(r.get("city_nme")==null?"":r.get("city_nme")+"");  
				     cell.setCellStyle(style);  
//					 cell = row.createCell( 6);
//					 cell.setCellValue(r.get("business_partner_nme")==null?"":r.get("business_partner_nme")+"");
//				     cell.setCellStyle(style);
					 cell = row.createCell( 5);
					 cell.setCellValue(r.get("contract_no")==null?"":r.get("contract_no")+"");  
				     cell.setCellStyle(style);  
//					 cell = row.createCell( 8);
//					 cell.setCellValue(r.get("plac_amount")==null?"":r.get("plac_amount")+"");
//				     cell.setCellStyle(style);
					 cell = row.createCell( 6);
					if(r.get("car_Flag")!=null&&"Y".equals(r.get("car_Flag"))){
						cell.setCellValue("0");
					}else{
						cell.setCellValue(r.get("payment_amt")==null?"":r.get("payment_amt")+"");
					}
				     cell.setCellStyle(style);  
					 cell = row.createCell( 7);
					 cell.setCellValue(r.get("payment_date")==null?"":r.get("payment_date")+"");  
				     cell.setCellStyle(style);  
					 cell = row.createCell(  8);
					 if(r.get("car_Flag")!=null&&"Y".equals(r.get("car_Flag"))){
						 cell.setCellValue(r.get("car_Date")==null?"":r.get("car_Date")+"");  
					 }else{
						 cell.setCellValue("");  
					 }
				     cell.setCellStyle(style);  
					 cell = row.createCell( 9);
					 cell.setCellValue(r.get("car_Flag")==null?"":r.get("car_Flag")+"");  
				     cell.setCellStyle(style);  
					 cell = row.createCell( 10);
					 cell.setCellValue(r.get("assign_overdue_dd")==null?"":r.get("assign_overdue_dd")+"");  
				     cell.setCellStyle(style);  
//					 cell = row.createCell( 14);
//					 cell.setCellValue(r.get("overdue_region")==null?"":r.get("overdue_region")+"");
//				     cell.setCellStyle(style);
				     cell = row.createCell( 11);
					 cell.setCellValue(r.get("settle_days")==null?"":r.get("settle_days")+"");  
				     cell.setCellStyle(style);  
//				     cell = row.createCell( 16);
//					 cell.setCellValue(r.get("plac_type")==null?"":r.get("plac_type")+"");
//				     cell.setCellStyle(style);
				     cell = row.createCell( 12);
					if(r.get("car_Flag")!=null&&"Y".equals(r.get("car_Flag"))){
						cell.setCellValue("0");
					}else{
						cell.setCellValue(r.get("commission_rate")==null?"":r.get("commission_rate")+"%");
					}
					cell.setCellStyle(style);
				     cell = row.createCell( 13);
					if(r.get("car_Flag")!=null&&"Y".equals(r.get("car_Flag"))){
						cell.setCellValue("0");
					}else{
						cell.setCellValue(r.get("commission")==null?"":r.get("commission")+"");
					}
				     cell.setCellStyle(style);  
				     cell = row.createCell( 14);
					 cell.setCellValue(r.get("agent_name")==null?"":r.get("agent_name")+"");  
				     cell.setCellStyle(style);  
				     cell = row.createCell( 15);
					 cell.setCellValue(r.get("assign_person")==null?"":r.get("assign_person")+"");  
				     cell.setCellStyle(style);  
				     cell = row.createCell( 16);
					 cell.setCellValue(r.get("settle_state")==null?"":r.get("settle_state")+"");  
				     cell.setCellStyle(style);  

				     if(type.equals("2")){
				    	 cell = row.createCell( 17);
						 cell.setCellValue(r.get("lost_contact_flag")==null?"":r.get("lost_contact_flag")+"");  
					     cell.setCellStyle(style);  
					     cell = row.createCell( 18);
						 cell.setCellValue(r.get("write_off_flag")==null?"":r.get("write_off_flag")+"");  
					     cell.setCellStyle(style);  
					     cell = row.createCell( 19);
						 cell.setCellValue(r.get("LOAN_CLASSIFICATION_DSC")==null?"":r.get("LOAN_CLASSIFICATION_DSC")+"");  
					     cell.setCellStyle(style);  
					     cell = row.createCell( 20);
						 cell.setCellValue(r.get("task_category_name_cn")==null?"":r.get("task_category_name_cn")+"");  
					     cell.setCellStyle(style);  
					     cell = row.createCell( 21);
						 cell.setCellValue(r.get("curr_overdue_dd")==null?"":r.get("curr_overdue_dd")+"");  
					     cell.setCellStyle(style);  
					     cell = row.createCell( 22);
						 cell.setCellValue(r.get("od_pricipal_amt")==null?"":r.get("od_pricipal_amt")+"");  
					     cell.setCellStyle(style);  
					     cell = row.createCell( 23);
						 cell.setCellValue(r.get("od_interest_amt")==null?"":r.get("od_interest_amt")+"");  
					     cell.setCellStyle(style);  
					     cell = row.createCell( 24);
						 cell.setCellValue(r.get("od_penalty_amt")==null?"":r.get("od_penalty_amt")+"");  
					     cell.setCellStyle(style);  
					     cell = row.createCell( 25);
						 cell.setCellValue(r.get("curr_fee_amt")==null?"":r.get("curr_fee_amt")+"");  
					     cell.setCellStyle(style);  
					     cell = row.createCell( 26);
						 cell.setCellValue(r.get("et_chg_amt")==null?"":r.get("et_chg_amt")+"");  
					     cell.setCellStyle(style);
					     cell = row.createCell( 27);
						 cell.setCellValue(r.get("writeoffstatus")==null?"":r.get("writeoffstatus")+"");  
					     cell.setCellStyle(style);
						 cell = row.createCell( 28);
						 cell.setCellValue(r.get("curr_user")==null?"":r.get("curr_user")+"");
						 cell.setCellStyle(style);
					 }
				} 
			}
			
		}catch(Exception e){
			logger.error("生成EXCEL异常："+e.getMessage(),e);
		}
		return wb;
	}

	public List getExportCommissionFeeByApply(String id) {
		List result = new ArrayList();
		SqlBuilder sb = SQL.begin();
		sb.sql("select fee.id, to_char(info.plac_date, 'YYYY-MM-DD') plac_date, casesum.region_cde,casesum.state_nme,casesum.city_nme, info.contract_no,info.plac_amount,");
		sb.sql(" fee.payment_amt,to_char(fee.payment_date, 'YYYY-MM-DD') payment_date, to_char(fee.payment_date, 'YYYY-MM-DD') car_Date,case when fee.settle_type ='C' then 'Y' else 'N' end  as car_Flag,  info.assign_overdue_dd,");
		sb.sql(" case when info.assign_overdue_dd>=0 and info.assign_overdue_dd<=90 then '0至90' when info.assign_overdue_dd>=91 and info.assign_overdue_dd<=180 then '91至180'  when info.assign_overdue_dd>=181  then '超过180'  end as overdue_region,");
		sb.sql(" case when fee.plac_type ='C' then '外包收车'  when fee.plac_type ='A' then '外包收全款' when fee.plac_type ='O' then '外包收逾期款' end as plac_type,");
		sb.sql(" fee.curr_user, fee.settle_days, fee.commission_rate, fee.commission ,  a.agent_name, info.assign_person ,");
		sb.sql(" case when Fee.settle_state = 'N' and Fee.adjust_state ='N' then '未结算' when Fee.adjust_state = 'P' then '申请调整' when Fee.adjust_state = 'Y' then '调整作废' when Fee.settle_state = 'P' and Fee.adjust_state = 'N' then '申请结算'  when Fee.settle_state = 'Y' then '已归档' when Fee.settle_state ='C'  then '已复核'  end as  settle_state,");
		sb.sql(" case when writeoff.cmswriteoffdate is null then 'N' when trunc(writeoff.cmswriteoffdate)-trunc(fee.payment_date) <=0 then 'Y' else 'N' end as  writeoffstatus,");
		sb.sql(" casesum.lost_contact_flag, casesum.write_off_flag,lc.LOAN_CLASSIFICATION_DSC, tc.task_category_name_cn , info.assign_person, his.curr_overdue_dd, his.od_pricipal_amt,his.od_interest_amt, his.od_penalty_amt,his.curr_fee_amt,his.et_chg_amt ");
		sb.sql(" from PM_AGENT_COMMISSION_info info  left join PM_AGENT_COMMISSION_FEE fee on info.id = fee.agent_commission_id  left join PM_AGENT_APPLY_MAP m on fee.id =m.fee_id");
		sb.sql(" left join pm_outsource_case poc on poc.case_id = info.case_id and poc.contract_no = info.contract_no ");
		sb.sql(" left join cm_case_sum casesum on casesum.case_id = info.case_id left join BD_AGENT_INFOMATION a on fee.agent_code = a.agent_id  ");
		sb.sql(" left join BD_WRITEOFFS writeoff on writeoff.case_id = info.case_id ");
		
		sb.sql(" left join PM_AGENT_COMMISSION_CASEHIS his on his.case_id = info.case_id and his.create_date = trunc( fee.payment_date,'DD') left join th_task_category tc on tc.task_category_id = info.task_category_id LEFT JOIN CONTRACT ct ON casesum.CONTRACT_ID=CT.CONTRACT_ID  LEFT JOIN LOAN_CLASSIFICATION_CODE lc ON ct.LOAN_CLASSIFICATION_CDE=LC.LOAN_CLASSIFICATION_CDE");
		sb.sql(" where m.state = 'Y' ");
		 
		if(id!=null&&!"".equals(id)){
			sb.sql("  and m.apply_id =  ? " ,id);
		}
		sb.sql(" order by fee.agent_code,fee.settle_date ");
		result = JdbcTemplateEx.getInstance().find(sb.end());
		return result;
	}

	public SQL updateApplyState(String feeId){
		SQL sql = SQL.begin().sql("update pm_agent_commission_apply a  set a.apply_state = 'C' where  exists (select 1 from pm_agent_apply_map m  where   m.fee_id = ? and  m.apply_id = a.id ) ",feeId)
						.sql(" and not exists (select 1 from pm_agent_apply_map m ,pm_agent_commission_fee fee where m.fee_id = fee.id and m.state = 'Y' and m.apply_id = a.id  and (fee.settle_state ='N' or fee.settle_state ='P')) ").end();
		return sql;
	}
	
	public void feeCheck(String feeId,String userId) {
		String feeSql = "update PM_AGENT_COMMISSION_FEE set settle_state ='C',check_man='"+userId+"', check_date=sysdate where id = '"+feeId+"'" ;
		// SQL sql = updateApplyState(feeId);
		String applySql ="update pm_agent_commission_apply a  set a.apply_state = 'C' where  exists (select 1 from PM_AGENT_COMMISSION_FEE m  where m.id = '"+feeId+"' and  m.apply_id = a.id ) "; 
		applySql =applySql+" and not exists (select 1 from pm_agent_apply_map m ,pm_agent_commission_fee fee where m.fee_id = fee.id and m.state = 'Y' and m.apply_id = a.id  and (fee.settle_state ='N' or fee.settle_state ='P')) ";
		JdbcTemplateEx.getInstance().batchUpdate(new String[]{feeSql,applySql});
		
	}

	public void batchFeeCheck(final String[] feeIds,final String userId){
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				
				for (String feeId : feeIds) {
					String feeSql = "update PM_AGENT_COMMISSION_FEE set settle_state ='C',check_man='"+userId+"', check_date=sysdate where id = '"+feeId+"'" ;
					// SQL sql = updateApplyState(feeId);
					String applySql ="update pm_agent_commission_apply a  set a.apply_state = 'C' where  exists (select 1 from PM_AGENT_COMMISSION_FEE m  where   m.id = '"+feeId+"' and  m.apply_id = a.id ) "; 
					applySql =applySql+" and not exists (select 1 from pm_agent_apply_map m ,pm_agent_commission_fee fee where m.fee_id = fee.id and m.state = 'Y' and m.apply_id = a.id  and (fee.settle_state ='N' or fee.settle_state ='P')) ";
					JdbcTemplateEx.getInstance().batchUpdate(new String[]{feeSql,applySql});
				}
				return null;
			}
		});
		
	}
	public boolean isCheck(String id) {
			
		SQL sql = SQL.begin().sql("select count(1) from PM_AGENT_COMMISSION_FEE fee where fee.settle_state != 'C' and  exists (select 1 from PM_AGENT_Apply_Map m where m.fee_id = fee.id and m.state ='Y' and m.apply_id =  ? )",id).end();
		int i =JdbcTemplateEx.getInstance().findInt(sql);
		if(i==0){
			return true;
		}else{
			return false;
		}
	}

	
}
