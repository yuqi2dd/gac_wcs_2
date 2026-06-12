package workbench.core.services;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-4-4
 */
public interface IEntityCallback {
	public Object execute(Object entity, IEntityManager em);
}
