package workbench.core.model.layout;

import java.util.ArrayList;
import java.util.List;

import workbench.exceptions.Debug;



public class TableLayout{
    String title;
    List rows = new ArrayList();

    String width;
    String height;

    String style;
    String className;
    boolean hideTitle = false;

    public String getTitle(){
        return title;
    }

    public void setTitle(String title){
        this.title = title;
    }
    
    public String getStyle(){
    	return style;
    }
    
    public void setStyle(String style){
    	this.style = style;
    }

    public String getWidth(){
        return width;
    }

    public void setWidth(String width){
        this.width = width;
    }

    public String getHeight(){
        return height;
    }

    public void setHeight(String height){
        this.height = height;
    }

    public String getClassName(){
        return className;
    }

    public void setClassName(String className){
        this.className = className;
    }

    public List getRows(){
        return rows;
    }

    public void addRow(RowLayout row){
        Debug.check(row);
        rows.add(row);
    }
    
    public boolean hasRow(){
    	return rows.size() > 0;
    }

    public int getTotalColspan(){
        if(rows.size() <= 0)
            return 1;
        RowLayout row = (RowLayout)rows.get(0);
        return row.getTotalColspan();
    }
    
    public boolean containsField(String fieldName){
    	int i,n=rows.size();
    	for(i=0;i<n;i++){
    		RowLayout row = (RowLayout)rows.get(i);
    		if(row.containsField(fieldName))
    			return true;
    	}
    	return false;
    }

    public void normalize(){
        int max = 0;
        int i,n=rows.size();
        for(i=0;i<n;i++){
            RowLayout row = (RowLayout)rows.get(i);
            int ttlSpan = row.getTotalColspan();
            if(ttlSpan > max)
                max = ttlSpan;
        }

        for(i=0;i<n;i++){
            RowLayout row = (RowLayout)rows.get(i);
            int ttlSpan = row.getTotalColspan();
            if(ttlSpan < max){
                // expand the last column
                List cols = row.getColumns();
                ColumnLayout col = (ColumnLayout)cols.get(cols.size()-1);
                col.setColspan(col.getColspan() + max - ttlSpan);
            }
        }
    }

	public boolean isHideTitle() {
		return hideTitle;
	}

	public void setHideTitle(boolean hideTitle) {
		this.hideTitle = hideTitle;
	}

}