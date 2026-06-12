package workbench.functions.content.services;

import workbench.core.db.SQL;
/**
 * 
 * @author cn01350
 * content.hbm.xml--->TM_content,TM_content_entity
 * contentType.hbm.xml---> TM_Content_type
 * contentTemplate.hbm.xml--->TM_content_template
 */
public class ContentTemplateQuery {
    /**
     * get content template list by contentTypeId
     * @param contentTypeId
     * @return SQL
     */ 
	public static SQL getTemplatesByContentType(String contentTypeId) {
		return SQL.begin()
				.sql(" select content_template_id as contentTemplateId, content_template_name as contentTemplateName, content_template_document as document from tm_content_template where content_type_id =?",contentTypeId)
				.end();
	}
	public static SQL getTemplateIdAndNameByContentType(String contentTypeId) {
		return SQL.begin()
				.sql(" select content_template_id as contentTemplateId, content_template_name as contentTemplateName from tm_content_template where content_type_id =?",contentTypeId)
				.end();
	}
	
	public static SQL getTemplatesByRoleId(String contentTypeId, String roleId) {
		return SQL.begin()
				.sql("select content_template_id as contentTemplateId, content_template_name as contentTemplateName FROM TM_CONTENT_TEMPLATE WHERE CONTENT_TEMPLATE_ID IN (SELECT TEMPLATE_ID FROM TMP_ROLE_AUTH WHERE ROLE_ID = (SELECT ROLE_ID FROM SM_ROLE_POSITION WHERE POSITION_ID=?)) AND CONTENT_TYPE_ID = ?",roleId,contentTypeId)
				.end();
	}
	
	public static SQL getTemplatesByTaskType(String contentTypeId, String taskTypeId) {
		return SQL.begin()
				.sql("select content_template_id as contentTemplateId, content_template_name as contentTemplateName FROM TM_CONTENT_TEMPLATE WHERE CONTENT_TEMPLATE_ID IN 	(SELECT TEMPLATE_ID FROM TMP_TASK_AUTH 	WHERE TASK_CATEGORY_ID = (SELECT TASK_CATEGORY_ID FROM TH_TASK_CATEGORY WHERE TASK_CATEGORY_ID=?)) AND CONTENT_TYPE_ID = ? AND DISABLE_FLAG='N'",taskTypeId,contentTypeId)
				.end();
	}
	
	/**
	 * get contenttemplate's document by contentttemplate id
	 * @param templateId template id
	 * @return SQL
	 */
	public static SQL getDocumentByTemplateId(String templateId){
		return SQL.begin()
			.sql("select content_template_document from tm_content_template where content_template_id =?",templateId)
			.end();
	}
	/**
	 *  get content's Document By entityID and entityType
	 * @param entityID TM_Content_Entity.entity_id
	 * @param entityType TM_Content_Entity.entity_type
	 * @return SQL
	 */
	public static SQL getDocByEntityID_EntityType(String entityID,String entityType){
		return SQL.begin()
			.sql("select c.id,c.name,c.document from Content c where c.entityID = ?",entityID).sql(" and c.entityType = ?",entityType)
			.end();
	}
}
