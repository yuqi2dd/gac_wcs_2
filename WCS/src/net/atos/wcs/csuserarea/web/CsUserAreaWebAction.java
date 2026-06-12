package net.atos.wcs.csuserarea.web;

import java.util.Iterator;
import java.util.List;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import net.atos.wcs.entity.csuserarea.CsUserArea;
import net.atos.wcs.entity.csuserarea.CsUserAreaId;
import workbench.apps.css.entities.generated.CityRegion;
import workbench.core.web.DaoWebAction;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;

public class CsUserAreaWebAction extends DaoWebAction{
	
	//列出外包专员与区域映射表
	public Object actListCsUser(){
		String userId=request("userId").stringValue();
		SqlBuilder sqlBuilder =  SQL.begin().sql("select cca.area_code A, cca.od_days_start odDaysStart, cca.od_days_end odDaysEnd, " +
				"su.user_name_CN U,cca.user_id UI,cca.task_category  T,sp.POSITION_NAME  N,sp.position_id P ,cca.type TYPE ,cca.outsource_litiga_flag F " +
				"from CT_CsUser_Area cca left join SM_USER su on cca.user_id=su.user_id  " +
				"left join SM_POSITION sp on cca.position_id=sp.position_Id ");
		
		if(userId!=null&&!"".equals(userId)){
			sqlBuilder.sql("where cca.user_id=?",userId);
		}
		sqlBuilder.sql(" ORDER BY cca.TYPE,cca.task_category,cca.area_code,cca.outsource_litiga_flag,cca.od_days_start,cca.od_days_end");
		List<CsUserArea> lists= JdbcTemplateEx.getInstance().find(sqlBuilder.end());
		
		
		//用户
		SqlBuilder userListBuilder =  SQL.begin().sql("select cca.user_id,su.user_name_cn " +
				"from CT_CsUser_Area cca left join SM_USER su on cca.user_id=su.user_id   " +
				"group by cca.user_id,su.user_name_cn "
				);
		List<CsUserArea> userlists= JdbcTemplateEx.getInstance().find(userListBuilder.end());
		
		this.setTransientVar("lists",lists);
		this.setTransientVar("userlists",userlists);
		
		return success();
	}
	
	//删除外包专员与区域映射记录
	public Object actRemoveCsuserarea(){
		String userid=request("userId").stringValue();
		String areacode=request("areaCode").stringValue();
		String taskCategory=request("taskCategory").stringValue();
		String positionId=request("positionId").stringValue();
		String type=request("type").stringValue();
		String odDaysEnd=request("odDaysEnd").stringValue();
		String odDaysStart=request("odDaysStart").stringValue();
		String sql="delete from CT_CSUSER_AREA where USER_ID='"+userid+"' AND AREA_CODE='"+areacode
				+"' AND TASK_CATEGORY='"+taskCategory+"' AND POSITION_ID='"+positionId+"' and type = '"+type+"' "
				+" and od_Days_Start="+odDaysStart+" and od_Days_End="+odDaysEnd;
		JdbcTemplateEx.getInstance().update(sql);
		return actListCsUser();
		
	}
	//预新增外包专员与区域映射记录
	public Object actPreAddCsuserarea(){
		String sqlPosition="from Position";
		List<Position> positionlist= HibernateTemplateEx.getInstance().find(sqlPosition);
		this.setTransientVar("positionlist",positionlist);
		String sql="from CityRegion";
		List<CityRegion> areaList= HibernateTemplateEx.getInstance().find(sql);
		this.setTransientVar("areaList",areaList);
		return success();
	}
	
