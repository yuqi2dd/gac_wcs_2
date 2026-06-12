package workbench.utils;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

import org.dom4j.Element;

import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

public class MappingFieldUtil {

	public final static int BY_PROPERTIES = 1;

	public final static int BY_RESOURCEBUNDLE = 2;

	public final static int BY_PROPERTYRESOURCEBUNDLE = 3;

	public final static int BY_CLASS = 4;

	public final static int BY_CLASSLOADER = 5;

	public final static int BY_SYSTEM_CLASSLOADER = 6;

	public final static Properties loadProperties(final String name,
			final int type) throws IOException {
		Properties p = new Properties();
		InputStream in = null;
		if (type == BY_PROPERTIES) {
			in = new BufferedInputStream(new FileInputStream(name));
			Debug.check(in);
			p.load(in);
		} else if (type == BY_RESOURCEBUNDLE) {
			ResourceBundle rb = ResourceBundle.getBundle(name, Locale
					.getDefault());
			Debug.check(rb);
			p = new ResourceBundleAdapter(rb);
		} else if (type == BY_PROPERTYRESOURCEBUNDLE) {
			in = new BufferedInputStream(new FileInputStream(name));
			Debug.check(in);
			ResourceBundle rb = new PropertyResourceBundle(in);
			p = new ResourceBundleAdapter(rb);
		} else if (type == BY_CLASS) {
			Debug.check(MappingFieldUtil.class.equals(new MappingFieldUtil()
					.getClass()));
			in = MappingFieldUtil.class.getResourceAsStream(name);
			Debug.check(in);
			p.load(in);
			// return new JProperties().getClass().getResourceAsStream(name);
		} else if (type == BY_CLASSLOADER) {
			Debug.check(MappingFieldUtil.class.getClassLoader().equals(
					new MappingFieldUtil().getClass().getClassLoader()));
			in = MappingFieldUtil.class.getClassLoader().getResourceAsStream(
					name);
			Debug.check(in);
			p.load(in);
			// return new
			// JProperties().getClass().getClassLoader().getResourceAsStream(name);
		} else if (type == BY_SYSTEM_CLASSLOADER) {
			in = ClassLoader.getSystemResourceAsStream(name);
			Debug.check(in);
			p.load(in);
		}

		if (in != null) {
			in.close();
		}
		return p;

	}

	public final static void loadPropertiesByName(Properties p,
			final String name, final int type) throws IOException {
		// Properties p = new Properties();
		InputStream in = null;
		if (type == BY_PROPERTIES) {
			in = new BufferedInputStream(new FileInputStream(name));
			Debug.check(in);
			p.load(in);
		} else if (type == BY_RESOURCEBUNDLE) {
			ResourceBundle rb = ResourceBundle.getBundle(name, Locale
					.getDefault());
			Debug.check(rb);
			p = new ResourceBundleAdapter(rb);
		} else if (type == BY_PROPERTYRESOURCEBUNDLE) {
			in = new BufferedInputStream(new FileInputStream(name));
			Debug.check(in);
			ResourceBundle rb = new PropertyResourceBundle(in);
			p = new ResourceBundleAdapter(rb);
		} else if (type == BY_CLASS) {
			Debug.check(MappingFieldUtil.class.equals(new MappingFieldUtil()
					.getClass()));
			in = MappingFieldUtil.class.getResourceAsStream(name);
			Debug.check(in);
			p.load(in);
			// return new JProperties().getClass().getResourceAsStream(name);
		} else if (type == BY_CLASSLOADER) {
			Debug.check(MappingFieldUtil.class.getClassLoader().equals(
					new MappingFieldUtil().getClass().getClassLoader()));
			in = MappingFieldUtil.class.getClassLoader().getResourceAsStream(
					name);
			Debug.check(in);
			p.load(in);
			// return new
			// JProperties().getClass().getClassLoader().getResourceAsStream(name);
		} else if (type == BY_SYSTEM_CLASSLOADER) {
			in = ClassLoader.getSystemResourceAsStream(name);
			Debug.check(in);
			p.load(in);
		}

		if (in != null) {
			in.close();
		}

	}

