<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
 	
</script>
<div align="right"><a class="btn blue" href="phoneCategoryList.jsp?objectName=AgentPhone&objectEvent=PhoneCategoryList">>><fmt:message key="agentPhoneCategory" /></a></div>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th style="width: 120px">
		     <a class="btn blue" href="agentphonenew.jsp?objectName=AgentPhone&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    
		    </th>
	        <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	        <c:forEach var="_hdr" items="${_fields}">
			<th style="width: 120px"><c:out value="${_hdr.showName}" /></th>
		    </c:forEach>
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	
		<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt1">
		<tr>
			<td>
			<std:urlencode var="_pkValue" value="${_row[thisObj.dsMeta.pkField]}" />
			<a href="agentphoneviews.jsp?objectName=AgentPhone&objectEvent=ViewDetail&sapId=<c:out value="${_pkValue}"/>"><fmt:message key="View" /></a>
			|
			<a href="agentphoneupdate.jsp?objectName=AgentPhone&objectEvent=PreUpdate&sapId=<c:out value="${_pkValue}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del();"  href="agentPhonelists.jsp?objectName=AgentPhone&objectEvent=Remove&sapId=<c:out value="${_pkValue}"/>"><fmt:message key="delete" /></a>
			
			
			</td>
		
			<c:forEach var="_hdr" items="${_fields}">
			<td  style="word-break:break-all;word-wrap:break-word;" >
				<c:out value="${_row[_hdr.name]}" />
			</td>
		</c:forEach>
			
			</tr>
	</c:forEach>
	
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>