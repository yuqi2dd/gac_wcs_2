<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
    <!-- 引入水印功能 -->
    <%@include file="/basepage/module/watermark.jsp" %>
	<!-- 引入脱敏，但无小眼睛组件 -->
	<%@include file="/basepage/module/desensitization_no_eye.jsp" %>

	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
	<script language="JavaScript" src="<%=basePath%>collection/litiga/import/importLitigaInfo.js"></script>
	<script language="JavaScript" src="<%=basePath%>base/carInfo/import/importCarInfo.js"></script>
	<script src="<%=basePath%>ui/scripts/validation/validateInput.js" type="text/javascript"></script>
	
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

/* 	jQuery(function(){
		changeInputArea();
		$("#queryValue").attr("value","<c:out value='${queryValue}'/>");
		$("#queryValue2").attr("value","<c:out value='${queryValue2}'/>");
		$("#queryField").change(function(){
		changeInputArea();
	})}) */
	
	function goPage(rownum,taskId,caseId,categoryId,contractNo,contractId)
	{
		var url = "taskview.jsp?objectName=TaskManager&objectEvent=QueryTask"
	    window.location = url + "&taskId="+taskId +"&caseId="+caseId 
	    	+ "&categoryId="+categoryId +"&contractNo="+contractNo+"&contractId="+contractId+"&rownum="+rownum;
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
			  overdueDD1:{minLength:0,maxLength:10,type:"int"},
			  overdueDD2:{minLength:0,maxLength: 10,type:"int"},
			  outstandingAmt1:{minLength:0,maxLength: 10,type:"money"},
			  outstandingAmt2:{minLength:0,maxLength: 10,type:"money"},
			  scoreCard1:{minLength:0,maxLength: 1000,type:"int"},
			  scoreCard2:{minLength:0,maxLength: 1000,type:"int"}
		 };
		validateForm(rules,"","");
	}
	
	// 全选/取消全选功能
	function toggleSelectAll() {
		var selectAll = document.getElementById('selectAll');
		var checkboxes = document.querySelectorAll('.task-checkbox');
		
		for (var i = 0; i < checkboxes.length; i++) {
			checkboxes[i].checked = selectAll.checked;
		}
		
		updateBatchButton();
	}
	
	// 更新批量按钮状态
	function updateBatchButton() {
		var checkedBoxes = document.querySelectorAll('.task-checkbox:checked');
		var batchBtn = document.getElementById('batchApplyBtn');
		
		if (checkedBoxes.length > 0) {
			batchBtn.disabled = false;
			batchBtn.value = '批量脱敏申请 (' + checkedBoxes.length + ')';
		} else {
			batchBtn.disabled = true;
			batchBtn.value = '批量脱敏申请';
		}
	}
	
	// 批量脱敏申请
	function batchDesensitizationApply() {
		var checkedBoxes = document.querySelectorAll('.task-checkbox:checked');
		
		if (checkedBoxes.length === 0) {
			alert('请先选择要申请脱敏的任务');
			return;
		}
		
		// 收集选中的合同号
		var contractNos = [];
		for (var i = 0; i < checkedBoxes.length; i++) {
			var contractNo = checkedBoxes[i].getAttribute('data-contract-no');
			if (contractNo && contractNo.trim() !== '') {
				contractNos.push(contractNo);
			}
		}
		
		if (contractNos.length === 0) {
			alert('选中的任务中没有有效的合同号');
			return;
		}
		
		// 显示确认对话框
		if (!confirm('确定要为 ' + contractNos.length + ' 个合同申请脱敏吗？\n合同号：' + contractNos.join(', '))) {
			return;
		}
		
		// 发送批量申请请求
		submitBatchApplication(contractNos);
	}
	
	// 提交批量申请
	function submitBatchApplication(contractNos) {
		// 显示加载提示
		var batchBtn = document.getElementById('batchApplyBtn');
		var originalText = batchBtn.value;
		batchBtn.disabled = true;
		batchBtn.value = '申请中...';
		$.ajax({
			url: '<%=basePath%>base/ajaxpage.jsp',
			type: 'POST',
			data: {
				objectName: 'DesensitizationAuth',
				objectEvent: 'BatchApply',
				contractNos: contractNos.join(','),
			},
			success: function(result) {
				result = result.replace(/\r\n/g, '');
				console.log('批量申请结果:', result);
				
				try {
					var response = JSON.parse(result);
					if (response.success) {
						alert('批量申请成功！\n成功：' + response.successCount + ' 个\n失败：' + response.failCount + ' 个' +
							  (response.failMessages ? '\n失败原因：' + response.failMessages.join(', ') : ''));
						
						// 清除选中状态
						clearAllSelections();
					} else {
						alert('批量申请失败：' + (response.message || '未知错误'));
					}
				} catch (e) {
					console.error('解析响应失败:', e, result);
					// 简单处理：如果包含SUCCESS就认为成功
					if (result.indexOf('SUCCESS') !== -1) {
						alert('批量申请已提交，请等待审批');
						clearAllSelections();
					} else {
						alert('批量申请失败：' + result);
					}
				}
			},
			error: function() {
				alert('网络请求失败，请稍后重试');
			},
			complete: function() {
				// 恢复按钮状态
				batchBtn.disabled = false;
				batchBtn.value = originalText;
				updateBatchButton();
			}
		});
	}
	
	// 清除所有选中状态
	function clearAllSelections() {
		document.getElementById('selectAll').checked = false;
		var checkboxes = document.querySelectorAll('.task-checkbox');
		for (var i = 0; i < checkboxes.length; i++) {
			checkboxes[i].checked = false;
		}
		updateBatchButton();
	}
	
	// 页面加载完成后绑定事件
	$(document).ready(function() {
		// 绑定全选按钮事件
		$('#selectAll').change(toggleSelectAll);
		
		// 绑定单个复选框事件
		$(document).on('change', '.task-checkbox', function() {
			// 检查是否所有复选框都被选中
			var totalCheckboxes = $('.task-checkbox').length;
			var checkedCheckboxes = $('.task-checkbox:checked').length;
			
			$('#selectAll').prop('checked', totalCheckboxes === checkedCheckboxes);
			
			updateBatchButton();
		});
		
		// 初始化按钮状态
		updateBatchButton();
	});
	</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
