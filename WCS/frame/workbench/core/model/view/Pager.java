package workbench.core.model.view;

import java.io.Serializable;
import java.util.Iterator;
import java.util.List;

import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * page index start from 1
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class Pager implements Serializable{

	private static final long serialVersionUID = 2170751715436120972L;

	private int pageSize;
    private int currentPage;
    private int totalCount;
    private int currentPos;
    private boolean readOnly=false;
  //  private boolean first = true;

    IPageViewer viewer;
    String name;
    
    /**
     * @param pageSize maximum amount of items in a single page
     */
    public Pager(IPageViewer viewer, int pageSize){
        Debug.check(viewer);
        Debug.check(pageSize > 0);

        this.viewer = viewer;
        this.pageSize = pageSize;
        this.totalCount = viewer.getTotalCount();
        this.currentPage = 1;
        this.currentPos = 1;
    }
    public Pager(IPageViewer viewer, int pageSize,boolean readOnly){
        Debug.check(viewer);
        Debug.check(pageSize > 0);

        this.viewer = viewer;
        this.pageSize = pageSize;
        this.totalCount = viewer.getTotalCount();
        this.currentPage = 1;
        this.currentPos = 1;
        this.readOnly=readOnly;
    }
   
    public Pager(List data, int pageSize){
    	this(new ListPageViewer(data), pageSize);
    }

    public Pager(Pager pager){
    	this.viewer = pager.getViewer();
    	this.pageSize = pager.getPageSize();
    	this.totalCount = pager.getTotalCount();
    	this.currentPage = 1;
    	this.currentPos = 1;
    }
    
    public IPageViewer getViewer(){
    	return viewer;
    }
    
    public String toString(){
    	StringBuffer buf = new StringBuffer();
    	buf.append("pager{viewer=").append(viewer).append(',')
		   .append("pageSize=").append(pageSize).append(',')
		   .append("currentPage=").append(currentPage).append(',')
		   .append("totalCount=").append(totalCount).append("}");
    	return buf.toString();
    }

    public void refresh(){
        totalCount = -1;
    }
    
    public String getName(){
    	return name;
    }
    
    public void setName(String name){
    	this.name = name;
    }

    public int getTotalCount(){
    	if(totalCount < 0){
    		totalCount = viewer.getTotalCount();
    	}
        return totalCount;
    }
    
    public boolean isEmpty(){
    	return getTotalCount() <= 0;
    }
    
    public int getFirstPageIndex(){
    	return 1;
    }
    
    public int getLastPageIndex(){
        int pageCount = getPageCount();
        if(pageCount <= 0){
            return 1;
        }else{
            return pageCount;
        }
    }
    
    /**
     * index of the first item in current page
     */
    public int getPageStart(){
        Debug.check(currentPage > 0);
        return (getCurrentPage() - 1) * getPageSize() + 1;
    }
    
    public int getPageEnd(){
    	int n = getPageStart() + getPageSize() - 1;
    	if(n < 0)
    		n = 0;
    	return n;
    }
    
    public int getNextPageStart(){
    	return getPageStart() + getPageSize();
    }

    public int getPageSize(){
        return pageSize;
    }

    public int getPageCount(){
        return (getTotalCount() + pageSize - 1) / pageSize;
    }

    public void fixCurrentPage(){
        if(currentPage <= 0){
            currentPage = 1;
            //first = true;
            fixCurrentPos();
            return;
        }

        int pageCount = getPageCount();
        if(pageCount == 0){
            currentPage = 1;
        }else if(currentPage >= pageCount){
            // the last valid page index
            currentPage = pageCount;
        }
        if(currentPage == 1){
        	//first = true;
        }else{
        	//first = false;
        }
        fixCurrentPos();
    }

    /**
     * get index of current page, starting from 1
     */
    public int getCurrentPage(){
        return currentPage;
    }
    
    public boolean isFirstPage(){
    	return getCurrentPage() == getFirstPageIndex();
    }
    
    public boolean isLastPage(){
    	return getCurrentPage() == getLastPageIndex();
    }

    /**
     * @return index of current page
     */
    public int moveTo(int index){
    	if(index == currentPage)
    		return currentPage;
        currentPage = index;
        fixCurrentPage();
        return currentPage;
    }

    public int moveNext(){
        return moveTo(currentPage + 1);
    }

    public int movePrev(){
        return moveTo(currentPage - 1);
    }

    public int moveFirst(){
        currentPage = getFirstPageIndex();
        return currentPage;
    }

    public int moveLast(){
        currentPage = getLastPageIndex();
        return currentPage;
    }

    public int adjustPageSize(int newPageSize){
        Debug.check(newPageSize > 0);
        if(pageSize == newPageSize)
        	return currentPage;
        
        int currentStart = getPageStart();
        pageSize = newPageSize;

        currentPage = calcItemPageIndex(currentStart);
        return currentPage;
    }
    
    public int calcItemPageIndex(int pos){
    	return (pos + pageSize - 1) / pageSize;
    }
    
    public int calcPaneLeftPage(int paneSize){
    	int curPage = getCurrentPage();
    	int n = (curPage/ paneSize)*paneSize;
    	if(n == 0)
    		return 1;
    	return n;
    }
    
    public int calcPaneRightPage(int paneSize){
    	int n = calcPaneLeftPage(paneSize) + paneSize;
    	if(n >= getPageCount())
    		n = getPageCount();
    	if(n <= 0)
    		n = 1;
    	return n;
    }
    
    public boolean isItemInPage(int pos){
    	return pos >= getPageStart() && pos <= getPageEnd();
    }
    
    public void fixCurrentPos(){
    	if(!isItemInPage(currentPos)){
    		currentPos = getPageStart();
    	}
    	if(currentPos <= 0){
    		currentPos = 1;
    	}else if(currentPos >= getTotalCount()){
    		currentPos = getTotalCount();
    	}
    }
    
    public int getCurrentPos(){
    	fixCurrentPos();
    	return currentPos;
    }

    public List listPage(){
    	
    	if(getTotalCount() <= 0)
    		return null;
    	List ret=null;
    	if(!this.readOnly)
             ret = viewer.listPage(getPageStart(), getPageSize());
    	else{
    		 ret = viewer.listPage(getPageStart(), getPageSize(),true);
    	}
        if(ret == null)
        	refresh();
        return ret;
    }
   
    public Object getItemData(){
    	return viewer.getOne(getCurrentPos());
    }
    
    public int itemMoveTo(int pos){
    	currentPos = pos;
    	moveTo(calcItemPageIndex(pos));
    	fixCurrentPos();
    	return currentPos;
    }
    
    public int itemMoveNext(){
    	return itemMoveTo(currentPos + 1);
    }
    
    public int itemMovePrev(){
    	return itemMoveTo(currentPos - 1);
    }
    
    public int itemMoveFirst(){
    	return itemMoveTo(1);
    }
    
    public int itemMoveLast(){
    	return itemMoveTo(getTotalCount());
    }
    
    /**
     * for use in jstl 
     * @return
     */
    public List getPageData(){
    	return listPage();
    }
    
    public Iterator pageIterator(){
    	return new PageIterator(this);
    }
    
    public Iterator itemIterator(){
    	return new PageItemIterator(this);
    }
}

