<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>

<form name="form1" action="attachmenttypeview.jsp?objectName=AttachmentType&objectEvent=Add" method="post">

<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field">
      <tr>
		<td class="tdTitle"><c:out value="${field.showName}" /></td>
		<td>
			<span class="text-muted">
			<%@ include file="/base/std/field_inputor.inc" %>
			</span>
		</td>
	  </tr>
	</c:forEach>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitForm()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='attachmenttypelist.jsp?objectName=AttachmentType&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>
<script>
function submitForm(){
 		
 		var typeId = $("input[name='typId']").val();
 		if(typeId ==  ''){
 			alert('<fmt:message key="Attachment.Type.Id"/><fmt:message key="NotNull"/>');
 			return;
 		}
 		if(typeId.match(/[\x01-\xFF]*/) == false){
 			alert('<fmt:message key="Attachment.Type.Id"/><fmt:message key="OnlyLetterOrDigit"/>');
 			return;
 		}
 		form1.submit();
 	}
</script>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>