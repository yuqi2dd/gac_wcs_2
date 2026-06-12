package workbench.functions.mainleader.web;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.model.ds.DataSourceMeta;
import workbench.core.model.layout.CardLayout;
import workbench.core.model.view.Pager;
import workbench.core.web.CodeTableWebAction;
import workbench.core.web.DaoWebAction;
import workbench.functions.user.services.PositionHandler;

public class PositionTaskTypePowerWebAction extends CodeTableWebAction{
	public Object actQuery() {
		boolean noRequery = request("noRequery").booleanValue(false);
		String orderbyField=request("orderbyField").stringValue();
		if (noRequery) {
			Pager pager = getPager();
			if (pager != null) {
				pager.refresh();
				return finish();
			}
		}
	    String queryField = request(QUERY_FIELD_NAME).stripedStringValue();
		String queryValue = request(QUERY_VALUE_NAME).stripedStringValue();
		/**
		 * 宋超群 2008 12 10日修改
		 * 查询功能
		 */
		String keyWord=getRequest().getParameter("keyWord");
		String selectField;
		SQL cond = null;
		if(queryValue==null){
        	queryValue=this.getPositionId();
        }
		if(keyWord!=null){
			keyWord = request("keyWord").stripedStringValue();
			selectField=request("selectField").stripedStringValue();
			if(selectField != null &&  keyWord != null) {//List positionIdList=PositionHandler.getInstance().findChildPositionsByPositionId(queryValue);
				cond=SQL.begin().sql(" o.").sql(selectField).sql(" like ? ","%"+keyWord+"%").end();
			}
			makePager(cond, true);
			return success();
		}
        /**
         * 结束
         */
		
		List positionIdList=PositionHandler.getInstance().findChildPositionsByPositionId(queryValue);
		cond=SQL.begin().sql("o."+queryField).in(positionIdList).end();
		if(orderbyField!=null){
			SQL orderby=SQL.begin().sql(" order by o."+orderbyField).end();
			if(cond==null)
				cond=orderby;
			else
				cond=cond.extend(orderby);
		}
		makePager(cond, true);
		return success();
	}
	public Object actRemove(){
		 super.actRemove();
			
			Pager pager = getPager();
			if (pager != null) {
				pager.refresh();
				return finish();
			}
		
	 return success();
	}
	public Object actPreAdd(){
		String positionId=request("_positionId").stringValue();
		if(positionId==null){
			positionId=getPositionId();
		}
        List positionList=PositionHandler.getInstance().findChildPositionsByPositionId(positionId);
		setTransientVar("positionList",PositionHandler.getInstance().findPositionNamebyPositionId(positionList));
		//setTransientVar("userList",PositionHandler.getInstance().findChildUsersByPositionId(positionList));
	 return success();
	}
	public Object actCheckPositionUserPower(){
		setCheckEditAuth(false);
		setCheckAuth(false);
		String checkName=request("checkName").stringValue("NoPositionWithTaskType");
		setTransientVar("resultList",PositionHandler.getInstance().checkPositionUserPower(checkName));
		setTransientVar("checkName",checkName);
		return success();
	}
}
