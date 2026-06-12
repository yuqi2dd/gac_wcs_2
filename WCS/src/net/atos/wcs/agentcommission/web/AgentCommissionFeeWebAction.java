package net.atos.wcs.agentcommission.web;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.*;

import net.atos.wcs.entity.agent.AgentInfomation;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import net.atos.wcs.agentcommission.service.AgentCommissionFeeHandler;
import net.atos.wcs.entity.agentcommission.AgentCommissionAdjust;
import net.atos.wcs.entity.agentcommission.AgentCommissionApply;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;
import workbench.utils.StringUtils;

public class AgentCommissionFeeWebAction extends DaoWebAction {

	// 专用锁对象
	private static final Object APPLY_LOCK = new Object();
	/**
	 * 外包公司查询自己名下的佣金
	 * @return
	 */
	public Object actQueryCommission(){
		String contractNo=request("contractNo").stringValue();
		//佣金产生日期
		String settleDate=request("settleDate").stringValue();
		String settleState =request("settleState").stringValue();
		String applyFlag ="F";
		String positionId = this.getPositionId();
		/**
		 * 2017-07-28
		 * 在我的服务费界面中，每个阶段的结算状态记录都显示自此页面中，造成信息量过大；建议此页面只显示“未结算”案件信息；相关其他信息在“我的服务费结算申请”界面中查看并导出；
		 */
		settleState ="N";
		SQL sql =AgentCommissionFeeHandler.getInstance().getQueryCommissionSQL(positionId,contractNo,settleDate,settleState);
		this.makePagerNew_SQL(sql);
		this.loadDsMeta();
		applyFlag =AgentCommissionFeeHandler.getInstance().getApplyFlag(positionId,settleDate);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("settleState", settleState);
		this.setTransientVar("settleMonth", "");

		this.setTransientVar("settleDate", settleDate);
		this.setTransientVar("applyFlag", applyFlag);

		return success();
	}

	/**
	 * 外包公司查询已经发起的佣金结算申请 commissionapplylist
	 * @return
	 */
	public Object actQueryApply(){
		String applyState =request("applyState").stringValue();
		String settleDate1=request("settleDate1").stringValue();
		String settleDate2=request("settleDate2").stringValue();
		String positionId = this.getPositionId();
		SQL sql =AgentCommissionFeeHandler.getInstance().getQueryApplyPositionIdBySQL(positionId,settleDate1,settleDate2,applyState);
		this.makePagerNew_SQL(sql);
		this.loadDsMeta();
		this.setTransientVar("applyState", applyState);
		this.setTransientVar("settleDate1", settleDate1);
		this.setTransientVar("settleDate2", settleDate2);

		return success();
	}


	/**
	 * 外包专员查看自己负责案件的佣金信息、佣金结算专员可以查看到所有区域的佣金信息
	 * @return
	 */
	public Object actQueryAdjust(){
		String contractNo=request("contractNo").stringValue();
		String agentCode =request("agentCode").stringValue();

		//佣金产生日期
		String settleState=request("settleState").stringValue();
		String settleDate1=request("settleDate1").stringValue();
		String settleDate2=request("settleDate2").stringValue();
		String positionId = this.getPositionId();
		String userId = this.getUserId();

		SQL sql =AgentCommissionFeeHandler.getInstance().getQueryAdjustSQL(positionId,userId,agentCode,contractNo,settleState,settleDate1,settleDate2);
		this.makePagerNew_SQL(sql);
		this.loadDsMeta();
		List angentList = AgentCommissionFeeHandler.getInstance().getPositionList(positionId,userId);

		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("settleState", settleState);
		this.setTransientVar("settleDate1", settleDate1);
		this.setTransientVar("settleDate2", settleDate2);
		this.setTransientVar("isCheck",AgentCommissionFeeHandler.getInstance().checkPosition(positionId)?"N":"Y");
		this.setTransientVar("angentList", angentList);
		this.setTransientVar("agentCode", agentCode);
		return success();
	}
	/**
	 * 专员查询申请
	 * @return
	 */
	public Object actQueryApplyCommission(){
		String applyState =request("applyState").stringValue();
		String agentCode =request("agentCode").stringValue();

		String settleDate1=request("settleDate1").stringValue();
		String settleDate2=request("settleDate2").stringValue();
		SQL sql =AgentCommissionFeeHandler.getInstance().getQueryApplySQL(settleDate1,settleDate2,applyState,agentCode);
		this.makePagerNew_SQL(sql);
		this.loadDsMeta();
		List angentList = AgentCommissionFeeHandler.getInstance().getPositionList();
		this.setTransientVar("agentCode", agentCode);
		this.setTransientVar("applyState", applyState);
		this.setTransientVar("settleDate1", settleDate1);
		this.setTransientVar("settleDate2", settleDate2);
		this.setTransientVar("angentList", angentList);
		return success();
	}
	/**
	 * 外包公司发起佣金结算申请页面
	 * @return
	 */
	public Object actPreApply(){
		String settleDate=request("settleDate").stringValue();
		if(settleDate!=null&&!"".equals(settleDate)){
			String positionId = this.getPositionId();
			String applyFlag =AgentCommissionFeeHandler.getInstance().getApplyFlag(positionId,settleDate);
			if(!applyFlag.equals("T")){
				this.setTransientVar("settleDate", settleDate);
				this.setTransientVar("type", applyFlag);
			}else{
				AgentCommissionApply apply = new AgentCommissionApply();
				apply.setApplyDate(DateUtils.getBusinessDate("0001"));
				AgentCommissionFeeHandler.getInstance().initApply(apply,positionId,settleDate);
				if(apply.getSettlementCount()==null||apply.getSettlementCount().intValue() == 0){
					this.setTransientVar("type", "N");
					this.setTransientVar("settleDate", settleDate);
				}else{
					this.setTransientVar("apply", apply);
					this.setTransientVar("settleDate", settleDate);
				}
			}
		}
		return success();
	}

