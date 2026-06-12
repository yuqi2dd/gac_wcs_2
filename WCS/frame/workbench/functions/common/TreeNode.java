package workbench.functions.common;
import java.util.Hashtable;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/*
 * Created on 2005¦~10¤ë9¤é
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */

/**
 * @author Administrator
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class TreeNode {
    protected final Log logger = LogFactory.getLog(getClass());
    private Hashtable node = null;
    
    public TreeNode(String name, String parent, int value, int level)
    {
        node = new Hashtable();
        node.put("name", name);
        node.put("parent", parent);
        node.put("value", new Integer(value));
        node.put("level", new Integer(level));
      
    }
    public TreeNode(String name, String parent, int value, int level,String showName)
    {
        node = new Hashtable();
        node.put("name", name);
        node.put("parent", parent);
        node.put("value", new Integer(value));
        node.put("level", new Integer(level));
        node.put("showName",showName);
    }
    public String getName()
    {
        if (node != null)
        {
            if (node.get("name") != null)
                return (String) node.get("name");
        }
        return "";
    }
    
    public String getParent()
    {
        if (node != null)
        {
            if (node.get("parent") != null)
                return (String) node.get("parent");
        }
        return "";
    }

    public int getValue()
    {
        if (node != null)
        {
            if (node.get("value") != null)
                return ((Integer) node.get("value")).intValue();
        }
        return -1;
    }
    
    public void setValue(int value)
    {
        if (node != null)
        {
            if (node.get("value") != null)
            {
                node.remove("value");
            }
            node.put("value", new Integer(value));
        }
    }
    
    public int getLevel()
    {
        if (node != null)
        {
            if (node.get("level") != null)
                return ((Integer) node.get("level")).intValue();
        }
        return 0;
    }
   public String getShowName()
   {
	  if(node!=null)
	  {
		  if(node.get("showName")!=null)
			  return (String)node.get("showName");
	  }
	  return null;
   }
   public void setShowName(String showName)
   {
       if (node != null)
       {
           if (node.get("showName") != null)
           {
               node.remove("showName");
           }
           node.put("value",showName);
       }
   }
   
}
