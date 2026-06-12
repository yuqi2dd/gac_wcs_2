package workbench.functions.infmodule.online.query;

import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import org.dom4j.Element;
import org.springframework.context.i18n.LocaleContextHolder;

import workbench.core.model.layout.CardLayout;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.entities.constants.QueryConstants;
import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.MessageHeaderItem;
import workbench.functions.infmodule.message.KeyBuilder;

public class OnlineQueryUtil implements QueryConstants {
	boolean useCache = true;

	Map cache = new Hashtable();

	ResourceBundle bundle = null;

	String rootpath = "/resource/onlineQuery/";

	String bundlePrefix = "online";

	public synchronized OLQueryEntity loadConfigByName(String filename, Map paras) {
		if (useCache) {
			OLQueryEntity ol = (OLQueryEntity) cache.get(filename);
			if (ol != null) {
				return new OLQueryEntity(ol, paras);
			}
		}
		bundle = ResourceBundle.getBundle(bundlePrefix, LocaleContextHolder
				.getLocale());

		Element node = Dom4jUtils.loadFromClassPath(rootpath + filename
				+ ".xml");
		OLQueryEntity ol = this.load(node, bundle);
		if (useCache)
			cache.put(filename, ol);

		return new OLQueryEntity(ol, paras);
	}

	public synchronized OLQueryEntity loadConfigByName(String filename) {
		if (useCache) {
			OLQueryEntity ol = (OLQueryEntity) cache.get(filename);
			if (ol != null) {
				return ol;
			}
		}
		bundle = ResourceBundle.getBundle(bundlePrefix, LocaleContextHolder
				.getLocale());

		Element node = Dom4jUtils.loadFromClassPath(rootpath + filename
				+ ".xml");
		OLQueryEntity ol = this.load(node, bundle);
		if (useCache)
			cache.put(filename, ol);

		return ol;
	}

	// 获取key所指向特定field的值 @K
	public String getHeaderMetaValue(String key, MessageHeader meta) {
		Map metaIndexMap = meta.getFieldMetaMap();
		List metaList = meta.getFieldMetaList();
		int index;
		String result = null;
		if (metaIndexMap.containsKey(key)) {
			index = ((Integer) metaIndexMap.get(key)).intValue();
			result = ((MessageHeaderItem) metaList.get(index)).getValue();
		}
		return result;
	}

	// 将key所指向的feild值设为String value @K
	public void setHeaderMetaValue(String key, String value, MessageHeader meta) {
		Map metaIndexMap = meta.getFieldMetaMap();
		List metaList = meta.getFieldMetaList();
		int index;
		MessageHeaderItem itm;
		if (metaIndexMap.containsKey(key)) {
			index = ((Integer) metaIndexMap.get(key)).intValue();
			itm = (MessageHeaderItem) metaList.get(index);
			if (itm.getType().startsWith("n"))
				itm.setValue(KeyBuilder.formatNumberL(itm.getLength(), value));
			else
				itm.setValue(KeyBuilder.formatStringR(itm.getLength(), value));
		}
	}

	// @K
	public Map fillParasMapRec(byte[] b, MessageHeader meta) throws Exception {
		ByteArrayInputStream bis = new ByteArrayInputStream(b);
		String strField;
		byte[] field;
		Map paras = new HashMap();
		Iterator it = meta.getFieldMetaList().iterator();
		while (it.hasNext()) {
			MessageHeaderItem metai = (MessageHeaderItem) it.next();
			field = new byte[metai.getLength()];
			bis.read(field);
			strField = new String(field);
			paras.put(metai.getName(), strField);
		}
		return paras;

	}

	public  MessageHeader loadBodyByName(String filename, Map paras) {
		return loadMessageHeaderByName(filename, paras);
	}