	/**
	 * 外包公司发起佣金结算申请
	 * @return
	 */
	public synchronized Object actApply() {
		String positionId = this.getPositionId();
		String settlementMonth = request("settlementMonth").stringValue();
		logger.info("外包公司发起佣金结算申请 -" + this.getUserId() + " ,positionId: " + positionId + " , settlementMonth: " + settlementMonth);
		synchronized (APPLY_LOCK) {
			logger.info("成功获取APPLY_LOCK同步锁，开始执行同步代码块");
			String applyFlag = AgentCommissionFeeHandler.getInstance().getApplyFlag(positionId, settlementMonth);
			if (!applyFlag.equals("T")) {
				this.setTransientVar("settleDate", settlementMonth);
				this.setTransientVar("type", applyFlag);
			} else {
				AgentCommissionApply apply = new AgentCommissionApply();

				String agentCode = request("agentCode").stringValue();
				String agentName = request("agentName").stringValue();
				String applyState = request("applyState").stringValue();

				//佣金产生日期
				Integer settlementCount = request("settlementCount").intValue();
				double commission = request("commission").doubleValue();

				//	String applyDate=request("applyDate").stringValue();
				apply.setCommission(BigDecimal.valueOf(commission));
				apply.setAgentCode(agentCode);
				apply.setAgentName(agentName);
				apply.setApplyDate(DateUtils.getBusinessDate("0001"));
				apply.setApplyer(this.getUserId());
				apply.setApplyState(applyState);
				apply.setSettlementCount(settlementCount);
				apply.setSettlementMonth(settlementMonth);
				AgentCommissionFeeHandler.getInstance().Apply(apply);

				this.setTransientVar("settleDate", settlementMonth);
				this.setTransientVar("type", "applySave");
			}
			logger.info("actApply方法执行完成，释放APPLY_LOCK同步锁");
			return success();
		}
	}
	/**
	 * 专员、外包公司根据ID查询申请以及明细
	 * @return
	 */
	public Object actViewCommissionapply(){
		this.validateAuth("'5000000202','5000000206'");//漏洞修复，只有具备“我的服务费结算申请”或“服务费管理台账”菜单权限的岗位才能访问该方法接口

		String id=request("id").stringValue();
		AgentCommissionApply apply =AgentCommissionFeeHandler.getInstance().getAgentCommissionApplyById(id);
		if(apply!=null){
			String settlementMonth = apply.getSettlementMonth();
			String agentCode =apply.getAgentCode();
			List l = AgentCommissionFeeHandler.getInstance().getCommissionListByApply(id);
			this.setTransientVar("apply", apply);
			this.setTransientVar("commissionFees", l);
			this.setTransientVar("applyState", apply.getApplyState());
			
		}
		return success();
	}
	/**
	 * 佣金结算审批拒绝
	 * @return
	 */
	public Object actReject(){
		String id =request("id").stringValue();
		
		String approvalMemo = request("approvalMemo").stringValue();
		
		if(id!=null){
			if( AgentCommissionFeeHandler.getInstance().isCheck(id)){
				AgentCommissionFeeHandler.getInstance().rejectApply(id,this.getUserId(),approvalMemo);
			}else{
	        	this.setTransientVar("type", "NoCheck");
	    		
	        }
		}
		return actViewCommissionapply();
	}
	/**
	 * 佣金结算审批通过
	 * @return
	 */
	public Object actApprove(){
		//AgentCommissionApply apply = new AgentCommissionApply();
		String id =request("id").stringValue();
		String applyState="Y";
		String approvalMemo = request("approvalMemo").stringValue();
		
		if(id!=null){
	        if( AgentCommissionFeeHandler.getInstance().isCheck(id)){
	        	AgentCommissionApply apply = (AgentCommissionApply) HibernateTemplateEx.getInstance().get(AgentCommissionApply.class, id);
	        	if(apply.getApplyState().equals("C")){
	        		apply.setApprovalMemo(approvalMemo);
	        		apply.setApprover(this.getUserId());
	        		apply.setApproveDate(DateUtils.getBusinessDate("0001"));
	        		apply.setApplyState(applyState);
			
	        		AgentCommissionFeeHandler.getInstance().updateApply(apply,applyState);
	        	}
	        }else{
	        	this.setTransientVar("type", "NoCheck");
	    		
	        }
		}
		return actViewCommissionapply();
	}
	

