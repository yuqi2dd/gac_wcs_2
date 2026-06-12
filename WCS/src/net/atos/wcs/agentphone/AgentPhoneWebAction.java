package net.atos.wcs.agentphone;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.atos.wcs.entity.agentphone.AgentPhone;
import net.atos.wcs.entity.agentphone.PhoneCategory;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.model.ds.EnumLoader;
import workbench.core.services.EntityManager;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.DateUtils;

public class AgentPhoneWebAction extends DaoWebAction {

	public Object actViewList() {
		SQL sql = SQL.begin().sql("select ap from AgentPhone ap order by ap.sapId asc").end();
		this.makePager(sql);

		return success();
	}

	public Object actViewDetail() {
		String sapId = request("sapId").stringValue();
		AgentPhone phone = (AgentPhone) this.getEntityDao().getEntity(sapId);
		setTransientVar("agentPhone", phone);
		setTransientVar("sapId", sapId);
		return success();
	}

	public Object actPreAdd() {
		List isvlid = EnumLoader.getInstance().loadByName("List", "YesOrNo").getData();
		SQL sql = SQL.begin().sql("").end();

		setTransientVar("YesOrNo", isvlid);
		return success();

	}

	public Object actAdd() {

		String phoneNo = request("phoneNo").stringValue();
		String isValid = request("isValid").stringValue();
		try {
			AgentPhone ap = new AgentPhone();
			ap.setPhoneNo(phoneNo);
			ap.setIsValid(isValid);
			ap.setUpdateUserId(this.getUserId());
			ap.setUpdateDt(DateUtils.getBusinessTimestamp("0001"));
			HibernateTemplateEx.getInstance().save(ap);
			HibernateTemplateEx.getInstance().flush();
			this.setTransientVar("agentPhone", ap);

			if (isValid != null && isValid.trim().equals("Y")) {
				//AgtPhoneCacheInstance.getInstance().addAgtPhone(ap.getPhoneNo());
				AgtPhoneCacheInstance.getInstance().updateAgtCache();
			}

			return success();
		} catch (Exception e) {
			e.printStackTrace();
			throw Exceptions.code("AgentPhoneSaving_Error").param(phoneNo);
		}

	}

	public Object actPreUpdate() {
		String sapId = this.request("sapId").stringValue();

		AgentPhone agentPhone = (AgentPhone) HibernateTemplateEx.getInstance().get(AgentPhone.class, sapId);

		this.setTransientVar("agentPhone", agentPhone);
		List isvlid = EnumLoader.getInstance().loadByName("List", "YesOrNo").getData();
		setTransientVar("YesOrNo", isvlid);

		return success();
	}

	public Object actUpdate() {
		String sapId = this.request("sapId").stringValue();
		String phoneNo = this.request("phoneNo").stringValue();
		String isValid = this.request("isValid").stringValue();
		String oldPhone = ""; // 未更新前的电话号

		try {

			AgentPhone ap = (AgentPhone) HibernateTemplateEx.getInstance().get(AgentPhone.class, sapId);
			oldPhone = ap.getPhoneNo();
			ap.setPhoneNo(phoneNo);
			ap.setIsValid(isValid);
			ap.setUpdateUserId(this.getUserId());
			ap.setUpdateDt(DateUtils.getBusinessTimestamp("0001"));
			HibernateTemplateEx.getInstance().save(ap);

			HibernateTemplateEx.getInstance().flush();

//			if (isValid.trim().equals("Y")) {
//
//				if (!oldPhone.equals(ap.getPhoneNo())) {
//					// 如果号码变化，将移除旧的
//					AgtPhoneCacheInstance.getInstance().removeAgtPhone(oldPhone);
//				}
//				// 添加新号码
//				AgtPhoneCacheInstance.getInstance().addAgtPhone(ap.getPhoneNo());
//			} else {
//				// 如果无效，直接移除旧的号码，新的也无需加入
//				AgtPhoneCacheInstance.getInstance().removeAgtPhone(oldPhone);
//			}
			AgtPhoneCacheInstance.getInstance().updateAgtCache();
			this.setTransientVar("agentPhone", ap);

			return success();

		} catch (Exception e) {
			e.printStackTrace();
			throw Exceptions.code("AgentPhoneRemove_Error").param(sapId);
		}

	}

	public Object actRemove() {
		String sapId = this.request("sapId").stringValue();
		try {
			AgentPhone ap = (AgentPhone) HibernateTemplateEx.getInstance().get(AgentPhone.class, sapId);
			HibernateTemplateEx.getInstance().delete(ap);
			HibernateTemplateEx.getInstance().flush();

			// 直接移除,移除时会判断
			//AgtPhoneCacheInstance.getInstance().removeAgtPhone(ap.getPhoneNo());
			AgtPhoneCacheInstance.getInstance().updateAgtCache();
			return actViewList();
		} catch (Exception e) {
			e.printStackTrace();
			throw Exceptions.code("AgentPhoneRemove_Error").param(sapId);
		}

	}

