package net.atos.wcs.infoRepair.web;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;

import net.atos.wcs.entity.infoRepairData.InfoRepairData;
import net.atos.wcs.logger.MaintainLogger;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateRunnable;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.utils.DateUtils;
/**信息修复中行政区域、社保、公积金 数据维护web类
 * 
 * @author yuqi
 *
 */
public class InfoRepairWebAction extends DaoWebAction{
	public Object actQuery(){
		//SQL sql = SQL.begin().sql(" from InfoRepairData ").end();
		String sqlstr= "	select a.seq_id         seq_id,                 "
				 +"      a.data_type      data_type,                        "
				 +"      a.town_area      town_area,                        "
				 +"      a.village_street village_street,                   "
				 +"      a.data           data,                             "
				 +"      a.remark         remark,                           "
				 +"      a.update_time    update_time,                      "
				 +"      a.update_user    update_user,                      "
				 +"      b.state_nme      state_nme,                        "
				 +"      c.city_nme       city_nme                          "
				 +" from ct_info_repair_data a                              "
				 +" left join state_code b                                  "
				 +"   on a.state_name = b.state_cde                         "
				 +" left join city_code c                                   "
				 +"   on a.city_name = c.city_cde                           ";
		SQL sql = SQL.begin().sql(sqlstr).end();
		this.makePager_SQL(sql);
		return finish();
	}

	public Object actAdd(){
		String dataType=request("dataType").stringValue();
		String stateName=request("stateName").stringValue();
		String cityName=request("cityName").stringValue();
		String townArea=request("townArea").stringValue();
		String villageStreet=request("villageStreet").stringValue();
		String data=request("data").stringValue();
		String remark=request("remark").stringValue();
		String updateUser=this.getUserId();
		Timestamp updateTime=DateUtils.getSysTimestamp();
		
		InfoRepairData infoRepairData=new InfoRepairData();
		infoRepairData.setDataType(dataType);
		infoRepairData.setCityName(cityName);
		infoRepairData.setStateName(stateName);
		infoRepairData.setRemark(remark);
		infoRepairData.setUpdateTime(updateTime);
		infoRepairData.setUpdateUser(updateUser);
		infoRepairData.setTownArea(townArea);
		infoRepairData.setVillageStreet(villageStreet);
		infoRepairData.setData(data);
		HibernateTemplateEx.getInstance().save(infoRepairData);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return actQuery();
	}
	public Object actPreEdit(){
		String seqId = request("seqId").stringValue();
		InfoRepairData infoRepairData = (InfoRepairData)getEntityDao().getHibernateTemplate().load(InfoRepairData.class, seqId);
		
		String sqlstr= "	select a.seq_id         seq_id,                 "
				 +"      a.data_type      data_type,                        "
				 +"      a.town_area      town_area,                        "
				 +"      a.village_street village_street,                   "
				 +"      a.data           data,                             "
				 +"      a.remark         remark,                           "
				 +"      a.update_time    update_time,                      "
				 +"      a.update_user    update_user,                      " 
				 +"       a.city_name      city_name,                       " 
				 +"       a.state_name      state_name,                     "
				 +"      b.state_nme      state_nme,                        "
				 +"      c.city_nme       city_nme                          "
				 +" from ct_info_repair_data a                              "
				 +" left join state_code b                                  "
				 +"   on a.state_name = b.state_cde                         "
				 +" left join city_code c                                   "
				 +"   on a.city_name = c.city_cde                           " 
				 +" where a.seq_id=?";
		SQL sql = SQL.begin().sql(sqlstr,seqId).end();
		Map InfoRepairData = JdbcTemplateEx.getInstance().findFirst(sql);
		this.setTransientVar("InfoRepairData",InfoRepairData);
		return finish();
	}
	public Object actEdit(){
		String dataType=request("dataType").stringValue();
		String stateName=request("stateName").stringValue();
		String cityName=request("cityName").stringValue();
		String townArea=request("townArea").stringValue();
		String villageStreet=request("villageStreet").stringValue();
		String data=request("data").stringValue();
		String remark=request("remark").stringValue();
		String updateUser=this.getUserId();
		Timestamp updateTime=DateUtils.getSysTimestamp();
		String seqId = request("seqId").stringValue();
		InfoRepairData infoRepairData = (InfoRepairData)getEntityDao().getHibernateTemplate().load(InfoRepairData.class, seqId);
		
		infoRepairData.setDataType(dataType);
		infoRepairData.setCityName(cityName);
		infoRepairData.setStateName(stateName);
		infoRepairData.setRemark(remark);
		infoRepairData.setUpdateTime(updateTime);
		infoRepairData.setUpdateUser(updateUser);
		infoRepairData.setTownArea(townArea);
		infoRepairData.setVillageStreet(villageStreet);
		infoRepairData.setData(data);
		HibernateTemplateEx.getInstance().save(infoRepairData);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return actQuery();
	}
	public Object actRemove(){
		final String seqId = request("seqId").stringValue();
		final InfoRepairData infoRepairData = (InfoRepairData)getEntityDao().getHibernateTemplate().load(InfoRepairData.class, seqId);
		
		HibernateTemplateEx.getInstance().runInTransaction(new HibernateRunnable() {
			public Object doInHibernate(Session session) throws HibernateException {
				HibernateTemplateEx.getInstance().delete(infoRepairData);
				return null;
			}
		});
		
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return actQuery();
	}

}
