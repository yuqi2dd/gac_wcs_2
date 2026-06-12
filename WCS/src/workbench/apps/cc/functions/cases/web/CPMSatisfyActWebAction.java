package workbench.apps.cc.functions.cases.web;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import workbench.apps.cc.functions.conversion.one.ConversionHandler;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.view.ListPageViewer;
import workbench.core.model.view.Pager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;

public class CPMSatisfyActWebAction extends DaoWebAction {

	protected Log logger = LogFactory.getLog(this.getClass());
	
	public Object actCPMSatisfyActList() throws Exception
	{
		ListPageViewer listPageViewer = new ListPageViewer(getList());
		Pager pager = new Pager(listPageViewer, getPageSize());
		pager.setName(PAGER_NAME);
		thisObj.put(PAGER_NAME, pager);
		//setTransientVar("listField",getListField());
		return success();
		
	}
	
	public List getList() throws Exception {
		String caseId=request("caseId").stringValue();
		try {			
			
			/*SQL sql = SQL.begin().sql("select * from CV_SATISFY_ACT where SACT_ACCT_NBR in " +
					"(select acctnbr from cm_account where acct_entity_id in " +
					"(select acct_entity_id from cm_case_acct where case_id=?))",caseId).end();*/
			
			SQL acctnbrSQL = SQL.begin().sql("select acctbank, acctnbr from cm_account where acct_entity_id in ") 
			.sql( "(select acct_entity_id from cm_case_acct where case_id=?)",caseId).end();
			
			ArrayList<ArrayList<String>> list = new ArrayList<ArrayList<String>>();
			List params = JdbcTemplateEx.getInstance().find(acctnbrSQL);

			for (Iterator iterator = params.iterator(); iterator.hasNext();) {
				Map map = (Map) iterator.next();
				
				String acctbank = map.get("acctbank").toString().trim();
				while (acctbank.startsWith("0"))
					acctbank = acctbank.substring(1);
				
				String sql = "select * from CV_CPM_SCCSACTP where SACT_ACCT_BANK_ID=? and SACT_ACCT_NBR=? order by SACT_ACTION_DATE desc,SACT_ACTION_TIME desc";
				SQL querySQL= SQL.begin().sql(sql, acctbank, map.get("acctnbr")).end();
				List queryList;
				try{queryList = JdbcTemplateEx.getInstance4SecondDB().find(querySQL);}
				catch (Exception e){
					throw Exceptions.code("no data: ").param(
							sql);
				}
				for (Iterator iter = queryList.iterator(); iter.hasNext();) {
					
					Map array = (Map) iter.next();
					
					String acctbankId = String.valueOf(array.get("SACT_ACCT_BANK_ID"));			
					acctbankId = this.formatLeftZero(acctbankId, 4);

					String acctnbr = String.valueOf(array.get("SACT_ACCT_NBR"));
					
					String actionDate = String.valueOf(array.get("SACT_ACTION_DATE"));
					String actionTime = String.valueOf(array.get("SACT_ACTION_TIME"));
					String actiondate = this.formatDate(actionDate) + " " + this.formatTime(actionTime);
					
					String actioncode = String.valueOf(array.get("SACT_ACTION_CODE"));
					
					String workcolluserid = String.valueOf(array.get("SACT_WORK_COLL_USER_ID"));
					
					String contactplace = String.valueOf(array.get("SACT_CONTACT_PLACE"));
					
					String person= String.valueOf(array.get("SACT_CONTACT_PERSON"));
					
					String commitdate = String.valueOf(array.get("SACT_COMMIT_DATE"));
					
					commitdate = this.formatDate(commitdate);

					String actionamt = String.valueOf(array.get("SACT_ACTION_AMT"));
					
					String reviewDate = String.valueOf(array.get("SACT_REVIEW_DATE"));
					String reviewTime = String.valueOf(array.get("SACT_REVIEW_TIME"));
					String reviewdate = this.formatDate(reviewDate) + " " + this.formatTime(reviewTime);
					
					String reviewamt = String.valueOf(array.get("SACT_REVIEW_AMT"));
					
					String memoline = "";
					for( int i = 1; i <= 8; i ++)
					{
						String tmp = (String)array.get("SACT_MEMO_LINE"+i);
						if (tmp != null && !"".equals(tmp.trim()))
						{
							memoline += tmp + "<br/>";
						}
					}
					
					String[] values = new String[]{actiondate,contactplace,person,actioncode,commitdate,
							reviewdate,actionamt,acctnbr,workcolluserid,memoline};
							
					
					list.add(ConversionHandler.strArray2List(values));

				}
				
			}

			Comparator<ArrayList<String>> c = new Comparator<ArrayList<String>>() {

				public int compare(ArrayList<String> o1, ArrayList<String> o2) {
					String actionDate1 = o1.get(0);
					String actionDate2 = o2.get(0);
					return actionDate2.compareTo(actionDate1);
				}

			};

			Collections.sort(list, c);

			return list;
			//setTransientVar("list",list);
			
		} catch (Exception e) {
			this.logger.error(e);
			throw e;
		}

	}
	