	/**
	 * 校验分机号是否存在
	 *
	 * @return
	 */
	public Object actCheckPhoneNoExists() {

		String select = "select 1 from AgentPhone o where o.phoneNo = ?";

		List proName = new ArrayList(1);
		proName.add(request("phoneNo").stringValue());

		SQL hql = new SQL(select, proName);
		boolean isYes = HibernateTemplateEx.getInstance().existsByHQL(hql);
		if (isYes)
			setTransientVar("ajaxString", "Y");
		else
			setTransientVar("ajaxString", "N");
		return success();

	}

	/**
	 * 获取随机分机号码
	 *
	 * @return
	 */
	public Object actGetRandomExtension() {
		String taskCategoryId = request("taskCate").stringValue();

		HashMap phoneMap = AgtPhoneCacheInstance.getInstance().getAgtphoneMapCache();

		String extension = "";
		if(phoneMap != null){
			ArrayList spList = (ArrayList) phoneMap.get(taskCategoryId);
			if (spList != null && spList.size() > 0) {
				Random random = new Random();
				int randomNum = random.nextInt(spList.size());
				extension = spList.get(randomNum).toString();
			}
		}

		setTransientVar("ajaxString", extension);

		return success();

	}

	/**
	 * 准备添加外呼号码与队列的关系
	 * @return
	 */
	public Object actPreAddPhoneCategory() {
		String phoneNo = request("phoneNo").stringValue();

		SQL categorySql = SQL.begin().sql("select ttc.task_category_id,ttc.task_category_name_cn from  th_task_category TTC where case_type_id = 'PHONE_COLL'").end();
		List<?> listCategory = 		JdbcTemplateEx.getInstance().find(categorySql);

		SQL agentPhoneSql = SQL.begin().sql(" select phone_no from SM_AGENT_PHONE where is_valid = 'Y' ").end();
		List<?> agentPhonelist  = 		JdbcTemplateEx.getInstance().find(agentPhoneSql);

		this.setTransientVar("agentPhonelist", agentPhonelist);

		this.setTransientVar("listCategory", listCategory);
		return success();
	}

	/**
	 * 添加外呼号码与队列的关系
	 * @return
	 */
	public Object actAddPhoneCategory(){
		String phoneNo = request("phone").stringValue();
		String categoryId = request("category").stringValue();
		try{
			SQL sql = SQL.begin().sql("select 1 from sm_phone_category where phone = ?  and category = ?",phoneNo,categoryId).end();
			List<?> list =  JdbcTemplateEx.getInstance().find(sql);
			//已存在不继续添加
			if(list != null && list.size() > 0){
				throw Exceptions.code(phoneNo+" 与队列: "+categoryId+"已经配置映射关系");
			}

			PhoneCategory pCategory = new PhoneCategory();
			pCategory.setPhoneNo(phoneNo);
			pCategory.setTaskCategoryId(categoryId);
			HibernateTemplateEx hte = HibernateTemplateEx.getInstance();
			hte.save(pCategory);
			hte.flush();
			AgtPhoneCacheInstance.getInstance().updateAgtCache();
			//EntityManager.getInstance().save(pCategory);
			return actPhoneCategoryList();
			}catch(Exception e) {
				//e.printStackTrace();
				throw Exceptions.code(phoneNo+" 与队列: "+categoryId+"已经配置映射关系");
			}
	}

	/**
	 * 显示外呼号码与队列的关系
	 * @return
	 */
	public Object actPhoneCategoryList(){
		SQL sql = SQL.begin().sql("select cpc.id,cpc.phone,cpc.category,ttc.task_category_name_cn from sm_phone_category cpc,th_task_category ttc where cpc.category = ttc.task_category_id order by cpc.category").end();
		List<?> list =  JdbcTemplateEx.getInstance().find(sql);
		this.setTransientVar("phoneCateList", list);
		return success();
	}

	/**
	 * 检查是否已存在关系
	 * @return
	 */
	public Object actCheckPhoneCategory(){
		String phoneNo = request("phone").stringValue();
		String categoryId = request("category").stringValue();

		SQL sql = SQL.begin().sql("select 1 from sm_phone_category where phone = ?  and category = ?",phoneNo,categoryId).end();
		List<?> list =  JdbcTemplateEx.getInstance().find(sql);
		//已存在不继续添加
		if(list != null && list.size() > 0){

		}

		return success();
	}

	public Object actDelPhoneCategory(){
		String id = request("id").stringValue();
		SQL sql = SQL.begin().sql("delete from sm_phone_category where id = ?",id).end();
		 JdbcTemplateEx.getInstance().update(sql);
		 AgtPhoneCacheInstance.getInstance().updateAgtCache();
		return actPhoneCategoryList();
	}

}
