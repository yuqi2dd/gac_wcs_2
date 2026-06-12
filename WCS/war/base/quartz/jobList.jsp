<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ include file="/base/Validate.jsp"%>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script language="Javascript">
	var TABLE_NAME = "<fmt:message key='BatchJobMonitor'/>";

	function resume(jobFullName)
	{
		
		var scheduleTime = document.getElementsByName(jobFullName);
		var scheduleMsg = '<fmt:message key='scheduleConfirm'/>';
		var execMsg = '<fmt:message key='execConfirm'/>';
		var displayMsg = "";
		if (scheduleTime != null && scheduleTime[0] != null && scheduleTime[0].value.length > 0) {
			displayMsg = scheduleMsg;
		} else {
			displayMsg = execMsg;
		}
		if(confirm(displayMsg)) {
			form1.action='<%=basePath%>base/quartz/jobList.jsp?objectName=JobManage&objectEvent=ScheduleAutoJob&jobFullName='+jobFullName;		
			form1.submit();
		}
	}


	function resume_bizDate(jobFullName,dayStartTimeStr,dayEndTimeStr,intervalTimeStr){
		var intervalTime = document.form1.elements[intervalTimeStr].value;
		var dayStartTime = document.form1.elements[dayStartTimeStr].value;
		var dayEndTime = document.form1.elements[dayEndTimeStr].value;
        if(dayStartTime >= dayEndTime){
            var message = dayStartTime + ">=" + dayEndTime;
        	alert(message);
        	document.form1.elements[dayStartTimeStr].style.color="red";
        	document.form1.elements[dayEndTimeStr].style.color="red";
        	return false;
        }

        if(isNaN(intervalTime)){
            alert(intervalTime);
            return false;
        }else{

        }

		resume(jobFullName);
	}

$( 
  function() {
    var flag="<c:out value="${flag}"/>";
  	 if(flag=='true'){
  	 alert("<fmt:message key='batchAlertMsg'/>");
	}
  }
 );
</script>
<form name="form1" method="post">
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th>#</th>
		    <th><fmt:message key='JobName'/></th>
	    	<th><fmt:message key='Type'/></th>
			<th><fmt:message key='LastFiredTime'/></th>
			<th><fmt:message key='NextFireTime'/></th>
			<th><fmt:message key='Status'/></th>
			<th><fmt:message key='ScheduleTime'/></th>
			<th><fmt:message key='DayBatchSetting'/></th>
		</tr>
	</thead>
	<tbody>
    <c:forEach var="_hdr" items="${jobInfos}" >
		<tr>
			<td>
			<a href="<%=basePath%>base/quartz/taskList.jsp?objectName=JobManage&objectEvent=GetTaskInfos&jobFullName=<c:out value="${_hdr.jobFullName}" />"><fmt:message key='View'/></a>
			|&nbsp;
			<c:choose>
			<c:when test="${_hdr.jobDetail.bizDateRelated ==  'true'}" >
			<a href="#" onclick="resume('<c:out value="${_hdr.jobFullName}" />')" />
			</c:when>
			<c:otherwise>
			<a href="#" onclick="resume_bizDate('<c:out value="${_hdr.jobFullName}" />','<c:out value="${_hdr.dayStartTimeStr}" />','<c:out value="${_hdr.dayEndTimeStr}" />','<c:out value="${_hdr.intervalTimeStr}" />')" />
			</c:otherwise>
			</c:choose>
			<fmt:message key='scheduleJob'/></a>
			|&nbsp;<a href="<%=basePath%>base/quartz/jobList.jsp?objectName=JobManage&objectEvent=RemoveAutoJob&jobFullName=<c:out value="${_hdr.jobFullName}" />"><fmt:message key='Stopped'/></a>
		 	</td>
			<td><fmt:message key="${_hdr.jobName}" /></td>
			<td><fmt:message key="${_hdr.executeType}" /></td>
			<td><c:out value="${_hdr.lastFireTimeStr}" /></td>
			<td><c:out value="${_hdr.nextFireTimeStr}" /></td>
			<td><fmt:message key="${_hdr.status}" /></td>
			<td>
				<c:if test="${_hdr.jobDetail.bizDateRelated ==  'true'}" >
				<input name="<c:out value="${_hdr.jobFullName}" />" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd HH:mm:ss',minDate:'%y-%M-%d',maxDate:'%y-%M-#{%d+1}'})" class="Wdate" type="text" />
				</c:if>
				<c:if test="${_hdr.jobDetail.bizDateRelated ==  'false'}" >
		     	<fmt:message key='DayStartTime' /><input id="<c:out value="${_hdr.dayStartTimeStr}" />" name="<c:out value="${_hdr.dayStartTimeStr}" />" onfocus="WdatePicker({dateFmt:'HH:mm',minDate:'7:00:00',maxDate:'22:30:00'})" class="Wdate" type="text" value="<c:out value="${_hdr.dayStartTime}" />" style="width:55px" />	
			    <fmt:message key='DayEndTime' /><input id="<c:out value="${_hdr.dayEndTimeStr}" />" name="<c:out value="${_hdr.dayEndTimeStr}" />" onfocus="WdatePicker({dateFmt:'HH:mm',minDate:'7:00:00',maxDate:'22:30:00'})" class="Wdate" type="text" value="<c:out value="${_hdr.dayEndTime}" />" style="width:55px" />
			 	</c:if>
			</td>
			<td>
				<c:if test="${_hdr.jobDetail.bizDateRelated ==  'false'}" >
					<fmt:message key='IntervalTime' /><input type="text" name="<c:out value="${_hdr.intervalTimeStr}" />" id="<c:out value="${_hdr.intervalTimeStr}" />" value="<c:out value="${_hdr.intervalTime}" />" maxlength="3" style="width:30px" ><fmt:message key='Minute' />
				 </c:if>
			 </td>
		</tr>
	</c:forEach>
</tbody>
</table>
</form>
<input type="button" value="<fmt:message key='Reflesh'/>" class="button"
onclick="window.location='<%=basePath%>base/quartz/jobList.jsp?objectName=JobManage&objectEvent=GetJobInfos'" />
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
