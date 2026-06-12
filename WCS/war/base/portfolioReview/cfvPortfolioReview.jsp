<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
 	var TABLE_NAME = "CFV Portfolio review";
 	
 	var taskId = '<c:out value="${taskId}"/>';
 	var caseId = '<c:out value="${caseId}"/>';
 	var contractNo = '<c:out value="${contractNo}"/>';
 	var portfolioType = '<c:out value="${portfolioType}"/>';
 	
 	function goPage(stage, pTaskId){
 	    if(pTaskId!=undefined && pTaskId!=null){
 	       taskId = pTaskId;
 	    }
 		var url = "<%=basePath%>base/portfolioReview/cfvPortfolioReview.jsp?objectName=portfolio&objectEvent=PortfolioReview";
 		if(portfolioType==2){
 		  url = "<%=basePath%>base/portfolioReview/outsrcPortfolioReview.jsp?objectName=portfolio&objectEvent=PortfolioReview";
 		}
 		else if(portfolioType==3){
 		  url = "<%=basePath%>base/portfolioReview/litigPortfolioReview.jsp?objectName=portfolio&objectEvent=PortfolioReview";
 		}
 		if(stage!=0){
	      window.location = url + "&caseId="+caseId +"&contractNo="+contractNo+"&taskId="+taskId+"&portfolioType="+portfolioType+"&stage="+stage;
	    }
	    else{
	      window.location = url + "&caseId="+caseId +"&contractNo="+contractNo+"&taskId="+taskId+"&portfolioType="+portfolioType;
	    }
 	}
 	
 	function validateForm(){
	   var rules={
			   ptpAmount:{minLength: 0,maxLength:15,type:"money"},
			   odDays:{minLength: 0,maxLength:6,type:"int"},
			   odAmount:{minLength: 0,maxLength:15,type:"money"},
			   retAmount:{minLength: 0,maxLength:15,type:"money"},
			   retAmountSum:{minLength: 0,maxLength:15,type:"money"},
			   addrOfCar:{minLength: 0,maxLength:80,type:"string"},
			   nextAction :{minLength: 0,maxLength:500,type:"string"},
			   otherInfo:{minLength: 0,maxLength:500,type:"string"}
			};
			
		if(!validateField(rules)){
		   return false;
		}
		
		return true;
	 }   
	 
	 function submitform(){
		 if(validateForm()){
			 form1.submit();
		 }
	 }
	 
	 function loadSelStage(){
		 var ret = confirm("页面将重新载入，未保存的内容将会丢失！");
		 if(ret){
			 form1.action = "cfvPortfolioReview.jsp?objectName=portfolio&objectEvent=PreAddPortfolio&portfolioType=1";
			 form1.submit();
		 }
	 }
</script>

<body>
<c:set var="language">
	<c:choose>
		<c:when test="${sessionScope.language=='zh_CN'}">zh-cn</c:when>
		<c:when test="${sessionScope.language=='zh_TW'}">zh-tw</c:when>
		<c:when test="${sessionScope.language=='en_EN'}">en</c:when>
	</c:choose>
