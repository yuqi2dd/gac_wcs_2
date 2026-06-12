<%@ page language="java" import="java.util.*" pageEncoding="GBK"%>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple
%>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<fmt:setLocale value='zh_CN'/>
<script language="javascript">
	var TABLE_NAME = "核销后批量数据修正申请";

	function importFile(){
		//var input = document.getElementsByName('fileName')[0].value;
		//document.getElementsByName('fileName')[0].value = fileName;

		var isIE = /msie/i.test(navigator.userAgent) && !window.opera;
		var approveFile = document.form1.file2.value;
		if(approveFile==false) {
			alert("请选择修正审批表！");
			return;
		}
		var fileSize = 0;
		if (isIE && !document.form1.file2.files) {
			try{
				var fileSystem = new ActiveXObject("Scripting.FileSystemObject");
			}catch(e){
				alert('<fmt:message key="addToTrustedSite" />!');
			}
			fileSize = fileSystem.GetFile (approveFile).Size;
		} else {
			fileSize = document.form1.file2.files[0].size;
		}
		var size = fileSize / 1024 / 1024;
		if(size>15){
			alert("修正审批表过大，超出15M");
			return;
		}
		if(approveFile.lastIndexOf('\\') > 0){
			approveFile = approveFile.substring(approveFile.lastIndexOf('\\')+1,approveFile.length);
		}
		var now = new Date();
		var year = now.getFullYear();       //年
		var month = now.getMonth() + 1;     //月
		var day = now.getDate();            //日
		var date = year + "-";
		if(month < 10) date += "0";
		date += month + "-";
		if(day < 10) date += "0";
		date += day;
		if(approveFile.substring(0,approveFile.lastIndexOf(".")) != "batchdataapproval_"+date){
			alert("请上传正确的审批表：batchdataapproval_"+date);
			return;
		}

		var applyFile = $("#file1").val();
		if(applyFile==null || applyFile==""){
			alert("请选择修正申请文件！");
		}else{
			var str = applyFile.lastIndexOf(".");
			var newStr = applyFile.substring(str);
			if(newStr==".xls" || newStr==".xlsx"){
				document.form1.action="<%=basePath%>base/waiveOff/import/importWaiveOffRs.jsp?objectName=FeeWaiveoff&objectEvent=ImportWoBatchWaiveOff&approveFileName=" + escape(encodeURIComponent(approveFile));
				showWait(true);
				form1.submit();
			}else{
				alert("修正申请文件格式不符合，请重新上传！");
			}
		}
	}


	function showWait(show)
	{
		if(show)
		{
			//alert(show);
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
	}
</script>
<BR>
<form name="form1" method="post" enctype="multipart/form-data"  action="">
	<table class="dataTable table-striped table-hover table-border">
		<tbody>
		<tr>
			<td class="tdTitle"><font color="red">*</font>修正申请文件</td>
			<td>
				<input id="file1" name="file1" type="file" size="40"/>
			</td>
			<td class="tdTitle"><font color="red">*</font>修正审批表</td>
			<td>
				<input id="file2" name="file2" type="file" size="40"/>
			</td>
			<td><button type="button" onclick="importFile()" class="btn <%=TABLE_COLOR%>"><fmt:message key='import'/></button></td>
		</tr>
		</tbody>
	</table>
</form>
<!-- --------------------------------Operation Button------------------------------------------------ -->


<div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%">
	<table width="100%" height="100%">
		<tr align="center" valign="middle">
			<td>
				<table width="169" height="62" bgcolor="#ffff80" style="FILTER: Alpha(Opacity=75);width: 169px; height: 62px">
					<tr align="center" valign="middle">
						<td><fmt:message key="PleaseWaiting"/></td>
					</tr>
				</table>
			</td>
		</tr>
	</table>
</div>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>