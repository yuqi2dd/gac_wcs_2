package workbench.core.model.view;

import java.util.List;

public interface IPageViewer {
	public List getAll();
	
	public int getTotalCount();
	
	public List listPage(int startPos, int maxCount);
	
	public List listPage(int startPos, int maxCount,boolean readOnly);
	
	public Object getOne(int pos);
}
