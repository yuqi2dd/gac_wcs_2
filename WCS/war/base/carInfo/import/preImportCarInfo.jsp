<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script language="javascript">
var TABLE_NAME = "<fmt:message key='CarInfo.ImportCarInfo'/>";

function importFile(taskCategoryId,assignMethod,queryType){
	var file = $("#file1").val();
	if(file==null || file==""){
		alert("<fmt:message key="Attachment.FileSelect"/>");
	}else{
		var str = file.lastIndexOf(".");
		var newStr = file.substring(str);
		if(newStr==".xls" || newStr==".xlsx"){
			var importUrl = "<%=basePath%>/base/carInfo/import/importCarInfoResult.jsp?objectName=CarInfo&objectEvent=ImportCollection";
			importUrl = importUrl + "&taskCategoryId="+taskCategoryId+"&type="+assignMethod+"&queryType="+queryType;
			
			showWait(true);
			
			form1.action = importUrl;
			form1.submit();
			
			this.window.close();
		}else{
			alert("<fmt:message key="FileFormatError"/>");	
		}
	}
}

function showWait(show){
	if(show){
		document.getElementById("wait").style.visibility ="visible";
		document.getElementById("wait").style.cursor = "wait";
	} else {
		document.getElementById("wait").style.visibility = "hidden";
	}
}
</script>
<BR>
<form name="form1" method="post" enctype="multipart/form-data"  action="">
	<table class="dataTable table-striped table-hover table-border">
		<tbody>
		<tr>
			<td class="tdTitle" colspan="3" align="right"><a href="<%=basePath%>base/blank.jsp?objectName=CarInfo&objectEvent=DownloadTemp"><fmt:message key='downloadLitigaTemp'/></a>&nbsp; </td>
		</tr>
		<tr>
			<td class="tdTitle"><font color="red">*</font><fmt:message key="Attachment.FileSelect"/></td>
			<td>
				<input id="file1" name="file1" type="file" size="40"/>
			</td>
			<td><button type="button" onclick="importFile('<c:out value="${taskCategoryId}" />','<c:out value="${type}" />','<c:out value="${queryType}" />')" class="btn <%=TABLE_COLOR%>"><fmt:message key='import'/></button></td>
		</tr>
	</tbody>
	</table>
</form>

<!-- Import Result detail -->
<div id="importResultDiv" name="importResultDiv">
	<c:out value="${errStr }"/>
</div>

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