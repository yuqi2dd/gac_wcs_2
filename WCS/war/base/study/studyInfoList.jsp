<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML>
<html>
<head>
	<title><fmt:message key="study.studyInfo" /></title>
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

		/*td {
			white-space: nowrap;
			overflow: hidden;
			text-overflow: ellipsis;
		}*/

		input,select {
			min-height: 25px;
		}
	</style>
	<script>
		var TABLE_NAME = "<fmt:message key="study.studyInfo" />";
	</script>
	<script language="javascript">
		function del(id) {
			if (!confirm("<fmt:message key="isDelete"/>")) {
				window.event.returnValue = false;
				return;
			}

			var url = '<%=basePath%>base/blank.jsp?objectName=StudyInfo&objectEvent=Remove&id=' + id;
			$.ajax({
				url : url,
				type : 'POST',
				dataType : 'json',
				success : function(data) {
					//alert(data.msg);
					form1.submit();
				}
			});
		}

		function upload(id) {
			var url = '<%=basePath%>base/study/studyInfoEdit.jsp?objectName=StudyInfo&objectEvent=Edit';
			if(id) {
				url += '&id=' + id;
			}
			openWindow(url, 500, 300, 'studyUpload');
		}

		function reload() {
			form1.submit();
		}
		function view(id) {
			openFullWindow('<%=basePath%>base/study/studyInfoPreview.jsp?objectName=StudyPerson&objectEvent=View&onlyView=true&id=' + id);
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
			<form name="form1" id="form1" action="studyInfoList.jsp?objectName=StudyInfo&objectEvent=Query"
				  method="post">
				<div class="queryarea" style="font-size:12px">
					<table class="dataTable table-striped table-hover table-border">
						<tr>
							<td width="180px">
								<label for="fileType"><fmt:message key="study.studyInfo.fileType"/></label>
								<select id="fileType" name="fileType" onchange="form1.submit()">
									<option value=""><fmt:message key="SelectAll"/></option>
									<option <c:if test="${fileType == 't1'}">selected</c:if> value="t1"><fmt:message key="study.studyInfo.fileType.t1"/></option>
									<option <c:if test="${fileType == 't2'}">selected</c:if> value="t2"><fmt:message key="study.studyInfo.fileType.t2"/></option>
									<option <c:if test="${fileType == 't3'}">selected</c:if> value="t3"><fmt:message key="study.studyInfo.fileType.t3"/></option>
									<option <c:if test="${fileType == 't4'}">selected</c:if> value="t4"><fmt:message key="study.studyInfo.fileType.t4"/></option>
									<option <c:if test="${fileType == 't5'}">selected</c:if> value="t5"><fmt:message key="study.studyInfo.fileType.t5"/></option>
									<option <c:if test="${fileType == 't6'}">selected</c:if> value="t6"><fmt:message key="study.studyInfo.fileType.t6"/></option>
									<option <c:if test="${fileType == 't7'}">selected</c:if> value="t7"><fmt:message key="study.studyInfo.fileType.t7"/></option>
								</select>
							</td>
							<td  width="180px">
								<label for="fileTitle"><fmt:message key="study.studyInfo.fileTitle"/></label>
								<input type="text" name="fileTitle" id="fileTitle" style="width:100px;" value="<c:out value='${fileTitle }'/>" maxlength="200" />
							</td>
							<td  width="280px">
								<label for="ltcreateTime"><fmt:message key="study.studyInfo.createTime"/></label>
								<input type="text" name="ltcreateTime" id="ltcreateTime" autocomplete="off" style="width:100px;" value="<c:out value='${ltcreateTime }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-%d'})"/>
								-<input type="text" name="gtcreateTime" id="gtcreateTime" autocomplete="off" style="width:100px;" value="<c:out value='${gtcreateTime }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-%d'})"/>
							</td>
							<td>
								<input type="submit" class="btn btnSmall colors" value="<fmt:message key='Query'/>" />
							</td>
						</tr>
					</table>
				</div>
			</form>
			<div class="portlet-row page-bar">
				<%@ include file="/basepage/pagination.jsp" %>
			</div>
		</div>
		<table class="dataTable table-striped table-hover table-border">
			<thead class="flip-content">
			<th width="5%"  class="center"><fmt:message key="seq"/></th>
			<th width="10%" class="center"><fmt:message key="study.studyInfo.fileType"/></th>
			<th class="center"><fmt:message key="study.studyInfo.fileTitle"/></th>
			<th width="8%"  class="center"><fmt:message key="study.studyInfo.createTime"/></th>
			<th width="5%"  class="center"><fmt:message key="study.studyInfo.fileAuth"/></th>
			<th width="10%"  class="center"><fmt:message key="study.studyInfo.isStudy"/></th>
			<%--<th><fmt:message key="study.studyInfo.studyTime"/></th>

              <th><fmt:message key="study.studyInfo.filePath"/></th>
              <th><fmt:message key="study.studyInfo.fileSize"/></th>
              <th><fmt:message key="study.studyInfo.fileExt"/></th>
              <th><fmt:message key="study.studyInfo.updateUserName"/></th>
              <th><fmt:message key="study.studyInfo.updateUser"/></th>
              <th><fmt:message key="study.studyInfo.createUserName"/></th>
              <th><fmt:message key="study.studyInfo.createUser"/></th>
              <th><fmt:message key="study.studyInfo.createTime"/></th>

              <th><fmt:message key="study.studyInfo.deleteTime"/></th>
              <th><fmt:message key="study.studyInfo.createPosition"/></th>
              <th><fmt:message key="study.studyInfo.isDelete"/></th>--%>
			<th  width="18%">
				<%--Operation--%>
				<a class="btn blue" href="javascript:upload()"><span class="fa-plus"></span><fmt:message key="study.studyInfo.upload"/></a>
			</th>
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
					<td><c:out value="${list['fileTitle']}"/>.<c:out value="${list['fileExt']}"/></td>
					<td  class="center"><fmt:formatDate value="${list['createTime']}" pattern="yyyy-MM-dd" /></td>
					<td  class="center"><c:choose>
						<c:when test="${list['fileAuth'] == 2}"><fmt:message key="study.studyInfo.auth.download"/></c:when>
						<c:otherwise><fmt:message key="study.studyInfo.auth.view"/></c:otherwise>
					</c:choose></td>
					<td  class="center"><c:choose>
						<c:when test="${list['isStudy'] == '1'}"><fmt:message key="study.studyInfo.yes"/></c:when>
						<c:otherwise><fmt:message key="study.studyInfo.no"/></c:otherwise>
					</c:choose></td>
						<%--<td><c:out value="${list['studyTime']}"/></td>
                        <td><c:out value="${list['isStudy']}"/></td>
                        <td><c:out value="${list['fileType']}"/></td>
                        <td><c:out value="${list['filePath']}"/></td>
                        <td><c:out value="${list['fileSize']}"/></td>
                        <td><c:out value="${list['fileExt']}"/></td>
                        <td><c:out value="${list['updateUserName']}"/></td>
                        <td><c:out value="${list['updateUser']}"/></td>
                        <td><c:out value="${list['createUserName']}"/></td>
                        <td><c:out value="${list['createUser']}"/></td>
                        <td><c:out value="${list['createTime']}"/></td>
                        <td><c:out value="${list['updateTime']}"/></td>
                        <td><c:out value="${list['deleteTime']}"/></td>
                        <td><c:out value="${list['createPosition']}"/></td>
                        <td><c:out value="${list['isDelete']}"/></td>--%>
					<td  class="center">
						<a onclick="del('<c:out value="${list['id']}"/>');"
						   href="javascript:void(0)"><fmt:message
								key="delete"/></a>
						<a onclick="view('<c:out value="${list['id']}"/>')"
						   href="javascript:void(0)"><fmt:message
								key="view"/></a>
						<%--<a onclick="upload('<c:out value="${list['id']}"/>')"
						   href="javascript:void(0)"><fmt:message
								key="Edit"/></a>--%>
						<a href="<%=basePath%>base/blank.jsp?objectName=StudyInfo&objectEvent=Download&id=<c:out value="${list['id']}"/>" target="_self"><fmt:message
								key="downLoad"  /> </a>
						<a href="<%=basePath%>base/blank.jsp?objectName=StudyFeedback&objectEvent=Zip&siId=<c:out value="${list['id']}"/>">下载反馈结果</a>

					</td>
				</tr>
			</c:forEach>
			</tbody>
		</table>
		<!-- TASK LIST END -->
	</div>
	<!-- Pager bat BEGIN -->
	<div class="portlet-row page-bar">
		<%@ include file="/basepage/pagination.jsp" %>
	</div>
	<!-- Pager bat END -->
	<!-- END PAGE -->
</div>
</div>
<!-- END CONTAINER -->
</body>
<!-- END BODY -->
</html>