	/**
	 * 外包专员复核费用
	 * @return
	 */
	public Object actFeeCheck(){
		String feeId=request("feeId").stringValue();
		String userId = this.getUserId();
		if(!StringUtils.isNullOrEmpty(feeId)){
			AgentCommissionFeeHandler.getInstance().feeCheck(feeId,userId);
		}
		this.setTransientVar("redirect","/collection/agentcommission/adjustlist.jsp?objectName=AgentCommissionFee&objectEvent=QueryAdjust");
		
		return finish();
	}
	
	public Object actBatchFeeCheck(){

		String[] feeIdList = request("feeIdList").stringArrayValue();
		if(feeIdList!=null&&feeIdList.length>0){
			String userId = this.getUserId();
			
			AgentCommissionFeeHandler.getInstance().batchFeeCheck(feeIdList,userId);
		}
		this.setTransientVar("redirect","/collection/agentcommission/adjustlist.jsp?objectName=AgentCommissionFee&objectEvent=QueryAdjust");
		
		return finish();
	}
	/**
	 * 调整申请页面
	 * @return
	 */
	public Object actPreAdjust(){
		String applyId=request("applyId").stringValue();
		String adjustType=request("adjustType").stringValue();
		AgentCommissionAdjust adjust = AgentCommissionFeeHandler.getInstance().initAdjust(applyId,adjustType);
		this.setTransientVar("adjust", adjust);
		List angentList = AgentCommissionFeeHandler.getInstance().getPositionList();
		this.setTransientVar("angentList", angentList);
		
		return success();
	}
	
	/**
	 * 调整申请处理
	 * @return
	 * @throws ParseException
	 */
	public Object actAdjust() throws ParseException{
		
		String applyId =request("applyId").stringValue();
		String adjustType =request("adjustType").stringValue();
		String adjustAgentCode =request("adjustAgentCode").stringValue();
		double adjustAmt=request("adjustAmt").doubleValue();
		double adjustRate=request("adjustRate").doubleValue();
		double adjustCommission=request("adjustCommission").doubleValue();
		String adjustPaymentDate =request("adjustPaymentDate").stringValue();
		String adjustMemo =request("adjustMemo").stringValue();
		AgentCommissionAdjust adjust = new AgentCommissionAdjust();
		adjust.setAdjustAgentCode(adjustAgentCode);
		adjust.setAdjustAmt(adjustAmt);
		adjust.setAdjustCommission(adjustCommission);
		adjust.setAdjustMemo(adjustMemo);
		adjust.setAdjustPaymentDate(DateUtils.parse(adjustPaymentDate, "yyyy-MM-dd"));
		adjust.setAdjustRate(adjustRate);
		adjust.setAdjustState("P");
		adjust.setAdjustType(adjustType);
		adjust.setAdjuster(this.getUserId());
		adjust.setAdjustDate(DateUtils.getBusinessDate("0001"));
		adjust.setApplyId(applyId);
		AgentCommissionFeeHandler.getInstance().adjust(adjust);
		String path = this.getRequest().getContextPath();
		String baseUrl =  this.getRequest().getScheme()+"://"+ this.getRequest().getServerName()+":"+ this.getRequest().getServerPort()+path+"/";
		AgentCommissionFeeHandler.getInstance().sendMessgeManage(adjust,baseUrl);
		this.setTransientVar("type", "applySave");
		return success();
	}
	
