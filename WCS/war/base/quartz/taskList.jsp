<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script language="JavaScript" src="../js/datePicker/WdatePicker.js"></script>

<script language="Javascript">
var TABLE_NAME = "<fmt:message key='JobName'/>: <fmt:message key="${jobInfo.jobName}" /> / <fmt:message key='TfsBatch.BatchDate'/>: <c:out value="${bizDate}" /> / <fmt:message key='Status'/>: <c:out value="${jobInfo.status}" /> <c:if test="${jobInfo.jobName == 'conversion.convOneBatch' }">/报告:<c:out value="${reportMsg }"/></c:if>";

	function view(jobFullName)
	{
		var str = form1.bizDate.value;
		form1.action='<%=basePath%>base/quartz/taskList.jsp?objectName=JobManage&objectEvent=GetTaskInfos&jobFullName='+jobFullName+'&bizDate='+str;		
		form1.submit();
	}
	function refresh(jobFullName)
	{
		form1.action='<%=basePath%>base/quartz/taskList.jsp?objectName=JobManage&objectEvent=GetTaskInfos&jobFullName='+jobFullName;		
		form1.submit();
	}
	function exec(jobFullName)
	{
		if(confirm('<fmt:message key='Confirm'/>?!')){
			form1.action='<%=basePath%>base/quartz/taskList.jsp?objectName=JobManage&objectEvent=Exec&jobFullName='+jobFullName;		
			form1.submit();
		};

	}
	function execCurrently(jobFullName)
	{
		if(confirm('<fmt:message key='Confirm'/>?!')){
			form1.action='<%=basePath%>base/quartz/taskList.jsp?objectName=JobManage&objectEvent=ExecCurrently&jobFullName='+jobFullName;		
			form1.submit();
		};

	}
	function viewTaskLog(jobFullName, taskKey, bizDate)
	{
		form1.action='<%=basePath%>base/quartz/taskList.jsp?objectName=JobManage&objectEvent=GetTaskInfo&jobFullName='+jobFullName+'&taskKey='+taskKey+'&bizDate='+bizDate;		
		form1.submit();
	}
	
	function viewReport(){
		if (!confirm('温馨提示:\n\n报告产生过程需要若干时间,请不要离开该页面!'))
			return;
		document.getElementById('convReport').disabled = true;
		var str = form1.bizDate.value;
		var jobFullName = '<c:out value="${jobInfo.jobFullName}" />';
		form1.action = '<%=basePath%>base/quartz/taskList.jsp?objectName=JobManage&objectEvent=ConvReport&jobFullName='+jobFullName+'&bizDate='+str;
		form1.submit();
	}
	
</script>

<c:forEach var="_hdr" items="${taskInfos}">
	<P>
	<table class="dataTable table-border">
	<thead>
		<tr>
			<th width="12%"><fmt:message key='Seq'/>:</th>
			<th width="21%"><c:out value="${_hdr.seq}" /></th>
			<th width="12%"><fmt:message key='TaskName'/>:</th>
			<th width="21%"><fmt:message key="${_hdr.taskName}" /></th>
			<th width="12%"><fmt:message key='Dependency'/>:</th>
			<th width="21%"><c:out value="${_hdr.dependentSeq}" /></th>
		</tr>
	</thead>
	<tbody>
		<tr>
			<td><fmt:message key='StartTime'/>:</td>
			<td><c:out value="${_hdr.startTime}" /></td>
			<td><fmt:message key='EndTime'/>:</td>
			<td><c:out value="${_hdr.stopTime}" /></td>
			<td><fmt:message key='Status'/>:</td>
			<td><c:if test = "${not empty _hdr.status}"><fmt:message key="${_hdr.status}" /></c:if></td>
		</tr>
		<tr>
			<td colspan="1"><fmt:message key='Log'/>:</td>
			<td colspan="5">
			<div align="left"><c:forEach var="_logs" items="${_hdr.jobTaskLogs}">
				[ <c:out value="${_logs.formattedLogTime}" /> ]
				<c:out value="${_logs.message}" />
				<BR>
			</c:forEach></div>
			</td>
		</tr>
		</tbody>
	</table>
</c:forEach>

<form name="form1" method="post">
<table class="dataTable table-border">
	<tr>
		<td align="right">
		<input name="bizDate" type="text" onclick="WdatePicker()" class="Wdate" value="<c:out value="${bizDate}" />" readonly>
		<input type="button" value="<fmt:message key='View'/>" class="button"	onclick="view('<c:out value="${jobInfo.jobFullName}" />')" /> 
		<input type="button" value="<fmt:message key='Execute'/>" class="button"	onclick="exec('<c:out value="${jobInfo.jobFullName}" />')" /> 
		<c:if test = "${jobInfo.executeType == 'auto'}">
			<!-- input type="button" value="<fmt:message key='ExecuteCurrently'/>" class="button"	onclick="execCurrently('<c:out value="${jobInfo.jobFullName}" />')" /--> 
		</c:if>
		<!--input type="button" value="当日信息" class="button" onclick="refresh('<c:out value="${jobInfo.jobFullName}" />')" / --> 
		<input type="button" value="<fmt:message key='Back'/>" class="button"	onclick="window.location='<%=basePath%>base/quartz/jobList.jsp?objectName=JobManage&objectEvent=GetJobInfos'" />
		</td>
	</tr>
</table>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>