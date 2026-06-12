package workbench.apps.cc.functions.infmodule.onlineQuery;

import java.util.List;

import workbench.apps.cc.functions.infmodule.message.AbstractOnline;
import workbench.apps.cc.functions.infmodule.message.QueryWorkingArea;
import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.online.IOnlineQuery;
import workbench.functions.infmodule.online.query.OLQueryEntity;
import workbench.functions.infmodule.online.query.ResultSet;

/**
 * 在线查询实现类－－GDB版本（semacard）
 * 
 * @author cn01350
 */
public class OnlineQueryImpGDB extends AbstractOnline implements IOnlineQuery {
	/**
	 * 根据queryId(即交易代码）和输入条件列、各个域定义组装成查询消息报文，然后发送给主机，接收主机发送回的结果，
	 * 
	 * @return ResultSet
	 */

	// public ResultSet Query(String resultType, String queryId, List input,
	// List fieldMetaList) {
	public ResultSet Query(OLQueryEntity ol, MessageHeader msh) {

		String resultType = ol.getResultSetType();
		String queryId = ol.getId();
		List input = ol.getInputFieldList();
		List fieldMetaList = ol.getFieldMetaList();
		List mshList = msh.getFieldMetaList();

		// 组装报文
		byte[] msgtoSend = fillMsg(queryId, input, fieldMetaList, mshList);
		// get TraceNumber;
		traceNumber = getTCN(mshList);
		// 发送报文
		sendMsg(msgtoSend);
		// 接收报文
		byte[] rcMsg = this.ReceiviceMsg();
		// 解析报文且封装成ResultSet 返回结果为ResultSet
		if (rcMsg != null) {
			ResultSet rs = this.TranslateMsg(rcMsg, resultType, queryId,
					fieldMetaList, mshList);
			// 设置回应码
			String resCode = (String) QueryWorkingArea.resMap.get(traceNumber);
			setResCode(msh, resCode);
			QueryWorkingArea.resMap.remove(traceNumber);
			return rs;
		} else {
			// 设置回应码
			String resCode = (String) QueryWorkingArea.resMap.get(traceNumber);
			setResCode(msh, resCode);
			QueryWorkingArea.resMap.remove(traceNumber);
			return null;
		}
	}
}
