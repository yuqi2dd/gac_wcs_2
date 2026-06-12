package workbench.core.model.layout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import workbench.core.model.ds.DataSourceMeta;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.StringUtils;


public class LayoutParser implements LayoutConstants{
    DataSourceMeta meta;
    
    public void setLayoutMeta(DataSourceMeta meta){
    	this.meta  = meta;
    }
    public LayoutParser(DataSourceMeta meta)
    {
    	this.meta=meta;
    }
    public LayoutParser()
    {}
    public CardLayout parseCard(String s){
    	if(s==null||s.length()==0)
    		return null;
    	CardLayout card = new CardLayout();
    	List tables = parseTables(s);
    	card.setTables(tables);
    	return card;
    }
      
    public List parseTables(String s){
    	s = s.replace('\r','\n');
        String[] lines = s.split("\n");
        if(lines == null || lines.length <= 0)
        	return null;
        
        return parseTables(Arrays.asList(lines));
    }

    public List parseTables(List lines){
        if(lines == null || lines.size() <= 0)
            return null;
        List ret = new ArrayList(5);
        int i = 0,n=lines.size();
        do{
            int idxEnd = getEndLine(lines, i);
            if(idxEnd < 0)
            	idxEnd = n;
            if(idxEnd > i){
            	List sub = lines.subList(i-1 < 0 ? 0 : i-1,idxEnd);
            	TableLayout table = parseTable(sub,i);
            	if(table != null){
            		ret.add(table);
            	}
            }else{
            	idxEnd ++;
            }
            i = idxEnd;
        }while(i < n);
        return ret;
    }
    
    int getEndLine(List lines, int idx){
    	int i,n=lines.size();
    	for(i=idx;i<n;i++){
    		String s = (String)lines.get(i);
    		s = StringUtils.strip(s);
    		if(s != null && s.startsWith("="))
    			return i;
    	}
    	return n;
    }

    List strip(List lines){
        if(lines == null)
            return null;
        int i,n=lines.size();
        for(i=0;i<n;i++){
            String s = (String)lines.get(i);
            s = StringUtils.strip(s);
            if(s == null){
                lines.remove(i);
                i --;
                n --;
            }
        }
        return lines;
    }

    TableLayout parseTable(List lines, int idx){
        TableLayout table = new TableLayout();
        if(lines == null || lines.isEmpty())
        	return null;
        int i,n=lines.size();
        i = 0;
        String s = StringUtils.strip((String)lines.get(0));
        String title;
        if(s != null && s.startsWith("=")){
            title = parseTitle(s,idx);
            if(title.startsWith("!")){
            	table.setHideTitle(true);
            	title = title.substring(1);
            }
            table.setTitle(title);
            i = 1;
        }

        int nRow = 0;
        for(;i<n;i++){
            String sRow = (String)lines.get(i);
            sRow = StringUtils.strip(sRow);
            if(sRow == null)
                continue;
            RowLayout row = parseRowLayout(sRow, idx + i);
            nRow ++;
            boolean even = nRow % 2 == 0;
            String rowClassName = even ? "row-even" : "row-odd";
            row.setEvenRow(even);
            row.setClassName(rowClassName);
            table.addRow(row);
        }
        if(table.getTitle() == null && !table.hasRow())
        	return null;
        table.normalize();
        return table;
    }

    RowLayout parseRowLayout(String sRow, int idx){
        RowLayout row = new RowLayout();
        List names = Arrays.asList(sRow.split(" "));
        int i,n=names.size();
        for(i=0;i<n;i++){
            String name = (String)names.get(i);
            name = name.trim();
            if(name.length() <= 0)
            	continue;
            parseColumnLayout(row,name);
        }
        return row;
    }
    
    boolean isExCell(String name){
    	if(name == null)
    		return false;
    	if(name.startsWith("[") && name.endsWith("]"))
    		return true;
    	return false;
    }
    
    void parseColumnLayout(RowLayout row, String name){
        boolean noName = name.startsWith("!");
        boolean isnullable=name.startsWith("*");
        
        if(isnullable)
        	name=name.substring(1);
        else if(noName)
        	name = name.substring(1);
        int index=name.indexOf(',');
        int colspan=1;
        if(index!=-1){
        	colspan=Integer.valueOf(name.substring(index+1)).intValue();
        	name=name.substring(0,index);
        }
       
    	String orgName = name;
        if(isExCell(name)){
        	ColumnLayout nameCol = new ColumnLayout();
        	nameCol.setNameCell(true);
        	nameCol.setExCell(true);
        	nameCol.setFieldName(name);
        	row.addColumn(nameCol);
        	
        	ColumnLayout valueCol = new ColumnLayout();
        	valueCol.setNameCell(false);
        	valueCol.setExCell(true);
        	valueCol.setFieldName(name);
        	if(colspan>1)
        		valueCol.setColspan(colspan);
        	row.addColumn(valueCol);
        	
        	return;
        }    	
        

        if(name == null){
        	throw Exceptions.code("layout.CAN_err_unknown_field").param(orgName);
        }
        String viewName = meta == null ? name : meta.getShowName(name);
    
        boolean nullable = isnullable?false:meta==null? false:meta.getIsNullable(name);
     
        boolean addable = true; //meta == null ? true: meta.isAddable(name);
        boolean updatable = true; //meta == null ? true : meta.isUpdatable(name);
      
        
        if(!noName){
	        ColumnLayout nameCol = new ColumnLayout();
	        
	        nameCol.setFieldName(name);
	        nameCol.setNameCell(true);
	        nameCol.setNullable(nullable);
	        nameCol.setAddable(addable);
	        nameCol.setUpdatable(updatable);
	        nameCol.setShowName(viewName);
	        
	        row.addColumn(nameCol);
        }

        ColumnLayout valueCol = new ColumnLayout();
        valueCol.setNullable(nullable);
        valueCol.setAddable(addable);
        valueCol.setUpdatable(updatable);
        valueCol.setShowName(viewName);
        valueCol.setFieldName(name);
        valueCol.setNameCell(false);
        if(colspan>1)
    		valueCol.setColspan(colspan);
        else if(noName)
        	valueCol.setColspan(2);
        row.addColumn(valueCol);
    }
   private void addReadOnly(RowLayout row,String name,String viewName,boolean noName,int colspan){
	
       if(!noName){
	        ColumnLayout nameCol = new ColumnLayout();
	        
	        nameCol.setFieldName(name);
	        nameCol.setNameCell(true);
	        nameCol.setShowName(viewName);	        
	        row.addColumn(nameCol);
       }

       ColumnLayout valueCol = new ColumnLayout();
       valueCol.setShowName(viewName);
       valueCol.setFieldName(name);
       valueCol.setNameCell(false);
       if(colspan>1)
   		valueCol.setColspan(colspan);
       else if(noName)
       	valueCol.setColspan(2);
       row.addColumn(valueCol);
   }
    String parseTitle(String s, int idx){
    	int n=s.length();
    	int s1,s2;
    	for(s1=0;s1<n;s1++){
    		char c = s.charAt(s1);
    		if(c != ' ' && c != '=' && c != '\r')
    			break;
    	}
    	for(s2=n-1;s2>s1;s2--){
    		char c = s.charAt(s2);
    		if(c != ' ' && c != '=' && c != '\r')
    			break;    		
    	}
    	if(s2 <= s1)
    		return null;
    	String title = s.substring(s1,s2+1);
    	return StringUtils.strip(title);
    }
}