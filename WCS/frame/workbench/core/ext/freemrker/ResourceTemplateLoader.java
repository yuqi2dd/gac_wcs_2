package workbench.core.ext.freemrker;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UnsupportedEncodingException;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.IoUtils;
import freemarker.cache.TemplateLoader;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-2-24
 */
public class ResourceTemplateLoader implements TemplateLoader{
	ResourceLoader loader;
	
	public ResourceTemplateLoader(ResourceLoader loader){
		this.loader = loader;
	}

	public void closeTemplateSource(Object templateSource) throws IOException {
		
	}

	public Object findTemplateSource(String name) throws IOException {
		Resource res = loader.getResource(name);
		if(res == null)
			return null;
		if(res.exists())
			return res;
		return null;
	}

	public long getLastModified(Object templateSource) {
		try{
			return ((Resource)templateSource).getFile().lastModified();
		}catch(Exception e){
			return 0;
		}
	}

	public Reader getReader(Object templateSource, String encoding) throws IOException {
		if(encoding == null)
			encoding = System.getProperty("file.encoding");
		InputStream is = ((Resource)templateSource).getInputStream();
		try{
			return new InputStreamReader(is,encoding);
		}catch(UnsupportedEncodingException e){
			IoUtils.safeClose(is);
			throw Exceptions.source(e);
		}
	}
}
