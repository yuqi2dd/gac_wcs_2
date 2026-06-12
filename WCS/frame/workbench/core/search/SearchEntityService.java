/*
 * Created on 20059る30ら
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.core.search;

import java.math.BigDecimal;
import java.sql.Date;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;
import org.jfree.util.Log;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.EntityDao;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.entities.generated.ContentTemplate;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.content.services.ContentTemplateHandler;
import workbench.utils.StringUtils;

/**
 * @author Administrator
 * 
 *         TODO To change the template for this generated type comment go to
 *         Window - Preferences - Java - Code Style - Code Templates
 */
public class SearchEntityService extends EntityDao {
	public static Map typeMap = new HashMap();
	public static String alias = "ObjAlias";
	public static Map mappingMap = new HashMap();

	public SearchEntityService() {
		initMapping();
	}

	public static SearchEntity getSearchEntity(String entityClassName,
			String modelID) {
		SearchEntity searchEntity = new SearchEntity(entityClassName, modelID);
		if (mappingMap.containsKey(entityClassName)) {
			searchEntity.setMappingList((List) mappingMap.get(entityClassName));
		}
		initialEntity(searchEntity, modelID);
		return searchEntity;
	}

	public void initMapping() {
		Element e = Dom4jUtils
				.loadFromClassPath("/resource/MetaData/mappingForSearch.xml");
		List elsList = e.elements("list");
		Iterator it = elsList.iterator();
		while (it.hasNext()) {
			Element tmp = (Element) it.next();
			String name = tmp.attributeValue("name");
			String from = tmp.attributeValue("from");
			String to = tmp.attributeValue("to");
			String op = tmp.attributeValue("op");
			String on = tmp.attributeValue("on");
			MappingEntity mEntity = new MappingEntity(name, from, to, op, on);
			if (mappingMap.containsKey(from)) {
				((List) mappingMap.get(from)).add(mEntity);
			} else {

				List mappingList = new ArrayList(1);
				mappingList.add(mEntity);
				mappingMap.put(from, mappingList);
			}
			// mappingMap.put("name",mEntity);
		}
	}

	public MappingEntity getMappingEntity(String name, String from) {
		if (mappingMap.containsKey(from)) {
			List list = (List) mappingMap.get(from);
			for (int i = 0; i < list.size(); i++) {
				MappingEntity me = (MappingEntity) list.get(i);
				if (name.equals(me.getName())) {
					return me;
				}
			}

		}
		return null;
	}

	/*
	 * public static SearchEntity getSearchEntity(String entityClassName,String
	 * document,String modelID) { SearchEntity se=new
	 * SearchEntity(entityClassName,modelID); Element
	 * root_e=Dom4jUtils.load(document); initialEntity(se,root_e); return se; }
	 */
	public static SearchEntity getSearchEntity(ContentTemplate ct) {

		Element root_e = Dom4jUtils.load(ct.getContentTemplateDocument());
		String entityClass = root_e.attributeValue("EntityClass");
		SearchEntity se = new SearchEntity(entityClass, ct
				.getContentTemplateId());
		if (mappingMap.containsKey(entityClass)) {
			se.setMappingList((List) mappingMap.get(entityClass));
		}
		initialEntity(se, root_e);
		return se;
	}

	/**
	 * 功能：从数据库的实体表中获取查询实体的模板 返回参数:Element 模板的头节点
	 */
	private static void initialEntity(SearchEntity se, String model_id) {
		Element root_e = getSearchModel_XML_Root(model_id);
		se.setEntityClassName(root_e.attributeValue("EntityClass"));
		String showName = root_e.attributeValue("showName");
		if (root_e.attributeValue("package") != null)
			se.setPackageName(root_e.attributeValue("package"));
		if (showName != null) {
			se.setEntityClassShowName(showName);
		}
		String pkField = root_e.attributeValue("pkField");
		if (pkField != null) {
			se.setPkField(pkField);
		}
		HandleSelect(root_e, se);
		// HandleWhere(root_e,se.getWhereList(),se.getFieldMap());
		HandleWhere(root_e, se);
		// HandleOrderBy(root_e,se.getOrderList());
		HandleOrderBy(root_e, se);
		se.setReturn_SortNumber();
		if (typeMap.size() == 0) {
			setTypeMap();
		}
		HandleExtra(se, root_e);
	}

	private static void initialEntity(SearchEntity se, Element root_e) {

		se.setEntityClassName(root_e.attributeValue("EntityClass"));
		se.setEntityClassShowName(root_e.attributeValue("showName"));
		if (root_e.attributeValue("package") != null)
			se.setPackageName(root_e.attributeValue("package"));
		HandleSelect(root_e, se);
		Element where_e = root_e.element("where");
		if (where_e != null) {
			if ("true".equals(where_e.attributeValue("isHide")))
				se.setIsHideWhere(true);
		}
		// HandleWhere(root_e,se.getWhereList(),se.getFieldMap());
		HandleWhere(root_e, se);

		HandleOrderBy(root_e, se);
		se.setReturn_SortNumber();
		if (typeMap.size() == 0) {
			setTypeMap();
		}
		HandleExtra(se, root_e);
	}

