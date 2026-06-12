package workbench.functions.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import workbench.core.model.ds.EnumLoader;
import workbench.core.model.view.IPageViewer;
import workbench.utils.CurrencyUtils;

public class SpecialListBean extends ListBean
{
	IPageViewer viewer;
	int totalCount;
	static final int AMOUNT_INDEX = 6;
	static final int STATUS_INDEX = 9;
	
	public SpecialListBean(IPageViewer viewer, int itemsPerPage)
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
			List set = new ArrayList(map.entrySet());
			String columnValues[] = new String[set.size()-1];
			for (int j=0;j<set.size()-1;j++)
			{
				Object temp = ((Entry) set.get(j)).getValue();
				if (temp == null)
					columnValues[j] = "--";
				else
					columnValues[j] = temp+"";
				if(j==STATUS_INDEX)
				{
					if(columnValues[j]!=null)
					{
						columnValues[j] = (String) EnumLoader.getInstance()

								.loadByName("status").getDataMap().get(columnValues[j]);
					}
				}
					
			}
			String currencyCode = (String)((Entry) set.get(set.size()-1)).getValue();
			columnValues[AMOUNT_INDEX] = CurrencyUtils.getCurrencySymbol(currencyCode)+columnValues[AMOUNT_INDEX];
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
