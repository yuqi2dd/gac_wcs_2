package workbench.functions.infmodule;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class MessageHeader {
	/**
	 * 交易基本格式头定义 fieldMetaList中的元素为 MessageHeaderItem(boolean nullable, int
	 * length, String name, String type)
	 */

	private List fieldMetaList = new LinkedList();

	private Map fieldMetaMap = new HashMap();

	private String name = "_0000_";

	private int length;// total length

	
	public MessageHeader(MessageHeader mh, Map requestParas) {
		setFieldMetaList(mh.getFieldMetaList());
		//fieldMetaList.addAll(mh.getFieldMetaList());
		fieldMetaMap=mh.getFieldMetaMap();
		length = mh.getLength();
		name = mh.getName();
		Iterator it = requestParas.keySet().iterator();
		while (it.hasNext()) {
			String key = (String) it.next();
			Object value = (Object) requestParas.get(key);
			if (value != null) {
				if (value instanceof String)
					setValueByName(key, (String) value);
				else if (value instanceof String[]) {
					setValueByName(key, ((String[]) value)[0]);
				} else {
					setValueByName(key, value.toString());
				}

			}
		}
	}

	public MessageHeader() {

	}

	public List getFieldMetaList() {
		return fieldMetaList;
	}

	public void setFieldMetaList(List vfieldMetaList) {
		if(vfieldMetaList==null){
			return ;
		}
        Iterator it=vfieldMetaList.iterator();
        while(it.hasNext()){
        	MessageHeaderItem mhi=(MessageHeaderItem)it.next();
        	fieldMetaList.add(new MessageHeaderItem(mhi));
        }
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getLength() {
		return length;
	}

	public void setLength(int length) {
		this.length = length;
	}

	public String getValueByName(String name) {
		if (fieldMetaMap.containsKey(name)) {
			Integer value = (Integer) fieldMetaMap.get(name);
			if (value == null)
				return null;
			int index = value.intValue();
			MessageHeaderItem item = (MessageHeaderItem) fieldMetaList
					.get(index);
			return item.getValue();
		}
		return null;
	}

	public void setValueByName(String name, String value) {
		if (fieldMetaMap.containsKey(name)) {
			Integer index = (Integer) fieldMetaMap.get(name);
			// int index=Integer.parseInt(indexStr);
			if (index != null) {
				MessageHeaderItem item = (MessageHeaderItem) fieldMetaList
						.get(index.intValue());

				item.setValue(value);
			}
		}
	}

	public Map getFieldMetaMap() {
		return fieldMetaMap;
	}

	public void setFieldMetaMap(Map fieldMetaMap) {
		this.fieldMetaMap = fieldMetaMap;
	}

}
