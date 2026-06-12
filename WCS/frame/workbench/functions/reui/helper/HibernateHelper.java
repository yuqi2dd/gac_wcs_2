package workbench.functions.reui.helper;

import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.RuleSetInfo;

public class HibernateHelper {

	public List getRuleSetTypeInfoAll(){
		
		SQL sql=SQL.begin()
			.sql("from RuleSetTypeInfo as rsti order by rsti.seq")
				.end();

		List list = HibernateTemplateEx.getInstance().findByHQL(sql);

		return list;
	}
	
	public RuleSetInfo getRuleSetInfoBySeq(String seq){
		
		RuleSetInfo rsi = new RuleSetInfo();
		
		SQL sql=SQL.begin()
			.sql("from RuleSetInfo as rsi where rsi.seq = '" + seq + "'")
				.end();

		rsi = (RuleSetInfo) HibernateTemplateEx.getInstance().findByHQL(sql);

		return rsi;
	}
}