	private static void HandleExtra(SearchEntity se, Element root_e) {
		Element extraE = root_e.element("extra");
		if (extraE == null)
			return;
		List type = extraE.elements("extraField");
		if (type == null || type.size() <= 0)
			return;
		List extraSQL = new ArrayList(type.size());
		for (int i = 0; i < type.size(); i++) {
			Element temp = (Element) type.get(i);
			Map extraMap = new HashMap(4);
			String filedName = temp.attributeValue("name");
			String fieldOp = temp.attributeValue("operation");
			String fieldValue = temp.attributeValue("value");
			String fieldType = temp.attributeValue("type");
			extraMap.put("name", filedName);
			if (fieldOp == null)
				fieldOp = "=";
			extraMap.put("operation", fieldOp);
			if (fieldValue != null){
				extraMap.put("value", fieldValue);
			    //2010-7-15 yuanjun add
				extraMap.put("tvalue", fieldValue);
			}
			if (fieldType == null) {
				fieldType = se.getFieldType(filedName);
			}
			extraMap.put("type", fieldType);
			
			extraSQL.add(extraMap);
		}
		if (extraSQL.size() > 0)
			se.setExtraSQL(extraSQL);
	}

	private static void setTypeMap() {
		typeMap.put("Int", "Y");
		typeMap.put("Number", "Y");
		typeMap.put("Decimal", "Y");
		typeMap.put("Double", "Y");
		typeMap.put("Email", "N");
		typeMap.put("Phone", "N");
		typeMap.put("Float", "Y");
		typeMap.put("Varchar", "N");
		typeMap.put("Char", "N");
		typeMap.put("Date", "N");
		typeMap.put("Datetime", "N");
		typeMap.put("Timestamp", "N");
		typeMap.put("String", "N");
	}

	private static Element getSearchModel_XML_Root(String modelID) {
		// ContentService
		// contService=(ContentService)BeanLoader.getBean("contentService");
		String result = ContentTemplateHandler.getInstance()
				.getDocumentByTemplateId(modelID);
		// String path = "/resource/MetaData/testnew_task.xml";
		// return Dom4jUtils.loadFromClassPath(path);

		return Dom4jUtils.load(result);

	}

	/**
	 * 
	 * @param filepath
	 */
	private static void HandleSelect(Element root, SearchEntity se) {
		String EntityClassName = root.attributeValue("EntityClass");
		// String showName=root.attributeValue("showName");//实体名称
		String showName_F = null;// 实体字段名称显示名称
		String FieldName = null;
		String operator = null;
		String value = null;
		String validator = null;
		boolean isS = false;
		boolean isR = false;
		int RID = 0;
		boolean isO = false;
		int orderid = 0;
		String type = null;
		Element select = root.element("select");
		boolean isHide = false;
		if (select.attributeValue("isHide") != null) {
			isHide = Boolean.valueOf(select.attributeValue("isHide"))
					.booleanValue();
			if (isHide) {
				se.setIsHideSelect(true);
			}
		}

		List FieldList = select.elements();
		int len = FieldList.size();

		for (int i = 0; i < len; i++) {

			Element Field = (Element) FieldList.get(i);

			Element showName_Field = Field.element("showName");
			FieldName = Field.attributeValue("name");
			if (showName_Field == null) {
				showName_F = FieldName;
			} else
				showName_F = showName_Field.getText();

			Element isReturn = Field.element("isReturn");
			if (isReturn != null) {
				RID = Integer.valueOf(isReturn.attributeValue("ID")).intValue();
				isR = "true".equals(isReturn.getText());
			} else {
				RID = 0;
				isR = false;
			}
			Element isSelect = Field.element("isSelect");
			if (isSelect != null) {
				isS = "true".equals(isSelect.getText());
			} else
				isS = false;
			Element type_e = Field.element("type");
			if (type_e != null) {
				type = type_e.getText();
			}
			Element validate_e = Field.element("validator");
			if (validate_e != null) {
				validator = validate_e.getText();
			} else
				validator = null;
			EntityField tmp_f = new EntityField(EntityClassName, showName_F,
					FieldName, operator, value, isS, isR, RID, isO, orderid,
					type, validator);
			se.addField(FieldName, tmp_f);
		}
	}

