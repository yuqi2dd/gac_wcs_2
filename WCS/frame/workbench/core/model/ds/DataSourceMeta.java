package workbench.core.model.ds;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import workbench.core.model.layout.CardLayout;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

public class DataSourceMeta  implements java.io.Serializable{
	/**
	 * 
	 */
	private static final long serialVersionUID = -308202054697073292L;
	String pkField;
	String name;
	String showName;
	
	Map fieldsMap = new HashMap();

	List fields = new ArrayList();

	String nameField;

	String orderField;
	
	String entityClass;
	
	GroupMeta groupMeta;

	boolean defaultOrder;

	boolean useCache = true;
	
	Map<FieldMeta,String> searchFieldsmap = new HashMap<FieldMeta,String>();

	static DataSourceMetaLoader loader = new DataSourceMetaLoader();

	public boolean isUseCache() {
		return useCache;
	}

	public void setUseCache(boolean useCache) {
		this.useCache = useCache;
	}

	public static DataSourceMeta load(Element meta) {
		return loader.load(meta);
	}

	public static DataSourceMeta loadByName(String name) {
			return loader.loadByName(name);
	}
	
	public GroupMeta getGroupMeta() {
		return groupMeta;
	}
	public String getGroupField() {
		if (groupMeta == null)
			return null;
		return groupMeta.getGroupField();
	}
	
    public void setEntityclass(String classpath){
    	this.entityClass=classpath;
    }
    public String getEntityclass(){
    	return this.entityClass;
    }
	public String getNameField() {
		return nameField;
	}

	public void setNameField(String nameField) {
		this.nameField = nameField;
	}

	public boolean getDefaultOrder() {
		return defaultOrder;
	}

	public void setDefaultOrder(boolean defaultOrder) {
		this.defaultOrder = defaultOrder;
	}

	public String getOrderField() {
		return orderField;
	}

