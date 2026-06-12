package workbench.core.model.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import workbench.core.java.util.GenericBean;

public class BeanMapPageViewer implements IPageViewer {
	IPageViewer viewer;

	GenericBean bean;

	public BeanMapPageViewer(IPageViewer viewer, Class clazz) {
		this.viewer = viewer;
		this.bean = new GenericBean(clazz);
	}

	public List getAll() {
		return wrapList(viewer.getAll());
	}

	public Object getOne(int pos) {
		Object o = viewer.getOne(pos);
		return wrap(o);
	}

	Object wrap(Object o) {
		if (o == null)
			return null;
		Map map = (Map) o;
		Object ret = bean.newInstance();
		bean.setWrappedInstance(ret);
		bean.setPropertyValues(map);
		return bean.getWrappedInstance();
	}

	List wrapList(List list) {
		List temp = new ArrayList();
		int i, n=list.size();
		if(n==0)
			return null;
		for(i=0;i<n;i++){
			Object o = list.get(i);
			temp.add(wrap(o));
		}
		return temp;
	}

	public int getTotalCount() {
		return viewer.getTotalCount();
	}

	public List listPage(int startPos, int maxCount) {
		return wrapList(viewer.listPage(startPos, maxCount));
	}
	public List listPage(int startPos, int maxCount,boolean readOnly) {
		return wrapList(viewer.listPage(startPos, maxCount,readOnly));
	}

}
