<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script language="javascript">

</script>
<BR>
<table class="dataTable table-striped table-hover table-border">
		<tbody>
		<tr>
			<td align="center">
				<c:out value="${errStr}"/>
			</td>
			<td><a href="<%=basePath %>base/infoRepair/importOutRepair.jsp?objectName=ImportOutRepair&objectEvent=PreImportRepair"><fmt:message key='Back'/></a></button></td>
		</tr>
	</tbody>
	</table>
<!-- --------------------------------Operation Button------------------------------------------------ -->

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>