	/**
	 * 
	 * @param e
	 *            :xml Root节点
	 * @param fieldMap
	 *            :字段名Map
	 * @return List: where子句的List element where 下元素的情况包括：<and><or> 或者<>
	 */
	// private static void HandleWhere(Element e,List sqlList,Map fieldMap)
	// {
	// Element root=e.element("where");
	// if(root==null)
	// return ;
	//	   
	//		 
	// List where_And=root.elements();
	// if(where_And==null)
	// return ;
	// int len=where_And.size();
	//	   
	// for(int i=0;i<len;i++)
	// {
	// addFuhao("AND",sqlList);
	// Element temp=(Element)where_And.get(i);
	// handleAndOr(temp,sqlList);
	// }
	// if(len>0)
	// sqlList.remove(0);
	//	  
	// }
	private static void HandleWhere(Element e, SearchEntity se) {
		Element root = e.element("where");
		if (root == null)
			return;

		// se.setWhereString(root.getTextTrim());
		se.setWhereStringFirstTime(root.getTextTrim());
	}

	/**
	 * 
	 * @param e
	 * @return
	 */
	private static void HandleOrderBy(Element e, SearchEntity se) {

		Element root = e.element("orderby");
		List orderbylist = root.elements("orderby_field");
		int len = orderbylist.size();
		String seq_id_str = null;
		String orderby_fieldname = null;
		String order_type = "asc";
		for (int i = 0; i < len; i++) {
			Element temp = (Element) orderbylist.get(i);
			Element item = temp.element("seq_id");
			if (item != null) {
				seq_id_str = item.getText();
			}
			item = temp.element("orderby_fieldname");
			if (item != null) {
				orderby_fieldname = item.getText();

			}
			item = temp.element("order_type");
			if (item != null) {
				order_type = item.getText();

			}
			if (se.getIsReturn(orderby_fieldname)) {
				se
						.setField(orderby_fieldname, "isOrder", Boolean
								.valueOf(true));
				se.setField(orderby_fieldname, "orderType", order_type);
				se.setField(orderby_fieldname, "OrderID", Integer
						.valueOf(seq_id_str));
			}
			/*
			 * Map properties=new HashMap();
			 * properties.put("seq_id",seq_id_str);
			 * properties.put("orderby_fieldname",orderby_fieldname);
			 * properties.put("order_type",order_type);
			 * orderList.add(properties);
			 */

		}
	}

	private static void handleAndOr(Element e, List whereList) {
		if (e == null)
			return;
		Element left_e = e.element("left");
		Element right_e = e.element("right");
		boolean noChild = true;
		// 如果有<and> 或者<or>元素
		if (e.element("AND") != null || e.element("OR") != null)
			noChild = false;
		// 如果没有<left> 和<right>元素
		if (left_e == null && right_e == null) {
			handleTwoChild(e, whereList); // 逻辑错误！！！！
		}
		// //如果<left> 和<right>元素都有
		else if (left_e != null && right_e != null) {
			handleNoChild(e, whereList);
		}
		// 如果<left> 和<right>只有1个，而且<and> 或者<or>至少有一个
		else if (!noChild && (left_e == null || right_e == null)) {

			handleOneChild(e, whereList);
		} else
			// 什么元素都没有
			handleNoChild(e, whereList);
	}

	private static void handleNoChild(Element e, List whereList) {
		if (e == null)
			return;
		Element left_e = e.element("left");
		Element right_e = e.element("right");
		String type = e.getName();// and 或者 or
		if (left_e != null)
			addItem(left_e, whereList);
		if (right_e != null) {
			addFuhao(type, whereList);
			addItem(right_e, whereList);
		}
	}

	private static void handleOneChild(Element e, List whereList) {
		if (e == null)
			return;
		Element left_e = e.element("left");
		Element right_e = e.element("right");
		Element tmp = e.element("AND");
		if (tmp == null)
			tmp = e.element("OR");
		String type = e.getName();
		boolean left_emp = false;
		boolean right_emp = false;
		if (left_e == null)
			left_emp = true;
		if (right_e == null)
			right_emp = true;
		if (left_emp && !right_emp) {
			addFuhao("(", whereList);
			handleAndOr(tmp, whereList);
			addFuhao(")", whereList);
			addFuhao(type, whereList);
			addItem(right_e, whereList);

		} else if (!left_emp && right_emp && tmp != null) {

			addItem(left_e, whereList);
			addFuhao(type, whereList);
			addFuhao("(", whereList);
			handleAndOr(tmp, whereList);
			addFuhao(")", whereList);
		}
	}

	private static void handleTwoChild(Element e, List whereList) {
		if (e == null)
			return;

		Element left_e = e.element("left");
		Element right_e = e.element("right");
		String type = e.getName();
		if (left_e != null || right_e != null)
			return;
		addFuhao("(", whereList);
		List eList = e.elements();
		int len = eList.size();
		if (len > 2)
			len = 2;
		else if (len < 2)
			return;
		left_e = (Element) eList.get(0);
		addFuhao("(", whereList);
		handleAndOr(left_e, whereList);
		addFuhao(type, whereList);
		right_e = (Element) eList.get(1);
		handleAndOr(right_e, whereList);
		addFuhao(")", whereList);
	}

