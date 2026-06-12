package workbench.functions.reui.helper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import net.atos.wcs.CommonUtils;

import org.apache.log4j.Logger;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.BeanLoader;
import workbench.core.services.EntityManager;
import workbench.entities.generated.RuleSetInfo;
import workbench.entities.generated.RuleSetTypeInfo;
import workbench.functions.reui.bean.ConditionCell;
import workbench.functions.reui.bean.ConditionDef;
import workbench.functions.reui.bean.Entity;
import workbench.functions.reui.bean.ResultCell;
import workbench.functions.reui.bean.ResultDef;
import workbench.functions.reui.bean.Row;
import workbench.functions.reui.bean.RuleSet;
import workbench.functions.reui.bean.Table;
import workbench.functions.rule.IRuleManager;

import com.atos.batch.ApplicationInstance;

public class DroolsHelper {

	public static String RULE_CHECK_RESULT_SUCCESS = "Test Successfully!";
	
	static Logger logger = Logger.getLogger(DroolsHelper.class);
	private static boolean generateScript=false;
	
	public static void deployAll() throws IllegalArgumentException, InstantiationException, IllegalAccessException, ClassNotFoundException {
//		Session session = HibernateTemplateEx.getInstance().getSession(true);
		try {
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable(){
				public Object doInHibernate(Session session) throws HibernateException {
					IRuleManager ruleManager;
					if(CommonUtils.isWebApp()){
						ruleManager = (IRuleManager) BeanLoader.getBean("ruleManager");
					}
					else{
					   ruleManager = (IRuleManager) ApplicationInstance.ctx.getBean("ruleManager");
					}
					List list = HibernateTemplateEx.getInstance().find("from RuleSetTypeInfo");
					RuleSetTypeInfo ruleSetTypeInfo = null;
					long time = 0;
					for (Iterator iter = list.iterator(); iter.hasNext();) {
						try {
							time = System.currentTimeMillis();
							ruleSetTypeInfo = (RuleSetTypeInfo) iter.next();
							if (ruleSetTypeInfo.getCurRuleSetSeq() == null) continue;
							String content = null;
							//String content = getRuleStr(ruleSetTypeInfo.getCurRuleSetSeq());
							if(generateScript)
								content = getRuleStr(ruleSetTypeInfo.getCurRuleSetSeq());
							else
								content = ruleSetTypeInfo.getScriptContent();
							
							boolean flag = ruleManager.deploy(ruleSetTypeInfo.getSeq(), content);
							if(!flag) throw new Exception();
							System.out.println("Deploy Successfully! " + ruleSetTypeInfo.getSeq() + ":" + ruleSetTypeInfo.getCurRuleSetSeq() + ":" + (System.currentTimeMillis() - time) + "ms");
						} catch (Exception e) {
							System.out.println("Deploy Faild! " + ruleSetTypeInfo.getSeq() + ":" + ruleSetTypeInfo.getCurRuleSetSeq() + "   " + e);
							logger.error("Deploy Faild! " + ruleSetTypeInfo.getSeq() + ":" + ruleSetTypeInfo.getCurRuleSetSeq() + "   " + e);
						}
					}
					return null;
				}
			});
		} finally {
//			if(session != null) session.close();
		}
	}

	public static String getRuleStr(String ruleSetInfoSeq) throws IllegalArgumentException, InstantiationException, IllegalAccessException, ClassNotFoundException {
		RuleSetInfo ruleSetInfo = (RuleSetInfo) EntityManager.get(
				RuleSetInfo.class, ruleSetInfoSeq);
		RuleSet ruleSet = RuleSetHelper.getRuleSet(ruleSetInfo.getRuleSetType(), ruleSetInfo, null);
		return DroolsHelper.getDrl(ruleSet);
	}

	public static String getRuleStr(RuleSetInfo ruleSetInfo) throws IllegalArgumentException, InstantiationException, IllegalAccessException, ClassNotFoundException {
		RuleSet ruleSet = RuleSetHelper.getRuleSet(ruleSetInfo.getRuleSetType(), ruleSetInfo, null);
		return DroolsHelper.getDrl(ruleSet);
	}

	
	public static String getDrl(RuleSet ruleSet) throws InstantiationException, IllegalAccessException, ClassNotFoundException {

		String drl = "package " + ruleSet.getPkg() + ";\n\n";
		SimpleDateFormat smp = new SimpleDateFormat("yyyy-MM-dd");
		Iterator entityIter = ruleSet.getEntityMap().values().iterator();
		Iterator resultIter = ruleSet.getResultDefMap().values().iterator();

		HashMap myEntityMap = new HashMap();
		HashMap myResultMap = new HashMap();

		while (entityIter.hasNext()) {
			Entity entity = (Entity) entityIter.next();
			String cls = entity.getCls();
			drl += "import " + cls + ";\n\n";
			myEntityMap.put(entity.getAlias(), cls.substring(cls
					.lastIndexOf('.') + 1, cls.length()));
			drl += "#" + ruleSet.getRuleSetTypeInfo().getSeq() +"\n";
			drl += "#" + ruleSet.getRuleSetInfo().getSeq() +"\n\n";
		}

		while (resultIter.hasNext()) {
			ResultDef resultDef = (ResultDef) resultIter.next();
			myResultMap.put(resultDef.getKey(), resultDef.getScript());
//					.substring(0, resultDef.getScript().indexOf('(')));
		}

		int maxRowSize = 0;
		ArrayList tableList = new ArrayList(ruleSet.getTableMap().values());
//		for (Iterator iter = tableList.iterator(); iter.hasNext();) {
//			Table table = (Table) iter.next();
//			maxRowSize += table.getRowMap().size();
//		}
		Collections.sort(tableList, new Comparator(){
			public int compare(Object o1, Object o2) {
				Table table1 = (Table)o1;
				Table table2 = (Table)o2;
				return (new Integer(table1.getSeq())).compareTo(new Integer(table2.getSeq()));
			}
		});

		for (Iterator iter = tableList.iterator(); iter.hasNext();) {
			Table table = (Table) iter.next();

			String tableKey = table.getKey();

			HashMap conditionDef = table.getConditionDefMap();

			ArrayList rowList = new ArrayList(table.getRowMap().values());
			Collections.sort(rowList, new Comparator(){
				public int compare(Object o1, Object o2) {
					Row row1 = (Row)o1;
					Row row2 = (Row)o2;
					return (new Integer(row1.getSeq())).compareTo(new Integer(row2.getSeq()));
				}
			});
			Iterator rowListIter = rowList.iterator();

			while (rowListIter.hasNext()) {
				Row row = (Row) rowListIter.next();

//				drl += "#generated from " + row.getSeq() + "\n";
				
				drl += "rule \"TK_" + tableKey + "_TR_" + row.getSeq() + "\"\n";

				drl += "\tsalience " + (++maxRowSize) + "\n";

				drl += "\twhen\n";
				Iterator cellListIter = row.getConditionCellMap().values()
						.iterator();
				
				String whenStr = "";
				String defaultWhenStr = "";
				String[] conditionStrs;
				while (cellListIter.hasNext()) {
					ConditionCell conditionCell = (ConditionCell) cellListIter
							.next();
					ConditionDef c = (ConditionDef) conditionDef
							.get(conditionCell.getKey());
					String attr = c.getAttribute().getAttr();
					String attr1 = attr.substring(0, attr.indexOf('.'));
					String cls = myEntityMap.get(attr1).toString();
					defaultWhenStr = "\t\t" + attr1 + ":" + cls + "() \n";
					validDateCell(smp, conditionCell);
					conditionStrs = conditionCell.getOperator().getDrlStr(cls, c, conditionCell.getValue());
					for (int i = 0; i < conditionStrs.length; i++) {
						if(!conditionStrs[i].equals(""))
							whenStr += "\t\t" + conditionStrs[i] + "\n";
					}
				}

				if(whenStr.equals("")) whenStr = defaultWhenStr;
				
				drl += whenStr;
				drl += "\tthen\n";

				Iterator resultCellListIter = row.getResultCellMap().values()
						.iterator();

				while (resultCellListIter.hasNext()) {
					ResultCell resultCell = (ResultCell) resultCellListIter
							.next();

					String script = myResultMap.get(resultCell.getKey())
							.toString();

					drl += "\t\t" + script.replaceAll("@param", resultCell.getValue()) + "\n";
				}

				drl += "end\n\n";
			}

		}

		return drl;
	}
	
	public static void validDateCell(SimpleDateFormat smp, ConditionCell cc)  {
		if("None".equals(cc.getOperator().getNote())) return;
		if(!"date".equals(cc.getConditionDef().getAttribute().getDataType())) return;
		try {
			smp.parse(cc.getValue());
		} catch (ParseException e) {
			logger.error("rulePaseError",e);
			throw new RuntimeException(e);
		}
	}

	public static String check(String content){
		try {
			IRuleManager ruleManager = (IRuleManager) BeanLoader.getBean("ruleManager");
			ruleManager.parseCheck(content);
			return RULE_CHECK_RESULT_SUCCESS;
		} catch (Exception e) {
			return "Test Faild! [" + e.getMessage() + "]";
		}
	}
	
	public static String content4View(String content){
		StringBuffer buffer = new StringBuffer();
		String str = null;
		for (int i = 0; i < content.length(); i++) {
			str = content.substring(i, i+1); 
			if("\t".equals(str)){
				buffer.append("&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;");
			} else if ("\n".equals(str)){
				buffer.append("<BR>");
			} else {
				buffer.append(str);
			}
		}
		return buffer.toString();
	}
	
	public static void toBeDel(String[] args) {
		System.out.println(content4View("123\n234\n456"));
		
	}
}
