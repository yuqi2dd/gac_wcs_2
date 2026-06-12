package workbench.core.ext.freemrker;

import java.io.File;
import java.io.Reader;
import java.io.Writer;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import workbench.core.web.WebContext;
import workbench.core.web.tpl.ITemplateManager;
import workbench.exceptions.global.exceptions.Exceptions;
import freemarker.cache.TemplateLoader;
import freemarker.template.Configuration;
import freemarker.template.Template;

public class FreeMarkerManager implements ITemplateManager, InitializingBean, ApplicationContextAware{
	static Log logger = LogFactory.getLog(FreeMarkerManager.class);
	
	Configuration config;
	ApplicationContext context;
	File rootPath;
	String templateRootPath;
	TemplateLoader loader;
	boolean useCache;
	public void setTemplateRootPath(String templatePath)
	{
		this.templateRootPath=templatePath;
     
	/*	
		if(templatePath==null)
			Exceptions.code("freemarker.err_set_template_path_configuration");
		this.templateRootPath=templatePath;
		try{
		rootPath=new File(new URI(templatePath));
		}
		catch(URISyntaxException e)
		{
			throw Exceptions.code("freemarker.err_set_template_path_configuration").param(templatePath);
		}
		if(rootPath==null)
			Exceptions.code("freemarker.err_set_template_path_configuration").param(templatePath);*/
	}
	public void setRootPath(File rootPath){
		this.rootPath = rootPath;
	}
	
	public void setUseCache(boolean useCache){
		this.useCache = useCache;
	}
	
	public void setTemplateLoader(TemplateLoader loader){
		this.loader = loader;
	}
	
	public void setConfiguration(Configuration config){
		if(this.config != null)
			throw Exceptions.code("freemarker.err_reset_configuration");
		if(config == null)
			throw Exceptions.code("freemarker.err_set_null_configuration");
		this.config = config;
	}
	
	public void generate(String ftlName, Map vars, Writer out){
		try{
			if(!useCache)
				config.clearTemplateCache();
			Template ftl = config.getTemplate(ftlName);
			ftl.process(vars,out);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public void generate(Reader reader, Map vars, Writer out){
		try{
			new Template("/temp.ftl",reader,config).process(vars,out);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	Map buildVars(HttpServletRequest request){
		Enumeration e = request.getAttributeNames();
		Map vars = new HashMap();
		while(e.hasMoreElements()){
			Object o = e.nextElement();
			vars.put(o, request.getAttribute((String)o));
		}
		vars.put("contextPath",request.getContextPath());
		vars.put("request",request);
		return vars;
	}	
	
	public void afterPropertiesSet(){
		if(config == null){
			config = new Configuration();
			config.setLocalizedLookup(false);
		
		}
		if(loader != null){
			config.setTemplateLoader(loader);
		}else if(rootPath != null){
			try{
				config.setDirectoryForTemplateLoading(rootPath);
			}catch(Exception e){
				//logger.error("freemarker.err_set_root_path::"+rootPath);
				throw Exceptions.source(e);
			}
		}else if(context != null){
			config.setTemplateLoader(new ResourceTemplateLoader(context));
	     
		}else{
			throw Exceptions.code("freemarker.err_no_template_loader");
		}
	}

	public void setApplicationContext(ApplicationContext context){
		this.context = context;
	}

	public void render(String ftlName,Map args, WebContext context){
		Map vars = buildVars(context.getRequest());
		if(vars == null)
			vars = new HashMap();
		if(args != null)
			vars.putAll(args);
		generate(ftlName, vars, context.getOut());
	}
}