<div class="page-content" style="padding:0px;">
  <!-- BEGIN portlet -->
  <div class="portlet colors">
  	<!-- BEGIN Category Title-->
	<div class="portlet-row">
         <div class="CategoryTree">
         	<ul>
				<li id="categoryList">
					<a href="#" class="tit"><c:out value="${taskCategory.taskCategoryNameCn}"/></a>
					<ul>
				<c:forEach var="cat" items="${categoryCount}" varStatus="vt">
						<li><a href="tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList&taskCategoryId=<c:out value="${cat['task_category_id']}" />&type=<c:out value="${cat['type']}" />"><c:out value="${cat['task_category_name_cn']}" /></a><i>(<span title="total"><c:out value="${cat['taskcount']}" /></span>:<span style="color:red" title="new task"><c:out value="${cat['newtask']}" /></span>/<span style="color:green" title="handled"><c:out value="${cat['handled']}" /></span>)</i><i><c:out value="${cat['type']}" /></i></li>
				</c:forEach>
					</ul>
				</li>
				
			</ul>
         </div>
    </div>
    <!-- BEGIN order by-->
    <div class="portlet-row">
    <form name="form1" id="form1" action="tasklist.jsp?objectName=TaskManager&objectEvent=QueryTaskList" method="post">
	<input type="hidden" id="taskCategoryId" name="taskCategoryId" value="<c:out value="${taskCategory.taskCategoryId}"/>"/>
	<input type="hidden" id="type" name="type" value="<c:out value="${type}"/>"/>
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
    			<input type="text" name="createTime" id="createTime" style="width:100px;" value="<c:out value='${createTime }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-#{%d+180}'})"/>
   			</td>
    		<td><!-- 省份 -->
    			<label for="province"><fmt:message key="CaseSum.stateNme"/></label>
    			<input type="text" name="province" id="province" style="width:100px;" value="<c:out value='${province }'/>"/>
   			</td>
    		<td><!-- 城市 -->
    			<label for="city"><fmt:message key="CaseSum.cityNme"/></label>
    			<input type="text" name="city" id="city" style="width:100px;" value="<c:out value='${city }'/>"/>
   			</td>
    		<td><!-- 最近行动代码 -->
    			<label for="actionCode"><fmt:message key="CaseSum.lstActionName"/></label>
    			<input type="text" name="actionCode" id="actionCode" style="width:100px;" value="<c:out value='${actionCode }'/>"/>
   			</td>
   		</tr>
    	<tr>
    		<td><!-- 逾期天数 -->
    			<label for="overdueDD1"><fmt:message key="CaseSumNew.overdueDD"/></label>
    			<input type="text" name="overdueDD1" id="overdueDD1" style="width:50px;" value="<c:out value='${overdueDD1}'/>"/>
    			-
    			<input type="text" name="overdueDD2" id="overdueDD2" style="width:50px;" value="<c:out value='${overdueDD2}'/>"/>
   			</td>
    		<td><!-- 逾期金额 -->
    			<label for="outstandingAmt1"><fmt:message key="CaseSum.totalOdAmt"/></label>
    			<input type="text" name="outstandingAmt1" id="outstandingAmt1" style="width:50px;" value="<c:out value='${outstandingAmt1 }'/>"/>
    			-
    			<input type="text" name="outstandingAmt2" id="outstandingAmt2" style="width:50px;" value="<c:out value='${outstandingAmt2 }'/>"/>
   			</td>
			<td><!-- M1催收评分 -->
				<label for="scoreCard1"><fmt:message key="CaseSumNew.scoreCard"/></label>
				<input type="text" name="scoreCard1" id="scoreCard1" style="width:50px;" value="<c:out value='${scoreCard1}'/>"/>
				-
				<input type="text" name="scoreCard2" id="scoreCard2" style="width:50px;" value="<c:out value='${scoreCard2}'/>"/>
			</td>
			<td><!-- M2风险等级 -->
				<label for="m2RiskLevel"><fmt:message key="m2RiskLevel"/></label>
				<select id="m2RiskLevel" name="m2RiskLevel">
					<option value="" <c:if test="${m2RiskLevel=='' }">selected</c:if>></option>
					<option value="Y" <c:if test="${m2RiskLevel=='Y' }">selected</c:if>>Y</option>
					<option value="N" <c:if test="${m2RiskLevel=='N' }">selected</c:if>>N</option>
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
			<td><!-- 联合贷标识 -->
				<label for="jlFlag"><fmt:message key="jlFlag"/></label>
				<select id="jlFlag" name="jlFlag">
					<option value="" <c:if test="${jlFlag=='' }">selected</c:if>></option>
					<option value="Y" <c:if test="${jlFlag=='Y' }">selected</c:if>>Y</option>
					<option value="N" <c:if test="${jlFlag=='N' }">selected</c:if>>N</option>
				</select>
			</td>
			<%--
    		<td><!-- 核销标识 -->
    			<label for="writeoffStatus"><fmt:message key="CaseSumNew.writeOffFlag"/></label>
    			<select id="writeoffStatus" name="writeoffStatus">
	    			<option value="" <c:if test="${writeoffStatus=='' }">selected</c:if>></option>
    				<option value="Y" <c:if test="${writeoffStatus=='Y' }">selected</c:if>>已核销</option>
    				<option value="W" <c:if test="${writeoffStatus=='W' }">selected</c:if>>待核销</option>
    				<option value="B" <c:if test="${writeoffStatus=='B' }">selected</c:if>>正在申请核销</option>
    				<option value="N" <c:if test="${writeoffStatus=='N' }">selected</c:if>>未核销</option>
   				</select>
			</td>
			<td><!-- 用户id-->
    			<label for="userId"><fmt:message key="UserID"/></label>
    			<input type="text" name="userId" id="userId" style="width:100px;" value="<c:out value='${userId}'/>"/>
   			</td>
    		<td><!-- ABS标识 -->
    			 <label for="absFlag"><fmt:message key="ABSFlag"/></label>
    			<select id="absFlag" name="absFlag">
	    			<option value="" <c:if test="${absFlag=='' }">selected</c:if>></option>
    				<option value="Y" <c:if test="${absFlag=='Y' }">selected</c:if>>Y</option>
    				<option value="N" <c:if test="${absFlag=='N' }">selected</c:if>>N</option>
    			</select>
			</td>
			--%>
   		</tr>
		<tr>
		<c:if test="${taskCategory.taskCategoryId == 'LIT_INTRNL' || taskCategory.taskCategoryId == 'OUT_LAWYER'}">
		    <td><!-- 诉讼阶段标识 -->
    		    <label for="lawstep"><fmt:message key="lawsuit.lawstep"/></label>
    				<select name="lawstep" id="lawstep">
			         <c:forEach var="ft" items="${lawStepMap}">
				        <option <c:if test="${lawstep==ft.key}">selected</c:if> value="<c:out value="${ft.key}"/>"><c:out value="${ft.value}"/></option>
			        </c:forEach>
			</select>
		</td>
			</td>
		</c:if>
		<td colspan="6"><!-- 一级排序 -->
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
		<option value="cc.risk_level" <c:if test="${firstOrder=='cc.risk_level'}">selected</c:if>><fmt:message key="riskCode"/></option>
		<option value="task.create_time" <c:if test="${firstOrder=='task.create_time'}">selected</c:if>><fmt:message key="Task.createTime"/></option>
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
	<input type="button" class="btn btnSmall colors" value="<fmt:message key='Query'/>" onclick="getReturnData()"/>
	
	<!-- 批量脱敏申请按钮 -->
	<input type="button" class="btn btnSmall colors" value="批量脱敏申请" onclick="batchDesensitizationApply()" id="batchApplyBtn" disabled/>
	
	<!-- 内部诉讼队列或外包律所队列 显示"导入诉讼信息"按钮 -->
	<c:if test="${taskCategory.taskCategoryId == 'LIT_INTRNL' || taskCategory.taskCategoryId == 'OUT_LAWYER'}">
		<input type="button" class="btn btnSmall colors" value="<fmt:message key='importLitigaInfo'/>" onclick="importLitigaInfo();"/>
	</c:if>
	
	<!-- 车辆处置专员，外包及诉讼专员【岗位】处理任务时  显示“导入车辆信息”按钮 -->
	<c:if test="${iscsuser == true}">
		<input type="button" class="btn btnSmall colors" value="<fmt:message key='importCarInfo'/>" onclick="importCarInfo('<c:out value="${taskCategory.taskCategoryId}" />','<c:out value="${taskCategory.assignMethod}" />','tasklist');"/>
	</c:if>	
