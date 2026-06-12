package workbench.apps.cc.functions.mainleader.service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Position;
class Node{
	String id;
	Node parent;
	List<Node> sonList=new ArrayList<Node>();
	//String status;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public Node getParent() {
		return parent;
	}
	public void setParent(Node parent) {
		this.parent = parent;
	}
	public List<Node> getSonList() {
		return sonList;
	}
	public void setSonList(List<Node> sonList) {
		this.sonList = sonList;
	}
}
public class Tree {
	 private Node root;
	 public Tree(Node root) {
		 this.root=root;
		 buildTree(root);
	 }
	 public static List<String> getSonList(String positionId){
		 List<String> sonList=new ArrayList<String>();
		 SQL sql = SQL.begin().sql("select position.positionId,position.parentPosition.positionId")
         			.sql(" from Position as position where position.parentPosition.positionId=?",positionId)
         			.sql(" and position.positionId!=?",positionId).end();
		 List list = HibernateTemplateEx.getInstance().findByHQL(sql);
			for(Iterator it = list.iterator();it.hasNext();){
				Object[] object = (Object[])it.next();
				sonList.add(object[0].toString());
			}
		 return sonList;
	 }
	 public static void buildTree(Node node) {
	    	List<String> sonList=getSonList(node.getId());
	    	if(sonList==null||sonList.size()==0) {
	    		node.setSonList(null);
	    		return;
	    	}
	    	for(Iterator<String> it=sonList.iterator();it.hasNext();) {
	    		String n=it.next();
	    		Node son=new Node();
	    		son.setId(n);
	    		son.setParent(node);
	    		node.getSonList().add(son);
	    		buildTree(son);
	    	}
	    }
	    
	   
		/*public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}*/

		public Node getRoot() {
			return root;
		}

		public void setRoot(Node root) {
			this.root = root;
		}
}
