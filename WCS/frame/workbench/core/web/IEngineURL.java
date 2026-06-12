package workbench.core.web;

import java.util.List;
import java.util.Map;

/**
 * $engineURL.view
 * $engineURL.engine
 * $engineURL.push.append("objectEvent","Query");
 * 
 * @author Canonical
 */
public interface IEngineURL {	
	String ENCODING_UTF8 = "UTF-8";
	
	public IPageURL getView();
	public IPageURL getEngine();
	
	public String getEncoding();
	public void setEncoding(String encoding);
	
	public List getParams();
	
	public IPageURL getPush();
	
	public IPageURL getPull();
	
	public IPageURL getBack();
	
	public IPageURL getRedirect();
	
	public IPageURL getBase();
	
	public interface IPageURL{
		String VAR_OPS = "$ops";
		String OP_READ_ONLY = "r";
		String OP_CARD_MODE = "c";
		
		public IPageURL copy();
		public IPageURL path(String path);
		public IPageURL append(String name, Object value);
		public IPageURL appendMap(Map vars);
		public IPageURL appendList(List params);
		public IPageURL replace(String name, Object value);
		public IPageURL remove(String name);
		public String getParam(String name);
		public List getParams();
		
		public String getOps();
		public boolean containsOp(String op);
		public IPageURL setOp(String op);
		public boolean isReadOnlyPage();
		public boolean isCardPage();
		
		public String getEncoding();
		public void setEncoding(String encoding);
		public String toUTF8();
		public String toString(String encoding);
	}
}