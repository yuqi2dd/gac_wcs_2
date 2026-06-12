<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME =  "<fmt:message key="commissionRate"/>";
 	
</script>
 <c:if test="${error == 'Y'}">
	<font color="red"><c:out value="${errorMsg}"></c:out></font>
	<c:if test="${!empty errors}">
	
		<table class="dataTable table-striped table-hover table-border">
		<thead>
		<th width="8%">
			<fmt:message key="errmsg" />
		</th>
     
		</thead>	
		<c:forEach var="error" items="${errors}" varStatus="vt" >
	 	<tr  >
	  	 <td>
		 	<c:out value="${error.msg}" /> 
	  	 </td>
      	</tr>
		</c:forEach>			
   	 	</table> 
   	</c:if>
</c:if>
 <c:if test="${error == 'N'}">
   <fmt:message key="Operation_Success" />
</c:if>
<br>
<a href="<%=basePath%>collection/agentcommission/commissionRateList.jsp?objectName=CommissionRate&objectEvent=Query"><fmt:message key='Back'/></a>&nbsp; 
			