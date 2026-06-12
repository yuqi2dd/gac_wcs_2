/*
 * Created on 2005¦~10¤ë8¤é
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package workbench.functions.common.services;

import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Map.Entry;

import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.dom4j.io.OutputFormat;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;

import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;
import workbench.functions.common.Perspective;


/**
 * @author Mathew Lee
 * 
 * TODO To change the template for this generated type comment go to Window -
 * Preferences - Java - Code Style - Code Templates
 */
public class PerspectiveService  
{

	private String perspectiveFileSuffix = ".xml";

	private SAXReader saxReader = new SAXReader();

	private File perspectiveRepository = null;
	
	private static String userPath = System.getProperty("user.dir");
	private static final String appName = "workbench";
	
	private static String rootPath = getRootPath();
	
	public static String getPath(){
		return rootPath;
	}
	
	public static void setRootPath(String path){
		Debug.check(path);
		rootPath = path;
	}


	/**
	 * @param perspectiveRepositoryPath
	 *            The perspectiveRepositoryPath to set.
	 */
	public void setPerspectiveRepositoryPath(String perspectiveRepositoryPath)
	{
		perspectiveRepositoryPath = rootPath + perspectiveRepositoryPath;
		perspectiveRepository = new File(perspectiveRepositoryPath);
		perspectiveRepository.getAbsolutePath();
		
	}
	
	private static String getRootPath()
	{
		if (userPath.indexOf("Tomcat") > 0)
			return getRootPathForTomcat();
		else
			return getRootPathForWeblogic();
		//return getRootPathForWeblogic();
	}
	private static String getRootPathForWeblogic()
	{
		String res = "/"+PerspectiveService.class.getName().replace('.','/')+".class";
		URL url = PerspectiveService.class.getResource(res);
		
		String urlStr = url.toString();

		String s = urlStr.toString();
		return s.substring(5, s.indexOf("WEB-INF")-1);
	}
	
	
	private static String getRootPathForTomcat() 
	{	
		File f = new File(userPath);
		userPath = f.getParent();
		f = new File(userPath);
		
		String temp = userPath;
		String temp2 = userPath;
		
		File[] fList = f.listFiles();
			
		for (int i=0; i<fList.length; i++)
		{
			File file = fList[i];
			if (file.isDirectory())
			{
				temp = userPath + "\\" + file.getName();
				
				File f2 = new File(temp);
				File[] fList2 = f2.listFiles();

				for (int j=0; j<fList2.length; j++)
				{
					File file2 = fList2[j];
					if (file2.isDirectory())
					{
						temp2 = temp + "\\" + file2.getName();
						if (file2.getName().equalsIgnoreCase(appName)){
							userPath = temp2;
							return userPath;
						}		
					}
				}		
			}
		}
		return userPath;
	}
		
	/**
	 * @return Returns the perspectiveFileSuffix.
	 */
	public String getPerspectiveFileSuffix()
	{
		return perspectiveFileSuffix;
	}

	/**
	 * @param perspectiveFileSuffix
	 *            The perspectiveFileSuffix to set.
	 */
	public void setPerspectiveFileSuffix(String perspectiveFileSuffix)
	{
		this.perspectiveFileSuffix = perspectiveFileSuffix;
	}

	private Hashtable readPerspectiveFile(String filename) throws Exception
	{
		Properties perspectiveProperties = new Properties();
		Document document = saxReader.read(filename);
		Element root = document.getRootElement();
		perspectiveProperties.put("CLASSNAME", "Perspective");
		List tempList = root.element("Entities").elements();
		loadStringArrayFromElement(root, "SearchTemplates");
		loadStringFromElement(root, "Name");
		return perspectiveProperties;
	}

	private String[] loadStringArrayFromElement(Element root, String tagName)
	{
		List tempList = root.element(tagName).elements();
		String[] temp = new String[tempList.size()];
		for (int i = 0; i < temp.length; i++)
		{
			temp[i] = ((Element) tempList.get(i)).getText();
			System.out.println(temp[i]);
		}
		return temp;
	}

