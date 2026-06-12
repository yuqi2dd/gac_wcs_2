<%@ taglib prefix="html" uri="http://jakarta.apache.org/struts/tags-html" %>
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
	<%@ include file="/basepage/header.jsp" %>
</head>
<script>
	function viewJpg(docName, userName){
		if(isIE()){
			window.parent.contentFrame.location = "<%=basePath%>collection/cases/actions/imsPhotos/imsAttachViewJpg.jsp?objectName=Attachment&objectEvent=ShowImsJpgPage&docName="
					+ encodeURI(encodeURI(docName)) + "&userName=" + userName + "&viewTime=" + getCurrTime();
		}else{
			window.parent.contentFrame.src = "<%=basePath%>collection/cases/actions/imsPhotos/imsAttachViewJpg.jsp?objectName=Attachment&objectEvent=ShowImsJpgPage&docName="
					+ encodeURI(encodeURI(docName)) + "&userName=" + userName + "&viewTime=" + getCurrTime();

		}
	}
	function viewPdf(fileName, filePath, userName) {
		if(isIE()){
			window.parent.contentFrame.location = "<%=basePath%>collection/cases/actions/pdf/viewAttachmentPdf.jsp?objectName=Attachment&objectEvent=ShowImsPdfPage&pdfFileName="
					+ fileName + "&pdfFilePath=" + filePath + "&userName=" + userName + "&viewTime=" + getCurrTime();
		}else{
			window.parent.contentFrame.src = "<%=basePath%>collection/cases/actions/pdf/viewAttachmentPdf.jsp?objectName=Attachment&objectEvent=ShowImsPdfPage&pdfFileName="
					+ fileName + "&pdfFilePath=" + filePath + "&userName=" + userName + "&viewTime=" + getCurrTime();
		}
	}

	function isIE(){
		var userAgent = navigator.userAgent; //取得浏览器的userAgent字符串
		var isIE = userAgent.indexOf("compatible") > -1 && userAgent.indexOf("MSIE") > -1; //判断是否IE<11浏览器
		var isIE11 = userAgent.indexOf('Trident') > -1 && userAgent.indexOf("rv:11.0") > -1;
		if(isIE || isIE11){
			return true;
		}else{
			return false;
		}
	}
	function getCurrTime() {
		var date = new Date();
		this.year = date.getFullYear();
		this.month = date.getMonth() + 1;
		this.date = date.getDate();
		this.hour = date.getHours() < 10 ? "0" + date.getHours() : date.getHours();
		this.minute = date.getMinutes() < 10 ? "0" + date.getMinutes() : date.getMinutes();
		this.second = date.getSeconds() < 10 ? "0" + date.getSeconds() : date.getSeconds();
		var currentTime = this.year+'-'+this.month + '-' + this.date + ' ' + this.hour + ':' + this.minute + ':' + this.second;
		return currentTime;
	}
</script>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
影像附件展示目录

<ul class="ma">
	<c:forEach items="${imsRootMap}" var="docTypeMap" varStatus="status">
		<li class="subMenu" title="点击展示图片集" onclick="viewJpg('<c:out value="${docTypeMap.key}" />','<%=session.getAttribute("username")%>')">
			<c:out value="${docTypeMap.key}" />
		</li>
		<ul>
			<c:forEach items="${docTypeMap.value['pdf']}" var="file">
				<li>
					&nbsp;&nbsp;<a href="javascript:void(0)" onclick="viewPdf('<c:out value="${file['url']}"/>','<c:out value="${imsFilePath}"/>','<%=session.getAttribute("username")%>');"><c:out value="${file['name']}" /></a>
				</li>
			</c:forEach>
		</ul>
	</c:forEach>
</ul>

</body>
</html>