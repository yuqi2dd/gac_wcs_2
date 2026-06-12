package workbench.apps.cc.functions.infmodule.mainframe;

import java.util.List;

import workbench.apps.cc.functions.infmodule.message.AbstractOnline;
import workbench.apps.cc.functions.infmodule.message.QueryWorkingArea;
import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.online.IMainFrameOnline;
import workbench.functions.infmodule.online.mainframe.MessageEntity;
import workbench.functions.infmodule.online.query.ResultSet;

public class MainFrameOnline extends AbstractOnline implements IMainFrameOnline {

	/**
	 * 在线修改客户资料
	 * 
	 * @return
	 */
	public ResultSet modifyCustomer(MessageEntity customer, MessageHeader msh) {
		// 数据转码
		//System.out.println("modifyCustomer is ok,return true");

		return doDeal(customer, msh);
	}

	/**
	 * 在线修改卡片标志
	 * 
	 * @return
	 */
	public ResultSet modifyCardBlock(MessageEntity cardblock, MessageHeader msh) {
		//System.out.println("modifyCardBlock is ok,return true");
		return doDeal(cardblock, msh);
	}

	/**
	 * 在线修改户口催收特别标志
	 * 
	 * @return
	 */
	public ResultSet modifyAccBlock(MessageEntity accountblock,
			MessageHeader msh) {
		//System.out.println("modifyAccBlock is ok,return true");
		return doDeal(accountblock, msh);
	}

	/**
	 * 单笔强行结案
	 * 
	 * @return true:成功结案;false:操作失败
	 */
	public ResultSet forceCloseCase(MessageEntity closecase, MessageHeader msh) {

		//System.out.println("forceCloseCase is ok,return true");
		// 解码
		return doDeal(closecase, msh);
	}

	public ResultSet doDeal(MessageEntity mse, MessageHeader msh) {
		String resultType = mse.getResultSetType();
		String queryId = mse.getId();
		List input = mse.getInputFieldList();
		List fieldMetaList = mse.getFieldMetaList();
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
