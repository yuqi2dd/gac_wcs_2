<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="User1"/>";
</script>

<table class="dataTable table-border">
   <tbody>

      <tr>
		<td class="tdTitle" width="10%"><fmt:message key="UserID"/></td>
		<td width="40%">
			<c:out value="${user.userId}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="pwdDteE"/></td>
		<td>
			<c:out value="${user.pwdDteE}"/>
		</td>
	</tr>
   </tbody>
</table>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>