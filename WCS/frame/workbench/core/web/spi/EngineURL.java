package workbench.core.web.spi;

import java.util.List;

import workbench.core.web.IEngineURL;
import workbench.core.web.WebConstants;
import workbench.core.web.IEngineURL.IPageURL;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * 
 * @author Canonical
 */
public class EngineURL implements IEngineURL, WebConstants{
	IPageURL view;
	IPageURL engine;
	
	IPageURL goback;
	
	IPageURL redirect;
	
	IPageURL base;
	
	List params;
	String encoding;
	
	public void setRedirect(IPageURL redirect){
		this.redirect = redirect;
	}
	
	public void setBack(IPageURL goback){
		this.goback = goback;
	}
	
	public String getEncoding(){
		return encoding;
	}
	
	public void setEncoding(String encoding){
		this.encoding = encoding;
		if(view != null)
			view.setEncoding(encoding);
		if(engine != null)
			engine.setEncoding(encoding);
		if(goback != null)
			goback.setEncoding(encoding);
		if(redirect != null)
			redirect.setEncoding(encoding);
	}
	
	/**
	 * @param contextPath The contextPath to set.
	 */
	public void setBase(IPageURL base) {
		this.base = base;
	}
	/**
	 * @return Returns the enginePath.
	 */
	public IPageURL getEngine() {
		if(engine == null)
			return null;
		return engine.copy();
	}
	/**
	 * @param enginePath The enginePath to set.
	 */
	public void setEngine(IPageURL enginePath) {
		this.engine = enginePath;
	}
	/**
	 * @return Returns the viewPath.
	 */
	public IPageURL getView() {
		if(view == null)
			return null;
		return view.copy();
	}
	/**
	 * @param viewPath The viewPath to set.
	 */
	public void setView(IPageURL view) {
		this.view = view;
	}
	
	public List getParams(){
		return params;
	}
	
	public void setParams(List params){
		this.params = params;
	}
	
	public IPageURL getPush(){
		if(engine == null)
			throw Exceptions.code("web.CAN_err_no_engine_path");
		return engine.copy().appendList(params);
	}
	
	public IPageURL getPull(){
		if(view == null)
			throw Exceptions.code("web.CAN_err_no_view_path");
		return view.copy().appendList(params);
	}
	
	public IPageURL getBack(){
		if(goback == null)
			return null;
		return goback.copy();
	}
	
	public IPageURL getRedirect(){
		if(redirect == null)
			return null;
		return redirect.copy();
	}
	
	public IPageURL getBase(){
		if(base == null)
			return new PageURL("");
		return base.copy();
	}
}