	public static void addItem(Element e, List whereList) {
		if (e == null)
			return;
		String FieldName = e.attributeValue("FieldName");
		String operator = e.attributeValue("operator");
		String value = e.attributeValue("value");
		Map properties = new HashMap();
		properties.put("operator", operator);
		properties.put("value", value);
		properties.put("FieldName", FieldName);
		whereList.add(properties);
	}

	private static void addFuhao(String op, List whereList) {
		Map properties = new HashMap();
		properties.put("FieldName", op);// (,),and,or
		whereList.add(properties);
	}

	/**
	 * 将select中的也加入到选择语句中去
	 * 
	 * @param se
	 * @return
	 */
	private static String addSelectToWhere(SearchEntity se) {
		Map fdmap = se.getFieldMap();
		List fdlist = se.getFieldIDList();
		Iterator it = fdlist.iterator();
		String sql = "";
		while (it.hasNext()) {
			String fdname = (String) it.next();
			EntityField ef = (EntityField) fdmap.get(fdname);

			if (ef.getIsSelect() && ef.getField_Value() != null) {
				String value = HandleOpAndValue(ef.getOperator(), ef
						.getField_Value(), ef.getType());

				if (se.getMappingList() == null
						|| !fdname.startsWith(se.getEntityClassName() + "_")) {
					fdname = alias + "." + fdname;
				}
				sql = sql + "AND " + fdname + " " + ef.getOperator() + " "
						+ value;
			}
		}
		if (sql.length() > 0)
			sql = sql.substring(3);
		return sql;
	}

	public static String formSQLStr(SearchEntity se) {
		String sql = "";
		String where = "";
		where = getWhere(se);
		String addwe = addSelectToWhere(se);
		if (where != null && where.length() > 0) {
			if (addwe != null && addwe.length() > 0)
				where = where + " and " + addwe;
		} else
			where = "where " + addwe;
		sql = getSelect(se) + " " + getFrom(se) + " " + where + " "
				+ getOrder(se);
		// sql=getSelect(se)+" "+getFrom(se)+" "+getWhere(se)+" "+addSelectToWhere(se)+" "+getOrder(se);
		return sql;
	}

	public static SQL formSQL(SearchEntity se) {
		String sql = "";
		String where = "";

		where = getWhere(se);
		String addwe = addSelectToWhere(se);
		if (where != null && where.length() > 0) {
			if (addwe != null && addwe.length() > 0)
				where = where + " and " + addwe;
		} else {
			if (addwe != null && addwe.length() > 0)
				where = "where " + addwe;
		}

		if (se.getMappingList() != null) {
			String selectStr = getSelect(se);
			String whereOn = addWhereOnStrByMapping(selectStr, se, where);
			if (where.length() > 0 && whereOn != null) {
				where = where + " and " + whereOn;
			} else if (whereOn != null) {
				where = "where " + whereOn;
			}
			// String fromStr=addFromStrByMapping(selectStr,se);
			String fromStr = addFromStrByMapping(where, selectStr, se);
			if (fromStr != null) {
				sql = selectStr + " " + getFrom(se) + "," + fromStr + " "
						+ where + " " + getOrder(se);
			} else {
				sql = getSelect(se) + " " + getFrom(se) + " " + where + " "
						+ getOrder(se);
			}

		} else {
			sql = getSelect(se) + " " + getFrom(se) + " " + where + " "
					+ getOrder(se);
		}
		SQL sqlObj = new SQL(sql);
		return sqlObj;
	}

	public static String addFromStrByMapping(String selectStr, SearchEntity se) {
		List mappingList = se.getMappingList();
		String result = "";
		String where = se.getWhereString();

		if (mappingList != null) {
			for (int i = 0; i < mappingList.size(); i++) {
				MappingEntity me = (MappingEntity) mappingList.get(i);
				String strName = me.getName() + ".";
				if (result.indexOf(strName) == -1
						&& (selectStr.indexOf(strName) != -1 || where
								.indexOf(strName) != -1)) {
					result = result + "," + me.toFromSQL();
				}
			}
		}
		if (result.length() > 0) {
			return result.substring(1);
		} else
			return null;
	}

	public static String addFromStrByMapping(String where, String selectStr,
			SearchEntity se) {
		List mappingList = se.getMappingList();
		String result = "";
		// String where=se.getWhereString();
		if (where == null) {
			where = "";
		}
		if (mappingList != null) {
			for (int i = 0; i < mappingList.size(); i++) {
				MappingEntity me = (MappingEntity) mappingList.get(i);
				String strName = me.getName() + ".";
				if (result.indexOf(strName) == -1
						&& (selectStr.indexOf(strName) != -1 || where
								.indexOf(strName) != -1)) {
					result = result + "," + me.toFromSQL();
				}
			}
		}
		if (result.length() > 0) {
			return result.substring(1);
		} else
			return null;
	}

