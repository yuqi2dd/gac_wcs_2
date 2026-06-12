<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
 	var TABLE_NAME = "<fmt:message key="logonHis"/>";
</script>

<form name="form1" id="form1" action="logonHis.jsp?objectName=Login&objectEvent=ViewList" method="post">
 <table class="dataTable table-striped table-hover table-border" >
    	<tr>
    		<td>
    			<label for="userId"><fmt:message key="UserID"/></label>
    		</td>
    		<td>
    			<input type="text" name="userId" id="userId" style="width:100px;" value="<c:out value='${userId}'/>"/>
   			</td>
   			<td>
    			<label for="clientIp"><fmt:message key="clientIp"/></label>
    		</td>
    		<td>
    			<input type="text" name="clientIp" id="clientIp" style="width:100px;" value="<c:out value='${clientIp}'/>"/>
   			</td>
   			<td>
    			<label for="loginTime1"><fmt:message key="loginTime"/></label>
    		</td>
    		<td>
    		<input type="text" name="loginTime1" id="loginTime1" style="width:100px;" value="<c:out value='${loginTime1}'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d %h:%m:%s',dateFmt:'yyyy-MM-dd HH:mm:ss' })"/>
    		-
    		<input type="text" name="loginTime2" id="loginTime2" style="width:100px;" value="<c:out value='${loginTime2}'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d %h:%m:%s',dateFmt:'yyyy-MM-dd HH:mm:ss' })"/>
    			
    	    </td>
   			<td>
   			<input type="submit" class="btn btnSmall colors" value="<fmt:message key='Query'/>" />
   			</td>
	
    	</tr>
 </table>
</form>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th><fmt:message key="UserID"/></th>
			<th><fmt:message key="clientIp"/></th>
			<th><fmt:message key="loginTime"/></th>
			<th><fmt:message key="logoutTime"/></th>
			<th><fmt:message key="loginResult"/></th>
		</tr>
	</thead>
	<tbody>
		<c:forEach var="his" items="${thisObj.pager.pageData}" varStatus="vt1">
		<tr>
			<td><c:out value="${his.userId}"/></td>
			<td><c:out value="${his.clientIp}"/></td>
			<td><c:out value="${his.loginTime}"/></td>
			<td><c:out value="${his.logoutTime}"/></td>
			<td><c:out value="${loginResultMap[his.logoutType]}"/></td>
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




