package workbench.core.java.util;

import java.beans.PropertyDescriptor;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.beanutils.MethodUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.InvalidPropertyException;
import org.springframework.beans.NotReadablePropertyException;
import org.springframework.beans.NullValueInNestedPathException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.util.ClassUtils;

import workbench.core.services.EntityManager;
import workbench.exceptions.global.exceptions.Exceptions;

public class GenericBean extends BeanWrapperImpl{
	ConstantsHelper constants;
	
	ITypeConverter converter;
	
	public GenericBean(){}
	
	public GenericBean(Object obj){
		super(obj);
	}
	
	public GenericBean(Class clazz){
		super(clazz);
	}
	
	public GenericBean(Object obj, boolean registerDefaultEditors){
		super(registerDefaultEditors);
		this.setWrappedInstance(obj);
	}

	public GenericBean(Class clazz, boolean registerDefaultEditors){
		this(BeanUtils.instantiateClass(clazz),registerDefaultEditors);
	}
	
	public Object getField(String name){
		Class clazz = getWrappedClass();
		while(clazz != null && clazz != Object.class){
			try{
				Field field = clazz.getDeclaredField(name);
				field.setAccessible(true);
				return field.get(getWrappedInstance());					
			}catch(NoSuchFieldException e){
				clazz = clazz.getSuperclass();	
			}catch(Exception e){
				throw Exceptions.source(e);
			}
		}	
		throw Exceptions.code("java.err_no_such_field").param(name);
	}
	
	public Class getFieldType(String name) {
		Class clazz = getWrappedClass();
		while(clazz != null && clazz != Object.class){
			try{
				Field field = clazz.getDeclaredField(name);
				return field.getType();	
			}catch(NoSuchFieldException e){
				clazz = clazz.getSuperclass();	
			}catch(Exception e){
				throw Exceptions.source(e);
			}
		}	
		throw Exceptions.code("java.err_no_such_field").param(name);
	}
	
	public void setField(String name,Object value){
		Class clazz = getWrappedClass();
		while(clazz != Object.class && clazz != null){
			try{
				Field field = clazz.getDeclaredField(name);
				field.setAccessible(true);
				field.set(getWrappedInstance(),value);		
				return;
			}catch(NoSuchFieldException e){
				clazz = clazz.getSuperclass();	
			}catch(Exception e){
				throw Exceptions.source(e);
			}
		}	
		throw Exceptions.code("java.err_no_such_field").param(name);
	}	
	
	public void setTypeConverter(ITypeConverter converter){
		this.converter = converter;
	}
	
	public List getReadablePropertyNames(){
		PropertyDescriptor[] pds = getPropertyDescriptors();
		if(pds == null)
			return null;
		int i,n=pds.length;
		List ret = new ArrayList(n);
		for(i=0;i<n;i++){
			PropertyDescriptor pd = pds[i];
			if(pd.getReadMethod() != null)
				ret.add(pd.getName());
		}
		return ret;
	}
	
	public List getWritablePropertyNames(){
		PropertyDescriptor[] pds = getPropertyDescriptors();
		if(pds == null)
			return null;
		int i,n=pds.length;
		List ret = new ArrayList(n);
		for(i=0;i<n;i++){
			PropertyDescriptor pd = pds[i];
			if(pd.getWriteMethod() != null)
				ret.add(pd.getName());
		}
		return ret;
	}
	
	public List getRWPropertyNames(){
		PropertyDescriptor[] pds = getPropertyDescriptors();
		if(pds == null)
			return null;
		int i,n=pds.length;
		List ret = new ArrayList(n);
		for(i=0;i<n;i++){
			PropertyDescriptor pd = pds[i];
			if(pd.getWriteMethod() != null && pd.getReadMethod() != null)
				ret.add(pd.getName());
		}
		return ret;		
	}
	
	public Map getAllPropertyValues(){
		PropertyDescriptor[] pds = getPropertyDescriptors();
		if(pds == null)
			return null;
		Map ret = new HashMap(pds.length);
		Object obj = this.getWrappedInstance();
		int i,n=pds.length;
		for(i=0;i<n;i++){
			PropertyDescriptor pd = (PropertyDescriptor)pds[i];
			Method method = pd.getReadMethod();
			if(method != null){
				try{
					Object value = method.invoke(obj,(Object[])null);
					ret.put(pd.getName(),value);
				}catch(InvocationTargetException e){
					throw Exceptions.source(e.getCause());
				}catch(Exception e){
					throw Exceptions.source(e);
				}
			}
		}
		return ret;
	}
	
	public List getChangedPropertyNames(GenericBean old, Collection propNames){
		if(propNames == null || propNames.isEmpty())
			return Collections.EMPTY_LIST;
		List ret = new ArrayList();
		Iterator it = propNames.iterator();
		while(it.hasNext()){
			String propName = (String)it.next();
			Object oldValue = old.getPropertyValue(propName);
			Object newValue = this.getPropertyValue(propName);
			if(oldValue == null){
				if(newValue != null)
				  ret.add(propName);
			}else if(!oldValue.equals(newValue)){
				ret.add(propName);
			}
		}
		return ret;
	}
	
