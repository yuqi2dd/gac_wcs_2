<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script language="javascript">
var TABLE_NAME = "<fmt:message key='agent.ImportCustomAction'/>";

var formaction = 'agentcommissionlist.jsp?objectName=AgentCommission&objectEvent=AddCommission';
 	function validateFile(){
		 var isIE = /msie/i.test(navigator.userAgent) && !window.opera;
		var filePath = document.form1.file1.value;
		var companyId = document.form1.companyId.value;
		var settlementAmt = document.form1.settlementAmt.value;
		var settlementMonth = document.form1.settlementMonth.value;
		if(filePath==false) {
			alert('<fmt:message key="Attachment.Upload.FileValidMsg" />');
			return;
		}
		var fileSize = 0;
		if (isIE && !document.form1.file1.files) {
	      var fileSystem = new ActiveXObject("Scripting.FileSystemObject");
	      var file = fileSystem.GetFile (filePath);
	      fileSize = file.Size;
	    } else {
	     fileSize = document.form1.file1.files[0].size;
	     }
	     var size = fileSize / 1024;
	     if(size>3500){
	      alert("File size more than 3.5 M");
	      return;
	     }
		form1.action = formaction + "&companyId=" + companyId + "&settlementAmt=" + settlementAmt+ "&settlementMonth=" + settlementMonth;
		var confirmResult = window.confirm('<fmt:message key="Attachment.Upload.ConfirmMsg" />');
		if(confirmResult) {
			form1.submit();
		}
		//form1.reset();
	}

function del(fileName){
	if(confirm('<fmt:message key="removeFile"/> ' + fileName + ' ?')){
		var input = document.getElementsByName('fileName')[0].value;
		document.getElementsByName('fileName')[0].value = fileName;
		document.form1.action="./preImportCustAction.jsp?objectName=importCustAction&objectEvent=DeleteFile";

		form1.submit();
	}
}
function importFile(){
	//var input = document.getElementsByName('fileName')[0].value;
	//document.getElementsByName('fileName')[0].value = fileName;
	var file = $("#file1").val();
	if(file==null || file==""){
		alert("<fmt:message key="Attachment.FileSelect"/>");
	}else{
		var str = file.lastIndexOf(".");
		var newStr = file.substring(str).toLowerCase();
		if(newStr==".xls" || newStr==".xlsx"){
			document.form1.action="<%=basePath%>collection/outsorc/import/importCustCollectionRs.jsp?objectName=OutImportExport&objectEvent=ImportCollection";
			showWait(true);
			form1.submit();
		}else{
			alert("<fmt:message key="FileFormatError"/>");	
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
			<td class="tdTitle" colspan="3" align="right"><a href="<%=basePath%>base/blank.jsp?objectName=OutImportExport&objectEvent=DownloadTemp"><fmt:message key='downloadTemplate'/></a>&nbsp; </td>
		</tr>
		<tr>
			<td class="tdTitle"><font color="red">*</font><fmt:message key="Attachment.FileSelect"/></td>
			<td>
				<input id="file1" name="file1" type="file" size="40"/>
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