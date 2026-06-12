package workbench.functions.workflow;

import java.util.Collection;
import java.util.List;

import com.opensymphony.workflow.WorkflowException;
import com.opensymphony.workflow.loader.ActionDescriptor;
import com.opensymphony.workflow.loader.StepDescriptor;
import com.opensymphony.workflow.loader.WorkflowDescriptor;

public interface WorkbenchWorkflow extends Comparable {

	public abstract String getName();

	public abstract String getDescription();

	public abstract WorkflowDescriptor getDescriptor();
	public abstract Collection getStepsWithAction(StepDescriptor stepDescriptor);
	public abstract Collection getAllActions();

	public abstract Collection getActionsWithResult(
			StepDescriptor stepdescriptor);

	public abstract boolean removeStep(StepDescriptor stepdescriptor);

	public abstract List getLinkedStatuses();

	public abstract void store() throws WorkflowException;

	public abstract boolean isActive() throws WorkflowException;

	public abstract boolean isSystemWorkflow() throws WorkflowException;

	public abstract boolean isEditable() throws  WorkflowException;

	public abstract boolean isDefault();

	public abstract int getNextActionId();

	public abstract Collection getStepsForTransition(
			ActionDescriptor actiondescriptor);

	public abstract boolean isInitialAction(ActionDescriptor actiondescriptor);

	public abstract boolean isCommonAction(ActionDescriptor actiondescriptor);

	public abstract boolean isGlobalAction(ActionDescriptor actiondescriptor);

	public abstract boolean isOrdinaryAction(ActionDescriptor actiondescriptor);

	public abstract String getActionType(ActionDescriptor actiondescriptor);

	public abstract void reset();

	// public abstract Collection getActionsForScreen(FieldScreen fieldscreen);
	public abstract StepDescriptor getLinkedStep(String status);
	// public abstract GenericValue getLinkedStatus(StepDescriptor
	// stepdescriptor);
	public Long getScreen(ActionDescriptor actionDescriptor) throws WorkflowException;
	
	
	public static final String JIRA_META_ATTRIBUTE_KEY_PREFIX = "jira.";

	public static final String JIRA_META_ATTRIBUTE_EDIT_ALLOWED = "jira.issue.editable";

	public static final String JIRA_META_ATTRIBUTE_ALLOWED_LIST[] = { "jira.issue.editable" };

	public static final String STEP_STATUS_KEY = "jira.status.id";

	public static final String WORKFLOW_DESCRIPTION_ATTRIBUTE = "jira.description";

	public static final String WORKFLOW_VIEW_FIELDLAYOUT_KEY_ATTRIBUTE = "jira.view.fieldlayout.key";

	public static final String DEFAULT_WORKFLOW_NAME = "jira";

	public static final String ACTION_TYPE_INITIAL = "initial";

	public static final String ACTION_TYPE_GLOBAL = "global";

	public static final String ACTION_TYPE_COMMON = "common";

	public static final String ACTION_TYPE_ORDINARY = "ordinary";
	
	
	// public static final Collection ACTION_TYPE_ALL =
	// EasyList.build("initial", "global", "common", "ordinary");

}