	/**
	 * 外包专员查询自己的调整申请
	 * @return
	 */
	public Object actQueryAdjustApply(){
		String adjustState =request("adjustState").stringValue();
		String adjustDate1=request("adjustDate1").stringValue();
		String adjustDate2=request("adjustDate2").stringValue();
		String contractNo=request("contractNo").stringValue();
		String agentId=request("agentId").stringValue();
		String init=request("init").stringValue();
		if(!"false".equals(init)){
			adjustState = "P";
		}
		String userId = this.getUserId();
		SQL sql =AgentCommissionFeeHandler.getInstance().actQueryAdjustApply(userId,adjustState,adjustDate1,adjustDate2,contractNo,agentId);
		this.makePagerNew_SQL(sql);
		this.loadDsMeta();
		this.setTransientVar("adjustState", adjustState);
		this.setTransientVar("adjustDate2", adjustDate2);
		this.setTransientVar("adjustDate2", adjustDate2);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("agentId", agentId);

		SQL agentSql = SQL.begin().sql("select a from AgentInfomation a order by nlssort(a.agentName,'NLS_SORT=SCHINESE_PINYIN_M') asc").end();
		List<?> agentList = HibernateTemplateEx.getInstance().findByHQL(agentSql);
		Map<String, String> agentInfoMap = new LinkedHashMap<String, String>();
		for(Iterator<?> it = agentList.iterator(); it.hasNext();){
			AgentInfomation agent = (AgentInfomation)it.next();
			agentInfoMap.put(agent.getAgentId(), agent.getAgentName());
		}
		this.setTransientVar("agentInfoMap", agentInfoMap);
		
		return success();
	}
	
	/**
	 * 审批岗位查看所有的调整申请
	 * @return
	 */
	public Object actQueryAdjustCommission(){
		String adjustState =request("adjustState").stringValue();
		String adjustDate1=request("adjustDate1").stringValue();
		String adjustDate2=request("adjustDate2").stringValue();
		String contractNo=request("contractNo").stringValue();
		String agentId=request("agentId").stringValue();
		String init=request("init").stringValue();
		if(!"false".equals(init)){
			adjustState = "P";
		}
		SQL sql =AgentCommissionFeeHandler.getInstance().actQueryAdjustApply(adjustState,adjustDate1,adjustDate2,contractNo,agentId);
		this.makePagerNew_SQL(sql);
		this.loadDsMeta();
		this.setTransientVar("adjustState", adjustState);
		this.setTransientVar("adjustDate1", adjustDate1);
		this.setTransientVar("adjustDate2", adjustDate2);
		this.setTransientVar("contractNo", contractNo);
		this.setTransientVar("agentId", agentId);

		SQL agentSql = SQL.begin().sql("select a from AgentInfomation a order by nlssort(a.agentName,'NLS_SORT=SCHINESE_PINYIN_M') asc").end();
		List<?> agentList = HibernateTemplateEx.getInstance().findByHQL(agentSql);
		Map<String, String> agentInfoMap = new LinkedHashMap<String, String>();
		for(Iterator<?> it = agentList.iterator(); it.hasNext();){
			AgentInfomation agent = (AgentInfomation)it.next();
			agentInfoMap.put(agent.getAgentId(), agent.getAgentName());
		}
		this.setTransientVar("agentInfoMap", agentInfoMap);
		
		return success();
	}
	
