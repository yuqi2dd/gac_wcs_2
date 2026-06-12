<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>
 	var TABLE_NAME = "批量核销申请";
</script>
<BR>
<table class="dataTable table-striped table-hover table-border">
		<tbody>
			<c:if test="${type=='F'}">
			<c:forEach var="rs" items="${errorList}"  varStatus="vs">
				<tr>
					<td align="center"><c:out value="${rs.errorStr}"/></td>
				</tr>
			</c:forEach>
			</c:if>
		<%-- <tr><td><a href="<%=basePath %>base/infoRepair/importOutRepair.jsp?objectName=ImportOutRepair&objectEvent=PreImportRepair"><fmt:message key='Back'/></a></td>
		</tr> --%>
			<c:if test="${type=='S'}">
				<tr>
					<td align="center">所有合同已经成功发起核销申请！</td>
				</tr>
			</c:if>
			
		</tbody>
</table>
<!-- --------------------------------Operation Button------------------------------------------------ -->

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>