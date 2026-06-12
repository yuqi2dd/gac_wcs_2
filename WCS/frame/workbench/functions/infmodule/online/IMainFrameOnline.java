package workbench.functions.infmodule.online;

import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.online.mainframe.MessageEntity;
import workbench.functions.infmodule.online.query.ResultSet;

public interface IMainFrameOnline {
	/**
	 * 在线修改客户资料
	 * 
	 * @return
	 */
	public ResultSet modifyCustomer(MessageEntity customer, MessageHeader msh);

	/**
	 * 在线修改卡片标志
	 * 
	 * @return
	 */
	public ResultSet modifyCardBlock(MessageEntity cardblock, MessageHeader msh);

	/**
	 * 在线修改户口催收特别标志
	 * 
	 * @return
	 */
	public ResultSet modifyAccBlock(MessageEntity accounbtBlock,
			MessageHeader msh);

	/**
	 * 单笔强行结案
	 * 
	 * @return true:成功结案;false:操作失败
	 */
	public ResultSet forceCloseCase(MessageEntity closecase, MessageHeader msh);

}
