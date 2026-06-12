<%@ taglib prefix="html" uri="http://jakarta.apache.org/struts/tags-html" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@page contentType="text/html;charset=GBK" %>


<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<link rel="stylesheet" type="text/css" href="imgmore.css"/>
	<script src="img2blob.js" type="text/javascript"></script>
	<script src="imgmore.js" type="text/javascript" charset="utf-8"></script>
</head>
<script>
	// function doNothing(){
	// 	window.event.defaultPrevented=true;
	// 	return false;
	// }
	$(document).ready(function(){
		$(document).bind("contextmenu",function(e){
			return false;
		});
	});
</script>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<div style="height:100%;width: 80%;margin: 10px auto;">
	<div class="img-content">
		<div class="small-img">
			<span class="left">&lt;&lt;</span>
			<span class="right">&gt;&gt;</span>
			<ul>

				<c:forEach items="${jpgFileList}" var="file">
					<li>
						<img class="moveimg" data-img2blob="<%=basePath%>base/ajax.jsp?objectName=Attachment&objectEvent=LoadImsJpgFile&fileName=<c:out value="${file['url']}"/>"/>
						<p class="img-name"><c:out value="${file['name']}"/></p>
					</li>
				</c:forEach>
			</ul>
		</div>

		<div class="big-img">
			<span class="img-rotate left" ></span>
			<span class="img-rotate right"></span>
			<div class="img-parent">
				<img class="shuiyin" data-img2blob=""/>
			</div>

		</div>
	</div>
</div>
</body>
</html>