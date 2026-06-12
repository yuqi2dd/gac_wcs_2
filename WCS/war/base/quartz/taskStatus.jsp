<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script> 
<script>
 	var TABLE_NAME = "<fmt:message key='ModifyTaskStatus'/>";
</script>

<script language="Javascript">

	function query()
	{
		var jobFullName = form1.jobFullName.value;
		var bizDate = form1.bizDate.value;
		form1.action='<%=basePath%>base/quartz/taskStatus.jsp?objectName=JobManage&objectEvent=QueryTaskList&jobFullName='+jobFullName+'&bizDate='+bizDate;		
		form1.submit();
	}
	
	function modify()
	{
		form1.action='<%=basePath%>base/quartz/taskStatus.jsp?objectName=JobManage&objectEvent=ModifyTaskStatus&jobFullName=<c:out value="${jobFullName}" />&bizDate=<c:out value="${bizDate}" />';		
		form1.submit();
	}
</script>

<form name="form1" method="post">
<table  class="dataTable table-striped table-hover">
<!-- 	<tr>
		<td>
			<table class="dataTable table-striped table-hover">
	  		  <tr>
         		<td width="9" align="left"></td>
         		<td  ><c:out value="test"/><fmt:message key='ModifyTaskStatus'/></td>
         		<td width="9" align="left"></td>
       		  </tr>
			</table>
		</td>
		<td width="30%"></td>
     	<td width="11" align="right" ></td>
	</tr> -->
	<tr>
		
<!-- --------------------------------Display column's Name and Content--------------------------- -->
		<td >
		<table class="dataTable table-striped table-hover">
		<thead>
			<tr >
				<td><div align="center"><fmt:message key='JobName'/></div></td>
				<td><div align="center"><fmt:message key='BizDate'/></div></td>
				<td><div align="center"><fmt:message key='TaskName'/></div></td>
				<td><div align="center"><fmt:message key='Status'/></div></td>
				<td width="10%"><div align="center"><fmt:message key='Operation'/></div></td>
			</tr>
		<thead>
	<tbody>
	
    <c:forEach var="_hdr" items="${taskList}">
		<tr >
			<td><div align="center"><fmt:message key="${_hdr.id.jobFullName}" /></div></td>
			<td><div align="center"><c:out value="${_hdr.id.bizDate}" /></div></td>
			<td><div align="center"><fmt:message key="${_hdr.taskName}" /></div></td>
			<td><div align="center"><c:out value="${_hdr.status}" /></div></td>
			<td><div align="center">
			<select name="<c:out value="${_hdr.id.taskKey}" />">
   				<option value="Failed" <c:if test="${_hdr.status == 'Failed'}">selected</c:if>>Failed</option>
   				<option value="Stopped" <c:if test="${_hdr.status == 'Stopped'}">selected</c:if>>Stopped</option>
 			</select>
  </div></td>
		</tr>	
	</c:forEach>
	</tbody>
		</table>
	</td>
	<!-- <td width="11" ></td> -->
	</tr>
<!-- ---------------------------------------------------------------------------------- -->
<!-- -------------------------------------Turn page Button--------------------------------------- -->
<!-- <tr><td colspan="2">
<table width="100%" border="0" cellspacing="0" cellpadding="0">
<tr> 
<td width="14">
  </td>
<td align="right" >&nbsp;
</td>
<td width="16" align="right" >
   </td>
</tr>
</table>
  </td>
  <td width="11"></td>
</tr> -->

<!-- --------------------------------Operation Button------------------------------------------------ -->

<table align="right">
<tr>
<td ></td>
<td >
</td>
<td >

<select name="jobFullName">
  <c:forEach var="_hdr" items="${jobList}">
    <option value="<c:out value="${_hdr.jobFullName}" />"      <c:if test="${_hdr.jobFullName == jobFullName}">selected</c:if>      ><fmt:message key='${_hdr.jobName}'/></option>
  </c:forEach>
  </select>&nbsp;<input name="bizDate" type="text" size="10" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" value="<c:out value="${bizDate}" />" readonly>&nbsp;<input type="button" value="<fmt:message key='Query'/>" class="btn <%=TABLE_COLOR%>" onclick="query();" />&nbsp;<input type="button" value="<fmt:message key='modify'/>" class="btn <%=TABLE_COLOR%>" onclick="modify();" /></td>
</tr>
</table>
</table>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
