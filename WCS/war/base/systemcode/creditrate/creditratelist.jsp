<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key="CreditRate"/>";
</script>

<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th>
		      <a class="btn blue" href="creditratenew.jsp?objectName=CreditRate&objectEvent=PreAdd"><span class="fa-plus"></span>New</a>
		    </th>
	    	<th><fmt:message key="CreditYear"/></th>
			<th><fmt:message key="CreditRate"/></th>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="rate" items="${rateList}">
		<tr>
			<td>
			<a href="creditrateview.jsp?objectName=CreditRate&objectEvent=ViewDetail&configId=<c:out value="${rate.configId}"/>"><fmt:message key="View" /></a>
			|
			<a onclick="del();" href="creditratelist.jsp?objectName=CreditRate&objectEvent=Remove&configId=<c:out value="${rate.configId}"/>"><fmt:message key="delete" /></a>
			</td>
		
		
		<td><c:out value="${rate.creditYear}"/></td>
		<td><c:out value="${rate.creditRate}"/>%</td>
		
     
		</tr>
		 </c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>

