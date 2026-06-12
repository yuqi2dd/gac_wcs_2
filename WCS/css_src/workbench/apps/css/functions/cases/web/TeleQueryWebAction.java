package workbench.apps.css.functions.cases.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.entities.generated.User;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.QueryField;
import workbench.functions.query.web.QueryWebAction;
import workbench.functions.user.services.PositionHandler;
import workbench.functions.user.services.UserHandler;

/**
 * Document ME!!!
 * @author WangTao 
 * @date 2011-12-27
 */
public class TeleQueryWebAction extends QueryWebAction {
	
	@Override
	public Object actView() {
		String queryType = request("queryType").stripedStringValue();
		QueryDefinition queryDefinition= getQueryService().findQueryDefinition(queryType);
		setTransientVar("queryDefinition", queryDefinition);
		
		List userList = UserHandler.getInstance().findAllSubUsers(getPositionId(),getUserId());
		List userMapList=new ArrayList();
		for (Iterator iterator = userList.iterator(); iterator.hasNext();) {
			User user = (User) iterator.next();
			Map userMap = new HashMap();
			userMap.put("id", user.getUserId());
			userMap.put("value", user.getUserNameCn());
			userMapList.add(userMap);
		}
		Map selectionMap = new HashMap();
		selectionMap.put("subUsers", userMapList);
		queryDefinition.getQueryFields();
		setTransientVar("queryType", queryType);
		setTransientVar("selectionMap", selectionMap);
		return success();
	}
	 
	protected void prepareQuery(Map<String, String> operatorMap,
			Map<String, String> valueMap,
			QueryDefinition queryDefinition) {
		QueryField queryField=new QueryField();
		queryField.setFieldName("CaseSum.currPositionId");
		queryField.setOperators(QueryField.OPERATOR_IN);
		queryDefinition.addQueryField(queryField);
		operatorMap.put("CaseSum.currPositionId", QueryField.OPERATOR_IN);
		String positionId=getPositionId();
		
		List subPositionId=PositionHandler.getInstance().findChildPositionsByPositionId(positionId);
		StringBuffer positionIds=new StringBuffer();
		for (Iterator iterator = subPositionId.iterator(); iterator.hasNext();) {
			String pId = (String) iterator.next();
			positionIds.append(pId).append(",");
		}
		positionIds.append(positionId);
		valueMap.put("CaseSum.currPositionId", positionIds.toString());
	}
	 
}
