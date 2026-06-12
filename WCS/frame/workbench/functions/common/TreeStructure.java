/*
 * Created on 2005?10?3?
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.functions.common;



import java.util.Collection;
import java.util.TreeMap;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * @author Administrator
 * 
 * TODO To change the template for this generated type comment go to Window -
 * Preferences - Java - Code Style - Code Templates
 */
public class TreeStructure
{
	protected final Log logger = LogFactory.getLog(getClass());

	public String separator = "/";

	protected TreeMap tree = null;

	protected String[] parameters = null;

	public TreeStructure(String[] parameters)
	{
		this.tree = new TreeMap();
		this.parameters = parameters;
	}

	public TreeStructure(String[] parameters, String separator)
	{
		this.tree = new TreeMap();
		this.parameters = parameters;
		this.separator = separator;
	}

	public void addNode(String name, String parent, int value)
	{
		int level = 0;
		TreeNode node = null;
		if (parent.equals(""))
		{
			level = 1;
			node = new TreeNode(name, parent, value, 1);
			if (tree.containsKey(name))
			{
				int oldValue = ((TreeNode) tree.get(name)).getValue();
				((TreeNode) tree.get(name)).setValue(oldValue + value);
			} else
			{
				tree.put(name, node);
			}
		} else
		{
			level = parent.split(separator).length + 1;
			node = new TreeNode(name, parent, value, level);
			//added by taorong, to count the entity of a parent
			if(tree.containsKey(parent)){
				int oldValue = ((TreeNode) tree.get(parent)).getValue();
				((TreeNode) tree.get(parent)).setValue(oldValue + value);
			}
			//:~
			if (tree.containsKey(parent + separator + name))
			{
				int oldValue = ((TreeNode) tree.get(parent + separator + name)).getValue();
				((TreeNode) tree.get(parent + separator + name)).setValue(oldValue + value);
			} else
			{
				tree.put(parent + separator + name, node);
			}
			if (!tree.containsKey(parent))
			{
				int lastSeparator = parent.lastIndexOf(separator);
				if (lastSeparator == -1)
					addNode(parent, "", 1);//-1
				else
				{
					String parentName = parent.substring(lastSeparator + 1);
					String parentParent = parent.substring(0, lastSeparator);
					addNode(parentName, parentParent, 1);//-1
				}
			}
		}
	}
	public void addNodeAndName(String name, String parent, int value,String showName)
	{
		int level = 0;
		TreeNode node = null;
		if (parent.equals(""))
		{
			level = 1;
			//node = new TreeNode(name, parent, value, 1);
			  node = new TreeNode(name,parent,value,1,showName);
			if (tree.containsKey(name))
			{
				int oldValue = ((TreeNode) tree.get(name)).getValue();
				((TreeNode) tree.get(name)).setValue(oldValue + value);
			} else
			{
				tree.put(name, node);
			}
		} else
		{
			level = parent.split(separator).length + 1;
			//node = new TreeNode(name, parent, value, level);
			node=new TreeNode(name,parent,value,level,showName);
			//added by taorong, to count the entity of a parent
			if(tree.containsKey(parent)){
				int oldValue = ((TreeNode) tree.get(parent)).getValue();
				((TreeNode) tree.get(parent)).setValue(oldValue + value);
			}
			//:~
			if (tree.containsKey(parent + separator + name))
			{
				int oldValue = ((TreeNode) tree.get(parent + separator + name)).getValue();
				((TreeNode) tree.get(parent + separator + name)).setValue(oldValue + value);
			} else
			{
				tree.put(parent + separator + name, node);
			}
			if (!tree.containsKey(parent))
			{
				int lastSeparator = parent.lastIndexOf(separator);
				if (lastSeparator == -1)
					//addNode(parent, "", 1);//-1
					 addNodeAndName(parent,"",1,showName);
				else
				{
					String parentName = parent.substring(lastSeparator + 1);
					String parentParent = parent.substring(0, lastSeparator);
					//addNode(parentName, parentParent, 1);//-1
					addNodeAndName(parentName,parentParent,1,showName);
				}
			}
		}
	}
	public void mergeTree(TreeStructure newTreeStructure)
	{
		/**
		 * TODO Implement tree merge
		 */
		TreeNode tmpNode = null;
		TreeNode oldNode = null;
		while (!newTreeStructure.tree.isEmpty())
		{

			String findKey = (String) newTreeStructure.tree.firstKey();
			tmpNode = (TreeNode) (newTreeStructure.tree.get(findKey));
			// String name=tmpNode.getName();

			int newValue = tmpNode.getValue();
			if (tree.containsKey(findKey))
			{
				oldNode = (TreeNode) tree.get(findKey);
				int oldValue = oldNode.getValue();
				oldNode.setValue(oldValue + newValue);
			} else
			{
				String parent = tmpNode.getParent();
				String name = tmpNode.getName();
				addNode(name, parent, newValue);
			}
			newTreeStructure.tree.remove(findKey);
		}

	}

	public Collection nodeSet()
	{

		return tree.values();
	}
/*
	public Criterion getCriterion(String nodeName, String nodeParent)
			throws InvalidCriterionException, CriterionIncompleteException
	{
		Criterion criterion = null;
		Criterion leftCriterion = null;
		Criterion rightCriterion = null;
		String nodePath = null;
		String[] values = null;

		if (nodeParent.equals(""))
		{
			nodePath = nodeName;
			values = new String[1];
			values[0] = nodeName;
		} else
		{
			nodePath = nodeParent + separator + nodeName;
			values = nodePath.split(separator);
		}


		// [Mathew] changed (parameters.length > values.length) to (parameters.length < values.length)
		if (parameters.length < values.length)
		{
			throw new CriterionIncompleteException(
					"Criterion created from tree structure is incomplete.  The number of returned valuesis larger than the number of requested parameters.");
		}
		// modified by taorong, intend to support group the entities by their
		// relation entities'property
		// TODO only support one-layer relation
		
		
		
		// [Mathew] changed (i < parameters.length) to (i < values.length)
		for (int i = 0; i < values.length; i++)
		{
			if (criterion == null)
			{
				String[] p = parameters[i].split("\\.");
				if (p.length == 1)
					criterion = Restrictions.equal(p[0], values[i], Restrictions.TYPE_STRING);
				else if (p.length == 2)
				{
					criterion = Restrictions.createSimpleCriterion(p[0], p[1],
							Restrictions.OPR_EQUAL, values, Restrictions.TYPE_STRING);
				}else{
					throw new InvalidCriterionException("Invalid relationKey:"+parameters[i]);
				}

			} else
			{
				leftCriterion = criterion;
				String[] p = parameters[i].split("\\.");
				if (p.length == 1)
					rightCriterion = Restrictions.equal(p[0], values[i], Restrictions.TYPE_STRING);
				else if (p.length == 2)
				{
					rightCriterion = Restrictions.createSimpleCriterion(p[0], p[1],
							Restrictions.OPR_EQUAL, values, Restrictions.TYPE_STRING);
				}else{
					throw new InvalidCriterionException("Invalid relationKey:"+parameters[i]);
				}
				criterion = new AndCriterion(leftCriterion, rightCriterion);
			}
			
		}

		return criterion;
	}*/
}
