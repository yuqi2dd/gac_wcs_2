<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
	<script language="JavaScript" src="<%=basePath%>collection/litiga/import/importLitigaInfo.js"></script>
	<script language="JavaScript" src="<%=basePath%>base/carInfo/import/importCarInfo.js"></script>
	<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
	
	<script>
	var ctx = '<%=request.getContextPath() %>';//获取上下文路径
	
	jQuery(function(){
		$("#categoryList").hover(function(){
			$(this).addClass("selected");
			$(this).children("a:eq(0)").addClass("h2-tit");
			$(this).children("ul").show();
		},function(){
			$(this).removeClass("selected");
			$(this).children(".tit").removeClass("h2-tit");
			$(this).children("ul").hide();
		})

	})

function goPage(taskId,caseId,categoryId,contractNo,contractId)
{
	var url = "caseview.jsp?objectName=AgentCaseManager&objectEvent=QueryCase"
    window.location = url + "&taskId="+taskId +"&caseId="+caseId 
    	+ "&categoryId="+categoryId +"&contractNo="+contractNo+"&contractId="+contractId;
}
function beforeGoPage(search){
	var taskCategoryId = search.getQuery("taskCategoryId");
    if(taskCategoryId == null)
    	search = search + "&taskCategoryId="+$("#taskCategoryId").val();
	return search;
}
function getReturnData(){
	var rules = {
		  formName:'form1',
		  bpName:{minLength:0,maxLength:10,type:"string"},
			  contractNo:{minLength:0,maxLength:10,type:"string"},
			  province:{minLength:0,maxLength:10,type:"string"},
			  city:{minLength:0,maxLength:10,type:"string"},
			  actionCode:{minLength:0,maxLength:10,type:"string"},
		  overdueDD1:{minLength:0,maxLength: 10,type:"int"},
		  overdueDD2:{minLength:0,maxLength: 10,type:"int"},
		  outstandingAmt1:{minLength:0,maxLength: 10,type:"money"},
		  outstandingAmt2:{minLength:0,maxLength: 10,type:"money"}
	  };
	validateForm(rules,"","")
}
	</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<div class="page-content" style="padding:0px;">
  <!-- BEGIN portlet -->
  <div class="portlet colors">
	<div class="portlet-row">
    <!-- TASK LIST BEGIN -->   
    <form name="form1" id="form1" action="caselist.jsp?objectName=AgentCaseManager&objectEvent=Query" method="post">
    <div class="queryarea" style="font-size:12px">
    <table class="dataTable table-striped table-hover table-border" >
    	<tr>
    		<td><!-- 当事人 -->
    			<label for="bpName"><fmt:message key="GacBpMain.businessPartnerNme"/></label>
    			<input type="text" name="bpName" id="bpName" style="width:100px;" value="<c:out value='${bpName }'/>" maxlength="20" onblur="validInput_GbkAndChar(this)"/>
   			</td>
    		<td><!-- 合同号 -->
    			<label for="contractNo"><fmt:message key="CaseSum.contractNo"/></label>
    			<input type="text" name="contractNo" id="contractNo" style="width:100px;" value="<c:out value='${contractNo }'/>" maxlength="10" onblur="validInput_CharAndNum(this)"/>
   			</td>
    		<td><!-- 派单时间 -->
    			<label for="createTime"><fmt:message key="to_char(task.create_time,'yyyy-MM-dd')"/></label>
    			<input type="text" name="createTime" id="createTime" style="width:80px;" value="<c:out value='${createTime }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-#{%d+180}'})"/>
   			</td>
    		<td><!-- 省份 -->
    			<label for="province"><fmt:message key="CaseSum.stateNme"/></label>
    			<input type="text" name="province" id="province" style="width:80px;" value="<c:out value='${province }'/>"/>
   			</td>
    		<td><!-- 城市 -->
    			<label for="city"><fmt:message key="CaseSum.cityNme"/></label>
    			<input type="text" name="city" id="city" style="width:100px;" value="<c:out value='${city }'/>"/>
   			</td>
    		<td><!-- 最近行动代码 -->
    			<label for="actionCode"><fmt:message key="CaseSum.lstActionName"/></label>
    			<input type="text" name="actionCode" id="actionCode" style="width:80px;" value="<c:out value='${actionCode }'/>"/>
   			</td>
   		</tr>
    	<tr>
    		<td><!-- 逾期天数区间 -->
    			<label for="overdueDD1"><fmt:message key="CaseSumNew.overdueDD"/></label>
    			<input type="text" name="overdueDD1" id="overdueDD1" style="width:50px;" value="<c:out value='${overdueDD1 }'/>"/>
    			-
    			<input type="text" name="overdueDD2" id="overdueDD2" style="width:50px;" value="<c:out value='${overdueDD2 }'/>"/>
   			</td>
    		<td><!-- 逾期金额区间 -->
    			<label for="outstandingAmt1"><fmt:message key="CaseSum.totalOdAmt"/></label>
    			<input type="text" name="outstandingAmt1" id="outstandingAmt1" style="width:50px;" value="<c:out value='${outstandingAmt1 }'/>"/>
    			-
    			<input type="text" name="outstandingAmt2" id="outstandingAmt2" style="width:50px;" value="<c:out value='${outstandingAmt2 }'/>"/>
   			</td>
   			<td><!-- 核销状态 -->
    			<label for="writeoffStatus"><fmt:message key="CaseSumNew.writeOffFlag"/></label>
    			<select id="writeoffStatus" name="writeoffStatus">
	    			<option value="" <c:if test="${writeoffStatus=='' }">selected</c:if>></option>
    				<option value="Y" <c:if test="${writeoffStatus=='Y' }">selected</c:if>>已核销</option>
    				<option value="W" <c:if test="${writeoffStatus=='W' }">selected</c:if>>待核销</option>
    				<option value="B" <c:if test="${writeoffStatus=='B' }">selected</c:if>>正在申请核销</option>
    				<option value="N" <c:if test="${writeoffStatus=='N' }">selected</c:if>>未核销</option>
   				</select>
			</td>
    		<td><!-- 收车状态 -->
    			<label for="repossStatus"><fmt:message key="CaseSumNew.repossStatus"/></label>
    			<select id="repossStatus" name="repossStatus">
	    			<option value="" <c:if test="${repossStatus=='' }">selected</c:if>></option>
	    			<option value="Y" <c:if test="${repossStatus=='Y' }">selected</c:if>>已收车</option>
					<option value="P" <c:if test="${repossStatus=='P' }">selected</c:if>>已放车</option>
					<option value="N" <c:if test="${repossStatus=='N' }">selected</c:if>>未收车</option>
				</select>
			</td>
    		
			<td><!-- 外包公司 -->
    			<label for="agentId"><fmt:message key="Agent"/></label>
    			<select name="agentId" style="width:150px;">
    				<option value="" selected></option>
    				<c:forEach var="agent" items="${agentList}" varStatus="vt">
    					<option value="<c:out value='${agent.id}'/>" <c:if test="${agentId==agent.id}">selected</c:if>><c:out value="${agent.value }"/></option>
					</c:forEach>
				</select>
			</td>
    		<td><!-- 队列 -->
    			<label for="taskCategoryId"><fmt:message key="TaskType.taskTypeName"/></label>
    			<select name="taskCategoryId" style="width:110px;">
    				<option value="" selected></option>
    				<c:forEach var="cat" items="${catList}" varStatus="vt">
    					<option value="<c:out value='${cat.id}'/>" <c:if test="${taskCategoryId==cat.id}">selected</c:if>><c:out value="${cat.name }"/></option>
					</c:forEach>
   				</select>
			</td>
   		</tr>
		<tr>
			<td><!-- ABS标识 -->
    			 <label for="absFlag"><fmt:message key="ABSFlag"/></label>
    			<select id="absFlag" name="absFlag">
	    			<option value="" <c:if test="${absFlag=='' }">selected</c:if>></option>
    				<option value="Y" <c:if test="${absFlag=='Y' }">selected</c:if>>Y</option>
    				<option value="N" <c:if test="${absFlag=='N' }">selected</c:if>>N</option>
    			</select>
			</td>
		<td colspan="5">
	<fmt:message key="firstOrderField" />
	<select name="firstOrderField">
		<option value="" <c:if test="${firstOrder==''}">selected</c:if>></option>
		<option value="cc.region_cde" <c:if test="${firstOrder=='cc.region_cde'}">selected</c:if>><fmt:message key="CityRegion"/></option>
		<option value="cc.state_cde" <c:if test="${firstOrder=='cc.state_cde'}">selected</c:if>><fmt:message key="CaseSum.stateNme"/></option>
		<option value="cc.city_cde" <c:if test="${firstOrder=='cc.city_cde'}">selected</c:if>><fmt:message key="CaseSum.cityNme"/></option>
		<option value="cc.ptp_result" <c:if test="${firstOrder=='cc.ptp_result'}">selected</c:if>><fmt:message key="CaseSumNew.ptpResult"/></option>
		<option value="contract.EXTERNAL_CONTRACT_NBR" <c:if test="${firstOrder=='contract.EXTERNAL_CONTRACT_NBR'}">selected</c:if>><fmt:message key="CaseSumNew.contractNo"/></option>
		<option value="cc.WRITE_OFF_FLAG" <c:if test="${firstOrder=='cc.WRITE_OFF_FLAG'}">selected</c:if>><fmt:message key="WriteoffStatus"/></option>
		<option value="cc.RESIDE_DUE_PRINCIPAL_AMT" <c:if test="${firstOrder=='cc.RESIDE_DUE_PRINCIPAL_AMT'}">selected</c:if>><fmt:message key="principalOsAmt"/></option>
	</select>
	<select name="firstSort">
		<option value="DESC" <c:if test="${firstSort=='DESC'}">selected</c:if>><fmt:message key="DESC"/></option>
		<option value="ASC" <c:if test="${firstSort=='ASC'}">selected</c:if>><fmt:message key="ASC"/></option>
	</select>
	<fmt:message key="secondOrderField" />
	<select name="secondOrderField">
		<option value="" <c:if test="${secondOrder==''}">selected</c:if>></option>
		<option value="task.appoint_date" <c:if test="${secondOrder=='task.appoint_date'}">selected</c:if>><fmt:message key="CaseSum.actAppointTime"/></option>
		<option value="cc.last_collection_code" <c:if test="${secondOrder=='cc.last_collection_code'}">selected</c:if>><fmt:message key="CaseSum.lstActionName"/></option>
		<option value="cc.last_collection_time" <c:if test="${secondOrder=='cc.last_collection_time'}">selected</c:if>><fmt:message key="CaseSum.lstActionTime"/></option>
		<option value="cc.overdue_dd" <c:if test="${secondOrder=='cc.overdue_dd'}">selected</c:if>><fmt:message key="caseinfo.overdueDD"/></option>
		<option value="cc.total_Od_Amt" <c:if test="${secondOrder=='cc.total_Od_Amt'}">selected</c:if>><fmt:message key="CaseSum.totalOdAmt"/></option>
		<option value="cc.curr_Rental_Id" <c:if test="${secondOrder=='cc.curr_Rental_Id'}">selected</c:if>><fmt:message key="CaseSum.currRentalId"/></option>
	</select>
	<select name="secondSort">
		<option value="DESC" <c:if test="${secondSort=='DESC'}">selected</c:if>><fmt:message key="DESC"/></option>
		<option value="ASC" <c:if test="${secondSort=='ASC'}">selected</c:if>><fmt:message key="ASC"/></option>
	</select>
	<input type="button" class="btn btnSmall colors" value="<fmt:message key='Query'/>" onclick="getReturnData();"/>
	
	<!-- “导入诉讼信息”按钮 -->
	<input type="button" class="btn btnSmall colors" value="<fmt:message key='importLitigaInfo'/>" onclick="importLitigaInfo();"/>
	
	<!-- 车辆处置专员，外包及诉讼专员【岗位】处理任务时  显示“导入车辆信息”按钮 -->
	<c:if test="${iscsuser == true}">
		<input type="button" class="btn btnSmall colors" value="<fmt:message key='importCarInfo'/>" onclick="importCarInfo('<c:out value="${taskCategory.taskCategoryId}" />','<c:out value="${taskCategory.assignMethod}" />','caselist');"/>
	</c:if>	
	
