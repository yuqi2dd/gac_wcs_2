<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
	
 	function submitForm(){
 		
 		var rules = {
 				  formName:'form1',
 				  contentTemplateId:{minLength: 8,maxLength:8,type:"id"},
 				  contentTemplateName:{minLength:1,maxLength: 30,type:"string"},
 				  contentTemplateDocument:{minLength:1,maxLength:40,type:"string"}
			  };
		validateForm(rules,"workbench.entities.generated.ContentTemplate","contentTemplateId");
 	}
 	
</script>

<form name="form1" id="form1" action="scriptsview.jsp?objectName=Scripts&objectEvent=Add" method="post">

<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field">
      <tr>
		<td class="tdTitle"><c:out value="${field.showName}" /></td>
		<td>
			<c:choose>  
	    		<c:when test="${field.name == 'contentType'}">
	   			<div class="smsEdit">
	   				<select style="width:160px" id="contentType" name="contentType" size=1 class="select">
	   					<option value="1004"><fmt:message key="1004"/></option>
	   				</select>
				</div>		
	    		</c:when>
	    		<c:otherwise>
				<span class="text-muted">
					<%@ include file="/base/std/field_inputor.inc" %>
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