class PageIterator implements Iterator{
	Pager pager;
	List data;
	boolean first;
	
	public PageIterator(Pager pager){
		this.pager = new Pager(pager);
		first = true;
	}
	
	public boolean hasNext(){
		if(first)
			return !pager.isEmpty();
		return pager.isLastPage();
	}
	
	public Object next(){
		pager.moveNext();
		first = false;
		return pager.listPage();
	}
	
	public void remove(){
		throw Exceptions.notAllowed();
	}
}

class PageItemIterator implements Iterator{
	Pager pager;
	Iterator it;

	public PageItemIterator(IPageViewer viewer, int pageSize){
		Debug.check(viewer);
		this.pager = new Pager(viewer, pageSize);
	}

	public PageItemIterator(Pager pager){
		Debug.check(pager);
		this.pager = new Pager(pager);
	}

	public int size(){
		return pager.getTotalCount();
	}

	public void remove(){
		throw Exceptions.notAllowed();
	}

	public boolean hasNext(){
		if(it == null){
			if(pager.isLastPage())
				return false;
			pager.moveNext();
			List list = pager.getPageData();
			if(list == null || list.size() <= 0)
				return false;
			it = list.iterator();
			return true;
		}else{
			if(it.hasNext())
				return true;

			it = null;
			return hasNext();
		}
	}

	public Object next(){
		if(hasNext())
			return it.next();

		throw Exceptions.code("stg.CAN_err_no_next_data");
	}
}