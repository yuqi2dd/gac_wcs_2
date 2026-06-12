package net.atos.wcs.fes.web;

import net.atos.wcs.batch.GacBatchConstants;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.web.DaoWebAction;

public class FesWebAction extends DaoWebAction implements  GacBatchConstants{
	
	public Object actQuery(){
		
		String payerAcct = request("payerAcct").stringValue();
		String payerName = request("payerName").stringValue();
		Double amount = request("amount").doubleValue();		
		
		
		
		SqlBuilder sb =  SQL.begin();
		String tableName1=getRemoteFESTableName("RTNDDJNL");
		String tableName2=getRemoteFESTableName("rtnjob");
		sb.sql("SELECT rd.FILENAME,rd.SERIALNO,rd.BANKCODE,rd.CURRENCY,rd.PAYEEACCT,rd.PAYEENAME,rd.PAYERACCT,rd.PAYERNAME,rd.AMOUNT,rd.USAGE,rd.STATUS,rd.ERRMSG,r.filedate,r.filetime from "+tableName1+" rd  left join "+tableName2+" r on rd.filename=r.filename  where  rd.filename like 'dd_indiv_corp_cms%' ");
		if(payerAcct!=null && !"".equals(payerAcct)){
			setTransientVar("payerAcct", payerAcct);
			sb.sql(" and rd.PAYERACCT like '%"+payerAcct+"%'");
		}
		if(payerName!=null && !"".equals(payerName)){
			setTransientVar("payerName", payerName);
			sb.sql(" and rd.payerName like '%"+payerName+"%'");
		}
		if(amount!=Double.MIN_VALUE){
			setTransientVar("amount", amount+"");
			sb.sql(" and rd.amount='"+amount+"'");
		}
		sb.sql(" order by r.filedate desc");
		SQL sqlStr = sb.end();
		
		//this.makeBackupDBPager_SQL(sqlStr);
		this.makePager_SQL(sqlStr);
		this.loadDsMeta();
		return finish();
	}
	
	private String getRemoteFESTableName(String tableName) {
			return tableName + "@" + FES_DBLINK_NAME_INTERFACE;
		}
}
