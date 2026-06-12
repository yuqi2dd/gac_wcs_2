<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<div class="page-content" style="margin-top:10px;">
  <table style="width:100%">
	<tr>
		<td style="width:50%;vertical-align:top;padding-right:10px;">
			<div class="portlet colors">
		  	<!-- BEGIN Category Title-->
			<div class="portlet-title">
		         <div class="caption"><i class="fa-home"></i><span id="table_title"><fmt:message key="pending"/></span></div>
		    </div>
		    <!-- END Category Title-->
			<div class="portlet-row">
				<table class="dataTable table-striped table-hover table-border">
					<tbody>
						<tr>
							<td><fmt:message key="TaskCount"/>:<c:out value="${taskCount}"/></td>
						</tr>
						<tr>
							<td>外包/诉讼重分配任务数:
							<c:if test="${outTaskCount!=0}"><span style="background-color: red"></c:if>
							<c:out value="${outTaskCount}"/>
							<c:if test="${outTaskCount!=0}"></span></c:if>
							</td>
						</tr>
						<tr>
							<td><fmt:message key="PTPTaskCount"/>:<c:out value="${ptpCount}"/></td>
						</tr>
						<tr>
							<td><fmt:message key="AppointmentCount"/>:<c:out value="${appointCount}"/></td>
						</tr>
						<tr>
							<td><fmt:message key="wfCount"/>:<c:out value="${wfCount}"/></td>
						</tr>
					</tbody>
				</table>
			</div>
			</div>
		</td>
		<td style="vertical-align:top;">
			<div class="portlet colors">
		  	<!-- BEGIN Category Title-->
			<div class="portlet-title">
		         <div class="caption"><i class="fa-home"></i><span id="table_title"><fmt:message key="Notice"/></span></span></div>
		    </div>
		    <!-- END Category Title-->
			<div class="portlet-row">
				<table class="dataTable table-striped table-hover table-border">
					<tbody >
					<c:forEach var="notice" items="${notesList}" varStatus="vt" >
						<tr>
						<td>
							<a href="base/notice/noticeview.jsp?objectName=Notice&objectEvent=ViewDetailPub&noticeId=<c:out value="${notice['NOTICE_ID']}"/>"><c:out value="${notice['TITLE']}"/></a>
							<c:out value="${notice['CREATE_USER']}"/>
							<fmt:formatDate value="${notice['CREATE_DATETIME']}" pattern="yyyy-MM-dd HH:mm" />
						</td>
						</tr>
					</c:forEach>
					</tbody>
				</table>
			</div>
			</div>
			
			<div class="portlet colors">
		  	<!-- BEGIN Category Title-->
			<div class="portlet-title">
		         <div class="caption"><i class="fa-home"></i><span id="table_title"><fmt:message key="Message"/></span></span></div>
		    </div>
		    <!-- END Category Title-->
			<div class="portlet-row">
				<table class="dataTable table-striped table-hover table-border">
					<tbody>
				<c:forEach var="message" items="${messageList}" varStatus="vt">
						<tr>
						<td>
							<a href="base/message/receivemessage/receivemessageview.jsp?objectName=Message&objectEvent=ViewDetail&messageId=<c:out value="${message['MSGID']}"/>&receiId=<c:out value="${message['MRID']}"/>"><c:out value="${message['TITLE']}"/></a>
							<c:out value="${message['USERID']}"/>
							<fmt:formatDate value="${message['CREATETIME']}" pattern="yyyy-MM-dd HH:mm" />
						</td>
						</tr>
				</c:forEach>
				
				<c:forEach var="unreadReply" items="${unreadReplyList}" varStatus="vt">
						<tr>
						<td>
							<a href="base/message/receivemessage/receivemessageview.jsp?objectName=Message&objectEvent=ViewDetail&messageId=<c:out value="${unreadReply['MSGID']}"/>&replyId=<c:out value="${unreadReply['replyId']}"/>">回复:<c:out value="${unreadReply['msgTitle']}"/></a>
							<c:out value="${unreadReply['replierId']}"/>
							<fmt:formatDate value="${unreadReply['replyTime']}" pattern="yyyy-MM-dd HH:mm" />
						</td>
						</tr>
				</c:forEach>
					</tbody>
				</table>
			</div>
			</div>
		</td>
	</tr>
  </table>
</div>

</body>
<!-- END BODY -->
</html>