	public Object actQueryUser(){
		String positionId=request("positionId").stringValue();
		SQL sql = SQL.begin().sql("select o from User o,UserPosition u where o.userId=u.id.userId and u.id.positionId=?",positionId).end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(sql);
		StringBuffer sb = new StringBuffer();
		for(Iterator<?> it=list.iterator();it.hasNext();){
			User u = (User)it.next();
			sb.append(u.getUserId()+",");
		}
		this.setTransientVar("ajaxString", sb.toString());
		return finish();
	}
	//新增外包专员与区域映射记录
	public Object actAddCsuserarea(){
		String userid=request("userid").stringValue();
		String areacode=request("areacode").stringValue();
		String cstype=request("csType").stringValue();
		String type=request("type").stringValue();
		String positionId=request("positionId").stringValue();
		int odDaysStart = request("odDaysStart").intValue();
		int odDaysEnd = request("odDaysEnd").intValue();
		String outsourceLitigaFlag=request("outsourceLitigaFlag").stringValue();
		String checkAreaPostionStr = "select c from CsUserArea c where c.id.areaCode=? and c.id.taskCategory=? and c.id.type = ? and c.id.outsourceLitigaFlag = ? and c.id.positionId <> ?";
		SQL checkAreaPostionSql = SQL.begin().sql(checkAreaPostionStr,areacode,cstype,type,outsourceLitigaFlag,positionId).end();
		List<?> listOne = HibernateTemplateEx.getInstance().findByHQL(checkAreaPostionSql);
		if(listOne!=null&&listOne.size()>0){//因【专员区域管理优化需求】中增加了“外包诉讼标识”的条件，故校验作此调整
			Exception ex = new Exception("同一区域且同样的“外包诉讼标识”只能添加同一个岗位下的专员用户!");
			getRequest().setAttribute("ex", ex);
			return forward("/base/error.jsp");
		}
		String checkSqlString="select c from CsUserArea c where c.id.areaCode=? and c.id.userId=? and c.id.taskCategory=?  and c.id.type = ? and c.id.positionId=? and c.id.outsourceLitigaFlag=?";
		SQL checkSql = SQL.begin().sql(checkSqlString,areacode,userid,cstype,type,positionId,outsourceLitigaFlag).end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(checkSql);
		if(list!=null&&list.size()>0){//除了逾期天数范围以外的条件合并筛出一组记录，各记录时间不能重叠
//			for(int i=0;i<list.size();i++){
//				CsUserArea cs=(CsUserArea) list.get(i);
//				if((cs.getId().getOdDaysStart()<=odDaysEnd&&odDaysEnd<=cs.getId().getOdDaysEnd())
//						||(cs.getId().getOdDaysEnd()>=odDaysStart&&odDaysStart>=cs.getId().getOdDaysStart())){
					Exception ex = new Exception("同一专员、区域、专员类型、岗位、外包诉讼标识和类型的记录，不能配置两条!");
					getRequest().setAttribute("ex", ex);
					return forward("/base/error.jsp");
//				}
//			}
//
		}
		
		// 不同专员映射时间不能重叠
		/*
		checkSqlString="select c from CsUserArea c where c.id.areaCode=? and c.id.userId!=? and c.id.taskCategory=? and c.id.positionId=? and c.odDaysStart<=? and c.odDaysEnd>=?";
		checkSql = SQL.begin().sql(checkSqlString,areacode,userid,cstype,positionId).sql("",new Integer(odDaysEnd),new Integer(odDaysStart)).end();
		list = HibernateTemplateEx.getInstance().findByHQL(checkSql);
		if(list!=null&&list.size()>0){
			Exception ex = new Exception("专员的映射时间不能重叠!");
			getRequest().setAttribute("ex", ex);
			return forward("/base/error.jsp");
		}
		*/
		CsUserArea csuserarea=new CsUserArea();
		CsUserAreaId csuserareaid=new CsUserAreaId();
		csuserareaid.setUserId(userid);
		csuserareaid.setAreaCode(areacode);
		csuserareaid.setTaskCategory(cstype);
		csuserareaid.setType(type);
		csuserareaid.setPositionId(positionId);
		csuserareaid.setOdDaysStart(odDaysStart);
		csuserareaid.setOdDaysEnd(odDaysEnd);
		csuserareaid.setOutsourceLitigaFlag(outsourceLitigaFlag);
		csuserarea.setId(csuserareaid);
		HibernateTemplateEx.getInstance().save(csuserarea);
		HibernateTemplateEx.getInstance().flush();
		HibernateTemplateEx.getInstance().clear();
		return actListCsUser();
		
	}
	
