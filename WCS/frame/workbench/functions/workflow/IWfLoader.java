package workbench.functions.workflow;

import java.util.List;

import workbench.entities.generated.WfDefinition;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public interface IWfLoader {
	public WfDefinition getWfDefinition(String wfName);
	public List getAllDefinitions();
}