	public static String addWhereOnStrByMapping(String selectStr,
			SearchEntity se, String whereStr) {
		List mappingList = se.getMappingList();
		String result = "";
		if (mappingList != null) {
			for (int i = 0; i < mappingList.size(); i++) {
				MappingEntity me = (MappingEntity) mappingList.get(i);
				String strName = me.getName();
				if (selectStr.indexOf(strName + ".") != -1
						|| whereStr.indexOf(strName + ".") != -1) {
					result = result + " and "
							+ me.toSQL(se.getEntityClassName(), alias);
				}
			}
		}
		if (result.length() > 5) {
			return result.substring(5);
		} else
			return null;
	}

	public static SQL formSQLByModelID(String entity_class_name, String model_id) {
		SearchEntity se = getSearchEntity(entity_class_name, model_id);
		if (se == null)
			return null;
		return formSQL(se);
	}

	public static String formSQLStrByModelID(String entity_class_name,
			String model_id) {
		SearchEntity se = getSearchEntity(entity_class_name, model_id);
		if (se == null)
			return null;
		return formSQLStr(se);
	}

	private static List sortedFieldIDList(SearchEntity se, String sortKey) {
		// sortKey:OrderID,ReturnID;
		int len = se.getFieldMap().size();
		List list = new ArrayList(len);

		for (int i = 1; i <= len; i++) {
			String fdname = se.getFieldNameByseqId(sortKey, i);
			if (fdname != null)
				list.add(fdname);
		}
		return list;
	}

	private static String getSelect(SearchEntity se) {
		String select = "";

		// List selects=se.getFieldIDList();
		List selects = sortedFieldIDList(se, "ReturnID");
		List returnList = se.getReturnList();
		returnList.clear();
		Map fdmap = se.getFieldMap();
		int len = selects.size();
		for (int i = 0; i < len; i++) {
			String FieldName = (String) selects.get(i);
			if (FieldName == null)
				continue;
			EntityField tmpEF = (EntityField) fdmap.get(FieldName);
			if (tmpEF.getIsReturn()) {
				if (se.getMappingList() == null)
					select = select + "," + alias + "." + FieldName;
				else {
					if (se.isInMappingList(FieldName)) {
						select = select + "," + FieldName;
					} else {
						select = select + "," + alias + "." + FieldName;
					}

				}

				returnList.add(tmpEF.getShowName());
			}
		}
		if (select == null || select.length() <= 0) {
			if (se.getPkField() != null)
				select = se.getPkField();
			else
				select = "";

		} else {
			String pkField = se.getPkField();
			if (pkField != null) {
				pkField = "select " + alias + "." + pkField + ",";
			} else
				pkField = "select ";
			select = pkField + select.substring(1);
		}
		return select;
	}
	
//	private static String getSelectTemp(String FieldName){
//		String select="";
//		String[] temp = FieldName.split("#")[1].split("||");
//		String selecttemp = "";
//		for(String s:temp){
//			selecttemp = selecttemp+alias+"."+s+"||";
//		}
//		select = select + "," +selecttemp.substring(0,selecttemp.length()-2);
//		return select;
//	}
	
