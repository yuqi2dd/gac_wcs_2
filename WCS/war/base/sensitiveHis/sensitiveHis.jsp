<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
 	var TABLE_NAME = "<fmt:message key="sensitiveMaintainHistory"/>";
</script>

<form name="form1" id="form1" action="sensitiveHis.jsp?objectName=AppSensitiveHis&objectEvent=ViewList" method="post">
 <table class="dataTable table-striped table-hover table-border" >
    	<tr>
    		<td>
    			<label for="modleType"><fmt:message key="ModelType"/></label>
    		</td>
    		<td>
    			<input type="text" name="modleType" id="modleType" style="width:100px;" value="<c:out value='${modleType}'/>"/>
   			</td>
   			<td>
    			<label for="operator"><fmt:message key="operator"/></label>
    		</td>
    		<td>
    			<input type="text" name="operator" id="operator" style="width:100px;" value="<c:out value='${operator }'/>"/>
   			</td>
   			<td>
    			<label for="operateTime1"><fmt:message key="operateTime"/></label>
    		</td>
    		<td>
    		<input type="text" name="operateTime1" id="operateTime1" style="width:100px;" value="<c:out value='${operateTime1 }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d %h:%m:%s',dateFmt:'yyyy-MM-dd HH:mm:ss' })"/>
    		-
    		<input type="text" name="operateTime2" id="operateTime2" style="width:100px;" value="<c:out value='${operateTime2 }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d %h:%m:%s',dateFmt:'yyyy-MM-dd HH:mm:ss' })"/>
    			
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
			<th><fmt:message key="ModelType"/></th>
			<th><fmt:message key="operateType"/></th>
			<th><fmt:message key="operator"/></th>
			<th><fmt:message key="operateTime"/></th>
			<th><fmt:message key="Operation"/></th>
		</tr>
	</thead>
	<tbody>
		<c:forEach var="his" items="${thisObj.pager.pageData}" varStatus="vt1">
		<tr>
			<td><c:out value="${his.modleType}"/></td>
			<td><c:out value="${his.operateType}"/></td>
			<td><c:out value="${his.operator}"/></td>
			<td><c:out value="${his.operateTime}"/></td>
			<td><c:out value="${his.content}"/></td>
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




