/*
 * Created on Dec 4, 2006
 *
 * Copyright 2006-2007 Atos Origin. All rights reserved.
 *
 */
package workbench.functions.reui.helper;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.dom4j.tree.DefaultElement;
import org.springframework.core.io.ClassPathResource;

import workbench.exceptions.Debug;
import workbench.functions.reui.BaseParamType;
import workbench.functions.reui.REUIConstant;
import workbench.functions.reui.bean.Attribute;
import workbench.functions.reui.bean.Entity;
import workbench.functions.reui.bean.ResultDef;
import workbench.functions.reui.bean.RuleSetDef;

/**
 * RuleSetDefHelper类主要功能是读取规则集的XML定义文件，并将其转化为RuleSetDef对象；
 * 现有的规则集XML定义文件均存放在静态常PATH所指定的路径中；
 * 
 * @author Ivan Yang
 *
 */
public class RuleSetDefHelper implements REUIConstant{

	public static final String PATH = "/resource/ruleDef/";
	public static final String PREFIX = ".xml";
	
	public static RuleSetDef getRuleSetDef(String key){
		Debug.check(key);
		try {
			ClassPathResource classPathResource = new ClassPathResource(PATH + key + PREFIX);
			InputStream in = null;
			in = classPathResource.getInputStream();
			RuleSetDef ruleSetDef = parseRuleSetDef(in);
			return ruleSetDef;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * paese RuleSet Definition
	 * 
	 * @param in
	 * @return
	 * @throws DocumentException
	 * @throws ClassNotFoundException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	private static RuleSetDef parseRuleSetDef(InputStream in) throws DocumentException, ClassNotFoundException, InstantiationException, IllegalAccessException{
		RuleSetDef ruleSetDef = new RuleSetDef();
		Element element = getElement(in);
		parsePkg(ruleSetDef, element);
		parseEntitys(ruleSetDef, element);
		parseResultDefs(ruleSetDef, element);
		return ruleSetDef;
	}
	
	/**
	 * 将输入流进行XML解析
	 * 
	 * @param in
	 * @return
	 * @throws DocumentException 
	 */
	private static Element getElement(InputStream in) throws DocumentException {
		SAXReader reader = null;
		Document document = null;
		Element root = null;
		try {
			reader = new SAXReader();
			document = reader.read(in);
			return document.getRootElement();
		}finally {
			if(root != null) root.clearContent();
			if(document != null) document.clearContent();
		}
	}
	
	
	/**
	 * parse rule package
	 * 
	 * @param ruleSetDef
	 * @param element
	 */
	private static void parsePkg(RuleSetDef ruleSetDef, Element element){
		String pkg = getAttrValue(element.attribute(XML_PACKAGE));
		ruleSetDef.setPkg(pkg);
	}

	
	/**
	 * Parse Object Entity
	 * 
	 * @param ruleSetDef
	 * @param element
	 * @throws ClassNotFoundException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	private static void parseEntitys(RuleSetDef ruleSetDef, Element element) throws ClassNotFoundException, InstantiationException, IllegalAccessException{
		HashMap entityMap = new HashMap();
		HashMap attributeMap = new HashMap();
		for (Iterator iter = element.element(XML_ENTITYS).elementIterator(XML_ENTITY); iter.hasNext();) {
			Element entityElement = (Element) iter.next();
			Entity entity = (Entity) getObject(Entity.class, entityElement);
			if(entityMap.containsKey(entity.getAlias())) throw new IllegalArgumentException("Entity alias duplicate! alias : " + entity.getAlias());
			for (Iterator it = entityElement.elementIterator(XML_ATTRIBUTE); it.hasNext();) {
				Attribute attribute = (Attribute) getObject(Attribute.class, (Element) it.next());
				if(attributeMap.containsKey(attribute.getAttr())) throw new IllegalArgumentException("Attribute duplicate! name : " + attribute.getAttr());
				attribute.setEntity(entity);
				BaseParamType baseParamType = getParamType(attribute, entity.getAlias(), entity.getCls(), attribute.getAttr(), attribute.getEnumKey());
				//modified by mazheng 20100722 start 
				if(baseParamType.getNote().equals("Number")){
					attribute.setDataType(attribute.getNote()+" 类型：Number ");
				}
				//end
				attribute.setParamType(baseParamType);
				attributeMap.put(attribute.getAttr(), attribute);
			}
			entity.setAttrList(new ArrayList(attributeMap.values()));
			attributeMap.clear();
			entityMap.put(entity.getAlias(), entity);
		}
		ruleSetDef.setEntitys(new HashSet(entityMap.values()));
	}

	
	/**
	 * 判断参数类型
	 * 
	 * @param attribute
	 * @param alias
	 * @param cls
	 * @param attr
	 * @param enumKey
	 * @return
	 * @throws ClassNotFoundException
	 * @throws InstantiationException
	 * @throws IllegalAccessException
	 */
	private static BaseParamType getParamType(Attribute attribute, String alias, String cls, String attr, String enumKey) throws ClassNotFoundException, InstantiationException, IllegalAccessException{
//		if(!(enumKey == null || "".equals(enumKey.trim()))) return ParamTypeHelper.getENum();
		Method[] methods = Class.forName(cls).getMethods();
		Method method = null;
		for (int i = 0; i < methods.length; i++) {
			method = methods[i];
			if (!method.getName().equals(getMethodName(alias, attr))) continue;
			if (method.getReturnType().equals(Integer.TYPE)) return ParamTypeHelper.getNumber();
			if (method.getReturnType().equals(Integer.class)) return ParamTypeHelper.getNumber();
			if (method.getReturnType().equals(Boolean.TYPE)) return ParamTypeHelper.getBoolean();
			if (method.getReturnType().equals(Boolean.class)) return ParamTypeHelper.getBoolean();
			if (method.getReturnType().equals(Short.TYPE)) return ParamTypeHelper.getNumber();
			if (method.getReturnType().equals(Short.class)) return ParamTypeHelper.getNumber();
			if (method.getReturnType().equals(Long.TYPE)) return ParamTypeHelper.getNumber();
			if (method.getReturnType().equals(Long.class)) return ParamTypeHelper.getNumber();
			if (method.getReturnType().equals(Float.TYPE)) return ParamTypeHelper.getNumber();
			if (method.getReturnType().equals(Float.class)) return ParamTypeHelper.getNumber();
			if (method.getReturnType().equals(Double.TYPE)) return ParamTypeHelper.getNumber();
			if (method.getReturnType().equals(Double.class)) return ParamTypeHelper.getNumber();
			if (method.getReturnType().equals(Character.TYPE)) return ParamTypeHelper.getString();
			if (method.getReturnType().equals(Character.class)) return ParamTypeHelper.getString();
			if (method.getReturnType().equals(BigDecimal.class)) return ParamTypeHelper.getNumber();
			if (method.getReturnType().equals(String.class)) return ParamTypeHelper.getString();
			if (method.getReturnType().equals(Date.class)) return ParamTypeHelper.getDate();
		}
		throw new IllegalArgumentException("Fit return type fail : " + attr);
	}
	
	
	/**
	 * 获得方法名称
	 * 
	 * @param alias
	 * @param attr
	 * @return
	 */
	private static String getMethodName(String alias, String attr){
		return "get" + attr.substring(alias.length() + 1, alias.length() + 2).toUpperCase() + attr.substring(alias.length() + 2);
		
	}
	
	
	/**
	 * parse Result Definition
	 * 
	 * @param ruleSetDef
	 * @param element
	 */
	private static void parseResultDefs(RuleSetDef ruleSetDef, Element element){
		HashSet results = new HashSet();
		for (Iterator iter = element.element(XML_RESULT_DEFS).elementIterator(XML_RESULT_DEF); iter.hasNext();) {
			Element subElement = (Element) iter.next();
			ResultDef resultDef = (ResultDef) getObject(ResultDef.class, subElement);
			List list = subElement.content();
			for (Iterator iterator = list.iterator(); iterator.hasNext();) {
				Object obj = (Object) iterator.next();
				if(obj instanceof DefaultElement){
					DefaultElement defaultElement = (DefaultElement) obj;
					if(XML_RESULT_SCRIPT.equalsIgnoreCase((defaultElement.getName())))
						resultDef.setScript(defaultElement.getStringValue());
				}
			}
			results.add(resultDef);
		}
		ruleSetDef.setResultDefs(results);
	}
	
	
	/**
	 * parse XML attribute
	 * 
	 * @param attribute
	 * @return
	 */
	private static String getAttrValue(org.dom4j.Attribute attribute){
		if(attribute == null) return null;
		else return attribute.getValue();
	}
	
	
	/**
	 * 实例化某个对象 同时将该对象中与对应element中attr同名的成员进行赋值
	 * 
	 * @param cls
	 * @param element
	 * @return
	 */
	private static Object getObject(Class cls, Element element) {
		try {
			Object obj = cls.newInstance();
			Method[] methods = obj.getClass().getMethods();
			for (int i = 0; i < methods.length; i++) {
				Method method = methods[i];
				if(!(method.getName().startsWith("set") 
						&& method.getParameterTypes().length == 1
						||(method.getParameterTypes().getClass().equals(String.class)))) continue;
				String key = method.getName().substring(3);
				key = key.substring(0, 1).toLowerCase() + key.substring(1);
				String value = getAttrValue(element.attribute(key));
				if(value == null) continue;
				method.invoke(obj, new Object[]{value});
			}
			return obj;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
	
	public static void toBeDel(String[] args) {
		System.out.println(getRuleSetDef("calcRisk1"));
	}
}