	public Map getPropertyValuesMap(List names){
		if(names == null)
			return null;
		Map ret = new HashMap(names.size());
		int i,n=names.size();
		for(i=0;i<n;i++){
			String name = (String)names.get(i);
			Object value = getPropertyValue(name);
			ret.put(name,value);
		}
		return ret;
	}
	
	public Map getNullablePropertyValuePropertyValuesMap(List names){
		if(names == null)
			return null;
		Map ret = new HashMap(names.size());
		int i,n=names.size();
		for(i=0;i<n;i++){
			String name = (String)names.get(i);
			Object value = getNullablePropertyValue(name);
			ret.put(name,value);
		}
		return ret;		
	}
	
	public List getPropertyValuesList(List names){
		if(names == null)
			return null;
		List ret = new ArrayList(names.size());
		int i,n=names.size();
		for(i=0;i<n;i++){
			String name = (String)names.get(i);
			Object value = getPropertyValue(name);
			ret.add(value);
		}
		return ret;
	}
	
	public List getNullablePropertyValuesList(List names){
		if(names == null)
			return null;
		List ret = new ArrayList(names.size());
		int i,n=names.size();
		for(i=0;i<n;i++){
			String name =(String)names.get(i);
			Object value = getNullablePropertyValue(name);
			ret.add(value);
		}
		return ret;
	}	

