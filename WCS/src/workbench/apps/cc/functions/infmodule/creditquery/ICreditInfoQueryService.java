package workbench.apps.cc.functions.infmodule.creditquery;

import workbench.app.cc.entities.generated.CreditInfoQueryRequest;
import workbench.app.cc.entities.generated.CreditInfoQueryRequestId;

public interface ICreditInfoQueryService {

	/**
	 * 向本地数据库插入一条新的查询记录
	 * @param creditInfoQueryRequest
	 * @return
	 * @throws Exception
	 */
	public boolean addNewQueryInfo(CreditInfoQueryRequest creditInfoQueryRequest) throws Exception ;
	
	/**
	 * 上传当前数据库中所有未返回结果的查询记录
	 * @return
	 * @throws Exception
	 */
	public boolean uploadRequest() throws Exception;
	
	/**
	 * 下载所有最新的zip文件，并同时解压，更新数据库,删除当前zip文件
	 * @return
	 * @throws Exception
	 */
	public boolean downloadResponse() throws Exception;
	
	/**
	 * 根据主键(id,name)查询当前记录是否已经曾在数据库中
	 * @param creditInfoQueryRequestId
	 * @return
	 */
	public CreditInfoQueryRequest queryInfoById(CreditInfoQueryRequestId creditInfoQueryRequestId);
	
	/**
	 * 对超过一定时间的记录或文件作清理
	 * @throws Exception
	 */
	public void cleanData() throws Exception ;
	
	/**
	 * 读取Report信息
	 * @param id
	 * @param name
	 * @return
	 */
	public String viewCreditReport(String id, String name) throws Exception;
	
	/**
	 * 更新重新提交的请求信息
	 * @param creditInfoQueryRequest
	 * @return
	 * @throws Exception
	 */
	public boolean updateQueryInfo(CreditInfoQueryRequest creditInfoQueryRequest) throws Exception;
	
}
