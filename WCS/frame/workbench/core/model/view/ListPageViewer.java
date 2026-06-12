package workbench.core.model.view;

import java.io.Serializable;
import java.util.List;

public class ListPageViewer implements IPageViewer,Serializable{
	private static final long serialVersionUID = -1947553913265199964L;
	
	protected List items;

    public ListPageViewer(List infoList){
       items = infoList;
    }

    public int getTotalCount(){
       return  items.size();
    }

    public List listPage(int  startPos, int maxCount){
        int start =startPos - 1;
        int end = start + maxCount;
        if(start > end) return null;
        if(start >= items.size()) return null;
        if(end < 0) return null;

        if(start < 0) start = 0;
        if(end > items.size()) end = items.size();
        return items.subList(start, end);
    }

    public List listPage(int  startPos, int maxCount,boolean readOnly){
    	 int start =startPos - 1;
         int end = start + maxCount;
         if(start > end) return null;
         if(start >= items.size()) return null;
         if(end < 0) return null;

         if(start < 0) start = 0;
         if(end > items.size()) end = items.size();
         return items.subList(start, end);
    }
    public List getAll(){
    	return items;
    }
    
    public Object getOne(int itemPos){
    	int pos = itemPos - 1;
    	if(pos >= items.size())
    		return null;
    	return items.get(pos);
    }
}


