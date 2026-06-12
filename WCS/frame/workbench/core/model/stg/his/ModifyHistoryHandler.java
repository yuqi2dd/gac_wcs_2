package workbench.core.model.stg.his;

import java.util.List;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.entities.generated.ModifyHistory;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-2-7
 */
public class ModifyHistoryHandler extends EntityDao{

	private static final long serialVersionUID = 1014136426230660013L;

	public List getModifyHistory(String entityType, String entityId){
		SQL cond = SQL.begin().sql(" o.entityType=? ",entityType)
		                      .sql(" and o.entityId=? ",entityId)
		                      .sql(" order by o.updateTime desc ")
		              .end();
		return this.list(cond).getAll();
	}
	
	public List getModifyHistoryByKey(String entityType, String entityKey){
		SQL cond = SQL.begin().sql(" o.entityType=? ",entityType)
        .sql(" and o.entityKey=? ",entityKey)
        .sql(" order by o.updateTime desc ")
        .end();
		return this.list(cond).getAll();
	}
	
	public static ModifyHistoryHandler getInstance(){
		HibernateTemplateEx tpl = HibernateTemplateEx.getInstance();
		ModifyHistoryHandler log = new ModifyHistoryHandler();
		log.setHibernateTemplate(tpl);
		return log;
	}
	
	public void addModifyHistory(ModifyHistory history){
		this.saveEntity(history);
	}
	
	public void addModifyRecordList(List list){
		this.saveAllEntity(list);
	}
}