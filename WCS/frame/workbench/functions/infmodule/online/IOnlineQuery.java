package workbench.functions.infmodule.online;

import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.online.query.OLQueryEntity;
import workbench.functions.infmodule.online.query.ResultSet;

public interface IOnlineQuery {
	/**
	 * 
	 * @param queryId 查询名称（同交易代码）
	 * @param input 查询条件（元素类型是InputItem）
	 * @param fieldMetaList 返回结果列表域的定义（长度，类型，名称）(元素类型是FieldItem) 
	 * @return ResultSet 系统自定义的结果集
	 */
	//public ResultSet Query(String resultType,String queryId,List input,List fieldMetaList);
	/**
	 * 
	 * @param ol 在线查询实体ol
	 * @param header 交易基本格式头
	 * @return ResultSet 系统自定义的结果集
	 */
	public ResultSet Query(OLQueryEntity ol,MessageHeader header);
}