	private static String getFrom(SearchEntity se) {
		String from = "from " + se.getEntityClassName() + " " + alias;

		return from;
	}
	/**
	 * @author Derek
	 * @param se
	 * @return
	 * @throws ParseException 
	 */
	public static SQL formSQLWithParams(SearchEntity se) throws ParseException {
		String sql = "";
		String where = "";

		SQL sqlObject = getWhereSQL(se);
		//sqlObject = addSelectToWhereSQL(se,sqlObject);
		// 复杂查询
		addSelectToWhereSQL(se,sqlObject);

		where = sqlObject.getText();

		if (se.getMappingList() != null) {
			String selectStr = getSelect(se);
			String whereOn = addWhereOnStrByMapping(selectStr, se, where);
			if (where.length() > 0 && whereOn != null) {
				where = where + " and " + whereOn;
			} else if (whereOn != null) {
				where = "where " + whereOn;
			}
			// String fromStr=addFromStrByMapping(selectStr,se);
			String fromStr = addFromStrByMapping(where, selectStr, se);
			if (fromStr != null) {
				sql = selectStr + " " + getFrom(se) + "," + fromStr + " "
						+ where + " " + getOrder(se);
			} else {
				sql = getSelect(se) + " " + getFrom(se) + " " + where + " "
						+ getOrder(se);
			}

		} else {
			sql = getSelect(se) + " " + getFrom(se) + " " + where + " "
					+ getOrder(se);
		}
		sqlObject.setText(sql);
		return sqlObject;
	}
	/*
	 * @author Derek
	 */
	private static SQL getWhereSQL(SearchEntity se) throws ParseException {
		SQL sql = null;
		String whereString = se.getWhereString();

		if (whereString == null || whereString.length() == 0) {
			sql = getExtraSQL(se);
			if(null != sql &&null != sql.getText() && sql.getText().length() > 0){
				sql.setText(" where " + sql.getText());
			}
			return sql;
		}
		String where = "";
		String[] array = whereString.split("");
		boolean in = false;
		for (int i = 0; i < array.length; i++) {
			String s = array[i];
			if (!in) {
				if (s.equals("'"))
					in = !in;
				else if (s.equals("["))
					s = alias + ".";
				else if (s.equals("]"))
					s = "";
				where += s;
			} else {
				if (s.equals("'"))
					in = !in;
				where += s;
			}
		}
		/**
		 * 为了增加一个最简易版本，而增加的处理
		 * 
		 */
		sql = getExtraSQL(se);
		//String extraSql = HandleExtraSQL(se);
		if (null != sql && null!=sql.getText() && sql.getText().length() > 0) {
			if (where != null && where.length() > 0)
				where = where + " and " + sql.getText();
			else
				where = sql.getText();
		}
		/**
		 * 结束
		 */
		if (where == null || where.length() == 0)
			return null;
		if (where != null)
			where = "where " + where;
		if (where.endsWith(" and ")) {
			where = where.substring(0, where.lastIndexOf(" and "));
		} else if (where.endsWith("AND")) {
			where = where.substring(0, where.lastIndexOf("AND"));
		} else if (where.endsWith("OR")) {
			where = where.substring(0, where.lastIndexOf("OR"));
		}
		sql.setText(where);
		return sql;
	}
	/**
	 * @author Derek
	 * @param se
	 * @return
	 * @throws ParseException 
	 */
	private static SQL getExtraSQL(SearchEntity se) throws ParseException {
		List extraSQL = se.getExtraSQL();
		if (extraSQL == null || extraSQL.size() <= 0)
			return new SQL("",new ArrayList());
		//String result = "";
		String text = "";
 		List params = new ArrayList();
		for (int i = 0; i < extraSQL.size(); i++) {
			Map itemMap = (Map) extraSQL.get(i);
			String value = (String) itemMap.get("value");
			if (value == null || value.length() <= 0)
				continue;
			String fieldName = (String) itemMap.get("name");
			String fieldOp = (String) itemMap.get("operation");
			String type = (String) itemMap.get("type");
			
			
			ArrayList list =  checkOpAndValue(fieldOp, value, type);
			if (!se.isInMappingList(fieldName))
				fieldName = alias + "." + fieldName;
			if (fieldName.equalsIgnoreCase("CaseSum_Action.createDatetime")){
				text = text + " Date(" + fieldName + ") " + fieldOp + (String)list.get(0) + " and ";
			}else{
				text = text + " " + fieldName + " " + fieldOp + (String)list.get(0) + " and ";
			}
			params.addAll((ArrayList)list.get(1));
		}

		if (text != null && text.endsWith(" and ")) {
			text = text.substring(0, text.lastIndexOf(" and "));
		}
		return new SQL(text,params);
	}
	/**
	 * @author Derek
	 * @param se
	 * @return
	 * @throws ParseException 
	 */
	private static SQL addSelectToWhereSQL(SearchEntity se,SQL sqlObject) throws ParseException {
		Map fdmap = se.getFieldMap();
		List fdlist = se.getFieldIDList();
		Iterator it = fdlist.iterator();
		
		String sql = "";
		List params = sqlObject.getParams();
		if (params == null){
			params = new ArrayList();
			sqlObject.setParams(params);
		}
		while (it.hasNext()) {
			String fdname = (String) it.next();
			EntityField ef = (EntityField) fdmap.get(fdname);

			if (ef.getIsSelect() && ef.getField_Value() != null) {
				ArrayList list = checkOpAndValue(ef.getOperator(), ef.getField_Value(), ef.getType());

				if (se.getMappingList() == null || !fdname.startsWith(se.getEntityClassName() + "_")) {
					fdname = alias + "." + fdname;
				}
				sql = sql + " AND " + fdname + " " + ef.getOperator() + (String)list.get(0);
				params.addAll((ArrayList)list.get(1));
			}
		}
		if (sql.length() > 0)
			sql = sql.substring(4);
		
		String text = sqlObject.getText();
		if (text != null && text.length() > 0) {
			if (sql != null && sql.length() > 0)
				text = text + " and " + sql;
		} else {
			if (sql != null && sql.length() > 0)
				text = " where " + sql;
		}
		sqlObject.setText(text);
		return sqlObject;
	}
	/**
	 * @author Derek
	 * @param op
	 * @param value
	 * @param type
	 * @return
	 * @throws ParseException 
	 */
	private static ArrayList checkOpAndValue(String op, String value, String type) throws ParseException {
		ArrayList sqlStatement = new ArrayList();
		
		String paramTaken = "";
		ArrayList valueList = new ArrayList();
		if ("like".equals(op)) {
			sqlStatement.add("?");
			valueList.add(new String(value + "%"));
			sqlStatement.add(valueList);
		} else if ("in".equals(op) || "not in".equals(op)) {
			String values[] = value.split(",");
			for (int i = 0; i < values.length; i++) {
				paramTaken = paramTaken + "?,";
				Object o = generalObject(values[i],type);
				valueList.add(o);
			}
			if (paramTaken.length() != 0) {
				paramTaken = paramTaken.substring(0,paramTaken.lastIndexOf(','));
			}
			paramTaken = "(" + paramTaken + ")";
		} else if ("between".equals(op)) {
			String[] vl = value.split(",");
			paramTaken = " ? and ?";
			valueList.add(generalObject(vl[0],type));
			valueList.add(generalObject(vl[1],type));
		} else if (("Date".equals(type))) {
			paramTaken = "?";
			valueList.add(generalObject(formatDate(value.trim(),true),type));
		} else if ("DateTime".equals(type)) {
			paramTaken = "?";
			valueList.add(generalObject(formatDate(value.trim(),false),type));
		} else{
			paramTaken = "?";
			valueList.add(generalObject(value,type));
		}
		sqlStatement.add(paramTaken);
		sqlStatement.add(valueList);
		return sqlStatement;
	}
	/**
	 * @author Derek
	 * @param str
	 * @param type
	 * @return
	 * @throws ParseException 
	 */
	private static Object generalObject(String str, String type) throws ParseException {
		if(type.equalsIgnoreCase("int")){
			return new Integer(str);
		}else if(type.equalsIgnoreCase("float")){
			return new Float(str);
		}else if(type.equalsIgnoreCase("number")){
			return new Integer(str);
		}else if(type.equalsIgnoreCase("decimal")){
			return new BigDecimal(str);
		}else if(type.equalsIgnoreCase("date")){
			java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
			java.util.Date date;
				date = sdf.parse(str);
				return new java.sql.Date(date.getTime());
		}else if(type.equalsIgnoreCase("Datetime")){
			java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			java.util.Date date;
				date = sdf.parse(str);
				return new java.sql.Date(date.getTime());			
		}else if(type.equalsIgnoreCase("timestamp")){
			java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			java.util.Date date;
				date = sdf.parse(str);
				return new java.sql.Timestamp(date.getTime());
		}else
			return str;
		/*else if(type.equalsIgnoreCase("email") || type.equalsIgnoreCase("phone") 
				||type.equalsIgnoreCase("string")||type.equalsIgnoreCase("varchar")
	||type.equalsIgnoreCase("char")){
			return str;
		}*/
	}
	private static String getWhere(SearchEntity se) {
		String where = "";

		// List wherelist=se.getWhereList();
		// if(wherelist==null)
		// {
		// String extraSql=HandleExtraSQL(se);
		// if(extraSql!=null)
		// where=" where "+extraSql;
		// return where;
		// }

		// int len=wherelist.size();
		// for(int i=0;i<len;i++)
		// {
		// Map tmp_map=(Map)wherelist.get(i);
		// String fdname=(String)tmp_map.get("FieldName");
		//        	
		// if("(".equals(fdname))
		// {
		// where=where+"(";
		// }
		// else if(")".equals(fdname))
		// {
		// where=where+")";
		// }
		// else if("AND".equals(fdname))
		// {
		// where=where+" AND";
		// }
		// else if("OR".equals(fdname))
		// {
		// where=where+" OR";
		// }
		// else
		// {
		//
		// String op=(String)tmp_map.get("operator");
		// String value=(String)tmp_map.get("value");
		// String type=se.getFieldType(fdname);
		// value=HandleOpAndValue(op,value,type);
		// where=where+" "+alias+"."+fdname+" "+op+" "+value;
		// }
		// }
		String whereString = se.getWhereString();

		if (whereString == null || whereString.length() == 0) {
			String extraSql = HandleExtraSQL(se);
			if (extraSql != null && extraSql.length() > 0)
				where = " where " + extraSql;
			return where;
		}
		String[] array = whereString.split("");
		boolean in = false;
		for (int i = 0; i < array.length; i++) {
			String s = array[i];
			if (!in) {
				if (s.equals("'"))
					in = in ? false : true;
				if (s.equals("["))
					s = alias + ".";
				if (s.equals("]"))
					s = "";
				where += s;

			} else {
				if (s.equals("'"))
					in = in ? false : true;
				where += s;
			}
		}
		/**
		 * 为了增加一个最简易版本，而增加的处理
		 * 
		 */
		String extraSql = HandleExtraSQL(se);
		if (extraSql != null && extraSql.length() > 0) {
			if (where != null && where.length() > 0)
				where = where + " and " + extraSql;
			else
				where = extraSql;
		}
		/**
		 * 结束
		 */

		if (where == null || where.length() == 0)
			return "";
		if (where != null)
			where = "where " + where;
		if (where.endsWith(" and ")) {
			where = where.substring(0, where.lastIndexOf(" and "));
		} else if (where.endsWith("AND")) {
			where = where.substring(0, where.lastIndexOf("AND"));
		} else if (where.endsWith("OR")) {
			where = where.substring(0, where.lastIndexOf("OR"));
		}

		return where;
	}

