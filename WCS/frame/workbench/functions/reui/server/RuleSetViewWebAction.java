package workbench.functions.reui.server;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;

import org.dom4j.DocumentException;

import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.reui.RuleSetHandler;
import workbench.functions.reui.bean.RuleSet;
import workbench.functions.reui.bean.Table;
import workbench.functions.reui.export.RuleSetExportHelper;
import workbench.functions.reui.helper.RuleSetHelper;

public class RuleSetViewWebAction extends DaoWebAction {

	/**
	 * 查看当前版本的规则集
	 * 直接从数据库中获得当前版本
	 *
	 *
	 * @return
	 * @throws ClassNotFoundException
	 * @throws DocumentExceptionda
	 * @throws IOException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	public Object actViewRuleDetail() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		RuleSet ruleSet = RuleSetHandler.getCurrentRuleSet4View(ruleType);
		getRequest().setAttribute("const", RuleSetHandler.getInstance().getConstant());

		if(ruleSet.getRuleSetInfo() != null) {
			getRequest().setAttribute("curRuleSetSeq", ruleSet.getRuleSetInfo().getSeq());
			getRequest().setAttribute("deployMethod", ruleSet.getRuleSetInfo().getDeployMethod());
			getRequest().setAttribute("modifyInfo", ruleSet.getRuleSetInfo().getModifyUser() + " / " + RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getModifyTime()));
			getRequest().setAttribute("approveInfo", ruleSet.getRuleSetInfo().getApproveUser() + " / " + RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getApproveTime()));
			getRequest().setAttribute("ruleKey", ruleSet.getRuleSetInfo().getSeq());
			getRequest().setAttribute("deployTime", RuleSetHelper.getDateStr(ruleSet.getRuleSetInfo().getDeployTime()));
		}

		getRequest().setAttribute("rules", RuleSetHandler.getRuleSetTypeInfos().iterator());
		getRequest().setAttribute("ruleType", ruleType);
		getRequest().setAttribute("note", ruleSet.getRuleSetTypeInfo().getRuleSetName());
		getRequest().setAttribute("description", ruleSet.getRuleSetTypeInfo().getDescription());
		getRequest().setAttribute("status", ruleSet.getStatus());
		getRequest().setAttribute("entities", RuleSetHandler.getInstance().getEntities(ruleSet).iterator());
		getRequest().setAttribute("results", RuleSetHandler.getInstance().getResultDefs(ruleSet).iterator());
		getRequest().setAttribute("tables", RuleSetHandler.getInstance().getTables(ruleSet).iterator());
		return success();
	}

	public Object actViewTable() throws IOException, ClassNotFoundException, DocumentException, InstantiationException, IllegalAccessException{
		String ruleKey = request("ruleKey").stringValue();
		String ruleType = request("ruleType").stringValue();
		String tableName = request("tableName").stringValue();
		RuleSet ruleSet = RuleSetHandler.getCurrentRuleSet4View(ruleType);
		Table table = RuleSetHandler.getInstance().getTable(ruleSet, tableName);
		getRequest().setAttribute("ruleKey", ruleKey);
		getRequest().setAttribute("ruleType", ruleType);
		getRequest().setAttribute("tableName", tableName);
		List results = RuleSetHandler.getInstance().getResultDefs(ruleSet);
		List condDefs = RuleSetHandler.getInstance().getConditionDefs(ruleSet, tableName);
		getRequest().setAttribute("colSize", String.valueOf(results.size() + condDefs.size() + 1));
		getRequest().setAttribute("tableNote", table.getName());
		getRequest().setAttribute("results", results.iterator());
		getRequest().setAttribute("condDefs", condDefs.iterator());
		getRequest().setAttribute("condInputs", RuleSetHandler.getInstance().getConditionInputs(condDefs, new HashMap()).iterator());
		getRequest().setAttribute("resultInputs", RuleSetHandler.getInstance().getResultInputs(results, new HashMap()).iterator());
		getRequest().setAttribute("rows", RuleSetHandler.getInstance().getRows(ruleSet, tableName, condDefs, results).iterator());
		return success();
	}

	public Object actExportRuleDetail() throws ClassNotFoundException, DocumentException, IOException, InstantiationException, IllegalAccessException{
		String ruleType = request("ruleType").stringValue();
		RuleSet ruleSet = RuleSetHandler.getCurrentRuleSet4View(ruleType);
		if(ruleSet.getRuleSetInfo()==null || ruleSet.getRuleSetContent().getTables().size()<1) {
			throw Exceptions.code("err.rule.no_table_to_export");
		}
		ByteArrayOutputStream out = new RuleSetExportHelper().export(ruleSet);
		ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
		downLoadFileToPC(in, ruleSet.getRuleSetTypeInfo().getRuleSetName() + "_" + ruleSet.getRuleSetInfo().getSeq() + ".xls");
		return success();
	}

	private void downLoadFileToPC(InputStream in, String fileName) throws IOException{

		this.setContentType("application/vnd.ms-excel;charset=GBK");
		this.setHeader("Content-disposition", "attachment;filename=" + fileName);
		OutputStream out=null;
		try {
			byte[]  b=new byte[1024];
			int cnt =0;
			out=getResponse().getOutputStream();
			while(true){
				 cnt = in.read(b);
				if(cnt == -1) break;
				out.write(b, 0, cnt);
			}
		} finally {
			if(in != null) in.close();
			if(out!=null)
				  out.close();
		}

	}


	
}
