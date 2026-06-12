<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
 	var TABLE_NAME = "诉讼 Portfolio review";
 	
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
			   otherItems:{minLength: 0,maxLength:500,type:"string"},
			   communicationInfo:{minLength: 0,maxLength:500,type:"string"},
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
			 form1.action = "litigPortfolioReview.jsp?objectName=portfolio&objectEvent=PortfolioReview&portfolioType=3";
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
							<th>代理商</th>
							<th>案件分派日期</th>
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
						<td align="center"><c:out value="${_row['position_name'] }"/></td>
						<td align="center"><fmt:formatDate value="${_row['assign_time'] }" pattern="yyyy-MM-dd"/></td>						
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
			
			
			<button type="button"
			onclick="window.location.href='<%=basePath%>base/portfolioReview/portfolioList.jsp?objectName=portfolio&objectEvent=GetPortfolioList'"
			class="btn default">
			  <fmt:message key="Back" />
		   </button>
		   --%>
		   <br/>
		   <!-- 表单开始 -->
			<div style="color:red" align="center"><c:out value="${errorMsg}"/></div>
			<form name="form1" id="form1" action="litigPortfolioReview.jsp?objectName=portfolio&objectEvent=SavePortfolio&portfolioType=3"  method="post" onsubmit="return validateForm();">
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
									 <option <c:if test="${litigPortfolio.id.stage==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
							</td>
							<td class="tdTitle">代理商名字</td>
					        <td class="inputTexd"><c:out value="${theAgentName}"/></td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">案件分派日期</td>
					        <td class="inputTexd"><fmt:formatDate value="${litigPortfolio.assignTime}" pattern="yyyy-MM-dd"/></td>
					       <td class="tdTitle">检查日期</td>
					        <td class="inputTexd"><input type="text" id="checkTime" name="checkTime" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})" value='<fmt:formatDate value="${litigPortfolio.checkTime}" pattern="yyyy-MM-dd"/>' /></td>
					    </tr>
					    
					    <tr>		       
					       <td class="tdTitle">承诺还款日期</td>
					        <td class="inputTexd"><input type="text" id="ptpDueDate" name="ptpDueDate" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"  value='<fmt:formatDate value="${litigPortfolio.ptpDueDate}" pattern="yyyy-MM-dd"/>'/></td>
					        <td class="tdTitle">承诺还款金额</td>
					        <td class="inputTexd"><input type="text" id="ptpAmount" name="ptpAmount" value='<c:out value="${litigPortfolio.ptpAmount}"/>'/></td>
					    </tr>
					   
					   <tr>		       
					       <td class="tdTitle">逾期天数</td>
					        <td class="inputTexd"><input type="text" id="odDays" name="odDays" value='<c:out value="${litigPortfolio.odDays}"/>'/></td>
					        <td class="tdTitle">逾期金额</td>
					        <td class="inputTexd"><input type="text" id="odAmount" name="odAmount" value='<c:out value="${litigPortfolio.odAmount}"/>'/></td>
					    </tr>
					    
					    <tr>		       
					       <td class="tdTitle">回款金额</td>
					        <td class="inputTexd"><input type="text" id="retAmount" name="retAmount" value='<c:out value="${litigPortfolio.retAmount}"/>'/></td>
					        <td class="tdTitle">累计回款金额</td>
					        <td class="inputTexd"><input type="text" id="retAmountSum" name="retAmountSum" value='<c:out value="${litigPortfolio.retAmountSum}"/>'/></td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">诉讼/仲裁材料提交</td>
					       <td class="inputTexd">
					          <select name="litigFileSubmitted" id="litigFileSubmitted">
								  <c:forEach var="items" items="${yesNoMap}">
									 <option <c:if test="${litigPortfolio.litigFileSubmitted==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					        </td>
					        
					       <td class="tdTitle">诉讼/仲裁立案</td>
					        <td class="inputTexd">
					          <select name="litigRegistered" id="litigRegistered">
								  <c:forEach var="items" items="${yesNoMap}">
									 <option <c:if test="${litigPortfolio.litigRegistered==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					        </td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">诉讼/仲裁开庭</td>
					        <td class="inputTexd">
					          <select name="courtSessionOpened" id="courtSessionOpened">
								  <c:forEach var="items" items="${yesNoMap}">
									 <option <c:if test="${litigPortfolio.courtSessionOpened==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					        </td>
					       <td class="tdTitle">诉讼/仲裁裁决</td>
					       <td class="inputTexd">
					           <select name="litigAdjudicated" id="litigAdjudicated">
								  <c:forEach var="items" items="${yesNoMap}">
									 <option <c:if test="${litigPortfolio.litigAdjudicated==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					       </td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">诉讼/仲裁裁决时间</td>
					        <td class="inputTexd">
					          <input type="text" id="litigAdjuTime" name="litigAdjuTime" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})" value='<fmt:formatDate value="${litigPortfolio.litigAdjuTime}" pattern="yyyy-MM-dd"/>' />
					        </td>
					       <td class="tdTitle">诉讼/仲裁执行材料提交</td>
					       <td class="inputTexd">
					           <select name="exeFileSubmitted" id="exeFileSubmitted">
								  <c:forEach var="items" items="${yesNoMap}">
									 <option <c:if test="${litigPortfolio.exeFileSubmitted==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					       </td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">诉讼/仲裁执行立案</td>
					        <td class="inputTexd">
					           <select name="executionRegistered" id="executionRegistered">
								  <c:forEach var="items" items="${yesNoMap}">
									 <option <c:if test="${litigPortfolio.executionRegistered==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					        </td>
					       <td class="tdTitle">诉讼/仲裁执行裁定</td>
					        <td class="inputTexd">
					           <select name="excecutionAdjudicated" id="excecutionAdjudicated">
								  <c:forEach var="items" items="${yesNoMap}">
									 <option <c:if test="${litigPortfolio.excecutionAdjudicated==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
								   </c:forEach>
							  </select>
					        </td>
					    </tr>
					    
					    <tr>
					        <td class="tdTitle">法院/仲裁委员会通知的其他事项</td>
					        <td class="inputTexd">
					           <textarea name="otherItems" id="otherItems" rows="6" cols="50" class="fiveoo"><c:out value="${litigPortfolio.otherItems}"/></textarea>
					        </td>
					       <td class="tdTitle">近期与法院/仲裁委员会沟通情况</td>
					       <td class="inputTexd">
					           <textarea name="communicationInfo" id="communicationInfo" rows="6" cols="50" class="fiveoo"><c:out value="${litigPortfolio.communicationInfo}"/></textarea>
					        </td>
					    </tr>
					    
					    <tr>
					       <td class="tdTitle">下一步行动计划</td>
					        <td class="inputTexd"><textarea name="nextAction" id="nextAction" rows="6" cols="50" class="fiveoo"><c:out value="${litigPortfolio.nextAction}"/></textarea></td>
					       <td class="tdTitle">其他信息</td>
					        <td class="inputTexd"><textarea name="otherInfo" id="otherInfo" rows="6" cols="50" class="fiveoo"><c:out value="${litigPortfolio.otherInfo}"/></textarea></td>
					    </tr>
				</table>
				<div class="form-actions">
					<button type="button" onclick="submitform();"
						class="btn">
						<fmt:message key="Save" />
					</button>
					<%--
					<button type="button"
						onclick="goPage()"
						class="btn default">
						<fmt:message key="Back" />
					</button>
					 --%>
				</div>
			</form>
			<!-- 表单结束 -->
		</div>
	</div>
		
	<div style="height:160px;"></div>
</body>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
