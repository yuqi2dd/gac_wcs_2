package workbench.functions.query.service;

import java.util.Map;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.services.BeanLoader;
import workbench.functions.query.QueryBuilder;
import workbench.functions.query.QueryBuilderForCustomizedSQL;
import workbench.functions.query.QueryDefinition;
import workbench.functions.query.QueryInput;

/**
 * Document ME!!!
 * @author WangTao 
 * @date 2011-12-27
 */
public class QueryService extends EntityDao{
	private QueryBuilder builder= new QueryBuilder();
	private QueryBuilderForCustomizedSQL builderCustomized = new QueryBuilderForCustomizedSQL();
	
	public QueryDefinition findQueryDefinition(String queryType) {

		return ((QueryDefinition) BeanLoader.getBean(queryType)).getClone();
	}
	
	public SQL buildSQL(QueryDefinition queryDefinition,Map<String,String> operatorMap, Map<String,String>  valueMap, String orderField, String orderSort) {
		
		QueryInput queryInput=new QueryInput(operatorMap,valueMap,orderField,orderSort);
		return builder.build(queryDefinition, queryInput);
	}
	
	public SQL buildCustomizedSQL(QueryDefinition queryDefinition,Map<String,String> operatorMap, Map<String,String>  valueMap, String orderField, String orderSort) {
		
		QueryInput queryInput = new QueryInput(operatorMap,valueMap,orderField,orderSort);
		return builderCustomized.build(queryDefinition, queryInput);
	}
	
	//调用只有SQL中的部分where语句  add by YuQi
	public String buildWhereSQL(QueryDefinition queryDefinition,Map<String,String> operatorMap, Map<String,String>  valueMap, String orderField, String orderSort) {
		
		QueryInput queryInput=new QueryInput(operatorMap,valueMap,orderField,orderSort);
		return builder.justBuildWhere(queryDefinition, queryInput);
	}
	public String buildFromSQL(QueryDefinition queryDefinition,Map<String,String> operatorMap, Map<String,String>  valueMap, String orderField, String orderSort) {
		
		QueryInput queryInput=new QueryInput(operatorMap,valueMap,orderField,orderSort);
		return builder.justBuildFrom(queryDefinition, queryInput);
	}
	
	
}
