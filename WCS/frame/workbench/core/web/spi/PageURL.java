package workbench.core.web.spi;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.core.web.IEngineURL;
import workbench.core.web.IEngineURL.IPageURL;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * @author Canonical
 */
public class PageURL implements IPageURL{
	String contextPath;
	String basePath;
	List params;
	String encoding;
	
	public PageURL(String basePath){
		this(null,basePath,null,null);
	}
	
	public PageURL(String contextPath, String basePath, List params,String encoding){
		Debug.check(basePath);
		this.contextPath = contextPath == null ? "" : contextPath;
		this.basePath = basePath == null ? "" : basePath;
		this.params = params == null ? new ArrayList(5) : new ArrayList(params);
		this.encoding = encoding;
	}
	
	public IPageURL copy(){
		return new PageURL(contextPath,basePath, params,encoding);
	}
	
	public IPageURL path(String path){
		if(path == null || path.length() <= 0)
			return this;
		path = path.replace('\\','/');
		if(path.startsWith("/")){
			if(basePath.endsWith("/"))
				path = path.substring(1);
			basePath += path;
		}else{
			if(!basePath.endsWith("/"))
				basePath += "/";
			basePath += path;
		}
		return this;
	}
	
	public String getEncoding(){
		return encoding;
	}
	
	public void setEncoding(String encoding){
		this.encoding = encoding;
	}
	
	void _append(String name, Object value){
		if(value == null)
			value = "";
		params.add(new String[]{name,value.toString()});
	}
	
	public IPageURL replace(String name, Object value){
		if(value == null)
			value = "";
		int i,n=params.size();
		for(i=0;i<n;i++){
			String[] row = (String[])params.get(i);
			if(row[0].equals(name)){
				row = new String[2];
				row[0] = name;
				row[1] = value.toString();
				params.set(i,row);
				return this;
			}
		}
		_append(name,value);
		return this;
	}
	
	public IPageURL remove(String name){
		Iterator it = params.iterator();
		while(it.hasNext()){
			String[] row = (String[])it.next();
			if(row[0].equals(name))
				it.remove();
		}
		return this;
	}
	
	public IPageURL append(String name, Object value){
		if(value instanceof Collection){
			Iterator it = ((Collection)value).iterator();
			while(it.hasNext()){
				append(name,it.next());
			}
		}else{
			_append(name,value);
		}
		return this;
	}
	
	public IPageURL appendMap(Map vars){
		if(vars == null || vars.isEmpty())
			return this;
		Iterator it = vars.entrySet().iterator();
		while(it.hasNext()){
			Map.Entry entry = (Map.Entry)it.next();
			append((String)entry.getKey(),entry.getValue());
		}
		return this;
	}
	
	public IPageURL appendList(List params){
		if(params == null)
			return this;
		int i,n=params.size();
		for(i=0;i<n;i++){
			String[] row = (String[])params.get(i);
			append(row[0],row[1]);
		}
		return this;
	}
	
	public String getParam(String name){
		int i,n=params.size();
		for(i=0;i<n;i++){
			String[] row = (String[])params.get(i);
			if(row[0].equals(name))
				return row[1];
		}
		return null;
	}
	
	public List getParams(){
		return this.params;
	}
	
	public String getOps(){
		return getParam(VAR_OPS);
	}
	
	public boolean containsOp(String op){
		if(op == null || op.length() <= 0)
			return false;		
		String ops = getOps();
		if(ops == null)
			return false;
		int i,n=op.length();
		for(i=0;i<n;i++){
			if(ops.indexOf(op.charAt(i))< 0)
				return false;
		}
		return true;
	}
	
	public IPageURL setOp(String op){
		if(op == null || op.length() <= 0)
			return this;
		String ops = getOps();
		if(ops == null)
			return append(VAR_OPS, op);
		
		int i,n=ops.length();
		for(i=0;i<n;i++){
			if(ops.indexOf(op.charAt(i)) < 0)
				ops += op.charAt(i);
		}
		return replace(VAR_OPS, ops);
	}
	
	public boolean isReadOnlyPage(){
		return containsOp(OP_READ_ONLY);
	}
	
	public boolean isCardPage(){
		return containsOp(OP_CARD_MODE);
	}
	
	void encodeParams(StringBuffer buf, String enc){
		int i,n=params.size();
		try{
			for(i=0;i<n;i++){
				String[] row = (String[])params.get(i);
				String name = row[0];
				String value = row[1];
				buf.append("&").append(URLEncoder.encode(name,enc)).append("=");
				buf.append(URLEncoder.encode(value,enc));
			}		
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	
	public String toString(){
		return toString(this.encoding == null ? IEngineURL.ENCODING_UTF8 : this.encoding);
	}
	
	public String toString(String enc){
		StringBuffer buf = new StringBuffer();
		buf.append(basePath);
		if(basePath.indexOf('?') < 0)
			buf.append('?');
		encodeParams(buf,enc);
		return buf.toString();
	}
	
	public String toUTF8(){
		return toString(IEngineURL.ENCODING_UTF8);
	}
}
