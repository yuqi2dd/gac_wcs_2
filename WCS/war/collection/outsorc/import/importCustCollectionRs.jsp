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
	document.form1.action="<%=basePath%>collection/outsorc/import/preImportCustCollection.jsp?objectName=OutImportExport&objectEvent=ImportCollection";
	showWait(true);
	form1.submit();   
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
<table class="dataTable table-striped table-hover table-border">
		<tbody>
		<tr>
			<td align="center">
				<c:out value="${errStr}"/>
			</td>
			<td><a href="<%=basePath %>collection/outsorc/import/preImportCustCollection.jsp?objectName=OutImportExport&objectEvent=PreImport"><fmt:message key='Back'/></a></button></td>
		</tr>
	</tbody>
	</table>
<!-- --------------------------------Operation Button------------------------------------------------ -->

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>