	// ---------------------------------------------- servlet used
	/*
	 * public static Properties loadProperties(ServletContext context, String
	 * path) throws IOException { assert (context != null); InputStream in =
	 * context.getResourceAsStream(path); assert (in != null); Properties p =
	 * new Properties(); p.load(in); in.close(); return p; }
	 */

	// ---------------------------------------------- support class
	/**
	 * ResourceBundle Adapter class.
	 */
	public static class ResourceBundleAdapter extends Properties {
		public ResourceBundleAdapter(ResourceBundle rb) {
			Debug.check(rb instanceof java.util.PropertyResourceBundle);
			this.rb = rb;
			java.util.Enumeration e = rb.getKeys();
			while (e.hasMoreElements()) {
				Object o = e.nextElement();
				this.put(o, rb.getObject((String) o));
			}
		}

		private ResourceBundle rb = null;

		public ResourceBundle getBundle(String baseName) {
			return ResourceBundle.getBundle(baseName);
		}

		public ResourceBundle getBundle(String baseName, Locale locale) {
			return ResourceBundle.getBundle(baseName, locale);
		}

		public ResourceBundle getBundle(String baseName, Locale locale,
				ClassLoader loader) {
			return ResourceBundle.getBundle(baseName, locale, loader);
		}

		public Enumeration getKeys() {
			return rb.getKeys();
		}

		public Locale getLocale() {
			return rb.getLocale();
		}

		public Object getObject(String key) {
			return rb.getObject(key);
		}

		public String getString(String key) {
			return rb.getString(key);
		}

		public String[] getStringArray(String key) {
			return rb.getStringArray(key);
		}

		protected Object handleGetObject(String key) {
			return ((PropertyResourceBundle) rb).handleGetObject(key);
		}

	}

	public static Hashtable loadFromHBM_XML(String entityClassName) {
		Hashtable mappingfield = new Hashtable();
		entityClassName = entityClassName.replace('.', '/');
		String classPath = "/" + entityClassName + ".hbm.xml";
		Element root = Dom4jUtils.loadFromClassPath(classPath);

		if (root == null)
			throw Exceptions.code("entityCalssName.hbm.xml_can_not_found")
					.param(entityClassName);
		Element classEle = root.element("class");
		mappingfield.put("_class_name", entityClassName);
		mappingfield.put("_table_name", classEle.attributeValue("table"));
		List elesList = classEle.elements();
		Iterator it = elesList.iterator();
		while (it.hasNext()) {
			Element currentEle = (Element) it.next();
			String name = currentEle.getName();
			if ("property".equals(name)) {
				if (currentEle.element("column") != null)
					mappingfield
							.put(currentEle.attributeValue("name"), currentEle
									.element("column").attributeValue("name"));
				else
					mappingfield
					.put(currentEle.attributeValue("name"), currentEle.attributeValue("column"));
			} else if ("many-to-one".equals(name)) {
				if (currentEle.element("column") != null)
					mappingfield
							.put(currentEle.attributeValue("name"), currentEle
									.element("column").attributeValue("name"));
				else
					mappingfield
					.put(currentEle.attributeValue("name"), currentEle.attributeValue("column"));
			} else if ("set".equals(name)) {
				Element key = currentEle.element("key");
				String col = key.element("column").attributeValue("name");
				mappingfield.put(currentEle.attributeValue("name"), col);
			} else if ("id".equals(name)) {
				String col = currentEle.element("column")
						.attributeValue("name");
				if (col != null)
					mappingfield.put(currentEle.attributeValue("name"), col);
			}else if("composite-id".equals(name)){
				List elemts=currentEle.elements("key-property");
				
				for(int i=0;i<elemts.size();i++){
				   Element e=(Element)elemts.get(i);
				   String proName=e.attributeValue("name");
				   Element col=e.element("column");
				   if(col!=null){
					   String colName=col.attributeValue("name");
					    mappingfield.put(proName,colName);
				   }else{
					   String colName=e.attributeValue("column");
					    mappingfield.put(proName,colName);
				   }
				   
				}
			}
		}
		return mappingfield;
	}

}
