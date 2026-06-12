package workbench.functions.infmodule.online.query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.model.layout.CardLayout;
import workbench.entities.constants.QueryConstants;

public class OLQueryEntity implements QueryConstants {
	protected String id;// 在线查询实体ID

	protected String showName;// 在线查询实体显示名称

	protected int maxLength;// 在线查询实体最大数据长度（字节）

	protected int maxInputLength;// 在线查询实体最大(输入)数据长度（字节）

	protected Map fieldMetaMap;// 在线查询实体Fieldmeta

	protected List fieldMetaList;// 在线查询实体的顺序List

	protected List inputList;// 在线查询实体条件输入列表OLQueryInput对象的集合（不同查询条件的集合）页面处理

	protected CardLayout detailLayout;

	protected CardLayout nonDetailLayout; // 非明细的显示，包括查询条件和其它信息（只是针对多包交易而言）

	protected String[] listLayout = null;

	protected int lineSize;

	protected int detailSize;

	protected String searchPartId = DEFAULT_SEARCH_PART_ID;

	protected Map inputMap; // 查询条件的Map (key:partId, value=OLQueryInput对象)

	protected List inputFieldList;// 具有数据的inputlist其中数据类型是InputItem.

	/**
	 * 在线查询类型 setType: 1:single 单包 2:multitude&direct 多包全部显示
	 * 3:multitude&indirect 多包键值显示，提供链接显示明细
	 */
	protected String resultSetType;

	// private Map layOuts;

	public OLQueryEntity() {
		inputList = new ArrayList();
		fieldMetaMap = new HashMap();
		fieldMetaList = new ArrayList();
	}

	protected void fillInputList(Map requestMap) {
		if (requestMap == null || requestMap.size() == 0)
			return;
		this.inputFieldList = new ArrayList();
		Iterator it = this.fieldMetaList.iterator();
		while (it.hasNext()) {
			FieldItem fi = (FieldItem) it.next();
			if (fi.getIotype().startsWith("i")) {
				String name = fi.getName();
				// String[] value=(String[])requestMap.get(name);
				Object value = requestMap.get(name);
				String strValue = null;
				if (value != null) {

					if (value instanceof String[]) {
						strValue = ((String[]) value)[0];
					} else {
						strValue = value.toString();
					}
				}
				InputItem ii = this.getInputItemByName(name);

				if (ii != null) {

					if (value != null)
						ii.setValue(strValue);
					else
						ii.setValue(null);

				} else {
					ii = new InputItem(-1, fi.getName(), null, "String", fi
							.getLength());
					ii.setType(fi.getType());
					ii.setPrecision(fi.getPrecision());
				}
				this.maxInputLength = this.maxInputLength + ii.getLength();
				inputFieldList.add(ii);
			}
		}

	}

	protected OLQueryEntity(OLQueryEntity ol, Map paras) {
		inputList = new ArrayList();
		inputList.addAll(ol.getInputList());
		fieldMetaMap = ol.getFieldMetaMap();
		inputMap = ol.getInputMap();
		fieldMetaList = ol.getFieldMetaList();
		resultSetType = ol.getResultSetType();
		id = ol.getId();
		showName = ol.getShowName();
		detailLayout = ol.getDetailLayout();
		listLayout = ol.getListLayout();
		maxLength = ol.getMaxLength();
		detailSize = ol.getDetailSize();
		lineSize = ol.getLineSize();
		String[] searchPartStr = (String[]) paras.get("searchPart");
		if (searchPartStr != null)
			searchPartId = searchPartStr[0];
		fillInputList(paras);
	}
	

	/*
	 * 查询结果集ID 生成规则：userId+resultSetTypeId+timestamp
	 */
	// private String ResultSetId;
	public String getId() {
		return this.id;
	}

	public void setId(String entityId) {
		this.id = entityId;
	}

	public String getShowName() {
		return this.showName;
	}

	public void setShowName(String show_name) {
		this.showName = show_name;
	}