	public  MessageHeader loadMessageHeaderByName(String filename, Map paras) {
		if (useCache) {
			MessageHeader mh = (MessageHeader) cache.get(filename);
			if (mh != null)
				{ 
				 return getMessageHeader(mh,paras);
				}
		}
        MessageHeader mh=initMessageHeader(filename);
        
		return getMessageHeader(mh,paras);
	}
	public synchronized MessageHeader getMessageHeader(MessageHeader mh,Map paras){
		return new MessageHeader(mh,paras);
	}
    private synchronized MessageHeader initMessageHeader(String filename){
    	if(useCache&&cache.containsKey(filename)){
    		return (MessageHeader)cache.get(filename);
    	}
    	Element node = Dom4jUtils.loadFromClassPath(rootpath + filename
				+ ".xml");
		MessageHeader mh = this.loadMsgHdr(node);

		if (useCache)
			cache.put(filename, mh);
	 
		return mh;
    }
	public int initField(OLQueryEntity ol, Element root) {
		List fields = root.elements("Field");
		int i = 0, n = fields.size();
		Map fieldMap = ol.getFieldMetaMap();
		List fieldList = ol.getFieldMetaList();
		int detailSize = 0;
		for (i = 0; i < n; i++) {
			Element tmp = (Element) fields.get(i);
			String name = tmp.attributeValue("name");
			String showNameKey = tmp.attributeValue("showNameKey");
			String length = tmp.attributeValue("length", "0");
			String type = tmp.attributeValue("type", "ans");
			String iotype = tmp.attributeValue("iotype", "o");

			String showName = showNameKey;

			String precision = null;
			String lens[] = length.split("\\.");
			if (lens.length > 1) {
				length = lens[0];
				precision = lens[1];
			}
			if (bundle != null && showNameKey != null)
				showName = bundle.getString(showNameKey);
			else
				showName = name;
			FieldItem item = new FieldItem(name, showName, Integer
					.parseInt(length), type);

			item.setIotype(iotype);
			boolean isDetail = Boolean.valueOf(
					tmp.attributeValue("isDetail", "false")).booleanValue();
			item.setIsDetailItem(isDetail);
			boolean isListItem = Boolean.valueOf(
					tmp.attributeValue("isListItem", "false")).booleanValue();
			item.setListItem(isListItem);
			if (precision != null)
				item.setPrecision(Integer.parseInt(precision));
			if (isDetail) {
				detailSize = detailSize + item.getLength()
						+ item.getPrecision();
			}
			fieldMap.put(name, item);
			fieldList.add(item);
		}
		return detailSize;
	}

	protected MessageHeader loadMsgHdr(Element root) {
		MessageHeader msh = new MessageHeader();
		String id = root.attributeValue("id");
		msh.setName(id);
		int length = Integer.valueOf(root.attributeValue("totalLength"))
				.intValue();
		msh.setLength(length);

		List fields = root.elements("Field");

		int i = 0, n = fields.size();
		List fieldList = msh.getFieldMetaList();
		Map fieldMap = msh.getFieldMetaMap();
		for (i = 0; i < n; i++) {
			Element tmp = (Element) fields.get(i);
			String name = tmp.attributeValue("name");
			String lengthStr = tmp.attributeValue("length", "0");
			String type = tmp.attributeValue("type", "String");
			String isNullable = tmp.attributeValue("isNullable", "false");
			MessageHeaderItem item = new MessageHeaderItem(Boolean
					.getBoolean(isNullable), Integer.parseInt(lengthStr), name,
					type);
			fieldList.add(item);
			fieldMap.put(name, new Integer(i));
		}
		return msh;

	}

