<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
	function submitForm(){
 		
 		var rules = {
 				  formName:'form1',
 				  contentTemplateName:{minLength:1,maxLength: 30,type:"string"},
 				  contentTemplateDocument:{minLength:1,maxLength:40,type:"string"}
			  };
		validateForm(rules,"","contentTemplateId");
 	}
</script>

<form name="form1" id="form1" action="scriptsview.jsp?objectName=Scripts&objectEvent=Update" method="post">
<input type="hidden" name="<c:out value='${thisObj.dsMeta.pkField}' />"
   value="<c:out value='${pkValue}' />" />
<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleUpdatableFields}" var="field">
      <tr>
		<td class="tdTitle"><c:out value="${field.showName}" /></td>
		<td>
		<c:choose>
    		<c:when test="${field.name == 'remark'}">
   			<div class="smsEdit">
				<textarea id="remark" name="remark" value="<c:out value="${record.remark}"/>" dataType="Require" maxLength="1000" style="width:98%" rows="8" require="true"><c:out value="${record.remark}"/></textarea><font color='red'>*</font>
			</div>		
    		</c:when>
    		<c:otherwise>
			<span class="text-muted">
				<%@ include file="/base/std/field_updator.inc" %>
			</span>
    		</c:otherwise>
    	</c:choose>
    	</td>
	  </tr>
	</c:forEach>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitForm()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='scriptslist.jsp?objectName=Scripts&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>