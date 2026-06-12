package workbench.core.web.struts;

      
import java.util.Enumeration;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;  
import javax.servlet.http.HttpServletRequestWrapper;  

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import workbench.core.web.util.XssShieldUtil;
      

public class XssAndSqlHttpServletRequestWrapper extends HttpServletRequestWrapper {  
          
	private static final Logger LOG = LoggerFactory.getLogger(XssAndSqlHttpServletRequestWrapper.class);	
	public XssAndSqlHttpServletRequestWrapper(HttpServletRequest req) {		
		super(req);	
	} 	
	
	@Override
	public String getParameter(String name) {
		name = XssShieldUtil.getInstance().stripXss(name);
		// 返回值之前 先进行过滤     
		return  XssShieldUtil.getInstance().stripXss(name,super.getParameter(name));   
	}     

	@Override    
	public String[] getParameterValues(String name) {    	
		name = XssShieldUtil.getInstance().stripXss(name);
		// 返回值之前 先进行过滤        
		String[] values = super.getParameterValues(name);       
		if(values != null){            
			for (int i = 0; i < values.length; i++) {                
				values[i] = XssShieldUtil.getInstance().getInstance().stripXss(name,values[i]);            
			}        
		}       
		return values;    
	} 	
	
	@Override	
	public Enumeration<String> getParameterNames() {		
		Enumeration<String> names = super.getParameterNames();		
		while(names.hasMoreElements()){			
			String name = names.nextElement();			
			name = XssShieldUtil.getInstance().getInstance().stripXss(name);		
		}
		return names;	
	}		
	
	@Override    
	public Map getParameterMap() {	    
		Map<String,String[]> paramMap = super.getParameterMap();        
		if (CollectionUtils.isEmpty(paramMap)) {            
			return paramMap;        
		}
		Set<String> key= paramMap.keySet();
		for (String object : key) {
			String[] str =paramMap.get(object);
			if (str != null) {               
				for (int i = 0; i < str.length; i++) {                    
					str[i] =  XssShieldUtil.getInstance().getInstance().stripXss(object,str[i]);               
				}           
			}
		}
		return paramMap;    
	}
}