package workbench.functions.infmodule.online.mainframe;

import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import org.dom4j.Element;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.model.layout.CardLayout;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.MessageHeaderItem;
import workbench.functions.infmodule.online.query.FieldItem;
import workbench.functions.infmodule.online.query.InputItem;
import workbench.functions.infmodule.online.query.OnlineQueryUtil;
import workbench.functions.infmodule.online.query.QueryLayoutParser;

public class OnlineModifyUtil extends OnlineQueryUtil{
	boolean useCache = true;

	Map cache = new Hashtable();

	ResourceBundle bundle = null;

	String rootpath = "/resource/onlineModify/";
	String bundlePrefix="online";

	public MessageEntity loadMessageEntityByName(String filename, Map paras) {
		if (useCache) {
			MessageEntity ol = (MessageEntity) cache.get(filename);
			if (ol != null) {
				return new MessageEntity(ol, paras);
			}
		}
		bundle = ResourceBundle.getBundle(bundlePrefix, LocaleContextHolder
				.getLocale());

		Element node = Dom4jUtils.loadFromClassPath(rootpath + filename
				+ ".xml");
		MessageEntity ol = this.load(node, bundle);
		if (useCache)
			cache.put(filename, ol);

		return new MessageEntity(ol, paras);
	}

	public MessageEntity loadMessageEntityByName(String filename) {
		if (useCache) {
			MessageEntity ol = (MessageEntity) cache.get(filename);
			if (ol != null) {
				return ol;
			}
		}
		bundle = ResourceBundle.getBundle(bundlePrefix, LocaleContextHolder
				.getLocale());

		Element node = Dom4jUtils.loadFromClassPath(rootpath + filename
				+ ".xml");
		MessageEntity ol = this.load(node, bundle);
		if (useCache)
			cache.put(filename, ol);

		return ol;
	}

	
	private MessageEntity load(Element root, ResourceBundle bundle) {
		MessageEntity dsMeta = new MessageEntity();
		String id = root.attributeValue("id");
		dsMeta.setId(id);

		String showNameKey = root.attributeValue("showNameKey");
		String metaShowName = showNameKey;
		if (showNameKey != null && bundle != null) {
			metaShowName = bundle.getString(showNameKey);
		}
		dsMeta.setShowName(metaShowName);

		int length = Integer.valueOf(root.attributeValue("totalLength"))
				.intValue();
		dsMeta.setMaxLength(length);

		String resultType = root.attributeValue("resultSetType");
		dsMeta.setResultSetType(resultType);

		// 初始化字段域
		int detailSize=initField(dsMeta, root);

		// 初始化查询输入条件
		
        this.initInput(dsMeta,root,bundle);
        

		// 初始化output部分
		Element output = root.element("output");
		if (output != null) {
			if ("3".equals(resultType)) {
				Element showList = output.element("List");
				String linesize = showList.attributeValue("lineSize","0");
				dsMeta.setLineSize(Integer.parseInt(linesize));

				String layoutStr = showList.getTextTrim();

				dsMeta.setListLayout(layoutStr.split(";"));

			}
			//如果是多包交易（可能以后单包交易也要改成这样），解析非明细部分的显示
			if(!resultType.equals("4")&&!resultType.equals("1"))
			{
				Element nonDetailEle = output.element("nonDetail");
				String nonDetailStr = nonDetailEle.getStringValue();
				CardLayout cardlayout = new QueryLayoutParser(dsMeta).parseCard(nonDetailStr);
				dsMeta.setNonDetailLayout(cardlayout);
			}
		
			
			//多包交易的明细显示
			Element detail = output.element("Detail");
			int detaillength = Integer.parseInt(detail.attributeValue("length",
					"0"));
			if(detaillength==0){
				detaillength=detailSize;
			}
			dsMeta.setDetailSize(detaillength);
			//String detailStr = detail.getTextTrim();
			String detailStr = detail.getStringValue();
			parseLayouts(dsMeta, detailStr);
		}

		return dsMeta;
	}

	

//	public MessageHeader loadMessageHeaderByName(String filename, Map paras) {
//		if (useCache) {
//			MessageHeader mh = (MessageHeader) cache.get(filename);
//			if (mh != null)
//				return new MessageHeader(mh, paras);
//		}
//
//		Element node = Dom4jUtils.loadFromClassPath(rootpath + filename
//				+ ".xml");
//		MessageHeader mh = this.loadMsgHdr(node);
//
//		if (useCache)
//			cache.put(filename, mh);
//		return new MessageHeader(mh, paras);
//
//	}

	
}
