package net.atos.wcs.batch.commission;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;

public class AgentCommissionHandler extends EntityDao {
	
	private static AgentCommissionHandler _inst;
	private static Object _obj = new Object();
	
	public static AgentCommissionHandler getInstance(){
		if(_inst == null){
			synchronized (_obj) {
				if(_inst == null)
					_inst = new AgentCommissionHandler();
			}
		}
		return _inst;
	}
	
	public List getAgentCommission(String yearMonth) throws ParseException{
		String startDt = getMonthFirstDay(yearMonth);
		String endDt = getMonthEndDay(yearMonth);
		SQL sql = SQL.begin().sql(" select A1.AGENT_CODE,A1.RECEIPT_AMT,")
		.sql(" CASE WHEN A1.HAND = 1 THEN A1.RECEIPT_AMT * PAR.RATE_FIRST/100")
		.sql(" WHEN A1.HAND = 2 THEN A1.RECEIPT_AMT * PAR.RATE_SECOND/100")
		.sql(" WHEN A1.HAND = 3 THEN A1.RECEIPT_AMT * PAR.RATE_THIRD/100")
		.sql(" WHEN A1.HAND = 4 THEN A1.RECEIPT_AMT * PAR.RATE_FOUR/100")
		.sql(" WHEN A1.HAND = 5 THEN A1.RECEIPT_AMT * PAR.RATE_FIVE/100")
		.sql(" WHEN A1.HAND = 6 THEN A1.RECEIPT_AMT * PAR.RATE_SIX/100")
		.sql(" WHEN A1.HAND = 7 THEN A1.RECEIPT_AMT * PAR.RATE_SEVEN/100")
		.sql(" WHEN A1.HAND = 8 THEN A1.RECEIPT_AMT * PAR.RATE_EIGHT/100")
		.sql(" END COMMISSION")
		.sql(" from (select POC.AGENT_CODE,")
		.sql(" SUM(RP.RECEIPT_AMT) RECEIPT_AMT,POC.HAND")
		.sql(" FROM PM_OUTSOURCE_CASE POC, CM_CASE_SUM CCS, RECEIVABLE_PAID RP")
		.sql(" WHERE  (RP.RECEIPT_DTE between POC.PLAC_DATE  AND POC.DUE_DATE)")
		.sql(" AND POC.CASE_ID = CCS.CASE_ID")
		.sql(" AND CCS.CONTRACT_ID = RP.CONTRACT_ID")
		.sql(" AND POC.STATUS = 'R'")
		.sql(" AND POC.DUE_DATE between TO_DATE (?, 'YYYY-MM-DD') and  TO_DATE (?, 'YYYY-MM-DD')",startDt,endDt)
		.sql(" GROUP BY POC.AGENT_CODE,POC.HAND) a1,PM_AGENT_RATE par where a1.AGENT_CODE = par.AGENT_ID")
		.end();
		List list = getJdbcTemplateEx().find(sql);
		return list;
	}
	
	public String getPreviousMonth(Calendar cl) throws ParseException{
		cl.add(Calendar.MONTH, -1);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
		String  previousMonth = sdf.format(cl.getTime());
		return previousMonth;
	}
	
	public String getMonthFirstDay(String yearMonth) throws ParseException{
		return yearMonth+"-01";
	}
	
	public String getMonthEndDay(String yearMonth) throws ParseException{
		Calendar cal2 = Calendar.getInstance();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
		Date first = sdf.parse(yearMonth);
		cal2.setTime(first);
		cal2.add(Calendar.MONTH, 1);
		cal2.set(Calendar.DAY_OF_MONTH, 1);
		cal2.add(Calendar.DAY_OF_MONTH, -1);
		SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
		return sdf2.format(cal2.getTime());
	}
}