	private String loadStringFromElement(Element root, String tagName)
	{
		String temp = root.element(tagName).getText();
		System.out.println(temp);
		return temp;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#add(workbench.core.runtime.perspective.Perspective)
	 */
	public void add(Perspective perspective)
	{

		// save perspective as a xml file
		File f = new File(perspectiveRepository, perspective.getId() + perspectiveFileSuffix);
		System.out.println(f.getAbsolutePath());
		if (f.exists())
			throw Exceptions.code("Perspective with the same id already exits!");

		try
		{
			Document doc = DocumentHelper.createDocument();
			Element root = doc.addElement("Perpective");
			Element entitiesElement = root.addElement("Entities");
			addStringArrayToElement(entitiesElement, "EntityName", perspective.getEntities());

			Element treeElement = root.addElement("TreeStructure");
			addStringArrayToElement(treeElement, "Parameter", perspective.getTreeStructure());

			Element ordersElement = root.addElement("DefaultOrders");
			addStringArrayToElement(ordersElement, "Order", perspective.getDefaultOrder());

			Element columnsElement = root.addElement("Columns");
			addStringArrayToElement(columnsElement, "Column", perspective.getColumns());

			Element searchElement = root.addElement("SearchTemplates");
			addStringArrayToElement(searchElement, "SearchTemplate", perspective
					.getSearchTemplates());
       
			Element contentViewPagesElement = root.addElement("ContentViewPages");
			Set s = perspective.getContentBeanPages().entrySet();
			Iterator it = s.iterator();
			while (it.hasNext())
			{
				Map.Entry entry = (Entry) it.next();
				contentViewPagesElement.addElement("ContentViewPage").addAttribute("name",
						(String) entry.getKey()).addText((String) entry.getValue());
			}

			Element restrictedPropertiesElement = root.addElement("RestrictedProperties");
			addStringArrayToElement(restrictedPropertiesElement, "Property", perspective
					.getRestrictedProperties());

			root.addElement("ItemsPerPage")
					.addText(Integer.toString(perspective.getItemsPerPage()));
			root.addElement("MaxResults").addText(Integer.toString(perspective.getMaxResults()));

			root.addElement("ListBeanPage").addText(perspective.getListBeanPage());
			root.addElement("TreeBeanPage").addText(perspective.getTreeBeanPage());
			root.addElement("SearchTemplatesPage").addText(perspective.getSearchTemplatesPage());
			root.addElement("PerspectivePage").addText(perspective.getPerspectivePage());
			root.addElement("LayoutType").addText(perspective.getLayoutType());

			root.addElement("DefaultListBeanCriteria").addText(
					perspective.getDefaultListBeanCriteria());
			root.addElement("DefaultContentBeanId").addText(perspective.getDefaultContentBeanId());
			root.addElement("DefaultContentBeanClassName").addText(
					perspective.getDefaultContentBeanClassName());

			OutputFormat format = OutputFormat.createPrettyPrint();
			XMLWriter writer = new XMLWriter(new FileOutputStream(f), format);
			writer.write(doc);
		} catch (Exception e)
		{
			// TODO: handle exception
			throw Exceptions.code(e.getMessage());// TODO
		}
	}

	/**
	 * 
	 * @param e
	 * @param name
	 * @param ss
	 */
	private void addStringArrayToElement(Element e, String name, String[] ss)
	{
		for (int i = 0; i < ss.length; i++)
		{
			e.addElement(name).addText(ss[i]);
		}
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#get(workbench.core.runtime.perspective.Perspective,
	 *      java.lang.String)
	 */
	public void get(Perspective perspective, String id) 
	{

		File f = new File(perspectiveRepository, perspective.getId() + perspectiveFileSuffix);
		if (!f.exists())
			throw Exceptions.code("Perspective '" + f.getAbsolutePath()
					+ "' does not exist!");

		try
		{
			Document doc = new SAXReader().read(f);
			Element root = doc.getRootElement();

			perspective.setName(perspective.getId());

			Element entitiesElement = root.element("Entities");
			perspective.setEntities(getStringArrayFromElement(entitiesElement));

			Element treeElement = root.element("TreeStructure");
			perspective.setTreeStructure(getStringArrayFromElement(treeElement));

			Element orderElement = root.element("DefaultOrders");
			perspective.setDefaultOrder(getStringArrayFromElement(orderElement));

			Element columnElement = root.element("Columns");
			perspective.setColumns(getStringArrayFromElement(columnElement));

			Element searchElement = root.element("SearchTemplates");
			perspective.setSearchTemplates(getStringArrayFromElement(searchElement));
            
			perspective.setFieldMap(this.getHashMapFromElement(searchElement));
			Element contentElement = root.element("ContentViewPages");
			Properties properties = new Properties();
			List l = contentElement.elements();
			for (int i = 0; i < l.size(); i++)
			{
				Element e = (Element) l.get(i);
				String name = e.attributeValue("name");
				String value = e.getText();
				properties.put(name, value);
			}
			perspective.setContentBeanPages(properties);

			Element restrictedElement = root.element("RestrictedProperties");
			perspective.setRestrictedProperties(getStringArrayFromElement(restrictedElement));

			int itemsPerPage = Integer.parseInt(root.element("ItemsPerPage").getText());
			perspective.setItemsPerPage(itemsPerPage);

			int maxResults = Integer.parseInt(root.element("MaxResults").getText());
			perspective.setMaxResults(maxResults);

			String listBeanPage = root.elementTextTrim("ListBeanPage");
			String treeBeanPage = root.elementTextTrim("TreeBeanPage");
			String searchTemplatesPage = root.elementTextTrim("SearchTemplatesPage");
			String perspectivePage = root.elementTextTrim("PerspectivePage");
			String layoutType = root.elementTextTrim("LayoutType");

			String defaultListBeanCriteria = root.elementTextTrim("DefaultListBeanCriteria");
			String defaultContentBeanId = root.elementTextTrim("DefaultContentBeanId");
			String defaultContentBeanClassName = root.elementTextTrim("DefaultContentBeanClassName");
			
			perspective.setListBeanPage(listBeanPage);
			perspective.setTreeBeanPage(treeBeanPage);
			perspective.setSearchTemplatesPage(searchTemplatesPage);
			perspective.setPerspectivePage(perspectivePage);
			perspective.setLayoutType(layoutType);
			
			perspective.setDefaultListBeanCriteria(defaultListBeanCriteria);
			perspective.setDefaultContentBeanId(defaultContentBeanId);
			perspective.setDefaultContentBeanClassName(defaultContentBeanClassName);

		} catch (Exception e)
		{
			throw Exceptions.code(e.getMessage());
		}
	}

	private String[] getStringArrayFromElement(Element e)
	{
		String[] temp = null;
		List tempList = e.elements();
		int len=0;
		if(tempList!=null)
		    len=tempList.size();
		if(len==0)
			return null;
		temp = new String[tempList.size()];
		for (int i = 0; i < len; i++)
		{
			temp[i] = ((Element) tempList.get(i)).getText();
		}
		return temp;
	}
	private HashMap getHashMapFromElement(Element e)
	{
		
		
		HashMap map=new HashMap();
		String showName=null;
		String name=null;
		List tempList = e.elements();
	    int len=tempList.size();
		for (int i = 0; i < len; i++)
		{
			name = ((Element) tempList.get(i)).getText();
			showName=((Element) tempList.get(i)).attributeValue("showName");
		   if(showName==null||showName.length()==0)
				showName=name;
		  // System.out.println("name is:"+name+"  showName:"+showName);
			map.put(name,showName);
		}
		return map;
	}
	
	public void delete(Perspective perspective) 
	{
		// TODO Auto-generated method stub
		//logger.debug("deleting perspective " + perspective.getName());
		File f = new File(perspectiveRepository, perspective.getId() + perspectiveFileSuffix);
		if (!f.delete())
		{
			throw Exceptions.code("Perspective delete failed.");
		}

	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#initPerspective(workbench.core.runtime.perspective.Perspective)
	 */
	/*public void initPerspective(Perspective perspective) throws OperationExecutionException
	{
		if (perspective.getLayoutType().equalsIgnoreCase("fulllayout")
				|| perspective.getLayoutType().equalsIgnoreCase("treeContentlayout")
				|| perspective.getLayoutType().equalsIgnoreCase("workingdayfulllayout"))
		{

			String[] entities = perspective.getEntities();
			TreeBean treeBean = new TreeBean();
			if(entities!=null){
				for (int i = 0; i < entities.length; i++)
				{
					treeBean.addTreeStructure(getBusinessModelManager().getEntityDataMap(entities[i],
							perspective.getTreeStructure()));
				}
			}
			perspective.setTreeBean(treeBean);
		}
		if (perspective.getLayoutType().equalsIgnoreCase("listcontentlayout"))
		{
			try
			{
				SearchTemplate searchTemplate = (SearchTemplate) getBusinessModelManager()
						.getEntityInstance("SearchTemplate",
								perspective.getDefaultListBeanCriteria());
				SearchCriteria criteria = searchTemplate.getCriteria();
				ListBean listBean = createListBean(perspective, criteria);
				perspective.setListBean(listBean);
			} catch (Exception e)
			{
				// TODO: handle exception
				throw new OperationExecutionException("failed to get the specific searchTemplate");
			}
		}
	}
*/
	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#expandTreeNode(workbench.core.runtime.perspective.Perspective,
	 *      java.lang.String)
	 */
	public void expandTreeNode(Perspective perspective, String nodePath)
			
	{
		// TODO Auto-generated method stub

	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#selectTreeNode(workbench.core.runtime.perspective.Perspective,
	 *      java.lang.String)
	 */
	/*
	public void selectTreeNode(Perspective perspective, String nodeName, String nodeParent)
			throws OperationExecutionException
	{
		try
		{
			TreeBean treeBean = perspective.getTreeBean();
			Criterion criterion = treeBean.getCriterion(nodeName, nodeParent);
			SearchCriteria criteria = new SearchCriteria();
			criteria.setCriterion(criterion);
//			 sychronize criteria properties from the perspective.
			criteria.setEntities(perspective.getEntities());
			criteria.setMaxResults(perspective.getMaxResults());
			criteria.setOrderBy(perspective.getDefaultOrder());
			criteria.setResultProperties(perspective.getColumns());
			executeSearch(perspective, criteria);
		} catch (Exception exception)
		{
			throw new OperationExecutionException(exception.getMessage(), exception);
		}
	}
*/
	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#changeSearchTemplate(workbench.core.runtime.perspective.Perspective,
	 *      java.lang.String)
	 */
	/*
	public void changeSearchTemplate(Perspective perspective, String searchTemplateName)
			throws OperationExecutionException
	{
		try
		{
			SearchTemplate searchTemplate = (SearchTemplate) getBusinessModelManager()
					.getEntityInstance("SearchTemplate", searchTemplateName);
			// searchTemplate.get();
			SearchBean searchBean = new SearchBean(searchTemplate);
			perspective.setSearchBean(searchBean);
		} catch (Exception exception)
		{
			logger.error(exception.getMessage(), exception);
			throw new OperationExecutionException(exception.getMessage(), exception);
		}
	}
    */
	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#executeSearch(workbench.core.runtime.perspective.Perspective,
	 *      workbench.core.runtime.businessmodel.SearchCriteria)
	 */
	/*
	public void executeSearch(Perspective perspective, SearchCriteria criteria)
			throws OperationExecutionException
	{
		perspective.setListBean(createListBean(perspective, criteria));
	}*/

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#nextListPage(workbench.core.runtime.perspective.Perspective)
	 */
	public void nextListPage(Perspective perspective)
	{
		if (perspective.getListBean() == null)
			throw Exceptions.code("Listbean not set in perspective '"
					+ perspective.getName() + "'");

		perspective.getListBean().nextPage();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#previousListPage(workbench.core.runtime.perspective.Perspective)
	 */
	public void previousListPage(Perspective perspective)
	{
		if (perspective.getListBean() == null)
			throw Exceptions.code("Listbean not set in perspective '"
					+ perspective.getName() + "'");

		perspective.getListBean().previousPage();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#gotoListPage(workbench.core.runtime.perspective.Perspective,
	 *      int)
	 */
	public void gotoListPage(Perspective perspective, int pageNumber)
			
	{
		if (perspective.getListBean() == null)
			throw Exceptions.code("Listbean not set in perspective '"
					+ perspective.getName() + "'");

		perspective.getListBean().setCurrentPage(pageNumber);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#openListItem(workbench.core.runtime.perspective.Perspective,
	 *      java.lang.String, java.lang.String)
	 */
	/*
	public void openListItem(Perspective perspective, String entityClassName,
			String entityInstanceID) throws OperationExecutionException
	{
		perspective
				.setContentBean(createContentBean(perspective, entityClassName, entityInstanceID));
	}

	public void newItem(Perspective perspective, String entityClassName)
			throws OperationExecutionException
	{
		// TODO will be changed by Mathew with ContentBean
		perspective.setContentBean(createNewContentBean(perspective, entityClassName));
	}*/

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#toggleSelectListItem(workbench.core.runtime.perspective.Perspective,
	 *      java.lang.String, java.lang.String)
	 */
	public void toggleSelectListItem(Perspective perspective, String entityClassName,
			String entityInstanceID)
	{
		// TODO Auto-generated method stub

		Hashtable selectedItems = perspective.getListBean().getSelectedItems();// TODO
		// should
		// get
		// from
		// listbean
		List idList = new ArrayList();
		if (selectedItems.containsKey(entityClassName))
		{
			idList = (List) selectedItems.get(entityClassName);
		}
		idList.add(entityInstanceID);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#performContentAction(workbench.core.runtime.perspective.Perspective,
	 *      java.lang.String, java.lang.Class[], java.lang.Object[])
	 */
	/*
	public void performContentAction(Perspective perspective, ContentBean contentBean,
			String operationName, Object[] parameterValue) throws OperationExecutionException
	{

		Entity entity = contentBean.getEntity();
		if (contentBean.getOperations().containsKey(operationName))
		{
			Class[] parameterTypes = (Class[]) ((Hashtable) contentBean.getOperations().get(
					operationName)).get("parameterTypes");
			getBusinessModelManager().performEntityOperation(entity, operationName, parameterTypes,
					parameterValue);
		} else if (operationName.equals("set") || operationName.equals("add")
				|| operationName.equals("delete"))
		{
			getBusinessModelManager().performEntityOperation(entity, operationName, null, null);
		} else
		{
			throw new OperationExecutionException("Operation '" + operationName
					+ "' not defined in class '" + contentBean.getEntityName() + "'");
		}
        
        //refresh ContentBean with modified entity.
        contentBean.setEntity(entity);
        contentBean.activateRelations();
	}
*/
	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.perspective.PerspectiveInterface#bulkPerformContentAction(workbench.core.runtime.perspective.Perspective,
	 *      java.lang.String, java.lang.Class[], java.lang.Object[])
	 */
	/*public void bulkPerformContentAction(Perspective perspective, String operationName,
			Object[] parameterValue) throws OperationExecutionException
	{
		// TODO Auto-generated method stub
		String entityClassName = perspective.getContentBean().getEntityName();
		Class[] parameterTypes = null;
		if (perspective.getContentBean().getOperations().containsKey(operationName))
		{
			parameterTypes = (Class[]) ((Hashtable) perspective.getContentBean().getOperations()
					.get(operationName)).get("parameterTypes");
		} else
		{
			throw new OperationExecutionException("Operation '" + operationName
					+ "' not defined in class '" + perspective.getContentBean().getEntityName()
					+ "'");
		}

		Hashtable selectedItems = new Hashtable();// TODO
		String[] entityInstanceIDs = (String[]) ((List) selectedItems.get(entityClassName))
				.toArray();
		getBusinessModelManager().performEntityOperations(entityClassName, entityInstanceIDs,
				operationName, parameterTypes, parameterValue);
	}
*/
	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.businessmodel.EntityInterface#find(workbench.core.runtime.businessmodel.SearchCriteria)
	 */
	/*
	public List find(String entityClassName, SearchCriteria criteria)
			throws OperationExecutionException
	{
		// TODO partly and simply implemented by taorong, but no deal with
		// String arrays.

		List perspectiveList = new ArrayList();
		File[] files = perspectiveRepository.listFiles();

		String[] row = null;
		String[] returnFields = criteria.getResultProperties();
		Properties perspectiveProperties = null;
		Perspective perspective = null;
		try
		{
			for (int i = 0; i < files.length; i++)
			{

				String id = files[i].getName();

				perspectiveProperties.put("id", id);
				perspectiveProperties.put("CLASSNAME", "Perspective");
				perspectiveProperties.put("name", id);

				perspective = (Perspective) getBusinessModelManager().getEntityInstance(
						"Perspective", id);

				perspectiveProperties.put("itemsPerPage", Integer.toString(perspective
						.getItemsPerPage()));
				perspectiveProperties.put("maxResults", Integer.toString(perspective
						.getMaxResults()));
				perspectiveProperties.put("perspectivePage", perspective.getPerspectivePage());
				perspectiveProperties.put("searchTemplatesPage", perspective
						.getSearchTemplatesPage());
				perspectiveProperties.put("treeBeanPage", perspective.getTreeBeanPage());
				perspectiveProperties.put("listBeanPage", perspective.getListBeanPage());
				perspectiveProperties.put("layoutType", perspective.getLayoutType());

				row = new String[returnFields.length];
				for (int j = 0; j < returnFields.length; j++)
				{
					row[j] = perspectiveProperties.getProperty(returnFields[j]);
				}

				if (criteria.evaluate(perspectiveProperties))
				{
					perspectiveList.add(row);
				}
			}
			return perspectiveList;
		} catch (Exception e)
		{
			logger.warn("invalid criterion");
			throw new OperationExecutionException(e.getMessage(), e);
		}
	}
*/
	/*
	 * (non-Javadoc)
	 * 
	 * @see workbench.core.runtime.businessmodel.EntityInterface#datamap(workbench.core.runtime.businessmodel.TreeStructure)
	 */
	/*
	public TreeStructure datamap(String entityClassName, String[] parameters)
			throws OperationExecutionException
	{
		// TODO Auto-generated method stub

		return null;
	}
*//*
	public ContentBean createNewContentBean(Perspective perspective, String entityClassName)
			throws OperationExecutionException
	{
		// TODO will be changed by Mathew with ContentBean
		try
		{
			Entity entity = getBusinessModelManager().createEntityInstance(entityClassName);
			ContentBean contentBean = new ContentBean(entity,
					perspective.getRestrictedProperties(), null, true);
			return contentBean;
		} catch (Exception exception)
		{
			logger.error(exception.getMessage(), exception);
			throw new OperationExecutionException(exception);
		}
	}

	public ContentBean createContentBean(Perspective perspective, String entityClassName,
			String entityInstanceID) throws OperationExecutionException
	{
		try
		{
			Entity entity = getBusinessModelManager().getEntityInstance(entityClassName,
					entityInstanceID);
			// entity.get();
			ContentBean contentBean = new ContentBean(entity,
					perspective.getRestrictedProperties(), null, true);//modified by taorong
			return contentBean;
		} catch (Exception exception)
		{
			logger.error(exception.getMessage(), exception);
			throw new OperationExecutionException(exception);
		}
	}*/
