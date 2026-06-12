<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

 	var TABLE_NAME = "<fmt:message key="AccountEventCode" />"; 
 	
</script>
<table class="dataTable table-border">
   <tbody>

      <tr>
		<td class="tdTitle" style="width:220px;"><fmt:message key="eventKey"/></td>
		<td>
			<c:out value="${accEventCode.eventKey}"/>
		</td>

	 <tr>
		<td class="tdTitle"><fmt:message key="mainEventType"/></td>
		<td >
			<c:out value="${accEventCode.mainEventType}"/>
		</td>
		
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="mainEventDec"/></td>
		<td >
			<c:out value="${accEventCode.mainEventDec}"/>
		</td>
		
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="subEventType"/></td>
		<td >
			<c:out value="${accEventCode.subEventType}"/>
		</td>
		
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="subEventDec"/></td>
		<td >
			<c:out value="${accEventCode.subEventDec}"/>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="amountCode"/></td>
		<td >
			<c:out value="${accEventCode.amountCode}"/>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="amountDec"/></td>
		<td >
			<c:out value="${accEventCode.amountDec}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="updateUserId"/></td>
		<td >
			<c:out value="${accEventCode.updateUserId}"/>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="updateDate"/></td>
		<td >
			<fmt:formatDate value="${accEventCode.updateDt}" pattern="yyyy-MM-dd" />
		</td>
	</tr>
   </tbody>
</table>
<div class="form-actions">
   <button type="button" onclick="window.location.href='accEventCodeupdate.jsp?objectName=AccountEventCode&objectEvent=PreUpdate&eventKey=<c:out value="${accEventCode.eventKey}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Edit"/></button>
    <button type="button" onclick="window.location.href='accEventCodelists.jsp?objectName=AccountEventCode&objectEvent=ViewList'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Back"/></button>                            
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>