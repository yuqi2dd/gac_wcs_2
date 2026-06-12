<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${agentPhone[thisObj.dsMeta.pkField]}" />"; 
 	
</script>
<table class="dataTable table-border">
   <tbody>

      <tr>
		<td class="tdTitle" style="width:220px;"><fmt:message key="AgentPhone.phoneNo"/></td>
		<td>
			<c:out value="${agentPhone.phoneNo}"/>
		</td>

	 <tr>
		<td class="tdTitle"><fmt:message key="isValid"/></td>
		<td >
			<c:out value="${agentPhone.isValid}"/>
		</td>
		
	</tr>
	 
   </tbody>
</table>
<div class="form-actions">
   <button type="button" onclick="window.location.href='agentphoneupdate.jsp?objectName=AgentPhone&objectEvent=PreUpdate&sapId=<c:out value="${agentPhone.sapId}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Edit"/></button>
    <button type="button" onclick="window.location.href='agentPhonelists.jsp?objectName=AgentPhone&objectEvent=ViewList'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Back"/></button>                            
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>