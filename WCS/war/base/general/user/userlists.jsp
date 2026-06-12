<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>

 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />";
 	
</script>
<c:set var="orgId" value="${orgId}" />
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
		    <th>
		     <a class="btn blue" href="usernew.jsp?objectName=User&objectEvent=PreAdd&orgId=<c:out value="${orgId}"/>"><span class="fa-plus"></span>New</a>
		    
		    </th>
	    <th><fmt:message key="UserID"/></th>
			<th><fmt:message key="employeeNum"/></th>
			<th><fmt:message key="userNameCn"/></th>
			<th><fmt:message key="userNameEn"/></th>
			<th><fmt:message key="phoneNum"/></th>
			<!--  <th><fmt:message key="mlId"/></th>-->
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	
		<c:forEach var="user" items="${thisObj.pager.pageData}" varStatus="vt1">
		<tr>
			<td>
			<a href="userviews.jsp?objectName=User&objectEvent=ViewDetail&userId=<c:out value="${user.userId}"/>"><fmt:message key="View" /></a>
			|
			<a href="userupdates.jsp?objectName=User&objectEvent=PreUpdate&userId=<c:out value="${user.userId}"/>"><fmt:message key="Edit" /></a>
			|
			<a onclick="del();"  href="userlists.jsp?objectName=User&objectEvent=Remove&userId=<c:out value="${user.userId}"/>&orgId=<c:out value="${orgId}"/>"><fmt:message key="delete" /></a>
			
			
			</td>
		
			<td><c:out value="${user.userId}"/></td>
			<td><c:out value="${user.employeeNum}"/></td>
			<td><c:out value="${user.userNameCn}"/></td>
			<td><c:out value="${user.userNameEn}"/></td>
			<td><c:out value="${user.phoneNum}"/></td>
			<!-- <td><c:out value="${user.mlId}"/></td> -->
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




