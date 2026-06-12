<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="addOutsourceCity"/>:<c:out value="${city['NAME']}"/>";
</script>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key="PositionId"/></th>
			<th><fmt:message key="PositionName"/></th>
			<th><fmt:message key="powerOne"/></th>
			<th><fmt:message key="powerTwo"/></th>
			<th><fmt:message key="powerThr"/></th>
			<th><fmt:message key="powerFour"/></th>
			<th><fmt:message key="powerFive"/></th>
			<th><fmt:message key="powerSix"/></th>
			<th><fmt:message key="powerSeven"/></th>
			<th><fmt:message key="powerEight"/></th>
			<th><a class="btn blue" href="outsourcecitynew.jsp?objectName=OutsourceCity&objectEvent=PreAdd&cityCode=<c:out value="${cityCode}"/>&cityName=<c:out value="${cityName}"/>"><span class="fa-plus"></span>New</a></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="pos" items="${positionList}" varStatus="vt">
		<tr>
			<td><c:out value="${pos['POSID']}"/></td>
			<td><c:out value="${pos['POSNAME']}"/></td>
			<td><c:out value="${pos['ONE']}"/></td>
			<td><c:out value="${pos['TWO']}"/></td>
			<td><c:out value="${pos['THR']}"/></td>
			<td><c:out value="${pos['FOUR']}"/></td>
			<td><c:out value="${pos['FIVE']}"/></td>
			<td><c:out value="${pos['SIX']}"/></td>
			<td><c:out value="${pos['SEVEN']}"/></td>
			<td><c:out value="${pos['EIGHT']}"/></td>
			<td>
			<a href="list.jsp?objectName=OutsourceCity&objectEvent=Remove&positionId=<c:out value="${pos['POSID']}"/>&cityCode=<c:out value="${cityCode}"/>"><fmt:message key="delete" /></a>
			<a href="outsourcecityview.jsp?objectName=OutsourceCity&objectEvent=View&positionId=<c:out value="${pos['POSID']}"/>&cityCode=<c:out value="${cityCode}"/>"><fmt:message key="Edit" /></a>
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>