	public Object invokeExactMethod(String methodName, Object[] args){
		try{
			return MethodUtils.invokeExactMethod(this.getWrappedInstance(),methodName,args);
		}catch(InvocationTargetException e){
			throw Exceptions.source(e.getCause());
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public Object invokeMethod(String methodName, Object[] args){
		try{
			return MethodUtils.invokeMethod(this.getWrappedInstance(),methodName,args);
		}catch(InvocationTargetException e){
			throw Exceptions.source(e.getCause());
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public void copyPropertiesTo(Object target){
		BeanUtils.copyProperties(this.getWrappedInstance(),target);
	}
	
	public void copyPropertiesTo(Object target, Collection propNames){
		if(propNames == null || propNames.isEmpty())
			return;
		BeanWrapperImpl bean = new BeanWrapperImpl(target);
		Iterator it = propNames.iterator();
		while(it.hasNext()){
			String name = (String)it.next();
			Object value = getPropertyValue(name);
			bean.setPropertyValue(name,value);
		}
	}
	
	public void copyPropertiesFrom(Object source, Collection propNames){
		if(propNames == null || propNames.isEmpty())
			return;
		BeanWrapperImpl bean = new BeanWrapperImpl(source);
		Iterator it = propNames.iterator();
		while(it.hasNext()){
			String name = (String)it.next();
			Object value = bean.getPropertyValue(name);
			setPropertyValue(name,value);
		}		
	}
	
	public void copyPropertiesFrom(Object source){
		BeanUtils.copyProperties(source, this.getWrappedInstance());
	}
	public void copyPropertiesFrom(Object source,String[] ignoreProperties){
		BeanUtils.copyProperties(source, this.getWrappedInstance(),ignoreProperties);
	}
	
	public ConstantsHelper getConstants(){
		if(constants == null){
			constants = new ConstantsHelper(this.getWrappedClass());
		}else{
			Class clazz = this.getWrappedClass();
			if(constants.getClassName().equals(clazz.getName()))
				return constants;
			constants = new ConstantsHelper(clazz);
		}
		return constants;
	}
	
	public Object safeGetPropertyValue(String propName, Object defaultValue){
		try{
			return getPropertyValue(propName);
		}catch(NotReadablePropertyException e){
			return defaultValue;
		}catch(NullValueInNestedPathException e){
			return defaultValue;
		}
	}
	
	public Object getNullablePropertyValue(String propName){
		try{
			return getPropertyValue(propName);
		}catch(NullValueInNestedPathException e){
			return null;
		}		
	}
	
	public Object safeGetPropertyValue(String propName){
		return safeGetPropertyValue(propName,null);
	}
	
	public boolean safeSetPropertyValue(String propName, Object value){
		try{
			setPropertyValue(propName,value);
			return true;
		}catch(InvalidPropertyException e){
			return false;
		}
	}
	
	protected Object doTypeConversionIfNecessary(String propertyName, String fullPropertyName,
			Object oldValue, Object newValue, Class requiredType) throws TypeMismatchException {
		if(Date.class.isAssignableFrom(requiredType)){
			return Coercions.toDate(newValue,null);
		}
		if(newValue instanceof BigDecimal){
			if(requiredType == Long.class)
				return new Long(((BigDecimal)newValue).longValue());
		}
		
		if(newValue instanceof String && ((String)newValue).length() <= 0){
			if(Number.class.isAssignableFrom(requiredType)){
				return null;
			}else if(requiredType==int.class||requiredType==double.class||requiredType==float.class)
			{
				newValue="0";
			}
		}
		
	
		if(converter != null && converter.canHandle(propertyName,requiredType)){
			return converter.convert(propertyName,requiredType,newValue);
		}
		
		return super.doTypeConversionIfNecessary(propertyName,fullPropertyName,oldValue,newValue,requiredType);
	}
	
	void _copyFields(Class clazz, Object o, Object ret, boolean includeTransient){
        Field fields[] = clazz.getDeclaredFields();
        AccessibleObject.setAccessible(fields, true);
        int i,n=fields.length;
        for(i = 0; i < n; i++)
        {
            Field f = fields[i];
            if(f.getName().indexOf('$')< 0 && (includeTransient || !Modifier.isTransient(f.getModifiers())) && !Modifier.isStatic(f.getModifiers())){
            	try{
            		Object value = f.get(o);
            		f.set(ret,value);
            	}catch(IllegalAccessException e){
            		e.printStackTrace();
            	}
            }
        }		
	}

	/**
	 * @return
	 */
	public Object cloneInstance(boolean includeTransient) {
		Object o = getWrappedInstance();
		Class clazz = o.getClass();
		Object ret = BeanUtils.instantiateClass(clazz);
        
        do{
        	_copyFields(clazz, o,ret,includeTransient);
        	clazz = clazz.getSuperclass();
        }while(clazz != Object.class);
        return ret;
	}
	
	public Object convertValueType(Object value, Class type){
		if(type.getName().toLowerCase().startsWith("java."))
		{
			return doTypeConversionIfNecessary(value,type);
		}
		else
			 return convertValueType_Special(value,type);	
	}
	public Object convertValueType_Special(Object value,Class type)
	{
		Object entity=EntityManager.getInstance().get(type.getName(),value);
		if(entity==null)
			Exceptions.code("can not find entity:").param(value);
		return entity;
						
	}
	public Map convertValues(Map values, Map types){
		if(values == null)
			return null;
		Map ret = new HashMap(values);
		Iterator it = ret.entrySet().iterator();
		while(it.hasNext()){
			Map.Entry entry = (Map.Entry)it.next();
		
			Class clazz=(Class)types.get(entry.getKey());
				if(clazz != null){
					Object value = convertValueType(entry.getValue(),clazz);
					 entry.setValue(value);
				}
			
		}
		return ret;
	}
	/**
	 * Ö§³Ö.²Ù×÷¼´ ¡Á¡Á.¡Á¡Á.¡Á¡Á
	 * @param values
	 * @param types
	 * @return
	 */
	public Map convertValuesDeep(Map values, Map types){
		if(values == null)
			return null;
		Map ret = new HashMap(values);
		Iterator it = ret.entrySet().iterator();
		while(it.hasNext()){
			Map.Entry entry = (Map.Entry)it.next();
			String[] keys=entry.getKey().toString().split(".");
			Object value=null;
			Class clazz=(Class)types.get(entry.getKey());
				if(clazz != null){
					 value = convertValueType(entry.getValue(),clazz);
					 entry.setValue(value);
				}
			
			
			Object valueItem=value;
			for(int i=1;i<keys.length;i++){
				try{
					clazz=clazz.getField(keys[i]).getType();
					valueItem=convertValueType(valueItem,clazz);
					
				}catch(Exception e){
					throw Exceptions.source(e);
				}
			}
			entry.setValue(valueItem);
			
		}
		return ret;
	}
    public Map convertValuesTo(Map values)
    {
    	if(values == null)
			return null;
		Map ret = new HashMap();
		Iterator it = values.entrySet().iterator();
		while(it.hasNext()){
			Map.Entry entry = (Map.Entry)it.next();
			Class clazz=(Class)this.getPropertyType((String)entry.getKey());
			//Class clazz = (Class)types.get(entry.getKey());
			if(clazz != null){
				Object value = convertValueType(entry.getValue(),clazz);
				ret.put(entry.getKey(),value);
				//entry.setValue(value);
			}
			
		}
		return ret;
    }
	public Object newInstance(){
		return BeanUtils.instantiateClass(getWrappedClass());
	}

	public static Class loadClass(String className){
		try{
			return ClassUtils.forName(className);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public static Object instantiate(Class clazz){
		return BeanUtils.instantiateClass(clazz);
	}
	
	public static Object instantiate(String className){
		return instantiate(loadClass(className));
	}
	/*public boolean comparePropertyValue(String property_name,Object value)
	{
		Object pro_value=this.getPropertyValue(property_name);
		if(pro_value!=null)
		   return pro_value.equals(value);
		else if(pro_value==null&&value==null)
		   return true;
		else
		  return false;
	}*/
	public boolean PropertyIsEmpty(String propertyname)
	{
		Object obj=this.getPropertyValue(propertyname);
		if(obj==null)
			return true;
		if(obj instanceof String)
			return obj.toString().length()==0;
		return false;
	}
}