</td>
	</table>
</form>
    <div class="portlet-row page-bar">
         <%@ include file="/basepage/bar/pager_bar.jsp" %>
    </div>	             
	</div>
	<table class="dataTable table-striped table-hover table-border" >
		<thead>
			<tr>
			    <th style="font-weight:normal;font-size:12px;">#</th>
				<th align="center"><fmt:message key="CaseSum.bpMain.businessPartnerNme"/></th>
				<th align="center" style="width:60px;"><fmt:message key="occupation"/></th>
				<th align="center"><fmt:message key="overdueDD"/></th>
				<th align="center"><fmt:message key="CaseSum.totalOdAmt"/></th>
				<th align="center" style="width:60px;"><fmt:message key="financialProductNme"/></th>
				<th align="center" style="width:60px;"><fmt:message key="AssetStyle"/></th>
				<th align="center"><fmt:message key="contractNo"/></th>
				<th align="center"><fmt:message key="stateCde"/></th>
				<th align="center"><fmt:message key="CaseSum.cityNme"/></th>
				<th align="center"><fmt:message key="CaseSum.lstActionName"/></th>
				<th align="center"><fmt:message key="Agent"/></th>
				<th align="center"><fmt:message key="CaseSum.lstActionTime"/></th>
				<th align="center"><fmt:message key="FinancedAmt"/></th>
				<th align="center"><fmt:message key="principalOsAmt"/></th>
				<th align="center"><fmt:message key="CashDepositPct"/></th>
				<th align="center"><fmt:message key="Task.createTime"/></th>
				<th align="center"><fmt:message key="CaseSumNew.ptpResult"/></th>
				<th align="center"><fmt:message key="WriteoffStatus"/></th>
				<th align="center"><fmt:message key="repossStatus"/></th>
				<th align="center"><fmt:message key="ABSFlag"/></th>
			</tr>
			
		</thead>
		<tbody>
    	<c:forEach var="_row" items="${thisObj.pager.pageData}"  varStatus="vt">
			<tr>
				<td width=30  align="center">
					<a href="javascript:goPage('<c:out value="${_row.taskId}" />','<c:out value="${_row.caseId}" />','<c:out value="${_row.taskCategoryId}" />','<c:out value="${_row.contractNbr}" />','<c:out value="${_row.contractId}" />')">
						<fmt:message key="doTask"/>
					</a>
				</td>
				<td align="center" width=40 >
				<div title="<c:out value="${_row['bpName'] }"/>" align="center" style="width:40px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
					<c:out value="${_row['bpName'] }"/>
					</div>
				</td>
				<td align="center" >
				<div title="<c:out value="${_row['occupation'] }"/>" align="center" style="width:60px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
					<c:out value="${_row['occupation'] }"/>
					</div>
				</td>
				<td align="center"><c:out value="${_row['totalODDays'] }"/></td>
				<td align="center"><c:out value="${_row['totalODAmt'] }"/></td>
				<td align="center">
					<div title="<c:out value="${_row['product'] }"/>" align="center" style="width:60px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
					<c:out value="${_row['product'] }"/>
					</div>
				</td>
				<td align="center">
					<div title="<c:out value="${_row['carStyle'] }"/>" align="center" style="width:60px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
					<c:out value="${_row['carStyle'] }"/>
					</div>
				</td>
				<td align="center"><c:out value="${_row['contractNbr'] }"/></td>
				<td align="center">
				<div title="<c:out value="${_row['provinceNme'] }"/>" align="center" style="width:40px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
				<c:out value="${_row['provinceNme'] }"/></div>
				</td>
				<td align="center">
				<div title="<c:out value="${_row['cityNme'] }"/>" align="center" style="width:40px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
				<c:out value="${_row['cityNme'] }"/></div>
				</td>
				<td align="center" width=50><c:out value="${_row['lstActionName'] }"/></td>
				<td align="center" width=80>
				<div title="<c:out value="${_row['agentName'] }"/>" align="center" style="width:80px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
				<c:out value="${_row['agentName'] }"/></div>
				</td>
				<td align="center" width=80>
				<div title="<c:out value="${_row['lstActionTime'] }"/>" align="center" style="width:80px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
				<c:out value="${_row['lstActionTime'] }"/></div>
				</td>
				<td align="center"><c:out value="${_row['financialAmt'] }"/></td>
				<td align="center"><c:out value="${_row['NonreceivablePrin'] }"/></td>
				<td align="center"><c:out value="${_row['DownpaymentPro'] }"/></td>
				<td align="center" style="width:80px;">
				<div title="<c:out value="${_row['createTime'] }"/>" align="center" style="width:80px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
				<c:out value="${_row['createTime'] }"/></div>
				</td>
				<td align="center"><c:out value="${_row['KPTPFlag'] }"/></td>
				<td align="center"><c:out value="${_row['WriteoffStatus'] }"/></td>
				<td align="center"><c:out value="${_row['repossStatus'] }"/></td>
				<td align="center"><c:out value="${_row['absflag'] }"/></td>
			</tr>
		</c:forEach>
		</tbody>
	</table>
    <!-- TASK LIST END -->    
	</div>
	<!-- Pager bat BEGIN -->
    <div class="portlet-row page-bar">
         <%@ include file="/basepage/bar/pager_bar.jsp" %>
    </div>
	<!-- Pager bat END -->
    <!-- END PAGE -->
   </div>
</div>
   <!-- END CONTAINER -->
</body>
<!-- END BODY -->
</html>
    
