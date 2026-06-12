<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "SME-批量核销申请";
</script>
<script language="javascript">
function importFile(){
	var file1 = $("#file1").val();
	var file2 = $("#file2").val();
	if(file1==null || file1==""){
		alert("核销审批材料不可为空，请选择核销审批文件！");
	}
	else if(file2==null || file2==""){
		alert("批量核销申请文件不可为空，请选择核销审批文件！");
	}
	else{
		var filePath1 = document.form1.file1.value;//上传路径
		var filePath2 = document.form1.file2.value;//上传路径
		if(filePath1.lastIndexOf('\\') > 0){
	     	filePath1 = filePath1.substring(filePath1.lastIndexOf('\\')+1,filePath1.length);
	     }
		var str = file2.lastIndexOf(".");
		var newStr = file2.substring(str);
		if(newStr==".xls" || newStr==".xlsx"){//判断批量核销申请文件的文件格式
			document.form1.action="<%=basePath%>base/writeoff/SMEbatchWriteoffRs.jsp?objectName=SMEBatchWriteoff&objectEvent=BatchImport&realName="+escape(encodeURIComponent(filePath1));
			//showWait(true);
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
			<td class="tdTitle" colspan="5" align="right"><a href="<%=basePath%>base/blank.jsp?objectName=SMEBatchWriteoff&objectEvent=DownloadTemp"><fmt:message key='downloadTemplate'/></a>&nbsp; </td>
		</tr>
		<tr>
			<td class="tdTitle"><font color="red">*</font>核销审批材料</td>
			<td>
				<input id="file1" name="file1" type="file" size="40"/>
			</td>
			<td class="tdTitle"><font color="red">*</font>批量核销申请文件</td>
			<td>
				<input id="file2" name="file2" type="file" size="40"/>
			</td>
			<td><button type="button" onclick="importFile()" class="btn <%=TABLE_COLOR%>"><fmt:message key='import'/></button></td>
		</tr>
		<tr>
			<td class="tdTitle" colspan="5" align="right"><a href="<%=basePath%>base/writeoff/SMEbatchWriteoffRs.jsp?objectName=SMEBatchWriteoff&objectEvent=QueryBatchRs">查看已批量上传核销文件的核销列表</a>&nbsp; </td>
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