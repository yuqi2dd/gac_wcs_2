package workbench.functions.common.menu;

import java.util.LinkedList;
import java.util.List;

public class Menu {
	private String id;
	private String name;
	private String url;
	private String icon;
	private List<Menu> subMenus;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public List<Menu> getSubMenus() {
		return subMenus;
	}
	public void setSubMenus(List<Menu> subMenus) {
		this.subMenus = subMenus;
	}
	
	public void addSubMenus(Menu menu){
		if(this.subMenus == null)
			this.subMenus = new LinkedList<Menu>();
		this.subMenus.add(menu);
		
	}
	public String getIcon() {
		return icon;
	}
	public void setIcon(String icon) {
		this.icon = icon;
	}
	
}
