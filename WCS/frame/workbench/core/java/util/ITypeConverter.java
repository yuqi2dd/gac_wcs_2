package workbench.core.java.util;

public interface ITypeConverter {
	public boolean canHandle(String name, Class type);
	
	public Object convert(String name, Class type, Object value);
}
