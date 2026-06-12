<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>

<form name="form1" action="orgview.jsp?objectName=Org&objectEvent=Add" method="post">

<table class="table table-striped">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.showForEditFields}" var="field">
      <tr>
		<td><c:out value="${field.showName}" /></td>
		<td>
			<span class="text-muted">
			<c:if test="${field.name=='parentOrgId' }">
			<input type="hidden" id="<c:out value="${field.name}"/>" name="<c:out value="${field.name}"/>" value="<c:out value="${parentOrg['orgId']}"/>"/>
				<c:out value="${parentOrg['orgId']}"/>
			</c:if>
			<c:if test="${field.name!='parentOrgId'}">
				<input type="text" id="<c:out value="${field.name}"/>" name="<c:out value="${field.name}"/>" value=""/>
			</c:if>
			</span>
		</td>
	  </tr>
	</c:forEach>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="submit" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='orgview.jsp?objectName=Org&objectEvent=ViewDetail&orgId=<c:out value='${parentOrg.orgId}' />'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>