	/**
	 * 查看调整申请详情
	 * @return
	 */
	public Object actViewAdjustApply(){
		String id = request("id").stringValue();
		AgentCommissionAdjust adjustApply= AgentCommissionFeeHandler.getInstance().getAgentCommissionAdjustById(id);
		if(adjustApply!=null){
			String applyid = adjustApply.getApplyId();
			String adjustid =adjustApply.getAdjustId();
			Map applyFee =AgentCommissionFeeHandler.getInstance().getAgentCommissionFeeById(applyid);
			Map adjustFee =AgentCommissionFeeHandler.getInstance().getAgentCommissionFeeById(adjustid);
			this.setTransientVar("adjustApply", adjustApply);
			this.setTransientVar("applyFee", applyFee);
			this.setTransientVar("adjustFee", adjustFee);
			
		}
		return success();
	}
	
	/**
	 * 
	 * @return
	 */
	public Object actAdjustApprove(){
		String id = request("id").stringValue();
		AgentCommissionAdjust adjustApply= AgentCommissionFeeHandler.getInstance().getAgentCommissionAdjustById(id);
		if(adjustApply!=null){
			if(adjustApply.getAdjustState().equals("P")){
				AgentCommissionFeeHandler.getInstance().adjustApprove(adjustApply,this.getUserId());
			}
		}
		
		return  actViewAdjustApply();
	}
	
	/**
	 * 
	 * @return
	 */
	public Object actAdjsutReject(){
		String id = request("id").stringValue();
		AgentCommissionAdjust adjustApply= AgentCommissionFeeHandler.getInstance().getAgentCommissionAdjustById(id);
		if(adjustApply!=null){
			if(adjustApply.getAdjustState().equals("P")){
				AgentCommissionFeeHandler.getInstance().adjustReject(adjustApply,this.getUserId());
			}
		}
		
		return  actViewAdjustApply();
	}
	/**
	 * 导出佣金费用
	 * @return
	 */
	public Object actExportCommissionFee(){
		
		String type = request("type").stringValue();
		String contractNo=request("contractNo").stringValue();
		String settleDate1=request("settleDate1").stringValue();
		String settleDate2=request("settleDate2").stringValue();
		
		//佣金产生日期,月
		String settleDate=request("settleDate").stringValue();
		String settleState =request("settleState").stringValue();
		String agentCode =request("agentCode").stringValue();
		String positionId = this.getPositionId();
		String userId = this.getUserId();
		 
		if(type!=null&&!"".equals(type)){
			List fees = AgentCommissionFeeHandler.getInstance().getExportCommissionFee(userId,positionId,type,agentCode,contractNo,settleDate,settleDate1,settleDate2,settleState);
			downToPc(fees,type);
		}
		
		return success();
	}
	
	private void downToPc(List feeList,String type){
		if(type!=null&&!"".equals(type)){
			OutputStream out=null;
			try{
				HSSFWorkbook wb =  AgentCommissionFeeHandler.getInstance().ParaseToXLS(type, feeList);
				setContentType("text/plain;charset=UTF-8");
				setHeader("Content-disposition", "attachment;filename=OutsourcingChargeSettle.xls");	
				out= getResponse().getOutputStream();
				wb.write(out);
			}catch(Exception e){
				logger.error("导出异常："+e.getMessage(),e);
			}finally{
				if(out!=null){
					try {
						out.close();
					} catch (IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
			
		}
	}
	public Object actExportApply(){
		
		String id = request("id").stringValue();
		String type = request("type").stringValue();
		
		//AgentCommissionApply apply =AgentCommissionFeeHandler.getInstance().getAgentCommissionApplyById(id);
		if(id!=null){
//			String month = apply.getSettlementMonth();
//			String agentCode = apply.getAgentCode();
			List fees = AgentCommissionFeeHandler.getInstance().getExportCommissionFeeByApply(id);
			downToPc(fees,type);
		}
		return success();
	}


	private void validateAuth(String modelId){
		SQL validSql = SQL.begin().sql("SELECT model_id FROM SM_ROLE_MODEL srm ,SM_ROLE_POSITION srp WHERE srm.ROLE_ID = srp.ROLE_ID AND srp.POSITION_ID = ? and srm.model_id in ("+ modelId +")", this.getPositionId()).end();
		List validList = JdbcTemplateEx.getInstance().find(validSql);
		if(validList != null && validList.size()>0){

		}else{
			try {
				this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问</font></b>");
				throw Exceptions.code("越权访问");
			} catch (IOException e) {
				e.printStackTrace();
				success();
			}
		}
	}
}
