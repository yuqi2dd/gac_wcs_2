<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script language="javascript">
function importFile(){
	var file = $("#file1").val();
	if(file==null || file==""){
		alert("<fmt:message key="Attachment.FileSelect"/>");
	}else{
		var outsocName = document.form1.outsocName.value;//外包公司名称
		var filePath = document.form1.file1.value;//上传路径
		var str = file.lastIndexOf(".");
		var newStr = file.substring(str);
		if(newStr==".xls" || newStr==".xlsx"){
			document.form1.action="<%=basePath%>base/infoRepair/importOutRepair.jsp?objectName=ImportOutRepair&objectEvent=ImportRepair&outsocName="+outsocName;
			showWait(true);
			form1.submit();
		}else{
			alert("<fmt:message key="FileFormatError"/>");	
		}
	}
}


	function showWait(show){
		if(show)
		{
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
			<td class="tdTitle" colspan="5" align="right"><a href="<%=basePath%>base/blank.jsp?objectName=ImportOutRepair&objectEvent=DownloadTemp"><fmt:message key='downloadTemplate'/></a>&nbsp; </td>
		</tr>
		<tr>
			<td class="tdTitle"><font color="red">*</font>选择外包公司</td>
			<td>
				<select id="outsocName" name="outsocName">
					<c:forEach var="outsoc" items="${outsocList}" varStatus="vs">
						<option value="<c:out value="${outsoc['agent_name']}"/>"><c:out value="${outsoc['agent_name']}"/></option>
					</c:forEach>
				</select>
				<span style="color: red;">*</span>
			</td>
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