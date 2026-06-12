package workbench.functions.common;

import workbench.core.model.view.IPageViewer;

public class NewListBean extends ListBean
{
	static final int DEFAULT_ITEMS_PER_PAGE = 20;
	IPageViewer viewer;
	int totalCount;
	
	public NewListBean(IPageViewer viewer)
	{
		this(viewer, DEFAULT_ITEMS_PER_PAGE);
	}
	
	public NewListBean(IPageViewer viewer, int itemsPerPage)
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
        pageData = viewer.listPage((currentPage-1) * itemsPerPage + 1, itemsPerPage);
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
