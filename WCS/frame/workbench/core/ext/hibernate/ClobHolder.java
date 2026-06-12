package workbench.core.ext.hibernate;

import java.io.Serializable;


public class ClobHolder implements Serializable{
	private static final long serialVersionUID = 11;
	
	String clobString;
	
	public ClobHolder(String clobString){
		this.clobString = clobString;
	}
	
	public String getString(){
		return clobString;
	}
}
