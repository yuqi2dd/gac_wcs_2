package workbench.functions.content;

import workbench.core.web.DaoWebAction;

public class GenerateContentWebAction extends DaoWebAction {

 
/*
    public ActionForward execute(ActionMapping mapping, ActionForm form, HttpServletRequest request, HttpServletResponse response) throws Exception
    {
        try
        {
            //Static strings
            String _SessionEntity = "generateContent.entity";
            String _SessionContent = "generateContent.content";
            
            HttpSession session = request.getSession();
            List contentTemplates = null;
            Content content = null;
            Entity entity = null;
            
            //Obtain request parameters
            String operation = request.getParameter("operation");
            String type = request.getParameter("type");
            String templateName = request.getParameter("templateName");
            String entityClassName = request.getParameter("entityClassName");
            String entityId = request.getParameter("entityId");
            
            //Handle default values of request parameters
            if (operation == null)
                operation = "showTemplates";
            
            if (type == null)
                type = "";
            
            if (templateName == null)
                templateName = "";
            
            if (entityClassName == null || entityClassName.equals(""))
                return throwError("EntityClassName not specified.",mapping, request);
            
            if (entityId == null || entityId.equals(""))
                return throwError("Entity Instance Id not specified.",mapping, request);
            //End of hanlding default values of request parameters
            
            //Obtain Entity from entityClassName and entityId, supports caching in session
            if (session.getAttribute(_SessionEntity) == null)
            {
                entity = getPerspectiveManager().getBusinessModelManager().getEntityInstance(entityClassName, entityId);
                session.setAttribute(_SessionEntity, entity);
            }
            else
            {
                entity = (Entity) session.getAttribute(_SessionEntity);
                if (!entity.getClass().getName().endsWith(entityClassName) ||
                    !entity.getId().equals(entityId))
                {
                    entity = getPerspectiveManager().getBusinessModelManager().getEntityInstance(entityClassName, entityId);
                    session.setAttribute(_SessionEntity, entity);
                }
            }
            //End of obtaining Entity
            
            //Obtain a list of content templates 
            if (!type.equals(""))
                contentTemplates = showTemplates(type);
            //End of obtaining a list of content templates
            
            //Obtain content generated from template or cached in session
            if (operation.equalsIgnoreCase("selectTemplate") && !templateName.equals(""))
            {
                content = selectTemplate(templateName, entity, null);
                session.setAttribute(_SessionContent, content);
            }
            else
            {
                if (session.getAttribute(_SessionContent) == null)
                {
                    content = (Content) getPerspectiveManager().getBusinessModelManager().createEntityInstance("Content");
                    session.setAttribute(_SessionContent, content);
                }
                else
                {
                    content = (Content) session.getAttribute(_SessionContent);
                }
                //update content if not generated from template with the request parameters
                updateContent(content, request);
            }
            //End of obtaining content
            
            //Handle send or close operations
            if (operation.equalsIgnoreCase("send"))
            {
                sendContent(content, entity);
                session.removeAttribute(_SessionContent);
                session.removeAttribute(_SessionEntity);
                return mapping.findForward("close");
            }
            else if (operation.equalsIgnoreCase("attach"))
            {
                attachContent(content, entity);
                session.removeAttribute(_SessionContent);
                session.removeAttribute(_SessionEntity);
                return mapping.findForward("close");
            }
            //End of handling send or close operations
            
            request.setAttribute("entityPropertyMap", BeanUtils.describe(entity));
            request.setAttribute("operation", operation);
            request.setAttribute("type", type);
            request.setAttribute("templateName", templateName);
            request.setAttribute("entityClassName", entityClassName);
            request.setAttribute("entityId", entityId);
            request.setAttribute("contentTemplates", contentTemplates);
            request.setAttribute("contentPropertyMap", BeanUtils.describe(content));
            
            return mapping.findForward("success");
        }
        catch (Exception exception)
        {
            logger.error(exception.getMessage(), exception);
            return throwError(exception.getMessage(), mapping, request);
        }
    }
    
    protected List showTemplates(String type) throws EntityInstantiationException, OperationExecutionException
    {
        ContentType contentType = (ContentType) getPerspectiveManager().getBusinessModelManager().getEntityInstance("ContentType", type);
        return contentType.findContentTemplatesByContentType();
    }
    
    protected Content selectTemplate(String templateName, Entity entity, Map data) throws EntityInstantiationException, OperationExecutionException
    {
        ContentTemplate contentTemplate = (ContentTemplate) getPerspectiveManager().getBusinessModelManager().getEntityInstance("ContentTemplate", templateName);
        return contentTemplate.generate(entity, data);
    }
    
    protected void attachContent(Content content, Entity entity) throws OperationExecutionException
    {
        content.add();
    }
    
    protected void sendContent(Content content, Entity entity) throws OperationExecutionException
    {
        attachContent(content, entity);
        Hashtable context = new Hashtable();
        
        context.put("task", entity);
        
        //used temporary without task implementation
        context.put("toAddress", "hongipmat@gmail.com");
        context.put("phoneNumber", "98767106");

        
        getPerspectiveManager().getBusinessModelManager().performEntityOperation(content, "sendContentOperation", context);
    }
    
    protected void updateContent(Content content, HttpServletRequest request) throws IllegalAccessException, InvocationTargetException
    {
        try
        {
            BeanUtils.populate(content, request.getParameterMap());
        }
        catch (Exception exception){}
    }*/
}