	public void setResultSetType(String type) {
		resultSetType = type;
	}

	public String getResultSetType() {
		return resultSetType;
	}

	public void setMaxLength(int length) {
		this.maxLength = length;
	}

	public int getMaxLength() {
		return this.maxLength;
	}

	public void setInputList(List input) {
		this.inputList = input;
	}

	public List getInputList() {
		return this.inputList;
	}

	public void setFieldMetaList(List fieldList) {
		this.fieldMetaList = fieldList;
	}

	public List getFieldMetaList() {
		return this.fieldMetaList;
	}

	public void setFieldMetaMap(Map fdMap) {
		this.fieldMetaMap = fdMap;
	}

	public Map getFieldMetaMap() {
		return this.fieldMetaMap;
	}

	public void addInputList(OLQueryInput input) {
		if (this.inputList != null) {
			inputList.add(input);
		}
	}

	public String getShowName(String name) {
		if (this.fieldMetaMap.containsKey(name)) {
			FieldItem item = (FieldItem) fieldMetaMap.get(name);
			if (item != null)
				return item.getShowName();
		}
		return name;
	}

	public void setListLayout(String[] layout) {
		this.listLayout = layout;
	}

	public String[] getListLayout() {
		return this.listLayout;
	}

	public void setDetailLayout(CardLayout layout) {
		this.detailLayout = layout;
	}

	public CardLayout getDetailLayout() {
		return this.detailLayout;
	}

	public int getLineSize() {
		return this.lineSize;
	}

	public void setLineSize(int linesize) {
		this.lineSize = linesize;
	}

	public Map getInputMap() {

		return this.inputMap;
	}

	public int getDetailSize() {
		return this.detailSize;
	}

	public void setDetailSize(int detailSize) {

		this.detailSize = detailSize;
	}

	public void addInputMap(OLQueryInput input) {
		if (inputMap == null)
			inputMap = new HashMap();
		inputMap.put(input.getPartId(), input);
	}

	// /**
	// * 按顺序取得所有的输入项
	// *
	// */
	// public List getInputFieldList(Map paras){
	// List inputItemList=new ArrayList();
	// Iterator it=getFieldMetaList().iterator();
	// String name=null;
	// while(it.hasNext()){
	// FieldItem fi=(FieldItem)it.next();
	//		 
	// if(fi.getIotype().startsWith("i")){
	// name=fi.getName();
	// String value=(String)paras.get(name);
	// InputItem ii=this.getInputItemByName(name);
	// ii.setValue(value);
	// inputItemList.add(ii);
	// }
	// }
	// return inputItemList;
	// }
	/**
	 * 按顺序取得所有的输入项
	 * 
	 */
	public List getInputFieldList() {
		return this.inputFieldList;
	}

	public void setNonDetailLayout(CardLayout layout) {
		this.nonDetailLayout = layout;
	}

	public CardLayout getNonDetailLayout() {
		return this.nonDetailLayout;
	}

	public String getInputItemValueByName(String name) {
		List currentInputList = (List) this.getInputMap()
				.get(this.searchPartId);
		Iterator it = currentInputList.iterator();
		while (it.hasNext()) {

			OLQueryInput oli = (OLQueryInput) it.next();
			InputItem ii = oli.getInputItemByName(name);
			if (ii != null) {
				return ii.getValue();
			}
		}
		return null;
	}

	public InputItem getInputItemByName(String name) {
		Iterator it = (Iterator) this.getInputMap().values().iterator();
		while (it.hasNext()) {
			OLQueryInput oli = (OLQueryInput) it.next();
			InputItem ii = oli.getInputItemByName(name);
			if (ii != null) {
				return new InputItem(ii);
			}
		}
		return null;
	}

	public int getMaxInputLength() {
		return maxInputLength;
	}

	public void setMaxInputLength(int maxInputLength) {
		this.maxInputLength = maxInputLength;
	}

}