/*
	public SearchBean createSearchBeanByEntityClassName(Perspective perspective,
			String entityClassName) throws OperationExecutionException
	{
		ContentBean contentBean = createNewContentBean(perspective, entityClassName);
		Criterion criterion = contentBean.createContentCriterion();
        String[] entities = { entityClassName };
        
        //Modified by Mathew for setting result columns and the order by field for search by class operation. 
        Set propertyKeys = contentBean.getProperties().keySet();
        propertyKeys.remove("id");
        String[] resultColumns = new String[propertyKeys.size()+2];
        resultColumns[0] = "id";
        resultColumns[1] = "CLASSNAME";
        
        for (int i = 2; i < resultColumns.length; i++)
        {
            resultColumns[i] = (String) propertyKeys.toArray()[i-2];
        }
        String[] orderBy = {"id"};
        
        SearchCriteria searchCriteria = new SearchCriteria();
		searchCriteria.setCriterion(criterion);
		searchCriteria.setEntities(entities);
		searchCriteria.setMaxResults(perspective.getMaxResults());
		searchCriteria.setOrderBy(orderBy);
		searchCriteria.setResultProperties(resultColumns);
		SearchBean searchBean = new SearchBean(searchCriteria);
		return searchBean;
	}
*/
	/*
	public ListBean createListBean(Perspective perspective, SearchCriteria criteria)
			throws OperationExecutionException
	{
		try
		{
			ListBean listBean = null;
            List listData = null;
			for (int i = 0; i < criteria.getEntities().length; i++)
			{
                listData = getBusinessModelManager().getEntityList(
                        criteria.getEntities()[i], criteria);
				if (listData != null)
                {
                    if (listBean == null)
                    {
    					listBean = new ListBean(listData, perspective.getItemsPerPage(),
    							false, perspective.getDefaultOrder());
                        listBean.setColumns(criteria.getResultProperties());
                    }
    				else
    					listBean.addListData(listData);
                }
			}
            //Modified by Mathew to use the result columns from criteria
            listBean.setColumns(criteria.getResultProperties());
			//listBean.setColumns(perspective.getColumns());
			listBean.setCurrentPage(1);
			return listBean;
		} catch (Exception exception)
		{
			throw new OperationExecutionException(exception.getMessage(), exception);
		}
	}
*/
	public Perspective get(String entityClassName, String id)
	{
		// TODO Auto-generated method stub


		File f = new File(perspectiveRepository, id + perspectiveFileSuffix);
		if (!f.exists())
			throw Exceptions.code("Perspective '" + f.getAbsolutePath()
					+ "' does not exist!");
		Perspective perspective = null;
		try
		{
			perspective = new Perspective(id);
			Document doc = new SAXReader().read(f);
			Element root = doc.getRootElement();

			perspective.setName(perspective.getId());

			Element entitiesElement = root.element("Entities");
			perspective.setEntities(getStringArrayFromElement(entitiesElement));

			Element treeElement = root.element("TreeStructure");
			if(treeElement!=null)
			perspective.setTreeStructure(getStringArrayFromElement(treeElement));

			Element orderElement = root.element("DefaultOrders");
			perspective.setDefaultOrder(getStringArrayFromElement(orderElement));

			Element columnElement = root.element("Columns");
			perspective.setColumns(getStringArrayFromElement(columnElement));

			Element searchElement = root.element("SearchTemplates");
			perspective.setSearchTemplates(getStringArrayFromElement(searchElement));
            perspective.setFieldMap(this.getHashMapFromElement(searchElement));
			
			Element contentElement = root.element("ContentViewPages");
			Properties properties = new Properties();
			List l = contentElement.elements();
			for (int i = 0; i < l.size(); i++)
			{
				Element e = (Element) l.get(i);
				String name = e.attributeValue("name");
				String value = e.getText();
				properties.put(name, value);
			}
			perspective.setContentBeanPages(properties);

			Element restrictedElement = root.element("RestrictedProperties");
			perspective.setRestrictedProperties(getStringArrayFromElement(restrictedElement));

			int itemsPerPage = Integer.parseInt(root.element("ItemsPerPage").getText());
			perspective.setItemsPerPage(itemsPerPage);

			int maxResults = Integer.parseInt(root.element("MaxResults").getText());
			perspective.setMaxResults(maxResults);

			String listBeanPage = root.elementTextTrim("ListBeanPage");
			String treeBeanPage = root.elementTextTrim("TreeBeanPage");
			String searchTemplatesPage = root.elementTextTrim("SearchTemplatesPage");
			String perspectivePage = root.elementTextTrim("PerspectivePage");
			String layoutType = root.elementTextTrim("LayoutType");

			String defaultListBeanCriteria = root.elementTextTrim("DefaultListBeanCriteria");
			String defaultContentBeanId = root.elementTextTrim("DefaultContentBeanId");
			String defaultContentBeanClassName = root.elementTextTrim("DefaultContentBeanClassName");
			
			perspective.setListBeanPage(listBeanPage);
			perspective.setTreeBeanPage(treeBeanPage);
			perspective.setSearchTemplatesPage(searchTemplatesPage);
			perspective.setPerspectivePage(perspectivePage);
			perspective.setLayoutType(layoutType);
			
			perspective.setDefaultListBeanCriteria(defaultListBeanCriteria);
			perspective.setDefaultContentBeanId(defaultContentBeanId);
			perspective.setDefaultContentBeanClassName(defaultContentBeanClassName);

		} catch (Exception e)
		{
			throw Exceptions.code(e.getMessage());
		}
		return perspective;
	}

}