	private OLQueryEntity load(Element root, ResourceBundle bundle) {
		OLQueryEntity dsMeta = new OLQueryEntity();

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
		int detailSize = initField(dsMeta, root);

		// 初始化查询输入条件

		this.initInput(dsMeta, root, bundle);

		// 初始化output部分
		Element output = root.element("output");
		if (output != null) {
			if ("3".equals(resultType)) {
				Element showList = output.element("List");
				String linesize = showList.attributeValue("lineSize", "0");
				dsMeta.setLineSize(Integer.parseInt(linesize));

				String layoutStr = showList.getTextTrim();

				dsMeta.setListLayout(layoutStr.split(";"));

			}
			// 如果是多包交易（可能以后单包交易也要改成这样），解析非明细部分的显示
			if (!resultType.equals("1")) {
				Element nonDetailEle = output.element("nonDetail");
				String nonDetailStr = nonDetailEle.getStringValue();
				CardLayout cardlayout = new QueryLayoutParser(dsMeta)
						.parseCard(nonDetailStr);
				dsMeta.setNonDetailLayout(cardlayout);
			}

			// 多包交易的明细显示
			Element detail = output.element("Detail");
			int detaillength = Integer.parseInt(detail.attributeValue("length",
					"0"));
			if (detaillength == 0) {
				detaillength = detailSize;
			}
			dsMeta.setDetailSize(detaillength);
			// String detailStr = detail.getTextTrim();
			String detailStr = detail.getStringValue();
			parseLayouts(dsMeta, detailStr);
		}

		return dsMeta;
	}

	// 取得查询条件的设置
	protected void initInput(OLQueryEntity entity, Element root,
			ResourceBundle bundle) {
		Element input = root.element("input");

		if (input != null) {
			List parts = input.elements("part");
			List items;
			Iterator partsIt = parts.iterator();
			while (partsIt.hasNext()) {
				Element part = (Element) partsIt.next();

				// 设置OLQueryItem的属性
				String partId = part.attributeValue("id");
				String name = part.attributeValue("name");
				String showNameKey = part.attributeValue("showNameKey");
				String showName = getShowName(part.attributeValue("showName"),
						showNameKey, bundle);

				OLQueryInput inputPart = new OLQueryInput(partId, name,
						showName);

				// 取得查询条件
				items = part.elements("item");
				// for (j = 0; j < items.size(); j++) { //items.size() ==0时
				// 会出现错误
				Iterator itemIt = items.iterator();
				while (itemIt.hasNext()) {
					Element item = (Element) itemIt.next();
					String enumName = item.attributeValue("enumName");

					String dataType = item.attributeValue("dataType", "String");
					String format=null;
					if(dataType.equals("Date")||dataType.equals("DateTime")){
						format=item.attributeValue("format", "ymd");
					}
					String value=item.attributeValue("value");
				
					String inputLength = item
							.attributeValue("inputLength", "0");
					String itemName = item.attributeValue("name");
					FieldItem fi = (FieldItem) entity.getFieldMetaMap().get(
							itemName);
					String itemShowName = fi.getShowName();

					String type = ((FieldItem) entity.getFieldMetaMap().get(
							itemName)).getType();
					boolean nullable = Boolean.getBoolean(item
							.attributeValue("nullable"));
					InputItem inputItem = new InputItem(itemName, itemShowName,
							enumName, dataType, Integer.parseInt(inputLength),
							nullable);
					inputItem.setType(type);
					inputItem.setPrecision(fi.getPrecision());
					inputItem.setLength(fi.getLength());
					inputItem.setFormat(format);
					inputItem.setValue(value);
					inputPart.addInputItemList(inputItem);
					// entity.addInputList(inputItem);

				}
				entity.addInputList(inputPart);
				entity.addInputMap(inputPart);
			}

		}
	}

	protected String getShowName(String showName, String showNameKey,
			ResourceBundle bundle) {
		if (showNameKey != null && bundle != null) {
			showName = bundle.getString(showNameKey);
		}
		return showName;

	}

	protected void parseLayouts(OLQueryEntity ol, String layoutStr) {
		CardLayout cardlayout = new QueryLayoutParser(ol).parseCard(layoutStr);
		ol.setDetailLayout(cardlayout);
	}
}
