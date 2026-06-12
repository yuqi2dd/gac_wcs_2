package workbench.functions.workflow.spi;

import java.util.Iterator;
import java.util.List;

import workbench.core.ext.hibernate.EntityDao;
import workbench.entities.generated.WfDefinition;
import workbench.functions.workflow.IWfLoader;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 */
public class HibernateWfLoader extends EntityDao implements IWfLoader {
	private static final long serialVersionUID = -1928575498427247346L;

	public HibernateWfLoader() {
		this.setEntityClass(WfDefinition.class);
	}

	public WfDefinition getWfDefinition(String wfName) {
		List list = this.getSession().createQuery("from WfDefinition wf")
				.list();
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			WfDefinition definition = (WfDefinition) iter.next();
			if (wfName.equals(definition.getWfName()))
				return definition;
		}
		return null;
	}

	public List getAllDefinitions() {
		List list = this.getSession().createQuery("from WfDefinition wf")
				.list();
		return list;
	}

}
