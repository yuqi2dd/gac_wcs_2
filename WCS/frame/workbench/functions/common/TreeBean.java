package workbench.functions.common;



import java.util.Collection;


/**
 * @author Administrator
 * 
 * TODO To change the template for this generated type comment go to Window -
 * Preferences - Java - Code Style - Code Templates
 */
public class TreeBean
{
	//private final Log logger = LogFactory.getLog(getClass());

	private TreeStructure tree = null;

	public TreeBean()
	{
	}

	public void addTreeStructure(TreeStructure newTree)
	{
		if (tree == null)
			tree = newTree;
		else
			tree.mergeTree(newTree);
	}

	public Collection getNodes()
	{
		return tree.nodeSet();
	}
/*
	public Criterion getCriterion(String nodeName, String nodeParent)
			throws CriterionIncompleteException, InvalidCriterionException
	{
		if (tree != null)
		{
			return tree.getCriterion(nodeName, nodeParent);
		} else
			throw new InvalidCriterionException("Tree Structure not defined in tree bean.");
	}*/
}
