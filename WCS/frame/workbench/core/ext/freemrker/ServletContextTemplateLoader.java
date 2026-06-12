package workbench.core.ext.freemrker;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;

import javax.servlet.ServletContext;

import freemarker.cache.TemplateLoader;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-2-24
 */
public class ServletContextTemplateLoader implements TemplateLoader{
	ServletContext context;
	
	public ServletContextTemplateLoader(ServletContext context){
		this.context = context;
	}

	public void closeTemplateSource(Object templateSource) throws IOException {
		
	}

	public Object findTemplateSource(String name) throws IOException {
		return name;
	}

	public long getLastModified(Object templateSource) {
		try{
			URL url = context.getResource((String)templateSource);
			if(url == null)
				return 0;
			if(url.getProtocol().equals("file"))
				return new File(url.getFile()).lastModified();
			return 0;
		}catch(Exception e){
			return 0;
		}
	}

	public Reader getReader(Object templateSource, String encoding) throws IOException {
		if(encoding == null)
			encoding = System.getProperty("file.encoding");
		return new InputStreamReader(context.getResourceAsStream((String)templateSource),encoding);
	}
}
