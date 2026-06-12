package workbench.core.model.layout;

import java.util.ArrayList;
import java.util.List;

import workbench.exceptions.Debug;



public class RowLayout{
    int rowspan = 1;

    List columns = new ArrayList(6);
    
    String className;
    
    boolean oddRow;
    
    public boolean isOddRow(){
    	return oddRow;
    }
    
    public boolean isEvenRow(){
    	return !oddRow;
    }
    
    public void setEvenRow(boolean even){
    	this.oddRow = !even;
    }
    
    public void setOddRow(boolean odd){
    	this.oddRow = odd;
    }

    public int getRowspan(){
        return rowspan;
    }

    public void setRowspan(int rowspan){
        this.rowspan = rowspan;
    }

    public List getColumns(){
        return columns;
    }

    public void addColumn(ColumnLayout col){
        Debug.check(col);
        this.columns.add(col);
    }

    public String getClassName(){
        return className;
    }

    public void setClassName(String className){
        this.className = className;
    }
    
    public boolean containsField(String fieldName){
    	int i,n=columns.size();
    	for(i=0;i<n;i++){
    		ColumnLayout col = (ColumnLayout)columns.get(i);
    		if(col.getFieldName().equals(fieldName))
    			return true;
    	}
    	return false;
    }

    public int getTotalColspan(){
        int total = 0;
        int i,n=columns.size();
        for(i=0;i<n;i++){
            ColumnLayout col = (ColumnLayout)columns.get(i);
            int colspan = col.getColspan();
            if(colspan <= 0)
                colspan = 1;
            total += colspan;
        }
        return total;
    }
}