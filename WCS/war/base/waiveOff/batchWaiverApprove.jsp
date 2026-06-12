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
 	var TABLE_NAME = "Batch waiver approval";
 	
 	// 查看减免历史
 	function viewWaiverHis(){
 	  var params = '&procInstId=<c:out value="${procInstId}"/>';
 	  
	  parent.parent.showDialog(window,800,450,"费用减免历史","<%=basePath%>base/waiveOff/waiverHistory.jsp?objectName=FeeWaiveoff&objectEvent=WaiverHistory"+params);
 	}
 	
 	var action = '<%=basePath%>base/waiveOff/aprvBatchFinish.jsp?objectName=FeeWaiveoff&objectEvent=';
 	function approve(){
 		var isOverMaxAmt='<c:out value="${overMaxWaiveAmt}"/>';
 		var approver=document.getElementById("approver").value;
 		if((approver==null||""==approver)&&"N"!=isOverMaxAmt){
 			alert('下一级别审批人，不可为空。如无法选择审批人，请联系系统管理员！');
			return;
 		}
 		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=FeeWaiveoff&objectEvent=CheckIsCancel&procInstId=<c:out value="${procInstId}"/>";
		$.get(url,function(isCancel) {
		isCancel = isCancel.replace(/\r\n/g, '');
				if (isCancel =='Y') {
					alert('该费用减免已取消申请，无法再发起审批');
					return;
				} else {
					if ('<c:out value="${approveStage}"/>' != '1' && '<c:out value="${isImport}"/>' != 'Y') {
						if (document.getElementById("approver").value == '') {
							alert('<fmt:message key="Approver" /><fmt:message key="NotNull" />');
							return;
						}
					}
	
					$("#btnApprove").attr("disabled", "true");
					$("#btnReject").attr("disabled", "true");
					action = action + 'BatchWaiverApprove';
					document.form1.action = action;
	
					showLoading();
	
					document.form1.submit();
	
					showLoading();
				}
	
			});
	}

	function reject() {
		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=FeeWaiveoff&objectEvent=CheckIsCancel&procInstId=<c:out value="${procInstId}"/>";
		$.get(url,function(isCancel) {
		isCancel = isCancel.replace(/\r\n/g, '');
				if (isCancel =='Y') {
					alert('该费用减免已取消申请，无法再发起拒绝');
					return;
				} else {
					$("#btnApprove").attr("disabled", "true");
					$("#btnReject").attr("disabled", "true");
					action = action + 'BatchWaiverReject';
					document.form1.action = action;
					document.form1.submit();
			}
	
		});
	}

	function back() {
		if ('<c:out value="${isImport}"/>' == 'Y') {
			window.location = '<%=basePath%>base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=ImportQuery';
		}else{
			window.location = '<%=basePath%>base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query';
		}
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
<input type="hidden"  name="procInstId" value="<c:out value="${procInstId}"/>"/>
<input type="hidden"  name="overMaxWaiveAmt" value="<c:out value="${overMaxWaiveAmt}"/>"/>
<!-- BEGIN Category Title-->
<div class="portlet-row">

<table class="dataTable table-striped table-hover table-border">
	  
	<tbody>	  
		<tr>
			<td><fmt:message key="CaseSum.bpMain.businessPartnerNme" /></td>
			<td><c:out value="${customerName}"/> &nbsp;<a href="javascript:viewWaiverHis()">查看历史减免</a></td> 
		</tr>
		<tr>
			<td colspan="2" align="center">申请减免列表
			</td>
		</tr>
		<tr>
			<td colspan="2">
			   <%--减免项列表 --%>
			   <table class="dataTable table-striped table-hover table-border">
				  <thead>
					  <tr>
					  		<th><fmt:message key="CaseSum.contractNo" /></th>
						    <th align="center">金额类型</th>
						    <th>金额</th>
							<th>减免百分比</th>				
							<th>减免金额</th>				
					  </tr>
				  </thead>
				  
				  <tbody>
				    <c:forEach items="${waiverlist}" var="waiver">
					     <tr>
					        <td>
					        <c:out value="${waiver[1]}"/>
					        </td>
							<td>
							    <c:if test="${waiver[0].waiveType =='1'}"><fmt:message key="feeWaiveOff" /></c:if>
								<c:if test="${waiver[0].waiveType =='2'}"><fmt:message key="rentalOverInst" /></c:if>
								<c:if test="${waiver[0].waiveType =='3'}"><fmt:message key="rentalInst" /></c:if>
								<c:if test="${waiver[0].waiveType =='4'}"><fmt:message key="packagePrincipal" /></c:if>
								<c:if test="${waiver[0].waiveType =='5'}"><fmt:message key="packageInterest" /></c:if>
								<c:if test="${waiver[0].waiveType =='6'}"><fmt:message key="packageCharge" /></c:if>
								<c:if test="${waiver[0].waiveType =='7'}"><fmt:message key="wcsInterest" /></c:if>
								<c:if test="${waiver[0].waiveType =='8'}"><fmt:message key="wcsCharge" /></c:if>
							</td>
							<td><c:out value="${waiver[0].amtWhenWaive}"/></td>
							<td><c:out value="${waiver[0].waivePercent}"/></td>
							<td><c:out value="${waiver[0].waiveAmt}"/></td>
						 </tr>
				    </c:forEach>
				  </tbody>
				</table> 
			</td>
		</tr>
		
		<tr>
			<td>总<fmt:message key="waiveAmt" /></td>
			<td><fmt:formatNumber value="${totalWaiveAmt}" pattern="#0.00"/></td>
		</tr>
		<tr>
			<td><fmt:message key="waiveReason" /></td>
			<td><c:out value="${waiveReason}"/></td>
		</tr>
		
		<tr>
			<td><fmt:message key="Approver" /></td>
			<td>
				<select name="approver" id="approver">
				<c:if test="${overMaxWaiveAmt != 'N'}">
			    <c:forEach items="${userList}" var="user">
			    	<option value="<c:out value="${user[0].userId}"/>:<c:out value="${user[1]}"/>"><c:out value="${user[0].userNameI18N}"/></option>
			    </c:forEach>
			    </c:if>
			    </select>
			</td>
		</tr>
		<tr>
			<td><fmt:message key="memo" /></td>
			<td><textarea name="comments" rows="4" cols="40" id="comments"></textarea></td>
		</tr>
	</tbody>
	</table>

</div>
</form>
<div class="form-actions">
   <%-- <button type="button" class="btn colors" onclick="window.location.href='orgnew.jsp?objectName=Org&objectEvent=PreAdd&parentOrgId=<c:out value="${record.orgId}"/>'"><fmt:message key="Add"/></button>   --%> 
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
