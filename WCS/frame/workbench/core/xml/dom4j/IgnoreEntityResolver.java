package workbench.core.xml.dom4j;

import java.io.ByteArrayInputStream;

import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;

public class IgnoreEntityResolver implements EntityResolver {
	public static final IgnoreEntityResolver SINGLETON = new IgnoreEntityResolver();
	
    public InputSource resolveEntity(String publicId, String systemId) {
        return new InputSource(new ByteArrayInputStream(new byte[0]));
    }
};
