/*
 * Created on 2005¦~10¤ë3¤é
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.functions.common;

import java.util.Hashtable;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * @author Administrator
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class ListBean {
    private final Log logger = LogFactory.getLog(getClass());
    protected List data = null;
    protected List pageData = null;
    protected int itemsPerPage = 10;
    protected int totalPage = 0;
    protected int currentPage = -1;
    private String[] columns = null;
    private String[] orderby= null;
    private Hashtable selectedItems = new Hashtable();
    
    protected ListBean(){}
    
    public ListBean(List data, int itemsPerPage, boolean initPageData,String[] orderby)
    {
        this.itemsPerPage = itemsPerPage;
        this.data = data;
        this.orderby=orderby;
        
        if (data==null||data.size() < itemsPerPage)
            totalPage = 1;
        else
            {
        	     totalPage = data.size()/itemsPerPage;
        	     if(totalPage*itemsPerPage<data.size())
        	    	 totalPage++;
            }
        
        if (data!=null&&initPageData)
            setCurrentPage(1);
    }
    
    public int getSize(){
    	if(data==null)
    		return 0;
    	return this.data.size();
    }
    /**
     * @return Returns the colums.
     */
    public String[] getColumns() {
        return columns;
    }
    /**
     * @param colums The colums to set.
     */
    public void setColumns(String[] columns) {
        this.columns = columns;
    }
    /**
     * @return Returns the currentPage.
     */
    public int getCurrentPage() {
        return currentPage;
    }
    /**
     * @param currentPage The currentPage to set.
     */
    public void setCurrentPage(int currentPage) {
    	if(this.currentPage==currentPage)
    		return;
        this.currentPage = currentPage;
        if (currentPage < totalPage)
        {
            pageData = data.subList((currentPage-1) * itemsPerPage, ((currentPage-1) * itemsPerPage) + itemsPerPage);
        }
        else
        {
            pageData = data.subList((totalPage-1) * itemsPerPage, data.size());
        }            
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
    /**
     * @return Returns the data.
     */
    public List getPageData()
    {
        return pageData;
    }
    
    public List getAllData()
    {
        return data;
    }
    
    /**
     * @return Returns the totalPage.
     */
    public int getTotalPage() {
        return totalPage;
    }
    /**
     * @return Returns the orderby.
     */
    public String[] getOrderby() {
        return orderby;
    }
    /**
     * @param orderby The orderby to set.
     */
    public void setOrderby(String[] orderby)
    {
        this.orderby=orderby;
    }
    
    public void addListData(List data)
    {    	
    	int[] indexOrderby=new int[orderby.length];
    	int insertIndex=0; 
    	int newIndex=0;   
    	boolean insertOk=false;
    	for(int i=0;i<orderby.length;i++)
    	{
    		for(int j=0;j<columns.length;j++)
    		{
    			if(orderby[i].equals(columns[j]))
    			{
    				indexOrderby[i]=j;
    				break;
    			}
    		}
    	}
        while(newIndex<data.size())
        {
        	String[] compStrNew=(String[])(data.get(newIndex));
    		insertOk=false;
    		while(insertIndex<this.data.size())
    		 {  
    			String[] compStrOld=(String[])(this.data.get(insertIndex));  			
    		   for(int k=0;k<indexOrderby.length;k++)
    		   {
    			  int compareResult=compStrNew[indexOrderby[k]].compareTo(compStrOld[indexOrderby[k]]);
    			  if(compareResult<0)
    		     {
    		       this.data.add(insertIndex,data.get(newIndex));
    		       newIndex++;
    		       insertOk=true;
    		       break;
    		     }
    		     else if(compareResult>0)
    		     {
    		    	 insertIndex++;
    		    	 break;
    		     }
    		     else if(k==(indexOrderby.length-1))
    		     {
    		    	 insertIndex++;
    		    	 this.data.add(insertIndex,data.get(newIndex));
    		    	 newIndex++;
    		    	 insertOk=true;
    		     }
    		   }
    		  if(insertOk)
    		      break;
    		}
    	  if(!insertOk)
    		  {
    		  this.data.add(insertIndex,data.get(newIndex));
    		  newIndex++;
    		  insertOk=true;  
    		  }
    		
    	}   	
    		
      
    	
    }
    public Hashtable getSelectedItems(){
    	return this.selectedItems;
    }
}
