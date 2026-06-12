package workbench.core.model.entity;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import workbench.exceptions.Debug;

/**
 * The tags are contained in ApsCase, signature some result 
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class Tags implements Serializable{
	private static final long serialVersionUID = -3743664866115543965L;
	
//	public static final String AUTO_CREDIT_CHECKED="AUTO_CREDIT_CHECKED";
//	
//	public static final String  BLACK_LIST_CHECKED="BLACK_LIST_CHECKED";
//
	String text;
	transient List tagList;
	
	public Tags(){}
	
	public Tags(String text){
		setText(text);
	}
	
	private void readObject(java.io.ObjectInputStream stream)
     throws IOException, ClassNotFoundException{
		stream.defaultReadObject();
		setText(this.text);
	}	
	
	public String getText(){
		return text;
	}
	
	public String toString(){
		return text;
	}
	
	public void setText(String text){
		this.tagList = parseTags(text);
		this.text = buildTags(tagList);
	}
	
	public List getTagList(){
		if(this.tagList==null){
			this.tagList = new ArrayList();
		}
		return this.tagList;
	}
	
	public boolean containsTag(String tag){
		return this.getTagList().contains(tag);
	}
	
	public boolean addTag(String tag){
		if(tag == null)
			return false;
		tag = tag.trim();
		if(tag.length() <= 0)
			return false;
		if(this.getTagList().contains(tag))
			return false;
		this.getTagList().add(tag);
		this.text = buildTags(this.getTagList());
		return true;
	}

	public boolean removeTag(String tag){
		if(!this.getTagList().remove(tag))
			return false;
		this.text = buildTags(this.getTagList());
		return true;
	}

	public static List parseTags(String text){
		if(text == null || text.length() <= 0)
			return new ArrayList(0);
		List ret = new ArrayList(Arrays.asList(text.split(",")));
		int i,n=ret.size();
		for(i=0;i<n;i++){
			String s = (String)ret.get(i);
			s = s.trim();
			ret.set(i,s);
			if(s.length() <= 0){
				ret.remove(i);
				n --;
				i --;
			}
		}
		return ret;
	}
	
	public static String buildTags(List tags){
		if(tags == null || tags.size() <= 0)
			return null;
		StringBuffer buf = new StringBuffer();
		int i,n=tags.size();
		for(i=0;i<n;i++){
			String s = (String)tags.get(i);
			buf.append(s);
			if(i != n-1)
				buf.append(",");
		}
		return buf.toString();
	}
	
	public static void toBeDel(String[] args){
		Tags tags = new Tags("a , b");
		tags.addTag("c ");
		Debug.check(tags.getTagList().size() == 3);
		Debug.check(tags.containsTag("a"));
		Debug.check(tags.containsTag("b"));
		Debug.check(tags.containsTag("c"));
	}
}
