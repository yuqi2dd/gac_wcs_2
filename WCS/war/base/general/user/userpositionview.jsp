<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

 	var TABLE_NAME = "<c:out value="${userId}" /> <fmt:message key="Position"/>";
</script>
<c:set var="userId" value="${user.userId}" />

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			
			<th><fmt:message key="PositionId"/></th>
			<th><fmt:message key="PositionName"/></th>
			<th><fmt:message key="ParentPosition"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="positions" items="${user.positions}" varStatus="vt">
		<tr>
			
			<td>
				<c:out value="${positions.positionId}" />
			</td>
			<td>
				<c:out value="${positions.positionName}" />
			</td>
			<td>
				<c:out value="${positions.parentPosition.positionId}" />
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>
	<div class="form-actions">
   <%--<button type="button" onclick="window.location.href='userpositionupdate.jsp?objectName=User&objectEvent=PreSetMapping&userId=<c:out value="${userId}"/>'" class="btn <%=TABLE_COLOR%>"><fmt:message key="Update"/></button>
			--%>
	<button type="button" onclick="window.location.href='userviews.jsp?objectName=User&objectEvent=ViewDetail&userId=<c:out value="${user.userId}"/>'" class="btn default"><fmt:message key="Back"/></button>  
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>