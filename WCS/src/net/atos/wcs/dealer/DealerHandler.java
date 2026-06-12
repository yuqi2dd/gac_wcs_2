package net.atos.wcs.dealer;

import workbench.core.ext.hibernate.EntityDao;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.BeanLoader;

/**
 * @author Challenger 2015-05-08
 */
public class DealerHandler extends EntityDao {
	private static final long serialVersionUID = 1L;

	static DealerHandler _instance = new DealerHandler();

	public static DealerHandler getInstance() {
		if (BeanLoader.containsBean(DealerHandler.class))
			return (DealerHandler) BeanLoader.getBean(DealerHandler.class);
		else {
			_instance.setHibernateTemplate(HibernateTemplateEx.getInstance());
			_instance.setJdbcTemplate((JdbcTemplateEx.getInstance()));
			return _instance;
		}
	}
	
	public static DealerHandler getInstance2() {
		return _instance;
	}

	/**
	 * 批量更新经销商数据
	 * 
	 * @return
	 */
	public boolean batchUpdateDealer() throws Exception {
//		System.out.println("Start batchUpdateDealer");
		boolean result = false;
		try {
			String delSql = "delete from bd_dealer t where t.is_modify is null or t.is_modify = 'N'";// 删除未被修改过的数据SQL
			String inserSql = this.getInsertSql();// 批量插入未被修改过的数据SQL

			String updateFaSql = this.getUpdateSql("fa");// 更新FA信息
			String updateFcSql = this.getUpdateSql("fc");// 更新FC信息
			String updateDmSql = this.getUpdateSql("dm");// 更新DM信息

			String[] sqlArr = { delSql, inserSql, updateFaSql, updateFcSql, updateDmSql };//

//			for (String str : sqlArr) {
//				System.out.println(str + ";");
//			}

			int[] resArr = JdbcTemplateEx.getInstance().batchUpdate(sqlArr);
			for(int i=0;i<resArr.length;i++){
				logger.info((i+1)+"第SQL成功更新数据"+resArr[i]+"条。");
			}
			
			result = true;
		} catch (Exception e) {
			e.printStackTrace();
			result = false;
			throw e;
		}

		return result;
	}

	/**
	 * 得到插入SQL
	 * 
	 * @return
	 */
	private String getInsertSql() {
		StringBuffer sbInsert = new StringBuffer();
		sbInsert.append("insert into bd_dealer (dealer_id,dealer_name,dealer_phone,dealer_addr,dealer_email,dealer_fa,dealer_fc,dealer_dm) ");
		sbInsert.append("SELECT  ");
		sbInsert.append("bm.business_partner_id , ");
		sbInsert.append("bm.business_partner_nme, ");
		sbInsert.append("max(bpdealar.phone_nbr) , ");
		sbInsert.append("max(ba.building_nme) , ");
		sbInsert.append("max(be.email_add) , ");
		sbInsert.append("(SELECT max(case when br.bp_primary_id = bm.business_partner_id then  br.bp_secondary_id  ");
		sbInsert.append(" else br.bp_primary_id end) as FAID FROM bp_relationship br inner join relationship_code rc on br.relationship_cde = rc.relationship_cde ");
		sbInsert.append(" WHERE 1 = 1 and rc.relationship_cde in ('00121') and (br.bp_primary_id = bm.business_partner_id or br.bp_secondary_id = bm.business_partner_id)) FAID ");
		sbInsert.append(" , ");
		sbInsert.append(" (SELECT max(case when br.bp_primary_id = bm.business_partner_id then  br.bp_secondary_id  ");
		sbInsert.append(" else br.bp_primary_id end) as FAID FROM bp_relationship br inner join relationship_code rc on br.relationship_cde = rc.relationship_cde ");
		sbInsert.append(" WHERE 1 = 1 and rc.relationship_cde in ('00122') and (br.bp_primary_id = bm.business_partner_id or br.bp_secondary_id = bm.business_partner_id)) FCID ");
		sbInsert.append(", ");
		sbInsert.append("(SELECT max(case when br.bp_primary_id = bm.business_partner_id then  br.bp_secondary_id  ");
		sbInsert.append(" else br.bp_primary_id end) as FAID FROM bp_relationship br inner join relationship_code rc on br.relationship_cde = rc.relationship_cde ");
		sbInsert.append(" WHERE 1 = 1 and rc.relationship_cde in ('00125') and (br.bp_primary_id = bm.business_partner_id or br.bp_secondary_id = bm.business_partner_id)) DMID ");
		sbInsert.append("FROM bp_main bm ");
		sbInsert.append("join bp_role br on bm.business_partner_id = br.business_partner_id ");
		sbInsert.append("join bp_role_code brc on brc.role_cde = br.role_cde ");
		sbInsert.append("left join BP_ADDRESS ba on ba.business_partner_id = bm.business_partner_id and ba.ADDRESS_TYPE_CDE = brc.role_cde ");
		sbInsert.append("left join bp_phone bpdealar on bpdealar.business_partner_id = bm.business_partner_id and bpdealar.phone_type_cde = brc.role_cde and bpdealar.phone_type_cde = '00001' ");
		sbInsert.append("left join bp_email be on be.business_partner_id = bm.business_partner_id ");
		sbInsert.append("where  ");
		sbInsert.append("not exists(select 1 from bd_dealer dealer where bm.business_partner_id = dealer.dealer_id and dealer.is_modify = 'Y') ");
		sbInsert.append("and ");
		sbInsert.append("brc.role_cde = '00001' ");
		sbInsert.append("GROUP BY bm.business_partner_id,bm.business_partner_nme ");

		return sbInsert.toString();
	}

	/**
	 * 得到更新SQL
	 * 
	 * @param flag
	 * @return
	 */
	private String getUpdateSql(String flag) {
		StringBuffer sbUpdate = new StringBuffer();

		sbUpdate.append("update BD_DEALER t set (t.dealer_");
		sbUpdate.append(flag);
		sbUpdate.append("_name,t.dealer_");
		sbUpdate.append(flag);
		sbUpdate.append("_phone)");
		sbUpdate.append("=(SELECT bm.business_partner_nme,bp.phone_nbr FROM bp_main bm left join bp_phone bp ");
		sbUpdate.append("on bp.business_partner_id = bm.business_partner_id ");
		sbUpdate.append("and bp.phone_type_cde = '00003' ");
		sbUpdate.append("where bm.business_partner_id = t.dealer_");
		sbUpdate.append(flag);
		sbUpdate.append(" and rownum <= 1)");
		sbUpdate.append(" where t.is_modify is null or t.is_modify = 'N'");

		return sbUpdate.toString();
	}

	public static void main(String[] args) {
		try {
			DealerHandler.getInstance().batchUpdateDealer();// 批量更新经销商数据,从bp_相关表中提取数据到bd_dealer中,AddByChaiLinglu20150508
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
