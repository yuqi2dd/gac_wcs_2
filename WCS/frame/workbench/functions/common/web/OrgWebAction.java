package workbench.functions.common.web;

import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Org;

public class OrgWebAction extends DaoWebAction {
	@Override
	public Object actQuery() {
		// TODO Auto-generated method stub
		return super.actQuery();
	}
	public Object actViewDetail(){
		String pkValue = requestPkValue();
		this.getOrgDetail(pkValue);

		return success();
	}
	private void getOrgDetail(String pkValue){
		Org org = (Org)HibernateTemplateEx.getInstance().get(Org.class, pkValue);
		
		setTransientVar(PK_VALUE_NAME, pkValue);
		setTransientVar(RECORD_NAME, org);
		
		SQL sql = SQL.begin().sql("select o from Org o where o.parentOrgId=? and o.parentOrgId<>o.orgId",pkValue).end();
		List subOrgList = HibernateTemplateEx.getInstance().findByHQL(sql);
		setTransientVar("subOrgList", subOrgList);
	}
	public Object actUpdate(){
		super.actUpdate();
		return this.actViewDetail();
	}
	public Object actPreAdd(){
		String parentOrgId = request("parentOrgId").stringValue();
		Org org = (Org)HibernateTemplateEx.getInstance().get(Org.class, parentOrgId);
		this.setTransientVar("parentOrg",org);
		return success();
	}
	
	public Object actAdd(){
		super.actAdd();
		
		this.getOrgDetail(request("parentOrgId").stringValue());
		
		return success();
	}
	
	public Object actAllowDelete() {
		String pkValue = requestPkValue();
		setTransientVar(PK_VALUE_NAME, pkValue);
		if(pkValue!=null){
			
			SQL sql = SQL.begin().sql("from Org o where o.parentOrgId=?",pkValue).end();
			
			List<Org> orgList = HibernateTemplateEx.getInstance().findByHQL(sql);
			if(orgList.size()>0){
				setTransientVar("isYes","N");
			}else {
				//setTransientVar("isYes","Y");
				//¸ÚÎ»
				sql=SQL.begin().sql("select distinct o.org_id  from sm_org o,sm_position p,cm_schema c where (o.org_id=p.org_id or o.org_id=c.org_id) and o.org_id=?",pkValue).end();
				System.out.print(sql.getText());
				//HibernateTemplateEx.getInstance().find(queryString)
				
				List<String> strList=JdbcTemplateEx.getInstance().find(sql);
				if(strList.size()>0){
					setTransientVar("isYes","B");
				}else {
					setTransientVar("isYes","Y");
				}
				
				
			}
			return success();
			
		}
		return null;
	}
}