	//编辑外包专员与区域映射
	public Object actEditCsuserarea(){
		String userId=request("userId").stringValue();
		String areaCode=request("areaCode").stringValue();
		String taskCategory=request("taskCategory").stringValue();
		String positionId=request("positionId").stringValue();
		String type=request("type").stringValue();
		String outsourceLitigaFlag=request("outsourceLitigaFlag").stringValue();
		
		this.setTransientVar("userId",userId);
		this.setTransientVar("areaCode",areaCode);
		this.setTransientVar("taskCategory",taskCategory);
		this.setTransientVar("positionId",positionId);
		this.setTransientVar("type",type);
		this.setTransientVar("outsourceLitigaFlag",outsourceLitigaFlag);
		
		
		String sqlStr="from Position where positionId = ?";
		SQL sql=SQL.begin().sql(sqlStr, positionId).end();
		List<Position> positionlist= HibernateTemplateEx.getInstance().findByHQL(sql);
		
		String positionName = "";
		if(positionlist!=null && positionlist.size()>0){
			positionName = positionlist.get(0).getPositionName();
		}
		this.setTransientVar("positionName",positionName);
		
		sqlStr="from CityRegion where regionCode=?";
		sql=SQL.begin().sql(sqlStr, areaCode).end();
		List<CityRegion> areaList= HibernateTemplateEx.getInstance().findByHQL(sql);
		
		String regionName = "";
		if(areaList!=null && areaList.size()>0){
			regionName = areaList.get(0).getRegionName();
		}
		this.setTransientVar("regionName",regionName);
		
		return success();
	}
	
	// 更新外包专员与区域映射记录
	public Object actUpdateCsuserarea() {
		String userId = request("userId").stringValue();
		String areaCode = request("areaCode").stringValue();
		String taskCategory = request("taskCategory").stringValue();
		String positionId = request("positionId").stringValue();
		String type = request("type").stringValue();
		String outsourceLitigaFlag = request("outsourceLitigaFlag").stringValue();
		
		int odDaysStart = request("odDaysStart").intValue();
		int odDaysEnd = request("odDaysEnd").intValue();
		
		/*String checkSqlString="select c from CsUserArea c where c.id.areaCode=? and c.id.userId=? and c.id.taskCategory=? and c.id.positionId=? and  type = ? and c.id.outsourceLitigaFlag=?";
		SQL checkSql = SQL.begin().sql(checkSqlString,areaCode,userId,taskCategory,positionId,type,outsourceLitigaFlag).end();
		List<?> list = HibernateTemplateEx.getInstance().findByHQL(checkSql);
		if(list!=null&&list.size()>0){
			for(int i=0;i<list.size();i++){
				CsUserArea cs=(CsUserArea) list.get(i);
				if((cs.getId().getOdDaysStart()<=odDaysEnd&&odDaysEnd<=cs.getId().getOdDaysEnd())
						||(cs.getId().getOdDaysEnd()>=odDaysStart&&odDaysStart>=cs.getId().getOdDaysStart())){
					Exception ex = new Exception("同一专员、同一区域、同一外包诉讼标识的记录，时间不能重叠!");
					getRequest().setAttribute("ex", ex);
					return forward("/base/error.jsp");
				}
			}
			
		}*/
		
		String sql="update CT_CSUSER_AREA set OD_DAYS_START= " + odDaysStart +", OD_DAYS_END="+ odDaysEnd 
				+ "where USER_ID='"+userId+"' AND AREA_CODE='"+areaCode+"' AND TASK_CATEGORY='"+taskCategory+"' AND POSITION_ID='"+positionId+"' and type = '"+type+"' and outsource_litiga_flag='" + outsourceLitigaFlag + "'";
		JdbcTemplateEx.getInstance().update(sql);
		return actListCsUser();

	}
}