	private static String HandleExtraSQL(SearchEntity se) {
		List extraSQL = se.getExtraSQL();
		if (extraSQL == null || extraSQL.size() <= 0)
			return null;
		String result = "";
		for (int i = 0; i < extraSQL.size(); i++) {
			Map itemMap = (Map) extraSQL.get(i);
			String value = (String) itemMap.get("value");
			if (value == null || value.length() <= 0)
				continue;
			String fieldName = (String) itemMap.get("name");
			String fieldOp = (String) itemMap.get("operation");
			String type = (String) itemMap.get("type");
			String realValue = HandleOpAndValue(fieldOp, value, type);
			if (!se.isInMappingList(fieldName))
				fieldName = alias + "." + fieldName;
			result = result + " " + fieldName + " " + fieldOp + " " + realValue
					+ " and ";
		}

		if (result != null && result.endsWith(" and ")) {
			result = result.substring(0, result.lastIndexOf(" and "));
		}
		return result;

	}

	private static String HandleOpAndValue(String op, String value, String type) {
		if ("like".equals(op)) {
			value = "'" + value + "%'";
		} else if ("in".equals(op) || "not in".equals(op)) {
			String values[] = value.split(",");
			String valueStr = "";
			for (int i = 0; i < values.length; i++) {
				String str = generalStr(values[i], type);
				valueStr = valueStr + str + ",";
			}
			if (valueStr.length() != 0) {
				valueStr = valueStr.substring(0, valueStr.lastIndexOf(','));
			}
			value = "(" + valueStr + ")";
		} else if ("between".equals(op)) {
			String[] vl = value.split(",");
			vl[0] = generalStr(vl[0], type);
			vl[1] = generalStr(vl[1], type);
			value = " " + vl[0] + " and " + vl[1];
		} else if (("Date".equals(type))) {
			value = generalStr(formatDate(value.trim(), true), type);
		} else if ("DateTime".equals(type)) {
			value = generalStr(formatDate(value.trim(), false), type);
		} else
			value = generalStr(value, type);
		return value;
	}

