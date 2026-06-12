package workbench.functions.common;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

import org.apache.commons.beanutils.ConvertUtils;

import workbench.core.model.view.IPageViewer;

public class SpecialListBean2 extends ListBean
{
	IPageViewer viewer;
	int totalCount;
	
	public SpecialListBean2(IPageViewer viewer, int itemsPerPage)
	{
		this.viewer = viewer;
		this.currentPage = -1;
		this.totalCount = viewer.getTotalCount();
		
		this.itemsPerPage = itemsPerPage; 
		this.totalPage = this.totalCount / this.itemsPerPage ;
		if(this.totalCount%this.itemsPerPage!=0)
			this.totalPage++;
		setCurrentPage(1);
	}
	public int getSize(){
    	return totalCount;
    }
    
   
    /**
     * @param currentPage The currentPage to set.
     */
    public void setCurrentPage(int currentPage) {
    	if(this.currentPage==currentPage || this.totalCount==0)
    		return;
        this.currentPage = currentPage;
        long a = System.currentTimeMillis();
        List list = viewer.listPage((currentPage-1) * itemsPerPage + 1, itemsPerPage);
        
        pageData = new ArrayList();
		for (int i = 0; i < list.size(); i++)
		{
			Map map = (Map) list.get(i);
			Set set = map.entrySet();
			String columnValues[] = new String[set.size()];
			int index = 0;
			for (Iterator it = set.iterator(); it.hasNext();)
			{
				Object temp = ((Entry) it.next()).getValue();
				if (temp == null)
					columnValues[index] = "N/A";
				else
					columnValues[index] = ConvertUtils.convert(temp);

				index++;
			}
			pageData.add(columnValues);
		}
		System.out.println("[setCurrentPage]Elapsed Time:"+(System.currentTimeMillis()-a));
    }
    /**
     * @param currentPage The currentPage to set.
     */
    public void nextPage() {
        if (currentPage < totalPage)
            setCurrentPage(currentPage + 1);
    }
    /**
     * @param currentPage The currentPage to set.
     */
    public void previousPage() {
        if (currentPage > 1)
            setCurrentPage(currentPage - 1);
    }


}
