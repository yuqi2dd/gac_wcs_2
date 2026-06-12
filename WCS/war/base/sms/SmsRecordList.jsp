<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 	var TABLE_NAME = "<fmt:message key="${thisObj.dsMeta.showName}" />";
</script>
<script>
	jQuery(function(){
		
})

function reflush(){
		
		alert("Ë¢ÐÂ");
	}
	

function openWin(name,url){
	parent.showDialog(window,600,300,name,url);
}

</script>

<form name="form1" action="SmsRecordList.jsp?objectName=SMSRecord&objectEvent=Query" method="post">
<table>
	<tr>
		<td><fmt:message key="contractNo"/></td><td><input type="text" name="contractNo" id="contractNo" value="<c:out value="${param.contractNo}"/>"></td>
		<td><fmt:message key="bpFullname"/></td><td><input type="text" name="bpFullname" id="bpFullname" value="<c:out value="${param.bpFullname}"/>"></td>
		<td><fmt:message key="phoneNo"/></td><td><input type="text" name="phoneNo" id="phoneNo" value="<c:out value="${param.phoneNo}"/>"></td>
	   	<td>&nbsp;<input type="submit" value="<fmt:message key="Search"/>"></td>
	</tr>
</table>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
	    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	    <c:forEach var="_hdr" items="${_fields}">
			<th><c:out value="${_hdr.showName}" /></th>
		</c:forEach>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<c:forEach var="_hdr" items="${_fields}">
			<td NOWRAP="true">
				<c:out value="${_row[_hdr.name]}" />
			</td>
		</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
	    
<%@ include file="/basepage/module/datalist_footer.jsp" %>

