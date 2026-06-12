package workbench.core.java;


public class Variant {
	Object o;
	
	private Variant(Object o){
		this.o = o;
	}
	
	public static Variant valueOf(Object o){
		return new Variant(o);
	}
	
	public boolean booleanValue(){
		if(o == null)
			return false;
		return false;
	}
}