</td>
</tr>
	</table>
	</form>
    </div>
    <!-- END order by -->
    <!-- END Category Title-->
    <div class="portlet-row page-bar">
         <%@ include file="/basepage/bar/pager_bar.jsp" %>
    </div>
	<div class="portlet-row">
    <!-- TASK LIST BEGIN -->                    
    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
	<table class="dataTable table-striped table-hover table-border" >
		<thead>
			<tr>
			    <th style="text-align:center;font-weight:normal;font-size:12px;width:30px;">
			        <input type="checkbox" id="selectAll" title="全选/取消全选"/>
			    </th>
			    <th style="text-align:center;font-weight:normal;font-size:12px;">#</th>
		   	<c:forEach var="_hdr" items="${_fields}">
		   	   <%-- 不显示'首付比例' --%>
		   	   <c:if test="${_hdr.name!='DownpaymentPro'}">
		   	       <c:choose>
					<c:when test="${_hdr.name=='lawstep'}">
					   <c:if test="${taskCategory.taskCategoryId == 'LIT_INTRNL' || taskCategory.taskCategoryId == 'OUT_LAWYER'}">
				       <th align="center" style="text-align:center;font-weight:normal;font-size:12px;width:26px;" ><c:out value="${_hdr.showName}" /></th>
				       </c:if>
			       </c:when>
			       <c:when test="${_hdr.name=='outsourceFlag'}">
					   <c:if test="${outsflag== 'Y'}">
				       <th align="center" style="text-align:center;font-weight:normal;font-size:12px;width:26px;" ><c:out value="${_hdr.showName}" /></th>
				       </c:if>
			       </c:when>
			       <c:when test="${_hdr.name=='absFlag'}">
			       	   <c:choose>
			       	   		<c:when test="${paralFlag== 'Y'}">
			       	   			<th align="center" style="text-align:center;font-weight:normal;font-size:12px;width:26px;" ><fmt:message key="parallelFlag"/></th>
			       	   		</c:when>
			       	   		<c:otherwise>
			       	   			<th align="center" style="text-align:center;font-weight:normal;font-size:12px;width:26px;" ><fmt:message key="absFlag"/></th>
			       	   		</c:otherwise>
			       	   </c:choose>
				       
			       </c:when>
			       
			       <c:when test="${_hdr.name=='repairStatus'}">
					   <c:if test="${isInfoRepair== 'true'}">
				       <th align="center" style="text-align:center;font-weight:normal;font-size:12px;width:26px;" ><c:out value="${_hdr.showName}" /></th>
				       </c:if>
			       </c:when>
			       <c:when test="${_hdr.name=='ptpTime'}">
					   <c:if test="${isCFVPosition== 'true'}">
				       <th align="center" style="text-align:center;font-weight:normal;font-size:12px;width:26px;" ><c:out value="${_hdr.showName}" /></th>
				       </c:if>
			       </c:when>
					<c:otherwise>
					  <th align="center" style="text-align:center;font-weight:normal;font-size:12px;<c:if test='${_hdr.name=="occupation"||_hdr.name=="product"||_hdr.name=="carStyle"||_hdr.name=="occupation"}'>width:60px;</c:if>"><c:out value="${_hdr.showName}" /></th>
					</c:otherwise>
					</c:choose>
			   </c:if>
			</c:forEach>
			</tr>
		</thead>
		<tbody>
    	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt" >
    	<c:if test="${_row.COLOR == 'R'}">
    		<tr style="background-color: red; ">
    	</c:if>
		<c:if test="${_row.COLOR == 'Y'}">
    		<tr style="background-color: yellow; ">
    	</c:if>
    	<c:if test="${_row.COLOR == 'N'}">
    		<tr>
    	</c:if>
				<td width=30 height=25 align="center">
					<input type="checkbox" name="taskCheckbox" class="task-checkbox" 
					       value="<c:out value="${_row.contractNbr}" />" 
					       data-contract-no="<c:out value="${_row.contractNbr}" />"
					       data-task-id="<c:out value="${_row.taskId}" />"
					       data-case-id="<c:out value="${_row.caseId}" />"/>
				</td>
				<td width=30 height=25 align="center">
					<a href="javascript:goPage('<c:out value="${_row.rownum}" />','<c:out value="${_row.taskId}" />','<c:out value="${_row.caseId}" />','<c:out value="${_row.taskCategoryId}" />','<c:out value="${_row.contractNbr}" />','<c:out value="${_row.contractId}" />')">
						<fmt:message key="doTask"/>
					</a>
				</td>
			<c:forEach var="_hdr" items="${_fields}">
			  <%-- 不显示'首付比例' --%>	
			  <c:if test="${_hdr.name!='DownpaymentPro'}">
			  <c:choose>
			     <c:when test="${_hdr.name=='lawstep'}">
			        <c:if test="${taskCategory.taskCategoryId == 'LIT_INTRNL' || taskCategory.taskCategoryId == 'OUT_LAWYER'}">
			          <td><div title="<c:out value="${lawStepMap[_row[_hdr.name]] }"/>" align="center" style="width:24px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
			          <c:out value="${lawStepMap[_row[_hdr.name]]}" />
			         </div>
					</td>
			        </c:if>
			     </c:when>
			     <c:when test="${_hdr.name=='absFlag'}">
			     <c:choose>
			     	<c:when test="${paralFlag == 'Y'}">
			         <c:choose>
			         <c:when test="${_row.parallelFlag=='Y'}">
					   <td class="tdRed">
					   <div title="Y" align="center" style="width:12px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
			              Y
				          </div>
				       </td>
					 </c:when>
					 <c:otherwise>
					   <td>  
					   <div title="N" align="center" style="width:12px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
			               N
				          </div>
				       </td> 
					 </c:otherwise>
					 </c:choose>
					 </c:when>
					 <c:otherwise>
					 	<td><c:out value="${_row[_hdr.name]}"/></td>
					 </c:otherwise>	 
					 </c:choose>
					         
			     </c:when>
			     <c:when test="${_hdr.name=='outsourceFlag'}">
			     <c:if test="${outsflag == 'Y'}">
			         <c:choose>
			         <c:when test="${_row.outsourceFlag=='A'}">
					   <td class="tdRed">
					   <div title="Y" align="center" style="width:12px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
			              Y
				          </div>
				       </td>
					 </c:when>
					 <c:otherwise>
					   <td>  
					   <div title="N" align="center" style="width:12px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
			               N
				          </div>
				       </td> 
					 </c:otherwise>
					 </c:choose>
					 </c:if>	         
			     </c:when>
			      <c:when test="${_hdr.name=='repairStatus'}">
						<c:if test="${isInfoRepair == 'true'}">
						<td>  
						<div title="<c:out value="${_row[_hdr.name]}"/>" style="width:42px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
			              <c:out value="${_row[_hdr.name]}"/>
			              </div>
				       </td> 
						</c:if>
					</c:when>
					<c:when test="${_hdr.name=='ptpTime'}">
						<c:if test="${isCFVPosition == 'true'}">
						<td>  
						<div title="<c:out value="${_row[_hdr.name]}"/>" style="width:42px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
			              <c:out value="${_row[_hdr.name]}"/>
			              </div>
				       </td> 
						</c:if>
					</c:when>
			     <c:when test="${_hdr.name=='lstActionTime'}">
			       <td> 
			       <div title="<c:out value="${_row[_hdr.name]}"/>" align="center" style="width:78px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;" >
			             <fmt:formatDate value="${_row[_hdr.name]}" pattern="MM-dd HH:mm" />
				    </div>
				    </td>
			     </c:when>
				  <c:when test="${_hdr.name=='riskLevel' || _hdr.name=='scoreCard' || _hdr.name=='m2RiskLevel' || _hdr.name=='m2ScoreCard'}">
					  <td>
						  <div title="<c:out value="${_row[_hdr.name]}"/>" style="width:42px;text-align:center;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">
							  <c:out value="${_row[_hdr.name]}" default="无" />
						  </div>
					  </td>
				  </c:when>
			     <c:otherwise>
					<c:choose>
					<c:when test="${_hdr.name=='appointTime'&&_row.isOverAppointDate=='Y'}">
					<td class="tdRed">
					</c:when>
					<c:when test="${_hdr.name=='absFlag'&&_row.absFlag=='Y'}">
					<td class="tdRed">
					</c:when>
					<c:when test="${_hdr.name=='repossStatus'&&_row.repossStatus=='已收车'}">
					<td class="tdRed">
					</c:when>
					<c:when test="${_hdr.name=='jlFlag'&&_row.jlFlag=='Y'}">
					<td class="tdRed">
					</c:when>
					<c:otherwise>
					<td>
					</c:otherwise>
					</c:choose>
					
						<div title="<c:out value="${_row[_hdr.name] }"/>" align="center"
						<c:choose><c:when test="${_hdr.name=='occupation'||_hdr.name=='product'||_hdr.name=='carStyle'||_hdr.name=='dealerName'}">
						style="width:58px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"
						</c:when>
						<c:when test="${ _hdr.name=='createTime' || _hdr.name=='appointTime'}">
						style="width:84px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"
						</c:when>
						<c:when test="${_hdr.name=='bpName'}">style="width:55px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"</c:when>
						<c:when test="${_hdr.name=='regionName'}">style="width:80px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"</c:when>
						<c:when test="${_hdr.name=='provinceNme'}">style="width:40px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"</c:when>
						<c:when test="${_hdr.name=='cityNme'}">style="width:40px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"</c:when>
						<c:when test="${_hdr.name=='lstActionName'}">style="width:42px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"</c:when>
						<c:when test="${_hdr.name=='WriteoffStatus'}">style="width:26px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"</c:when>
						<c:when test="${_hdr.name=='repossStatus'}">style="width:26px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"</c:when>
						<c:when test="${_hdr.name=='absFlag' ||_hdr.name=='appointTime'}">style="width:10px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"</c:when>
						<c:when test="${_hdr.name=='repairStatus'}">style="width:42px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;"</c:when>
						</c:choose>>
							<%@ include file="/base/std/field_list_viewer.inc"%>
						</div>
					</td>
				</c:otherwise>
				</c:choose>
			  </c:if>
			</c:forEach>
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
    
