package workbench.functions.workflow.spi;

import java.util.ArrayList;
import java.util.List;

import workbench.entities.generated.WfDefinition;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.workflow.IWfLoader;
import workbench.utils.IoUtils;

import org.springframework.core.io.Resource;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class ResourceWfLoader implements IWfLoader{
	Resource resource;
	String name;
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public void setResource(Resource resource){
		this.resource = resource;
	}
	
	public List getAllDefinitions() {
		try{
			String content = new String(IoUtils.getBytes(resource.getInputStream()));
			WfDefinition def = new WfDefinition();
			def.setWfName(getName());
			def.setWfdefContent(content);
			
			List ret = new ArrayList();
			ret.add(def);
			return ret;
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}

	public WfDefinition getWfDefinition(String wfName) {
		throw Exceptions.notAllowed();
	}

}
