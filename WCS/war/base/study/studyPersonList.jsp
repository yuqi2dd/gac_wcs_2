<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML>
<html>
<head>
	<title>文件查看及学习</title>
	<%@ include file="/basepage/header.jsp" %>
	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
	<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>
	<script src="<%=basePath%>ui/scripts/easyui/jquery.easyui.min.js" type="text/javascript"></script>
	<script src="<%=basePath%>ui/scripts/common.js" type="text/javascript"></script>
	<style>
		.center {
			text-align: center !important;
		}
		td,.center,.page-bar {
			padding:5px;
		}

/*
		td {
			white-space: nowrap;
			overflow: hidden;
			text-overflow: ellipsis;
		}
*/


		input,select {
			min-height: 25px;
		}
	</style>
	<script>
		var TABLE_NAME = "文件查看及学习";
		function view(id) {
			openFullWindow('<%=basePath%>base/study/studyInfoPreview.jsp?objectName=StudyPerson&objectEvent=View&id=' + id);
		}

		function freeback(id) {
			openWindow('<%=basePath%>base/study/studyFeedbackEdit.jsp?objectName=StudyFeedback&objectEvent=Edit&siId=' + id, 1000, 300, 'studyFeedback');
		}

		function reload() {
			form1.submit();
		}
	</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<div class="page-content" style="padding:5px;">
	<!-- BEGIN portlet -->
	<div class="portlet colors">
		<div class="portlet-row">
			<!-- TASK LIST BEGIN -->
		<form name="form1" id="form1" action="studyPersonList.jsp?objectName=StudyPerson&objectEvent=Query"
				  method="post" target="_self">
				<input type="hidden" name="download" id="download" value="false" />
				<div class="queryarea" style="font-size:12px">
					<table class="dataTable table-striped table-hover table-border">
						<tr>
							<td  width="180px">
								<label for="fileTitle"><fmt:message key="study.studyInfo.fileTitle"/></label>
								<input type="text" name="fileTitle" id="fileTitle" style="width:100px;" value="<c:out value='${fileTitle }'/>" maxlength="200" />
							</td>
							<td  width="320px">
								<label for="ltopenTime"><fmt:message key="study.studyPerson.openTime"/></label>
								<input type="text" autocomplete="off" name="ltopenTime" id="ltopenTime" style="width:100px;" value="<c:out value='${ltopenTime }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-%d'})"/>
								-<input type="text" autocomplete="off" name="gtopenTime" id="gtopenTime" style="width:100px;" value="<c:out value='${gtopenTime }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-%d'})"/>
							</td>
							<td>
								<input type="submit" class="btn btnSmall colors" value="<fmt:message key='Query'/>" />
							</td>
						</tr>
					</table>
				</div>
			</form>
		</div>
		<div class="portlet-row page-bar">
			<h2>待学习记录</h2>
		</div>
		<table class="dataTable table-striped table-hover table-border">
			<thead class="flip-content">
			<th width="5%" class="center"><fmt:message key="seq"/></th>
			<th width="10%" class="center"><fmt:message key="study.studyInfo.fileType"/></th>
			<th class="center"><fmt:message key="study.studyInfo.fileTitle"/></th>
			<th width="8%" class="center"><fmt:message key="study.studyInfo.createTime"/></th>
            <th width="10%" class="center"><fmt:message key="study.studyInfo.isStudy"/></th>
			<th width="8%" class="center"><fmt:message key="study.studyPerson.openStatus"/></th>
			<th width="8%"  class="center"><fmt:message key="Operation"/></th>
			</thead>
			<tbody>
			<c:forEach var="list" items="${lists2}" varStatus="status">
				<tr>
					<td class="center"><c:out value="${status.count}"/></td>
					<td>
						<c:choose>
							<c:when test="${list['fileType'] == 't1'}"><fmt:message key="study.studyInfo.fileType.t1"/></c:when>
							<c:when test="${list['fileType'] == 't2'}"><fmt:message key="study.studyInfo.fileType.t2"/></c:when>
							<c:when test="${list['fileType'] == 't3'}"><fmt:message key="study.studyInfo.fileType.t3"/></c:when>
							<c:when test="${list['fileType'] == 't4'}"><fmt:message key="study.studyInfo.fileType.t4"/></c:when>
							<c:when test="${list['fileType'] == 't5'}"><fmt:message key="study.studyInfo.fileType.t5"/></c:when>
							<c:when test="${list['fileType'] == 't6'}"><fmt:message key="study.studyInfo.fileType.t6"/></c:when>
							<c:otherwise><fmt:message key="study.studyInfo.fileType.t7"/></c:otherwise>
						</c:choose>
					</td>
					<td><c:out value="${list['fileTitle']}"/>.<c:out value="${list['fileExt']}"/></td>
					<td class="center"><fmt:formatDate value="${list['createTime']}" pattern="yyyy-MM-dd"/></td>
                    <td class="center"><c:choose>
                        <c:when test="${list['isStudy'] == '1'}"><fmt:message key="study.studyInfo.yes"/></c:when>
                        <c:otherwise><fmt:message key="study.studyInfo.no"/></c:otherwise>
                    </c:choose></td>
					<td  class="center">
						<c:choose>
							<c:when test="${empty list['openStatus'] and list['isStudy'] == 1}"><fmt:message key="study.studyInfo.openStatus0"/></c:when>
							<c:when test="${empty list['openStatus'] and list['isStudy'] == 0}"><fmt:message key="study.studyInfo.openStatus3"/></c:when>
							<c:when test="${empty list['openStatus'] and  empty list['isStudy']}"><fmt:message key="study.studyInfo.openStatus3"/></c:when>
							<c:when test="${list['openStatus'] == '0'}"><fmt:message key="study.studyInfo.openStatus0"/></c:when>
							<c:when test="${list['openStatus'] == '1'}"><fmt:message key="study.studyInfo.openStatus1"/></c:when>
							<c:when test="${list['openStatus'] == '2'}"><fmt:message key="study.studyInfo.openStatus2"/></c:when>
							<c:when test="${list['openStatus'] == '3'}"><fmt:message key="study.studyInfo.openStatus3"/></c:when>
							<c:when test="${list['openStatus'] == '4'}"><fmt:message key="study.studyInfo.openStatus4"/></c:when>
							<c:when test="${list['openStatus'] == '5'}"><fmt:message key="study.studyInfo.openStatus5"/></c:when>
						</c:choose>
					</td>
					<td class="center">
						<a onclick="view('<c:out value="${list['id']}"/>')" href="javascript:void(0)">
							<c:choose>
								<c:when test="${list['isStudy'] == '1'}">学习</c:when>
								<c:otherwise><fmt:message key="view"/></c:otherwise>
							</c:choose>
						</a>
					</td>
				</tr>
			</c:forEach>
			</tbody>
		</table>

		<br/><br/><br/><br/>
		<div class="portlet-row page-bar">
			<h2>已学习记录</h2>
		</div>
		<table class="dataTable table-striped table-hover table-border">
			<thead class="flip-content">
			<th width="5%" class="center"><fmt:message key="seq"/></th>
			<th width="10%" class="center"><fmt:message key="study.studyInfo.fileType"/></th>
			<th class="center"><fmt:message key="study.studyInfo.fileTitle"/></th>
			<th width="8%" class="center"><fmt:message key="study.studyInfo.createTime"/></th>
			<th width="10%" class="center"><fmt:message key="study.studyInfo.isStudy"/></th>
            <th width="14%" class="center"><fmt:message key="study.studyPerson.openTime"/></th>
            <th width="8%" class="center"><fmt:message key="study.studyPerson.userIp"/></th>
            <th width="8%" class="center"><fmt:message key="study.studyPerson.openStatus"/></th>
			<th width="12%"  class="center"><fmt:message key="Operation"/></th>
			</thead>
			<tbody>
			<c:forEach var="list" items="${lists}" varStatus="status">
				<tr>
					<td class="center"><c:out value="${status.count}"/></td>
					<td>
						<c:choose>
							<c:when test="${list['fileType'] == 't1'}"><fmt:message key="study.studyInfo.fileType.t1"/></c:when>
							<c:when test="${list['fileType'] == 't2'}"><fmt:message key="study.studyInfo.fileType.t2"/></c:when>
							<c:when test="${list['fileType'] == 't3'}"><fmt:message key="study.studyInfo.fileType.t3"/></c:when>
							<c:when test="${list['fileType'] == 't4'}"><fmt:message key="study.studyInfo.fileType.t4"/></c:when>
							<c:when test="${list['fileType'] == 't5'}"><fmt:message key="study.studyInfo.fileType.t5"/></c:when>
							<c:when test="${list['fileType'] == 't6'}"><fmt:message key="study.studyInfo.fileType.t6"/></c:when>
							<c:otherwise><fmt:message key="study.studyInfo.fileType.t7"/></c:otherwise>
						</c:choose>
					</td>
					<td class="tdtitle"><c:out value="${list['fileTitle']}"/>.<c:out value="${list['fileExt']}"/></td>
					<td class="center"><fmt:formatDate value="${list['createTime']}" pattern="yyyy-MM-dd"/></td>
					<td class="center"><c:choose>
						<c:when test="${list['isStudy'] == '1'}"><fmt:message key="study.studyInfo.yes"/></c:when>
						<c:otherwise><fmt:message key="study.studyInfo.no"/></c:otherwise>
					</c:choose></td>
                    <td class="center"><fmt:formatDate value="${list['openTime']}" pattern="yyyy-MM-dd HH:mm:ss"/></td>
					<td width="100px" title="<c:out value="${list['orgName']}"/>"><c:out value="${list['userIp']}"/></td>
					<td  class="center">
						<c:choose>
							<c:when test="${empty list['openStatus'] and list['isStudy'] == 1}"><fmt:message key="study.studyInfo.openStatus0"/></c:when>
							<c:when test="${empty list['openStatus'] and list['isStudy'] == 0}"><fmt:message key="study.studyInfo.openStatus3"/></c:when>
							<c:when test="${empty list['openStatus'] and  empty list['isStudy']}"><fmt:message key="study.studyInfo.openStatus3"/></c:when>
							<c:when test="${list['openStatus'] == '0'}"><fmt:message key="study.studyInfo.openStatus0"/></c:when>
							<c:when test="${list['openStatus'] == '1'}"><fmt:message key="study.studyInfo.openStatus1"/></c:when>
							<c:when test="${list['openStatus'] == '2'}"><fmt:message key="study.studyInfo.openStatus2"/></c:when>
							<c:when test="${list['openStatus'] == '3'}"><fmt:message key="study.studyInfo.openStatus3"/></c:when>
							<c:when test="${list['openStatus'] == '4'}"><fmt:message key="study.studyInfo.openStatus4"/></c:when>
							<c:when test="${list['openStatus'] == '5'}"><fmt:message key="study.studyInfo.openStatus5"/></c:when>
						</c:choose>
					</td>
					<td class="center">
						<a onclick="view('<c:out value="${list['id']}"/>')" href="javascript:void(0)">回顾</a>
						<c:if test="${list['fileAuth'] == 2}">
							<a href="<%=basePath%>base/blank.jsp?objectName=StudyInfo&objectEvent=Download2&id=<c:out value="${list['id']}"/>" target="_self"><fmt:message
									key="downLoad"  /> </a>
						</c:if>
						<a onclick="freeback('<c:out value="${list['id']}"/>')" href="javascript:void(0)">反馈自查结果</a>
					</td>
				</tr>
			</c:forEach>
			</tbody>
		</table>
		<div class="portlet-row page-bar">
			<%@ include file="/basepage/pagination.jsp" %>
		</div>
		<!-- TASK LIST END -->
	</div>
	<!-- Pager bat BEGIN -->

	<!-- Pager bat END -->
	<!-- END PAGE -->
</div>
</div>
<!-- END CONTAINER -->
</body>
<!-- END BODY -->
<script>
	function exportData() {
		$("#download").val("true");
		form1.submit();
		$("#download").val("false");
	}

</script>
</html>