	/**
	 * 根据页面传递的账户号、银行号查询催收历史
	 * @return
	 * @throws Exception
	 */
	public Object actGetListByAcct() throws Exception {
		String acctnbrStr=request("acctnbr").stringValue();
		String acctbank=request("banknbr").stringValue();
		List list = new ArrayList();
		try {			
				while (acctbank.startsWith("0"))
					acctbank = acctbank.substring(1);
				
				String sql = "select * from CV_CPM_SCCSACTP where SACT_ACCT_BANK_ID=? and SACT_ACCT_NBR=? order by SACT_ACTION_DATE desc,SACT_ACTION_TIME desc";
				SQL querySQL= SQL.begin().sql(sql, acctbank, acctnbrStr).end();

				List queryList = JdbcTemplateEx.getInstance4SecondDB().find(querySQL);
				for (Iterator iter = queryList.iterator(); iter.hasNext();) {
					
					Map array = (Map) iter.next();
					
					String acctbankId = String.valueOf(array.get("SACT_ACCT_BANK_ID"));			
					acctbankId = this.formatLeftZero(acctbankId, 4);

					String acctnbr = String.valueOf(array.get("SACT_ACCT_NBR"));
					
					String actionDate = String.valueOf(array.get("SACT_ACTION_DATE"));
					String actionTime = String.valueOf(array.get("SACT_ACTION_TIME"));
					String actiondate = this.formatDate(actionDate) + " " + this.formatTime(actionTime);
					
					String actioncode = String.valueOf(array.get("SACT_ACTION_CODE"));
					
					String workcolluserid = String.valueOf(array.get("SACT_WORK_COLL_USER_ID"));
					
					String contactplace = String.valueOf(array.get("SACT_CONTACT_PLACE"));
					
					String person= String.valueOf(array.get("SACT_CONTACT_PERSON"));
					
					String commitdate = String.valueOf(array.get("SACT_COMMIT_DATE"));
					
					commitdate = this.formatDate(commitdate);

					String actionamt = String.valueOf(array.get("SACT_ACTION_AMT"));
					
					String reviewDate = String.valueOf(array.get("SACT_REVIEW_DATE"));
					String reviewTime = String.valueOf(array.get("SACT_REVIEW_TIME"));
					String reviewdate = this.formatDate(reviewDate) + " " + this.formatTime(reviewTime);
					
					String reviewamt = String.valueOf(array.get("SACT_REVIEW_AMT"));
					
					String memoline = "";
					for( int i = 1; i <= 8; i ++)
					{
						String tmp = (String)array.get("SACT_MEMO_LINE"+i);
						if (tmp != null && !"".equals(tmp.trim()))
						{
							memoline += tmp + "<br/>";
						}
					}
					
					String[] values = new String[]{actiondate,contactplace,person,actioncode,commitdate,
							reviewdate,actionamt,acctnbr,workcolluserid,memoline};
							
					
					list.add(ConversionHandler.strArray2List(values));

				}
				ListPageViewer listPageViewer = new ListPageViewer(list);
				Pager pager = new Pager(listPageViewer, getPageSize());
				pager.setName(PAGER_NAME);
				thisObj.put(PAGER_NAME, pager);
				//setTransientVar("listField",getListField());
				return success();
			
		} catch (Exception e) {
			this.logger.error(e);
			throw e;
		}

	}
	/*
	public List getListField(){
		
		List listField=new ArrayList();
		listField.add("SACT_ACCT_BANK_ID");
		listField.add("SACT_ACCT_NBR");
		listField.add("SACT_ACTION_DATE");
		listField.add("actionCode");	
		listField.add("SACT_WORK_COLL_USER_ID");
		listField.add("SACT_CONTACT_PLACE");
		listField.add("SACT_CONTACT_PERSON");
		listField.add("SACT_COMMIT_DATE");
		listField.add("SACT_ACTION_AMT");	
		listField.add("SACT_REVIEW_DATE");
		listField.add("SACT_REVIEW_AMT");
		listField.add("SACT_MEMO_LINE");

		return listField;
	}*/
	
	private String formatLeftZero(String value, int length) {
		value = (value == null ? "0" : value);
		while (value.length() < length) value = "0" + value;
		return value;
	}
	
	private String formatDate(String date) {
		date = this.formatLeftZero(date, 8);
		return date.substring(0, 4) + "-" + date.substring(4, 6) + "-" + date.substring(6, 8);
	}
	
	private String formatTime(String time) {
		time = this.formatLeftZero(time, 8).substring(0, 8);
		return time.substring(0, 2) + ":" + time.substring(2, 4) + ":" + time.substring(4, 6) + "." + time.substring(6, 8);
	}
	
}
