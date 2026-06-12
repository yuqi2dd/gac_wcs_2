package workbench.functions.infmodule;

import java.util.Map;

import workbench.core.services.BeanLoader;
//import workbench.functions.channel.services.ChannelService;
import workbench.functions.channel.services.IChannel;
import workbench.functions.channel.services.IContent;
import workbench.functions.infmodule.online.IMainFrameOnline;
import workbench.functions.infmodule.online.mainframe.MessageEntity;
import workbench.functions.infmodule.online.mainframe.OnlineModifyUtil;

public class OnlineManager {
	private static OnlineManager _instance = null;// =new OnlineManager();

	private IChannel onlineMail; // 邮件接口

	private IChannel onlineLetter; // 信函接口

	private IChannel onlineSMS; // 短信接口

	private IMainFrameOnline mainframeModify; // 主机在线修改接口

	// private ChannelService channelservice=ChannelService.getInstance();
	private OnlineModifyUtil mLoader = new OnlineModifyUtil();

	// private OnlineSearchManager onlineSearchManager; //在线查询接口

	public static OnlineManager getInstance() {
		if (_instance == null) {
			if (BeanLoader.containsBean(OnlineManager.class)) {
				_instance = (OnlineManager) BeanLoader
						.getBean(OnlineManager.class);
			} else
				_instance = new OnlineManager();
		}
		return _instance;
	}

	public void setOnlineLetter(IChannel letter) {

		this.onlineLetter = letter;
	}

	public IChannel getBatchLetter() {
		if (this.onlineLetter == null)
			this.onlineLetter = (IChannel) BeanLoader.getBean("OLLetter");
		return this.onlineLetter;
	}

	public void setOnlineMail(IChannel mail) {
		this.onlineMail = mail;
	}

	public IChannel getOnlineMail() {
		if (this.onlineMail == null)
			this.onlineMail = (IChannel) BeanLoader.getBean("OLMail");
		return this.onlineMail;
	}

	public void setOnlineSMS(IChannel sms) {
		this.onlineSMS = sms;
	}

	public IChannel getOnlineSMS() {
		if (this.onlineSMS == null)
			this.onlineSMS = (IChannel) BeanLoader.getBean("OLSMS");
		return this.onlineSMS;
	}

	public void setMainframeModify(IMainFrameOnline mfb) {
		this.mainframeModify = mfb;
	}

	public IMainFrameOnline getMainframeModify() {
		if (this.mainframeModify == null)
			this.mainframeModify = (IMainFrameOnline) BeanLoader
					.getBean(IMainFrameOnline.class);
		return this.mainframeModify;
	}

	/**
	 * 单笔发送邮件
	 * 
	 * @return true:发送成功 ;false:发送失败
	 */
	public boolean sendMail(IContent content) {
		onlineMail.send(content, null);
		return true;
	}

	/**
	 * 单笔发送信函
	 * 
	 * @return true:发送成功 ;false:发送失败
	 */
	public boolean sendLetter(IContent content) {
		onlineLetter.send(content, null);
		return true;
	}

	/**
	 * 单笔发送短信
	 * 
	 * @return true:发送成功 ;false:发送失败
	 */
	public boolean sendSMS(IContent content) {
		return onlineSMS.send(content, null);
	}

	/**
	 * 单笔强行结案
	 * 
	 * @return true:成功结案 ; false：操作失败
	 */
	public String forceCloseCase(String id, Map paras, MessageHeader msh) {
		MessageEntity cardblock = getMessageEntityByName(id, paras);
		mainframeModify.forceCloseCase(cardblock, msh);
		return setResCode(msh);
	}

	/**
	 * 在线修改客户资料
	 * 
	 * @return true:成功修改;false:修改失败
	 */
	public String modifyCustomer(String id, Map paras, MessageHeader msh) {
		MessageEntity cardblock = getMessageEntityByName(id, paras);
		mainframeModify.modifyCustomer(cardblock, msh);
		return setResCode(msh);
	}
	private String setResCode(MessageHeader msh){
		String resCode=msh.getValueByName("ResponseCode");
		if("00".equals(resCode)){
			return null;
		}else if(resCode!=null){
			return resCode;
		}else{
			return "";
		}
	}

	/**
	 * 在线修改卡片标志
	 * 
	 * @return resCode
	 */
	public String modifyCardBlock(String id, Map paras, MessageHeader msh) {
		MessageEntity cardblock = getMessageEntityByName(id, paras);
		// cardblock.set
		mainframeModify.modifyCardBlock(cardblock, msh);
		return setResCode(msh);
//		if ("00".equals(resCode))
//			return true;
//		else
//			return false;
	}


	/**
	 * 在线修改户口催收特别标志
	 * 
	 * @return
	 */
	public String modifyAccBlock(String id, Map paras, MessageHeader msh) {
		MessageEntity cardblock = getMessageEntityByName(id, paras);
		mainframeModify.modifyAccBlock(cardblock, msh);
		return setResCode(msh);
//		if ("00".equals(resCode))
//			return true;
//		else
//			return false;
	}

	public MessageEntity getMessageEntityByName(String id, Map paras) {
		return mLoader.loadMessageEntityByName(id, paras);
	}

	public MessageHeader getMessageHeaderByName(String name, Map paras) {

		return mLoader.loadMessageHeaderByName(name, paras);

	}

	public MessageEntity getMessageEntityByName(String id) {
		return mLoader.loadMessageEntityByName(id);
	}
}
