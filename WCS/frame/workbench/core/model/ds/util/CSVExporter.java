package workbench.core.model.ds.util;

import java.io.Writer;
import java.util.Iterator;
import java.util.List;

import workbench.core.java.util.GenericBean;
import workbench.core.model.view.IPageViewer;
import workbench.core.model.view.Pager;
import workbench.utils.CSVWriter;

public class CSVExporter {
	List columns;
	List fields;
	Iterator it;
	
	public void setColumns(List columns){
		this.columns = columns;
	}
	
	public void setFields(List fields) {
		this.fields = fields;
	}
	
	public void setData(List data){
		it = data.iterator();
	}
	
	public void setData(IPageViewer data){
		setData(new Pager(data,100));
	}
	
	public void setData(Pager pager){
		it = pager.itemIterator();
	}

	public void export(CSVWriter out){
		out.writeln(columns);
		GenericBean bean = new GenericBean();
		while(it.hasNext()){
			Object o = it.next();
			bean.setWrappedInstance(o);
			List values = bean.getNullablePropertyValuesList(fields);
			out.writeln(values);			
		}
	}
	
	public void export(Writer out){
		export(new CSVWriter(out));
	}
}
