package workbench.functions.reui.server;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.jms.Session;

import org.apache.log4j.Logger;
import org.dom4j.DocumentException;

import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.RuleSetInfo;
import workbench.entities.generated.RuleSetTypeInfo;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.reui.REUIConstant;
import workbench.functions.reui.RuleSetHandler;
import workbench.functions.reui.bean.ConditionInput;
import workbench.functions.reui.bean.ResultInput;
import workbench.functions.reui.bean.RuleSet;
import workbench.functions.reui.bean.Table;
import workbench.functions.reui.helper.DroolsHelper;
import workbench.functions.reui.helper.RuleSetHelper;

public class RuleSetEditWebAction extends DaoWebAction implements REUIConstant {
	
	static Logger logger = Logger.getLogger(RuleSetEditWebAction.class);
	
	/**
	 * 编辑历史规则
	 * 
	 * @return
	 * @throws ClassNotFoundException
	 * @throws DocumentException
	 * @throws IOException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	public Object actViewHisRuleDetail() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String ruleKey = request("ruleKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSetFromHis4Edit(ruleType, ruleKey, user);
		getRequest().setAttribute("const", RuleSetHandler.getInstance().getConstant());
		getRequest().setAttribute("deployMethod",  ruleSet.getRuleSetInfo().getDeployMethod());
		getRequest().setAttribute("preDeployTime", RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getPreDeployTime()));
		getRequest().setAttribute("modifyInfo", ruleSet.getRuleSetInfo().getModifyUser() + " / " + RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getModifyTime()));
		getRequest().setAttribute("approveInfo", ruleSet.getRuleSetInfo().getApproveUser() + " / " + RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getApproveTime()));
		getRequest().setAttribute("rules", RuleSetHandler.getRuleSetTypeInfos().iterator());
		getRequest().setAttribute("ruleKey", ruleSet.getRuleSetInfo().getSeq());
		getRequest().setAttribute("ruleType", ruleSet.getRuleSetTypeInfo().getSeq());
		getRequest().setAttribute("note", ruleSet.getRuleSetTypeInfo().getRuleSetName());
		getRequest().setAttribute("description", ruleSet.getRuleSetTypeInfo().getDescription());
		getRequest().setAttribute("status", ruleSet.getStatus());
		getRequest().setAttribute("entities", RuleSetHandler.getInstance().getEntities(ruleSet).iterator());
		getRequest().setAttribute("results", RuleSetHandler.getInstance().getResultDefs(ruleSet).iterator());
		getRequest().setAttribute("tables", RuleSetHandler.getInstance().getTables(ruleSet).iterator());
		getRequest().setAttribute("RULE_STATUS_CANCEL_DEPLOY_APPLIED", RULE_STATUS_CANCEL_DEPLOY_APPLIED);
		getRequest().setAttribute("RULE_STATUS_DEPLOY", RULE_STATUS_DEPLOY);
		getRequest().setAttribute("RULE_STATUS_DEPLOY_APPLIED", RULE_STATUS_DEPLOY_APPLIED);
		getRequest().setAttribute("RULE_STATUS_MODIFIED", RULE_STATUS_MODIFIED);
		getRequest().setAttribute("RULE_STATUS_UNMODIFIED", RULE_STATUS_UNMODIFIED);
		return success();
	}
	
	/**
	 * 编辑规则
	 * 
	 * @return
	 * @throws ClassNotFoundException
	 * @throws DocumentException
	 * @throws IOException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	public Object actViewRuleDetail() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String ruleKey = request("ruleKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, ruleKey, user);
		getRequest().setAttribute("const", RuleSetHandler.getInstance().getConstant());
		getRequest().setAttribute("deployMethod",  ruleSet.getRuleSetInfo().getDeployMethod());
		getRequest().setAttribute("preDeployTime", RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getPreDeployTime()));
		getRequest().setAttribute("modifyInfo", ruleSet.getRuleSetInfo().getModifyUser() + " / " + RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getModifyTime()));
		getRequest().setAttribute("approveInfo", ruleSet.getRuleSetInfo().getApproveUser() + " / " + RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getApproveTime()));
		getRequest().setAttribute("rules", RuleSetHandler.getRuleSetTypeInfos().iterator());
		getRequest().setAttribute("ruleKey", ruleSet.getRuleSetInfo().getSeq());
		getRequest().setAttribute("ruleType", ruleSet.getRuleSetTypeInfo().getSeq());
		getRequest().setAttribute("note", ruleSet.getRuleSetTypeInfo().getRuleSetName());
		getRequest().setAttribute("description", ruleSet.getRuleSetTypeInfo().getDescription());
		getRequest().setAttribute("status", ruleSet.getStatus());
		getRequest().setAttribute("entities", RuleSetHandler.getInstance().getEntities(ruleSet).iterator());
		getRequest().setAttribute("results", RuleSetHandler.getInstance().getResultDefs(ruleSet).iterator());
		getRequest().setAttribute("tables", RuleSetHandler.getInstance().getTables(ruleSet).iterator());
		getRequest().setAttribute("RULE_STATUS_CANCEL_DEPLOY_APPLIED", RULE_STATUS_CANCEL_DEPLOY_APPLIED);
		getRequest().setAttribute("RULE_STATUS_DEPLOY", RULE_STATUS_DEPLOY);
		getRequest().setAttribute("RULE_STATUS_DEPLOY_APPLIED", RULE_STATUS_DEPLOY_APPLIED);
		getRequest().setAttribute("RULE_STATUS_MODIFIED", RULE_STATUS_MODIFIED);
		getRequest().setAttribute("RULE_STATUS_UNMODIFIED", RULE_STATUS_UNMODIFIED);
		return success();
	}
	

	public Object actViewHistoriedRules() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleKey = request("ruleKey").stringValue();
		RuleSetTypeInfo ruleSetTypeInfo = (RuleSetTypeInfo) EntityManager.get(RuleSetTypeInfo.class, ruleKey);
		List list = new ArrayList(ruleSetTypeInfo.getRuleSets());
		Collections.sort(list, new Comparator(){
			public int compare(Object o1, Object o2) {
				return ((RuleSetInfo) o1).getSeq().compareTo(((RuleSetInfo) o2).getSeq());
			}
		});
		getRequest().setAttribute("ruleSetName", ruleSetTypeInfo.getRuleSetName());
		getRequest().setAttribute("version", ruleSetTypeInfo.getCurRuleSetSeq());
		getRequest().setAttribute("rules", list.iterator());
		getRequest().setAttribute("ruleType", ruleSetTypeInfo.getSeq());
		return success();
	}

	public Object actViewScript() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		String content = DroolsHelper.getDrl(ruleSet);
		String c2 = DroolsHelper.content4View(content);
		System.out.println(c2);
		
		logger.debug(c2);
		
		getRequest().setAttribute("content", c2);
		getRequest().setAttribute("result", DroolsHelper.check(content));
		return actViewRuleDetail();
	}
	
	public Object actCreateTable() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableNote").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().addTable(ruleSet, tableName,ruleType);
		actViewRuleDetail();
		return success();
	}

	public Object actRemoveTable() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().removeTable(ruleSet, tableName,ruleType);
		actViewRuleDetail();
		return success();
	}
	
	public Object actViewTableConditionDef() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		getRequest().setAttribute("ruleType", ruleType);
//		getRequest().setAttribute("ruleKey", ruleType);
		getRequest().setAttribute("tableName", tableName);
		getRequest().setAttribute("tableNote", RuleSetHandler.getInstance().getTable(ruleSet, tableName).getName());
		getRequest().setAttribute("entities", RuleSetHandler.getInstance().getEntities(ruleSet).iterator());
		getRequest().setAttribute("condDefs", RuleSetHandler.getInstance().getConditionDefs(ruleSet, tableName).iterator());
		return success();
	}
	
	public Object actAddConditionDef() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String attrName = request("attrName").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().addConditionDef(ruleSet, tableName, attrName,ruleType);
		actViewTableConditionDef();
		return success();
	}
	
	public Object actRemoveConditionDef() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String conditionKey = request("conditionKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().removeConditionDef(ruleSet, tableName, conditionKey,ruleType);
		actViewTableConditionDef();
		return success();
	}
	
	public Object actConditionDefUp() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String conditionKey = request("conditionKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().conditionDefUp(ruleSet, tableName, conditionKey,ruleType);
		actViewTableConditionDef();
		return success();
	}
	
	public Object actConditionDefDown() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String conditionKey = request("conditionKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().conditionDefDown(ruleSet, tableName, conditionKey,ruleType);
		actViewTableConditionDef();
		return success();
	}
	
	public Object actViewTable() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleKey = request("ruleKey").stringValue();
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		getRequest().setAttribute("ruleKey", ruleKey);
		getRequest().setAttribute("ruleType", ruleType);
		getRequest().setAttribute("tableName", tableName);
		List results = RuleSetHandler.getInstance().getResultDefs(ruleSet);
		List condDefs = RuleSetHandler.getInstance().getConditionDefs(ruleSet, tableName);
		getRequest().setAttribute("colSize", String.valueOf(results.size() + condDefs.size() + 1));
		getRequest().setAttribute("tableNote", RuleSetHandler.getInstance().getTable(ruleSet, tableName).getName());
		getRequest().setAttribute("results", results.iterator());
		getRequest().setAttribute("condDefs", condDefs.iterator());
		getRequest().setAttribute("condInputs", RuleSetHandler.getInstance().getConditionInputs(condDefs, new HashMap()).iterator());
		getRequest().setAttribute("resultInputs", RuleSetHandler.getInstance().getResultInputs(results, new HashMap()).iterator());
		getRequest().setAttribute("rows", RuleSetHandler.getInstance().getRows(ruleSet, tableName, condDefs, results).iterator());
		getRequest().setAttribute("scrolltop", request("scrolltop").stringValue());
		return success();
	}
	

	public Object actMoveTo() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String rowKey = request("rowKey").stringValue();
		int targetRowNum = Integer.parseInt(request("targetRowNum").stringValue());
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().moveTo(ruleSet, tableName, rowKey, targetRowNum,ruleType);
		actViewTable();
		return success();
	}
	
	
	
	public Object actRowUp() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String rowKey = request("rowKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().rowUp(ruleSet, tableName, rowKey,ruleType);
		actViewTable();
		return success();
	}
	
	public Object actRowDown() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String rowKey = request("rowKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().rowDown(ruleSet, tableName, rowKey,ruleType);
		actViewTable();
		return success();
	}
	
	public Object actRemoveRow() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String rowKey = request("rowKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().removeRow(ruleSet, tableName, rowKey,ruleType);
		actViewTable();
		return success();
	}
	
	//colin modify start
	public Object actRecoverRow() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String rowKey = request("rowKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().recoverRow(ruleSet, tableName, rowKey,ruleType);
		getRequest().setAttribute("clientX",request("clientX").stringValue());
		getRequest().setAttribute("divY",request("divY").stringValue());
		actViewTable();
		return success();
	}
	//colin modify end
	
	public Object actAddRow() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		//getRequest().setAttribute("scrollTop", request("scrollTop").stringValue());
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().addRow(ruleSet, tableName, getParamMap(),ruleType);
		actViewTable();
		return success();
	}
	
	public Object actCopyRow() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String copyKey = request("copyKey").stringValue();
		String pasteKey = request("pasteKey").stringValue();
		String pasteSeq = request("pasteSeq").stringValue();
		HashMap copyInfor = new HashMap();
		copyInfor.put("copyKey", copyKey);
		copyInfor.put("pasteKey", pasteKey);
		copyInfor.put("pasteSeq", pasteSeq);
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().copyRow(ruleSet, tableName, copyInfor,ruleType);
		getRequest().setAttribute("scrolltop", request("scrolltop").stringValue());
		getRequest().setAttribute("copyRowKey",copyKey);
		actViewTable();
		return success();
	}
	
	public Object actModifyTableName() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String tableNote = request("tableNote").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().modifyTableName(ruleSet, tableName, tableNote,ruleType);
		actViewTable();
		return success();
	}

	public Object actEditRow() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String rowKey = request("rowKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().updateRow(ruleSet, tableName, rowKey, getParamMap(),ruleType);
		getRequest().setAttribute("scrolltop", request("scrolltop").stringValue());
		actViewTable();
		return success();
	}
	
	public Object actEditRowView() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		String rowKey = request("rowKey").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		getRequest().setAttribute("editRow", RuleSetHandler.getInstance().getEditRow(ruleSet, tableName, rowKey));
		getRequest().setAttribute("clientX",request("clientX").stringValue());
		getRequest().setAttribute("divY",request("divY").stringValue());
		actViewTable();
		return success();
	}

	
	public Object actDeployApply() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException, ParseException{
		String ruleType = request("ruleType").stringValue();
		String deployMethod = request("deployMethod").stringValue();
		String deployDate = request("deployDate").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		
		// throw exception when script test failed
		// add by Zhifeng Lu 2010-7-31
		String content = DroolsHelper.getDrl(ruleSet);
		String result = DroolsHelper.check(content);
		if(DroolsHelper.RULE_CHECK_RESULT_SUCCESS.equals(result)) {
			RuleSetHandler.getInstance().ruleSetDeployApply(ruleSet, deployMethod, deployDate,ruleType);
			actViewRuleDetail();
		} else {
			throw Exceptions.code("err.rule.script_check_failed").param("ERROR SOURCE: " + result);
		}
		
		return success();
	}

	public Object actCancelDeployApply() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		String user = getUserId();
		RuleSet ruleSet = RuleSetHandler.getRuleSet4Edit(ruleType, null, user);
		RuleSetHandler.getInstance().ruleSetCancelDeployApply(ruleSet,ruleType);
		actViewRuleDetail();
		return success();
	}


	public HashMap getParamMap(){
		HashMap map = new HashMap();
		Map tempMap = requestParasMap();
		for (Iterator iter = requestParasMap().keySet().iterator(); iter.hasNext();) {
			String key = iter.next().toString();
			if(key.startsWith(ResultInput.PREFIX) || key.startsWith(ConditionInput.PREFIX)) map.put(key, tempMap.get(key));
		}
		return map;
	}
}
