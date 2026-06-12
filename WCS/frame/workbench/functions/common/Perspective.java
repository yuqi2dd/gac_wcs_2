/*
 * Created on 2005¦~9¤ë29¤é
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.functions.common;


//import workbench.core.runtime.perspective.TreeBean;

import java.util.HashMap;
import java.util.Properties;


/**
 * @author Administrator
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class Perspective {
	protected String id="";
    protected String name = "";
    protected String[] entities = null;
    protected String[] restrictedProperties = null;
    protected String[] columns = null;
    protected String[] defaultOrder = null;
    protected int itemsPerPage = 0;
    protected int maxResults = 0;
    protected String[] searchTemplates = null;
    protected String[] treeStructure= null;
    protected String modelId=null;
    //protected ContentBean contentBean = null;
    protected ListBean listBean = null;
    protected TreeBean treeBean = null;
   
    
  

    protected String perspectivePage = "";
    protected String searchTemplatesPage = "";
    protected String treeBeanPage = "";
    protected String listBeanPage = "";
    protected Properties contentBeanPages = null;
    protected String layoutType = "";
    
    protected String defaultListBeanCriteria = "";
    protected String defaultContentBeanId="";
    protected String defaultContentBeanClassName="";
    
    protected String perspectiveType="";
    protected HashMap fieldMap=new HashMap();
    public String getPerspectiveType() {
		return perspectiveType;
	}
 public String getId(){
	 return this.id;
 }
 public void setId(String ID){
	 this.id=ID;
	 
 }
	public void setPerspectiveType(String perspectiveType) {
		this.perspectiveType = perspectiveType;
	}
     public HashMap getFieldMap() {
			return this.fieldMap;
		}

		public void setFieldMap(HashMap map) {
			this.fieldMap = map;
		}

	/**
     * @param key
     * @throws InvalidKeyException
     */
    public Perspective(String key)  {
        //super(key);
    	this.id=key;
    	this.name=key;
    }
    
    /**
     * @return Returns the columns.
     */
    public String[] getColumns() {
        return columns;
    }
    /**
     * @param columns The columns to set.
     */
    public void setColumns(String[] columns) {
        this.columns = columns;
    }
    /**
     * @return Returns the defaultOrder.
     */
    public String[] getDefaultOrder() {
        return defaultOrder;
    }
    /**
     * @param defaultOrder The defaultOrder to set.
     */
    public void setDefaultOrder(String[] defaultOrder) {
        this.defaultOrder = defaultOrder;
    }
    /**
     * @return Returns the contentViewPages.
     */
    public Properties getContentBeanPages() {
        return contentBeanPages;
    }
    /**
     * @param contentViewPages The contentViewPages to set.
     */
    public void setContentBeanPages(Properties contentBeanPages) {
        this.contentBeanPages = contentBeanPages;
    }
    /**
     * @return Returns the entities.
     */
    public String[] getEntities() {
        return entities;
    }
    /**
     * @param entities The entities to set.
     */
    public void setEntities(String[] entities) { 	
        this.entities = entities;
    }
    /**
     * @return Returns the listViewPage.
     */
    public String getListBeanPage() {
        return listBeanPage;
    }
    /**
     * @param listViewPage The listViewPage to set.
     */
    public void setListBeanPage(String listBeanPage) {
        this.listBeanPage = listBeanPage;
    }
    /**
     * @return Returns the name.
     */
    public String getName() {
        return name;
    }
    /**
     * @param name The name to set.
     */
    public void setName(String name) {
        this.name = name;
    }
    /**
     * @return Returns the restrictedProperties.
     */
    public String[] getRestrictedProperties() {
        return restrictedProperties;
    }
    /**
     * @param restrictedProperties The restrictedProperties to set.
     */
    public void setRestrictedProperties(String[] restrictedProperties) {
        this.restrictedProperties = restrictedProperties;
    }
    /**
     * @return Returns the searchTemplates.
     */
    public String[] getSearchTemplates() {
        return searchTemplates;
    }
    /**
     * @param searchTemplates The searchTemplates to set.
     */
    public void setSearchTemplates(String[] searchTemplates) {
        this.searchTemplates = searchTemplates;
    }
    /**
     * @return Returns the treeStructure.
     */
    public String[] getTreeStructure() {
        return treeStructure;
    }
    /**
     * @param treeStructure The treeStructure to set.
     */
    public void setTreeStructure(String[] treeStructure) {
        this.treeStructure = treeStructure;
    }
    /**
     * @return Returns the itemsPerPage.
     */
    public int getItemsPerPage() {
        return itemsPerPage;
    }
    /**
     * @param itemsPerPage The itemsPerPage to set.
     */
    public void setItemsPerPage(int itemsPerPage) {
        this.itemsPerPage = itemsPerPage;
    }
    /**
     * @return Returns the maxResults.
     */
    public int getMaxResults() {
        return maxResults;
    }
    /**
     * @param maxResults The maxResults to set.
     */
    public void setMaxResults(int maxResults) {
        this.maxResults = maxResults;
    }
    
    /**
     * @return Returns the perspectivePage.
     */
    public String getPerspectivePage() {
        return perspectivePage;
    }
    /**
     * @param perspectivePage The perspectivePage to set.
     */
    public void setPerspectivePage(String perspectivePage) {
        this.perspectivePage = perspectivePage;
    }
    /**
     * @return Returns the searchTemplatesPage.
     */
    public String getSearchTemplatesPage() {
        return searchTemplatesPage;
    }
    /**
     * @param searchTemplatesPage The searchTemplatesPage to set.
     */
    public void setSearchTemplatesPage(String searchTemplatesPage) {
        this.searchTemplatesPage = searchTemplatesPage;
    }
    
    /**
     * @return Returns the treeBeanPage.
     */
    public String getTreeBeanPage() {
        return treeBeanPage;
    }
    /**
     * @param treeBeanPage The treeBeanPage to set.
     */
    public void setTreeBeanPage(String treeBeanPage) {
        this.treeBeanPage = treeBeanPage;
    }
    /*
   public ContentBean getContentBean() {
        return contentBean;
    }
    public void setContentBean(ContentBean contentBean) {
        this.contentBean = contentBean;
    }*/
    public ListBean getListBean() {
        return listBean;
    }
    public void setListBean(ListBean listBean) {
        this.listBean = listBean;
    }
      public TreeBean getTreeBean() {
        return treeBean;
    }
    public void setTreeBean(TreeBean treeBean) {
        this.treeBean = treeBean;
    }
    
    public String getLayoutType() {
		return layoutType;
	}
	public void setLayoutType(String layoutType) {
		this.layoutType = layoutType;
	}
	
	public String getDefaultContentBeanClassName()
	{
		return defaultContentBeanClassName;
	}

	public void setDefaultContentBeanClassName(String defaultContentBeanClassName)
	{
		this.defaultContentBeanClassName = defaultContentBeanClassName;
	}

	public String getDefaultContentBeanId()
	{
		return defaultContentBeanId;
	}

	public void setDefaultContentBeanId(String defaultContentBeanId)
	{
		this.defaultContentBeanId = defaultContentBeanId;
	}

	public String getDefaultListBeanCriteria()
	{
		return defaultListBeanCriteria;
	}

	public void setDefaultListBeanCriteria(String defaultListBeanCriteria)
	{
		this.defaultListBeanCriteria = defaultListBeanCriteria;
	}
	public String getModelId() {
		return modelId;
	}
	public void setModelId(String modelId) {
		this.modelId = modelId;
	}
    
	
	/*
    
    public void initPerspective() throws OperationExecutionException
    {
        perspectiveInterface.initPerspective(this);
    }
    
    public void expandTreeNode(String nodePath) throws OperationExecutionException
    {
        perspectiveInterface.expandTreeNode(this, nodePath);
    }
    
    public void selectTreeNode(String nodeName, String nodeParent) throws OperationExecutionException
    {
        perspectiveInterface.selectTreeNode(this, nodeName, nodeParent);
    }
    
    public void changeSearchTemplate(String searchTemplateName) throws OperationExecutionException
    {
        perspectiveInterface.changeSearchTemplate(this, searchTemplateName);
    }
    
    public void executeSearch(SearchCriteria criteria) throws OperationExecutionException
    {
        perspectiveInterface.executeSearch(this, criteria);
    }
    
    public void nextListPage() throws OperationExecutionException
    {
        perspectiveInterface.nextListPage(this);
    }
    
    public void previousListPage() throws OperationExecutionException
    {
        perspectiveInterface.previousListPage(this);
    }
    
    public void gotoListPage(int pageNumber) throws OperationExecutionException
    {
        perspectiveInterface.gotoListPage(this, pageNumber);
    }
    
    public void newItem(String entityClassName) throws OperationExecutionException
    {
    	perspectiveInterface.newItem(this,entityClassName);
    }
    public void openListItem(String entityClassName, String entityInstanceID) throws OperationExecutionException
    {
        perspectiveInterface.openListItem(this, entityClassName, entityInstanceID);
    }
    
    public void toggleSelectListItem(String entityClassName, String entityInstanceID) throws OperationExecutionException
    {
        perspectiveInterface.toggleSelectListItem(this, entityClassName, entityInstanceID);
    }
    
    public void performContentAction(ContentBean contentBean, String operationName, Object[] parameterValue) throws OperationExecutionException
    {
        perspectiveInterface.performContentAction(this, contentBean, operationName, parameterValue);
    }
    
    public void bulkPerformContentAction(String operationName, Object[] parameterValue) throws OperationExecutionException
    {
        perspectiveInterface.bulkPerformContentAction(this, operationName, parameterValue);
    }    

    public ContentBean createNewContentBean(String entityClassName) throws OperationExecutionException
    {
        return perspectiveInterface.createNewContentBean(this, entityClassName);
    }
    
    public ContentBean createContentBean(String entityClassName, String entityInstanceID) throws OperationExecutionException
    {
        return perspectiveInterface.createContentBean(this, entityClassName, entityInstanceID);
    }
    
  
    
    public ListBean createListBean(SearchCriteria criteria) throws OperationExecutionException
    {
        return perspectiveInterface.createListBean(this, criteria);
    }*/
}
