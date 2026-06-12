<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
%>
 
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/prototype.js"></script>
<script language="JavaScript" src="<%=basePath%>base/js/inputType.js"></script>
<script language="JavaScript" src="<%=basePath%>base/js/encode.js"></script>
<script language="JavaScript" src="<%=basePath%>base/js/showOrHide.js"></script>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>

<script src="<%=basePath%>base/js/cal.js" ></script>
<script src="<%=basePath%>base/js/select.js" ></script>

<script language="javascript">
function submitform()
{

     
     if( Validator.Validate(form1,2))
             form1.submit();
     
       
}
var allOps=new Array();
var n_index=0;
var templateItems=new Array();
function changeTypeTo(contentTypeObj,ctObjId){
 var contentTypeId=js.select.getSelectItemValue(contentTypeObj);
 //contentTypeId=contentTypeObj.selectedIndex;
 var ctObj=_get_select(ctObjId);
 js.select.removeAll(ctObjId);
 
 for(var i=0;i<allOps.length;i++){
   if(allOps[i][0]==contentTypeId)
       _select_add(ctObj,allOps[i][1],allOps[i][2]);
 }
 
}
 

function addOps(contentTypeId,contentTemplateId,contentTemplateName){
  var temp=new Array(3);
  temp[0]=contentTypeId;
  temp[1]=contentTemplateId;
  temp[2]=contentTemplateName;

  allOps[n_index++]=temp;
}
function init(){
var contentTypeObj=_get_select("contentTypeId");
changeTypeTo(contentTypeObj,"contentTemplateId");
}
</script>

<form name="form1" action="tmptasktypeauthview.jsp?objectName=TmpTaskTypeAuth&objectEvent=AddTMP" method="post">

<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field">
   		
       		<tr class="tableContent">
				<td width="20%" class="tabletitle1 "><c:out value="${field.showName}"/></td>
				<td>	
				  <c:choose>
				   <c:when test="${field.name=='contentTemplateId'}">
				  <select style="width:160px" id="<c:out value="${field.name}"/>" name="<c:out value="${field.name}"/>" size=1>
				   <c:set var="list" value="${field.enumDataList}"/>
				   <c:forEach items="${list}" var="codelist">
						<option value="<c:out value="${codelist['id']}"/>"
						   <c:if test="${not empty field.idField}">
						      <c:set var="_id" value="${record[fieldname][field.idField]}" />
						   </c:if>
						   <c:if test="${empty field.idField}">
						   	  <c:set var="_id" value="${record[fieldname]}" />
						   </c:if>
						   
						    <c:if test="${_id == codelist['id']}">selected</c:if>>
						<c:out value="${codelist['value']}"/></option>
						<script language="javascript">
						addOps('<c:out value="${codelist.content_type_id}"/>','<c:out value="${codelist.id}"/>','<c:out value="${codelist.value}"/>');
						</script>
			</c:forEach>
		 </select>
				   </c:when>
   		          
					<c:when test="${field.name=='contentTypeId'}">
				   <select style="width:160px" id="<c:out value="${field.name}"/>" onchange="changeTypeTo(this,'contentTemplateId')" name="<c:out value="${field.name}"/>" size=1>
		 
		   <c:set var="list" value="${field.enumDataList}"/>
		   <c:forEach items="${list}" var="codelist">
						<option value="<c:out value="${codelist['id']}"/>"
						   <c:if test="${not empty field.idField}">
						      <c:set var="_id" value="${record[fieldname][field.idField]}" />
						   </c:if>
						   <c:if test="${empty field.idField}">
						   	  <c:set var="_id" value="${record[fieldname]}" />
						   </c:if>
						   
						    <c:if test="${_id == codelist['id']}">selected</c:if>>
						<c:out value="${codelist['value']}"/></option>
			</c:forEach>
		 </select>
					</c:when>
					<c:otherwise>
					<%@ include file="/base/std/field_inputor.inc" %>
					</c:otherwise>
				  </c:choose>
				</td>
			</tr>
			
			
			
		
		</c:forEach>
		
		<input type="hidden" name="metaName" id="metaName" value="<c:out value="${thisObj.dsMeta.name}"/>">
   </tbody>
</table>
<script language="javascript">
	init();
</script>
<div class="form-actions nobg fluid">
   <button type="submit" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='tmptasktypeauthlist.jsp?objectName=TmpTaskTypeAuth&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>