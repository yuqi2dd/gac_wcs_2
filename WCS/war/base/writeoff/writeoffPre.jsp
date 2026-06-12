<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script language="javascript">
var TABLE_NAME = "<fmt:message key='writeOffInfoPre'/>";

function importFile(){
	//var input = document.getElementsByName('fileName')[0].value;
	//document.getElementsByName('fileName')[0].value = fileName;
	var file = $("#file1").val();
	if(file==null || file==""){
		alert("<fmt:message key="Attachment.FileSelect"/>");
	}else{
		var str = file.lastIndexOf(".");
		var newStr = file.substring(str);
		if(newStr==".xls" || newStr==".xlsx"){
			document.form1.action="<%=basePath%>base/writeoff/writeoffPre.jsp?objectName=WriteoffExport&objectEvent=ImportCollection&exportType="+form1.exportType.value;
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
    <c:if test="${error == 'Y'}">
		<font color="red"><c:out value="${errorMsg}"></c:out></font>
	</c:if>
<table class="dataTable table-striped table-hover table-border">
		<tbody>
		<tr>
			<td class="tdTitle" colspan="4" align="right"><a href="<%=basePath%>base/blank.jsp?objectName=WriteoffExport&objectEvent=DownloadTemp"><fmt:message key='downloadTemplate'/></a>&nbsp; </td>
		</tr>
		<tr>
		<td class="tdTitle">
		 <div align="center">
		   <span>
			<font color="red">*</font>
			<fmt:message key="Attachment.Type" />
		   </span>
	     </div>
         </td>
        <td>
	      <select id="exportType" name="exportType" >
		  
			 	<option value="exportDdpayment"><fmt:message key="tab_Ddpayment" /></option>
			    <option value="exportyPreBill"><fmt:message key="writeOffPreBill" /></option>
			  <option value="writeOffDoc"><fmt:message key="writeoff.doc" /></option>
			  <option value="collRec"><fmt:message key="CollRec" /></option>
	      </select>
         </td>
		
			<td class="tdTitle"><font color="red">*</font><fmt:message key="Attachment.FileSelect"/></td>
			<td>
				<input id="file1" name="file1" type="file" size="40"/>
			<button type="button" onclick="importFile()" class="btn <%=TABLE_COLOR%>"><fmt:message key='export'/></button></td>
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