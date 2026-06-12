package workbench.core.services;

public interface IBeanLoader {
	public Object getBean(String name);
	public boolean containsBean(String name);
}