	private static String formatDate(String dateStr, boolean isDate) {
		if (isDate && dateStr.length() == 8) {
			return dateStr.substring(0, 4) + "-" + dateStr.substring(4, 6)
						+ "-" + dateStr.substring(6, 8);
		}
		else if (isDate && dateStr.length() == 10) {
			return dateStr;	
		} 
		else if(isDate){
			throw Exceptions.code("Date Format Should be: yyyy-mm-dd");
		}
		else if (!isDate) {
			int len = dateStr.trim().length();
			if (len == 14) {
				return dateStr.substring(0, 4) + "-" + dateStr.substring(4, 6)
						+ "-" + dateStr.substring(6, 8) + " "
						+ dateStr.substring(8, 10) + ":"
						+ dateStr.substring(10, 12) + ":"
						+ dateStr.substring(12, 14);
			} 
			else if (len < 14 && len >= 8) {

				return dateStr.substring(0, 4) + "-" + dateStr.substring(4, 6)
						+ "-" + dateStr.substring(6, 8) + " 00:00:00";
			}
			return dateStr;

		}
		return dateStr;

	}

	private static String generalStr(String str, String type) {
		if (typeMap.size() == 0)
			setTypeMap();
		String isNotAdd = (String) typeMap.get(type);
		if ("Y".equals(isNotAdd)) {
			return str;
		} else
			return "'" + str + "'";

	}

	private static String getOrder(SearchEntity se) {
		String orderby = "";

		List orderlist = sortedFieldIDList(se, "OrderID");

		Iterator it = orderlist.iterator();

		while (it.hasNext()) {
			String fdname = (String) it.next();
			if (fdname == null)
				continue;
			String type = se.getOrderType(fdname);

			if (!se.isInMappingList(fdname)) {
				fdname = alias + "." + fdname;
			}
			orderby = orderby + "," + fdname + " " + type;
		}
		if (orderby.length() > 0) {
			orderby = "order by " + orderby.substring(1);
		}
		return orderby;
	}

	public List execute(String str) {
		return getHibernateTemplateEx().find(str);
	}

	public List getResultList(SearchEntity se) {
		String sql = formSQLStr(se);
		if (sql.indexOf("select ") != -1 && sql.indexOf("from ") != -1)
			return this.execute(sql);
		else
			return null;
	}

	public void setWhereList(SearchEntity se, List wherelist) {
		se.setWhereList(wherelist);
	}

}
