package workbench.functions.workflow.state;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-6
 */
public interface IState {
	public String getId();
	public String getName();
	public String getDescription();
	
	public boolean isDefault();
}
