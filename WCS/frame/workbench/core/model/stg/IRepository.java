package workbench.core.model.stg;

public interface IRepository {
	public boolean exists(String id);
	public Object load(String id);
	public boolean remove(String id);
	public void save(String id, Object o);
}
