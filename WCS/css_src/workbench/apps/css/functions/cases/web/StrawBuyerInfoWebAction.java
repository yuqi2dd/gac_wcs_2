package workbench.apps.css.functions.cases.web;

import java.sql.Timestamp;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.cases.CaseSumNew;
import net.atos.wcs.entity.strawbuyer.StrawBuyer;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.core.model.stg.his.ModifyHistoryHandler;
import workbench.entities.constants.CaseConstants;
import workbench.entities.generated.ModifyHistory;
import workbench.utils.DateUtils;

public class StrawBuyerInfoWebAction extends DaoWebAction{
	public Object actPreUpdate(){
		String caseId = request("caseId").stringValue();
		this.setTransientVar("caseId", caseId);
		//ªÒ»°straw buyer info
		SQL sqlStraw = SQL.begin().sql("select o from StrawBuyer o where o.caseId = ? ",caseId).end();
		StrawBuyer sb = (StrawBuyer)HibernateTemplateEx.getInstance().findOneByHql(sqlStraw);
		this.setTransientVar("Straw", sb);
		return success();
	}
	public Object actUpdate(){
		String strawbuyerId = request("strawbuyerId").stringValue();		
	final	String caseId = request("caseId").stringValue();
	final	String hasStrawbuyer = request("hasStrawbuyer").stringValue();
		String strawbuyerName = request("strawbuyerName").stringValue();
		String strawbuyerIdNumber = request("strawbuyerIdNumber").stringValue();
		String strawbuyerContactPhone = request("strawbuyerContactPhone").stringValue();
		String strawbuyerResidentialAddress = request("strawbuyerResidentialAddress").stringValue();
		String strawbuyerWorkAddress = request("strawbuyerWorkAddress").stringValue();
		String strawbuyerUnitAddress = request("strawbuyerUnitAddress").stringValue();
		
		/*SQL sqlStraw = SQL.begin().sql("select o from StrawBuyer o where o.caseId = ? ",caseId).end();
		StrawBuyer sb = (StrawBuyer)HibernateTemplateEx.getInstance().findOneByHql(sqlStraw);

		String oldHasStrawbuyer = sb.getHasStrawbuyer();
		String oldStrawbuyerName = sb.getStrawbuyerName();
		String oldStrawbuyerIdNumber = sb.getStrawbuyerIdNumber();
		String oldstrawbuyerContactPhone = sb.getStrawbuyerContactPhone();
		String oldStrawbuyerResidentialAddress = sb.getStrawbuyerResidentialAddress();
		String oldStrawbuyerWorkAddress = sb.getStrawbuyerWorkAddress();
		String oldStrawbuyerUnitAddress = sb.getStrawbuyerUnitAddress();*/
		
	final	StrawBuyer	straw = (StrawBuyer)HibernateTemplateEx.getInstance().get(StrawBuyer.class, strawbuyerId);
		if(straw==null){
		final	StrawBuyer	sb = new StrawBuyer();
			sb.setHasStrawbuyer(hasStrawbuyer);
			sb.setStrawbuyerName(strawbuyerName);
			sb.setCaseId(caseId);
			sb.setStrawbuyerIdNumber(strawbuyerIdNumber);
			sb.setStrawbuyerContactPhone(strawbuyerContactPhone);
			sb.setStrawbuyerResidentialAddress(strawbuyerResidentialAddress);
			sb.setStrawbuyerWorkAddress(strawbuyerWorkAddress);
			sb.setStrawbuyerUnitAddress(strawbuyerUnitAddress);
			
			HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				
				public Object doInHibernate(Session session) throws HibernateException {
					
					HibernateTemplateEx.getInstance().save(sb);
					HibernateTemplateEx.getInstance().flush();
					
					CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
					caseSum.setStrawbuyerFlag(hasStrawbuyer);
					HibernateTemplateEx.getInstance().saveOrUpdate(caseSum);
					return null;
				}
			});
		}
		else
		{
			straw.setHasStrawbuyer(hasStrawbuyer);
			straw.setStrawbuyerName(strawbuyerName);
			straw.setCaseId(caseId);
			straw.setStrawbuyerIdNumber(strawbuyerIdNumber);
			straw.setStrawbuyerContactPhone(strawbuyerContactPhone);
			straw.setStrawbuyerResidentialAddress(strawbuyerResidentialAddress);
			straw.setStrawbuyerWorkAddress(strawbuyerWorkAddress);
			straw.setStrawbuyerUnitAddress(strawbuyerUnitAddress);
            HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
				
				public Object doInHibernate(Session session) throws HibernateException {
					
					HibernateTemplateEx.getInstance().saveOrUpdate(straw);
					HibernateTemplateEx.getInstance().flush();
					
					CaseSumNew caseSum = (CaseSumNew)HibernateTemplateEx.getInstance().get(CaseSumNew.class, caseId);
					caseSum.setStrawbuyerFlag(hasStrawbuyer);
					HibernateTemplateEx.getInstance().saveOrUpdate(caseSum);
					return null;
				}
			});
		}

		this.setTransientVar("type", "saved");
		return success();
	}
}
