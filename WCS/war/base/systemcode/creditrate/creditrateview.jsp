<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="CreditRate"/>";
</script>

<table class="dataTable table-border">
   <tbody>

     <tr>
		<td class="tdTitle"><fmt:message key="CreditYear"/></td>
		<td>
			<c:out value="${creditRate.creditYear}"/>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"><fmt:message key="CreditRate"/></td>
		<td>
			<c:out value="${creditRate.creditRate}"/>%
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="modifyTime"/></td>
		<td>
			<c:out value="${creditRate.modifyTime}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="operateUserId"/></td>
		<td>
			<c:out value="${creditRate.operateUserId}"/>
		</td>
	</tr>
   </tbody>
</table>
<div class="form-actions">
   <button type="button" onclick="window.location.href='creditratelist.jsp?objectName=CreditRate&objectEvent=Query'" class="btn default">Back</button>                              
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>