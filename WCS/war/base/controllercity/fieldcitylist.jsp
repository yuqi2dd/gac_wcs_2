<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="controllerCity"/>:<c:out value="${city['NAME']}"/>";
 	$( 
  function() {
 	var t='<c:out value="${IS_CONTROLLER}"/>';
 	if(t=='Y'){
 		alert('<fmt:message key="existedPositionInCon"/>');
 	}else if(t=='N'){
 		alert('<fmt:message key="existedPositionInField"/>');
 	}
  }
 );
</script>

<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
			<th><fmt:message key="PositionId"/></th>
			<th><fmt:message key="PositionName"/></th>
			<th><fmt:message key="power"/></th>
			<th><a class="btn blue" href="fieldcitynew.jsp?objectName=FieldCity&objectEvent=PreAdd&cityCode=<c:out value="${cityCode}"/>&cityName=<c:out value="${cityName}"/>"><span class="fa-plus"></span>New</a></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="pos" items="${positionList}" varStatus="vt">
		<tr>
			<td><c:out value="${pos['POSID']}"/></td>
			<td><c:out value="${pos['POSNAME']}"/></td>
			<td><c:out value="${pos['POWER']}"/></td>
			<td>
			<a href="fieldcitylist.jsp?objectName=FieldCity&objectEvent=RemoveController&positionId=<c:out value="${pos['POSID']}"/>&cityCode=<c:out value="${cityCode}"/>"><fmt:message key="delete" /></a>
			<a href="fieldcityview.jsp?objectName=FieldCity&objectEvent=View&positionId=<c:out value="${pos['POSID']}"/>&cityCode=<c:out value="${cityCode}"/>"><fmt:message key="Edit" /></a>
			</td>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>