package net.atos.wcs.app.common.utils;

import java.util.List;

import net.sf.json.util.PropertyFilter;

public class JsonPropertyFilter implements PropertyFilter{

	private List objs;
	
	public List getObjs() {
		return objs;
	}

	public void setObjs(List objs) {
		this.objs = objs;
	}

	@Override
	public boolean apply(Object arg0, String arg1, Object arg2) {
		if (objs.contains(arg1)) {
            return true;
        } else {
            return false;
        }
	}

}
