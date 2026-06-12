<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@page contentType="text/html;charset=GBK" %>


<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<meta http-equiv="X-UA-Compatible" content="IE=11">
	<%@ include file="/basepage/header.jsp" %>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<frameset cols="14%,*" border="5">

	<c:choose>
		<c:when test="${fileType != null}">
			<frame id="treeFrame" src="<%=basePath%>collection/cases/actions/imsAttachTree.jsp?objectName=Attachment&objectEvent=ShowRarAttachTree&atmtId=<c:out value="${atmtId }"/>&fileType=<c:out value="${fileType }"/>" scrolling="no" name="Left" />
		</c:when>
		<c:otherwise>
			<frame id="treeFrame" src="<%=basePath%>collection/cases/actions/imsAttachTree.jsp?objectName=Attachment&objectEvent=ShowImsAttachTree&atmtId=<c:out value="${atmtId }"/>" scrolling="no" name="Left" />
		</c:otherwise>
	</c:choose>

	<frame id="contentFrame" src="<%=basePath%>base/blank.jsp" scrolling="auto" name="Main" />

	<noframes>

		<body>

		<p>对不起，您的浏览器不支持“框架”！</p>

		</body>

	</noframes>

</frameset>
</html>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>