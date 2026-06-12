package workbench.core.model.layout;

import workbench.exceptions.Debug;



public class ColumnLayout{
    String className;
    Object viewer;
    Object inputor;
    int colspan = 1;
    
    boolean nameCell;
    boolean nullable = false;
    String fieldName;
    String viewName;
    boolean addable;
    boolean updatable;
    boolean exCell = false;
    
    public boolean isExCell(){
    	return exCell;
    }
    
    public void setExCell(boolean exCell){
    	this.exCell = exCell;
    }
    
    public boolean isNameCell(){
    	return nameCell;
    }
    /*
    public boolean isNullable(){
    	return nullable;
    }*/
    public boolean getNullable(){
    	return nullable;
    }
    
    public void setNameCell(boolean nameCell){
    	this.nameCell = nameCell;
    }
    
    public void setNullable(boolean nullable){
    	this.nullable = nullable; 
    }
    
    public void setUpdatable(boolean updatable){
    	this.updatable = updatable;
    }
    
    public boolean getUpdatable(){
    	return updatable;
    }
    
    public void setAddable(boolean addable){
    	this.addable = addable;
    }
    
    public boolean getAddable(){
    	return addable;
    }
    
    public String getFieldName(){
    	return fieldName;
    }
    
    public void setFieldName(String fieldName){
    	this.fieldName = fieldName;
    }
    
    public String getShowName(){
    	return viewName;
    }
    
    public void setShowName(String viewName){
    	this.viewName = viewName;
    }
    
    public int getColspan(){
    	return colspan;
    }
    
    public void setColspan(int colspan){
    	this.colspan = colspan;
    }
    
    public String getClassName(){
        return className;
    }

    public void setClassName(String className){
        this.className = className;
    }

    public Object getViewers(){
        return viewer;
    }

    public void setViewers(Object viewer){
        Debug.check(viewer);
        this.viewer = viewer;
    }

    public Object getInputors(){
        return inputor;
    }

    public void setInputors(Object inputor){
        Debug.check(inputor);
        this.inputor = inputor;
    }
}