</c:set>
	<div class="page-content">
		<div class="portlet colors">			
			<table class="dataTable table-striped table-hover table-border">
				<thead>
					<tr class="header">
							<th>任务队列</th>
					        <th>Portfolio时间区间</th>
							<th>Portfolio时间</th>	
							<th>实地催收员</th>
							<th>案件分派日期</th>
							<th>家访日期</th>
							<th>检查日期</th>
							<th>承诺还款日期</th>
							<th>承诺还款金额</th>
							<th>逾期天数</th>
							<th>逾期金额</th>
							<th>回款金额</th>
							<th>累计回款金额</th>	
							<th><fmt:message key ='Operation'/></th>					
					</tr>
				</thead>
				<tbody>
				 <c:forEach var="_row" items="${thisObj.pager.pageData}"  varStatus="vt">
					<tr>
						<td align="center"><c:out value="${_row['task_category_name'] }"/></td>
					    <td align="center"><c:out value="${_row['pfStartTime'] }"/> -> <c:out value="${_row['pfEndTime'] }"/></td>
					    <td align="center"><fmt:formatDate value="${_row['portfolio_time'] }" pattern="yyyy-MM-dd"/></td>
						<td align="center"><c:out value="${_row['CFV_person'] }"/></td>
						<td align="center"><fmt:formatDate value="${_row['assign_time'] }" pattern="yyyy-MM-dd"/></td>
						<td align="center"><fmt:formatDate value="${_row['CFV_time'] }" pattern="yyyy-MM-dd"/></td>
						<td align="center"><fmt:formatDate value="${_row['check_time'] }" pattern="yyyy-MM-dd"/></td>
						<td align="center"><fmt:formatDate value="${_row['PTP_due_date'] }" pattern="yyyy-MM-dd"/></td>
						<td align="center"><c:out value="${_row['PTP_amount'] }"/></td>
						<td align="center"><c:out value="${_row['od_days'] }"/></td>
						<td align="center"><c:out value="${_row['od_amount'] }"/></td>
						<td align="center"><c:out value="${_row['ret_amount'] }"/></td>
						<td align="center"><c:out value="${_row['ret_amount_sum'] }"/></td>
						<td align="center"><a href="javascript:goPage(<c:out value="${_row['stage']}" />, '<c:out value="${_row['task_id']}" />')">
		<fmt:message key='View'/></a></td>
					</tr>
				  </c:forEach>
				</tbody>
			</table>
			<%--
			<c:if test="${operation=='Add'}"><button onclick="goPage(0)" class="btn default"><fmt:message key ='Add'/></button></c:if>
			<c:if test="${operation=='Update'}"><button onclick="goPage(0)" class="btn default"><fmt:message key ='Update'/></button></c:if>
			 --%>
			 <br/>
		 
		     <!-- 表单开始 -->
		     <div style="color:red" align="center"><c:out value="${errorMsg}"/></div>
			<form name="form1" id="form1" action="cfvPortfolioReview.jsp?objectName=portfolio&objectEvent=SavePortfolio&portfolioType=1"  method="post" onsubmit="return validateForm();">
			    <input type="hidden" name="taskId" value="<c:out value="${taskId}"/>"/>
			    <input type="hidden" name="caseId" value="<c:out value="${caseId}"/>"/>
			    <input type="hidden" name="portfolioType" value="<c:out value="${portfolioType}"/>"/>
			    <input type="hidden" name="contractNo" value="<c:out value="${contractNo}"/>"/>
				<table class="dataTable table-striped table-hover table-border">
						<tr>
							<td class="tdTitle">Portfolio 时间区间</td>
							<td class="inputTexd">
							  <select name="stage" id="stage" onchange="loadSelStage()">
								  <c:forEach var="items" items="${stageMap}">
									 <option <c:if test="${cfvPortfolio.id.stage==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
							</td>
							<td class="tdTitle">实地催收员</td>
					        <td class="inputTexd"><c:out value="${cfvPersonName}"/></td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">案件分派日期</td>
					        <td class="inputTexd"><fmt:formatDate value="${cfvPortfolio.assignTime}" pattern="yyyy-MM-dd"/></td>
					       <td class="tdTitle">家访日期</td>
					        <td class="inputTexd"><input type="text" id="cfvTime" name="cfvTime" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})" value='<fmt:formatDate value="${cfvPortfolio.cfvTime}" pattern="yyyy-MM-dd"/>' /></td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">检查日期</td>
					        <td class="inputTexd"><input type="text" id="checkTime" name="checkTime" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})" value='<fmt:formatDate value="${cfvPortfolio.checkTime}" pattern="yyyy-MM-dd"/>' /></td>
					       <td class="tdTitle">承诺还款日期</td>
					        <td class="inputTexd"><input type="text" id="ptpDueDate" name="ptpDueDate" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"  value='<fmt:formatDate value="${cfvPortfolio.ptpDueDate}" pattern="yyyy-MM-dd"/>'/></td>
					    </tr>
					   
					   <tr>
					       <td class="tdTitle">承诺还款金额</td>
					        <td class="inputTexd"><input type="text" id="ptpAmount" name="ptpAmount" value='<c:out value="${cfvPortfolio.ptpAmount}"/>'/></td>
					       <td class="tdTitle">逾期天数</td>
					        <td class="inputTexd"><input type="text" id="odDays" name="odDays" value='<c:out value="${cfvPortfolio.odDays}"/>'/></td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">逾期金额</td>
					        <td class="inputTexd"><input type="text" id="odAmount" name="odAmount" value='<c:out value="${cfvPortfolio.odAmount}"/>'/></td>
					       <td class="tdTitle">回款金额</td>
					        <td class="inputTexd"><input type="text" id="retAmount" name="retAmount" value='<c:out value="${cfvPortfolio.retAmount}"/>'/></td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">累计回款金额</td>
					       <td class="inputTexd"><input type="text" id="retAmountSum" name="retAmountSum" value='<c:out value="${cfvPortfolio.retAmountSum}"/>'/></td>
					       
					       <td class="tdTitle">是否见到客户</td>
					       <td class="inputTexd">
					           <select name="metCustomer" id="metCustomer">
								  <c:forEach var="items" items="${yesNoMap}">
									 <option <c:if test="${cfvPortfolio.metCustomer==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					       </td>					       
					    </tr>
					    
					    <tr>
					       <td colspan="4">
						       <%-- 地址标识维护开始 (参考flagmaintain.jsp)--%>
						       <table class="dataTable table-striped table-hover table-border">
								<tbody>
									<tr>
										<td width="20%" colspan="2">地址有效性标识</td>
										<c:forEach items="${addrConCode}" var="row">
											<td width="10%"><c:out value="${row['VALUE']}"/></td>
										</c:forEach>
									</tr>
									<tr>
										<td rowspan="3"><fmt:message key="HomeAddress"/></td>
										<td><input class="cb1" type="checkbox" name="homeaddr1_avl" id="homeaddr1_avl"><fmt:message key="CaseSumNew.bpMain.businessPartnerNme"/></td>
										<c:forEach items="${addrConCode}" var="row">
											<td><input type="radio" name="ha1" class="ha1" value="<c:out value="${row['ID']}"/>"/></td>
										</c:forEach>
									</tr>
									<tr>
										<td><input class="cb1" type="checkbox" name="homeaddr2_avl" id="homeaddr2_avl"><fmt:message key="coborrower"/></td>
										<c:forEach items="${addrConCode}" var="row">
											<td><input type="radio" name="ha2" class="ha2" value="<c:out value="${row['ID']}"/>"/></td>
										</c:forEach>
									</tr>
									<tr>
										<td><input class="cb1" type="checkbox" name="homeaddr3_avl" id="homeaddr3_avl"><fmt:message key="guarantor"/></td>
										<c:forEach items="${addrConCode}" var="row">
											<td><input type="radio" name="ha3" class="ha3" value="<c:out value="${row['ID']}"/>"/></td>
										</c:forEach>
									</tr>
									
									<tr>
										<td rowspan="3"><fmt:message key="UnitAddress"/></td>
										<td><input class="cb1" type="checkbox" name="workaddr1_avl" id="workaddr1_avl"><fmt:message key="CaseSumNew.bpMain.businessPartnerNme"/></td>
										<c:forEach items="${addrConCode}" var="row">
											<td><input type="radio" name="wa1" class="wa1" value="<c:out value="${row['ID']}"/>"/></td>
										</c:forEach>
									</tr>
									<tr>
										<td><input class="cb1" type="checkbox" name="workaddr2_avl" id="workaddr2_avl"><fmt:message key="coborrower"/></td>
										<c:forEach items="${addrConCode}" var="row">
											<td><input type="radio" name="wa2" class="wa2" value="<c:out value="${row['ID']}"/>"/></td>
										</c:forEach>
									</tr>
									<tr>
										<td><input class="cb1" type="checkbox" name="workaddr3_avl" id="workaddr3_avl" ><fmt:message key="guarantor"/></td>
										<c:forEach items="${addrConCode}" var="row">
											<td><input type="radio" name="wa3" class="wa3" value="<c:out value="${row['ID']}"/>"/></td>
										</c:forEach>
									</tr>
								</tbody>
							   </table>
						       <%-- 地址标识维护结束 --%>
					       </td>
					       
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">是否见到车辆</td>
					        <td class="inputTexd">
					           <select name="sawCar" id="sawCar">
								  <c:forEach var="items" items="${yesNoMap}">
									 <option <c:if test="${cfvPortfolio.sawCar==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					        </td>
					       <td class="tdTitle">车辆地点</td>
					        <td class="inputTexd"><input type="text" id="addrOfCar" maxlength='80' name="addrOfCar" value='<c:out value="${cfvPortfolio.addrOfCar}"/>'/></td>
					    </tr>
					    
					    <tr>
					        <td class="tdTitle">车辆现状</td>
					        <td class="inputTexd">
					          <select name="statusOfCar" id="statusOfCar">
								  <c:forEach var="items" items="${carStatusMap}">
									 <option <c:if test="${cfvPortfolio.statusOfCar==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					        </td>
					       <td class="tdTitle">是否转到收车</td>
					       <td class="inputTexd">
					         <select name="toReclaimCar" id="toReclaimCar">
								  <c:forEach var="items" items="${yesNoMap}">
									 <option <c:if test="${cfvPortfolio.toReclaimCar==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					        </td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">收车日期</td>
					       <td class="inputTexd"><input type="text" name="reclaimCarDate" id="reclaimCarDate" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})" value='<fmt:formatDate value="${cfvPortfolio.reclaimCarDate}" pattern="yyyy-MM-dd"/>' /></td>
					       <td class="tdTitle">是否欺诈</td>
					       <td class="inputTexd">
					         <select name="isFraud" id="isFraud">
								  <c:forEach var="items" items="${yesNoMap}">
									 <option <c:if test="${cfvPortfolio.isFraud==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					       </td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">下一步行动计划</td>
					        <td class="inputTexd"><textarea name="nextAction" id="nextAction" rows="6" cols="50" class="fiveoo"><c:out value="${cfvPortfolio.nextAction}"/></textarea></td>
					       <td class="tdTitle">其他信息</td>
					        <td class="inputTexd"><textarea name="otherInfo" id="otherInfo" rows="6" cols="50" class="fiveoo"><c:out value="${cfvPortfolio.otherInfo}"/></textarea></td>
					    </tr>
				</table>
				<div class="form-actions">
					<button type="button" onclick="submitform();"
						class="btn">
						<fmt:message key="Save" />
					</button>					
				</div>
			</form>
		     <!-- 表单结束 -->
		</div>
	</div>
	
	<div style="height:160px;"></div>
	
	<script>
	      jQuery(document).ready(function() {
			$(".cb1").click(function(){
				var r=$(this).parent().parent().find("input:radio");
				if ($(this).attr("checked")!="checked"){
					r.attr("disabled","disabled");
				}else{
					r.removeAttr("disabled");
				}
		});});
		
	
		jQuery(document).ready(function() { 
		
	     	  if("<c:out value="${CaseFlag.homeAddr1FlagOn}"/>"=="Y"){	
	     	   $("#homeaddr1_avl").attr("checked","checked");
	     	   $(".ha1[value='<c:out value="${CaseFlag.homeAddr1Flag}"/>']").attr("checked","checked");
	     	   }else 
	     	   $(".ha1").attr("disabled","disabled");
	     	  	      
	      	  if("<c:out value="${CaseFlag.homeAddr2FlagOn}"/>"=="Y"){
	     	     $("#homeaddr2_avl").attr("checked","checked");
	     	 	 $(".ha2[value='<c:out value="${CaseFlag.homeAddr2Flag}"/>']").attr("checked","checked");
	     	 }else 
	   	  	 $(".ha2").attr("disabled","disabled");
	   	  	 
		       if("<c:out value="${CaseFlag.homeAddr3FlagOn}"/>"=="Y"){
	         $("#homeaddr3_avl").attr("checked","checked");
	         $(".ha3[value='<c:out value="${CaseFlag.homeAddr3Flag}"/>']").attr("checked","checked");
	       }else 
	       	$(".ha3").attr("disabled","disabled");
		      
	      	  
	      	 if("<c:out value="${CaseFlag.workAddr1FlagOn}"/>"=="Y"){
	     	  	$("input[name='workaddr1_avl']").attr("checked","checked");
	     	  	$(".wa1[value='<c:out value="${CaseFlag.workAddr1Flag}"/>']").attr("checked","checked");
	     	  	} else 
	     	  	$(".wa1").attr("disabled","disabled");
	
	     	  if("<c:out value="${CaseFlag.workAddr2FlagOn}"/>"=="Y"){
	     	  	$("input[name='workaddr2_avl']").attr("checked","checked");
	     	  	$(".wa2[value='<c:out value="${CaseFlag.workAddr2Flag}"/>']").attr("checked","checked");
	     	  	} else 
	     	  	$(".wa2").attr("disabled","disabled");
	     	  	
	     	  if("<c:out value="${CaseFlag.workAddr3FlagOn}"/>"=="Y"){
	     	  	$("input[name='workaddr3_avl']").attr("checked","checked");
	     	  	$(".wa3[value='<c:out value="${CaseFlag.workAddr3Flag}"/>']").attr("checked","checked");
	     	  	} else 
	     	  	$(".wa3").attr("disabled","disabled");
	      	      	  
	   	  });
	
	 </script>
</body>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
