package workbench.functions.workflow.state.spi;

import java.io.Serializable;

import workbench.functions.workflow.state.IState;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public class State implements IState, Serializable{
	private static final long serialVersionUID = -2919337810428053264L;
	
	String id;
	String name;
	String description;
	boolean isDefault;
	
	public String getName(){
		return name;
	}
	
	public void setName(String name){
		this.name = name;
	}
	
	public String getDescription() {
		return description;
	}
	
	public void setDescription(String description) {
		this.description = description;
	}
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}

	public boolean isDefault(){
		return isDefault;
	}
	
	public void setDefault(boolean isDefault){
		this.isDefault = isDefault;
	}
}
