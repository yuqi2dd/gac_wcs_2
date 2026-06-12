<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
 <%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<link href="<%=basePath%>ui/scripts/easyui/easyui.css" rel="stylesheet" type="text/css"/>


<link href="<%=basePath%>ui/scripts/easyui1.3.6/themes/gray/easyui.css" rel="stylesheet" type="text/css" />
<link href="<%=basePath%>ui/scripts/easyui1.3.6/themes/icon.css" rel="stylesheet" type="text/css" />
<script src="<%=basePath%>ui/scripts/easyui1.3.6/jquery.easyui.min.js" type="text/javascript"></script>
<script src="<%=basePath%>ui/scripts/easyui1.3.6/locale/easyui-lang-zh_CN.js" type="text/javascript"></script>
<script src="<%=basePath%>ui/scripts/easyui1.3.6/easyloader.js" type="text/javascript"></script>

<script>
	var TABLE_NAME = "批量数据修正审批";

 	var action = '<%=basePath%>base/waiveOff/aprvBatchFinish.jsp?objectName=FeeWaiveoff&objectEvent=';
 	function approve(){
 		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=FeeWaiveoff&objectEvent=ImportCheckIsCancel";
		$.get(url,function(isCancel) {
		isCancel = isCancel.replace(/\r\n/g, '');
				if (isCancel =='Y') {
					alert('存在已取消的修正申请无法再发起审批，请返回重新勾选');
					return;
				} else {
					$("#btnApprove").attr("disabled", "true");
					$("#btnReject").attr("disabled", "true");
					document.form1.action = "<%=basePath%>base/waiveOff/import/approveWaiveOffRs.jsp?objectName=FeeWaiveoff&objectEvent=BatchWaiverImportApprove";
	
					showLoading();
	
					document.form1.submit();
	
					showLoading();
				}
	
			});
	}

	function reject() {
		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=FeeWaiveoff&objectEvent=ImportCheckIsCancel";
		$.get(url,function(isCancel) {
		isCancel = isCancel.replace(/\r\n/g, '');
				if (isCancel =='Y') {
					alert('存在已取消的修正申请无法再发起审批，请返回重新勾选');
					return;
				} else {
					$("#btnApprove").attr("disabled", "true");
					$("#btnReject").attr("disabled", "true");
					document.form1.action = "<%=basePath%>base/waiveOff/import/approveWaiveOffRs.jsp?objectName=FeeWaiveoff&objectEvent=BatchWaiverImportReject";
					document.form1.submit();
			}
	
		});
	}

	function back() {
		window.location = '<%=basePath%>base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=ImportQuery';
 	}
 	
 	//采用jquery easyui loading css效果 
 	function showLoading(){
 	   	$("<div class=\"datagrid-mask\"></div>").css({ display: "block", width: "100%", height: $(document).height() }).appendTo("body");  
 	   	$("<div class=\"datagrid-mask-msg\"></div>").html("正在同步，请稍候。。。").appendTo("body").css({ display: "block", left: ($(document).outerWidth(true) - 190) / 2, top: ($(document).height() - 45) / 2 });
 	    $("<div class=\"datagrid-mask-msg\"></div>").css({zIndex:"99999999999"});
 	 } 
 	 function hideLoading(){ 
 	     $(".datagrid-mask").remove(); 
 	     $(".datagrid-mask-msg").remove();             
 	}
</script>

<form name="form1" action="" method="post">
<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td><fmt:message key="memo" /></td>
			<td><textarea name="comments" rows="4" cols="40" id="comments"></textarea></td>
		</tr>
	</tbody>
</table>

</div>
</form>
<div class="form-actions">
  <button type="button" onclick="approve()" class="btn <%=TABLE_COLOR%>" id="btnApprove"><fmt:message key="Approve"/></button>
  <button type="button" onclick="reject()" class="btn <%=TABLE_COLOR%>" id="btnReject"><fmt:message  key="Reject"/></button>
   <button type="button" onclick="back()" class="btn default"><fmt:message key="Back"/></button>
   <c:if test="${overMaxWaiveAmt == 'Y'&&isCheck=='N'}">
			<font color="red"><fmt:message key="overmaxWaiveAmt" />
			</font>
	</c:if>
	<c:if test="${overMaxWaiveAmt == 'B'}">
		<font color="red"><fmt:message key="transToBank" />
		</font>
	</c:if>
</div>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