	public void setOrderField(String orderField) {
		this.orderField = orderField;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	// public String getNameByShowName(String name){
	// name = getShowName(name);
	// return name;
	// }

	public Map<FieldMeta, String> getSearchFieldsmap() {
		return searchFieldsmap;
	}

	public void setSearchFieldsmap(Map<FieldMeta, String> searchFieldsmap) {
		this.searchFieldsmap = searchFieldsmap;
	}

	public String getShowName() {
		return showName;
	}

	public void setShowName(String showName) {
		this.showName = showName;
	}

	void addField(FieldMeta field) {
		Debug.check(field);
		fieldsMap.put(field.getName(), field);
		fields.add(field);
	}

	public boolean getIsNullable(String fname) {
		int len = fields.size();
		for (int i = 0; i < len; i++) {
			FieldMeta tmp = (FieldMeta) fields.get(i);
			if (tmp.getName().equals(fname)) {
				return tmp.isNullable();
			}
		}
		return false;
	}

	public void setFieldNull(String FieldName, boolean isnullable) {
		FieldMeta fm = (FieldMeta) fieldsMap.get(FieldName);
		fm.setNullable(isnullable);
		getFieldListNull(FieldName, isnullable);
	}

	public void getFieldListNull(String fname, boolean flag) {
		int len = fields.size();
		for (int i = 0; i < len; i++) {
			FieldMeta tmp = (FieldMeta) fields.get(i);
			if (tmp.getName().equals(fname)) {
				tmp.setNullable(flag);
				return;
			}
		}
	}

	public String getPkField() {
		return pkField;
	}

	public void setPkField(String pkField) {
		this.pkField = pkField;
	}

	public FieldMeta getField(String name) {
		return (FieldMeta) fieldsMap.get(name);
	}

	public String getShowName(String fieldName) {
		FieldMeta field = getField(fieldName);
		if (field == null)
			throw Exceptions.code("ds.err_unknown_field").param(fieldName);
		return field.getShowName();
	}

	public List getVisibleListableFields() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isVisible() && fieldMeta.isListable())
				ret.add(fieldMeta);
		}
		return ret;
	}

	public List getVisibleListableFieldsName() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isVisible() && fieldMeta.isListable())
				ret.add(fieldMeta.getName());
		}
		return ret;
	}
	public List getVisibleViewableFields() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isVisible() && fieldMeta.isViewable())
				ret.add(fieldMeta);
		}
		return ret;
	}

	public List getShowForEditFields() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isUpdatable() || fieldMeta.isShowForEdit())
				ret.add(fieldMeta);
		}
		return ret;
	}

	public List getVisibleAddableFields() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isVisible() && fieldMeta.isAddable())
				ret.add(fieldMeta);
		}
		return ret;
	}
	public List getQueriableFields() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isQueriable())
				ret.add(fieldMeta);
		}
		return ret;
	}

	public List getVisibleUpdatableFields() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isVisible() && fieldMeta.isUpdatable())
				ret.add(fieldMeta);
		}
		return ret;
	}

	public Map getListableFields() {
		Map ret = new HashMap();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isListable())
				ret.put(fieldMeta.getName(), fieldMeta);
		}
		return ret;
	}

	// ===================for show visible property in xml==============
	public List getViewableFields() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isViewable())
				ret.add(fieldMeta);
		}
		return ret;
	}

	public Map getViewableFields_Map() {
		Map ret = new HashMap();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isViewable())
				ret.put(fieldMeta.getName(), fieldMeta);
		}
		return ret;
	}

	public Map getAddableFields_Map() {
		Map ret = new HashMap();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isAddable())
				ret.put(fieldMeta.getName(), fieldMeta);
		}
		return ret;
	}

	public List getOnlyVisibleFields() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isVisible() && !fieldMeta.isEditable())
				ret.add(fieldMeta);
		}
		return ret;
	}

	public List getUpdatableFields() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isUpdatable()) {
				ret.add(fieldMeta);
			}
		}
		return ret;
	}

	public List getOnlyListableFields() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isListable()) {
				ret.add(fieldMeta);
			}
		}
		return ret;
	}

	// =============================add by Xu Ning=========================

	public List getUpdatableFieldNames() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isUpdatable()) {
				ret.add(fieldMeta.getName());
			}
		}
		return ret;
	}

	public List getAddableFieldNames() {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.isAddable())
				ret.add(fieldMeta.getName());
		}
		return ret;
	}

	public List getFieldsBySelector(String selector) {
		List ret = new ArrayList();
		int i, n = fields.size();
		for (i = 0; i < n; i++) {
			FieldMeta fieldMeta = (FieldMeta) fields.get(i);
			if (fieldMeta.matchSelector(selector))
				ret.add(fieldMeta);
		}
		return ret;
	}

	public List getFieldShowNames(List names) {
		List ret = new ArrayList(names.size());
		int i, n = names.size();
		for (i = 0; i < n; i++) {
			String name = (String) names.get(i);
			FieldMeta fieldMeta = getField(name);
			ret.add(fieldMeta.getShowName());
		}
		return ret;
	}

	public List getFieldBaseNames(List names) {
		List ret = new ArrayList(names.size());
		int i, n = names.size();
		for (i = 0; i < n; i++) {
			String name = (String) names.get(i);
			FieldMeta fieldMeta = getField(name);
			ret.add(fieldMeta.getBaseName());
		}
		return ret;
	}

	public String getBaseName(String name) {
		FieldMeta fieldMeta = getField(name);
		if (fieldMeta == null)
			throw Exceptions.code("ds.err_unknown_field").param(name);
		return fieldMeta.getBaseName();
	}

	public Map transToBaseName(Map vars) {
		if (vars == null)
			return null;
		Map ret = new HashMap(vars.size());
		Iterator it = vars.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			String name = (String) entry.getKey();
			String baseName = getBaseName(name);
			ret.put(baseName, entry.getValue());
		}
		return ret;
	}

	public List getFields(List names) {
		if (names == null)
			return null;
		List ret = new ArrayList(names.size());
		int i, n = names.size();
		for (i = 0; i < n; i++) {
			String name = (String) names.get(i);
			FieldMeta fieldMeta = getField(name);
			if(fieldMeta!=null)
			    ret.add(fieldMeta);
		}
		return ret;
	}

	public Map getFieldsMap() {
		return fieldsMap;
	}

	public void setFieldsMap(Map fieldsMap) {
		this.fieldsMap = fieldsMap;
	}

	public boolean pkNullable=false;

	public boolean isPkNullable() {
		return pkNullable;
	}

	public void setPkNullable(boolean getPkNullable) {
		this.pkNullable = getPkNullable;
	}


}
