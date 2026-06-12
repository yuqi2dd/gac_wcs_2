<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script>
 	var TABLE_NAME ="<fmt:message key='portfolioList'/>";
 	/*
 	function goPage(caseId,contractNo,taskId,portfolioType){
 	    
 		var url = "<%=basePath%>base/portfolioReview/cfvPortfolioReview.jsp?objectName=portfolio&objectEvent=PortfolioReview";
 		if(portfolioType==2){
 		  url = "<%=basePath%>base/portfolioReview/outsrcPortfolioReview.jsp?objectName=portfolio&objectEvent=PortfolioReview";
 		}
 		else if(portfolioType==3){
 		  url = "<%=basePath%>base/portfolioReview/litigPortfolioReview.jsp?objectName=portfolio&objectEvent=PortfolioReview";
 		}
	    window.location = url + "&caseId="+caseId +"&contractNo="+contractNo+"&taskId="+taskId+"&portfolioType="+portfolioType;
 	}
 	*/
 	
 	function goPage(taskId,caseId,categoryId,contractNo,contractId,portfolioType)
	{
		var url = "<%=basePath%>base/task/taskview.jsp?objectName=TaskManager&objectEvent=QueryTask"
	    //window.location = url + "&taskId="+taskId +"&caseId="+caseId 
	    //	+ "&categoryId="+categoryId +"&contractNo="+contractNo+"&contractId="+contractId+"&portfolioType="+portfolioType;
	    
	    var portfolioWindow = window.open(url + "&taskId="+taskId +"&caseId="+caseId 
	    	+ "&categoryId="+categoryId +"&contractNo="+contractNo+"&contractId="+contractId+"&portfolioType="+portfolioType, "portfolioWindow");
	    portfolioWindow.focus();
	}
	
 	function search(){
		 var rules = {
			  formName:'form1',
			  contractNo:{minLength:0,maxLength:10,type:"string"},
			  taskuserId:{minLength:0,maxLength:10,type:"string"},
			  overdueDD1:{minLength:0,maxLength:10,type:"int"},
			  overdueDD2:{minLength:0,maxLength: 10,type:"int"}
		  };
		validateForm(rules,"","") 
	}
</script>
<form id="form1" action="portfolioList.jsp?objectName=portfolioList&objectEvent=GetPortfolioList" method="post">
<table class="dataTable table-striped table-hover">
	<tr>
		<td><fmt:message key='PortfolioStatus'/></td>
		<td>
		<select name="PortfolioStatus" id="PortfolioStatus">
		<c:if test="${repossStatus=='' }">selected</c:if>></option>
		<option value="" <c:if test="${portfolioStatus==''}">selected</c:if>></option>
		<option value="A" <c:if test="${portfolioStatus=='A'}">selected</c:if>><fmt:message key="PortfolioStatusA"/></option>
		<option value="B" <c:if test="${portfolioStatus=='B'}">selected</c:if>><fmt:message key="PortfolioStatusB"/></option>
		<option value="C" <c:if test="${portfolioStatus=='C'}">selected</c:if>><fmt:message key="PortfolioStatusC"/></option>
		<option value="D" <c:if test="${portfolioStatus=='D'}">selected</c:if>><fmt:message key="PortfolioStatusD"/></option>
		<option value="E" <c:if test="${portfolioStatus=='E'}">selected</c:if>><fmt:message key="PortfolioStatusE"/></option>
		<option value="F" <c:if test="${portfolioStatus=='F'}">selected</c:if>><fmt:message key="PortfolioStatusF"/></option>
		<option value="G" <c:if test="${portfolioStatus=='G'}">selected</c:if>><fmt:message key="PortfolioStatusG"/></option>
		<option value="N" <c:if test="${portfolioStatus=='N'}">selected</c:if>><fmt:message key="PortfolioStatusN"/></option>
		</select></td>
		<td><c:out value='${lable4TaskuserId}'/></td><td><input type="text" name="taskuserId" id="taskuserId" value="<c:out value='${taskuserId}'/>"/></td> 
		<td><fmt:message key="contractNo"/></td><td><input type="text" name="contractNo" id="contractNo" value="<c:out value='${contractNo}'/>" maxlength="10" onblur="validInput_CharAndNum(this)"/></td>
		<td><fmt:message key="CaseSumNew.overdueDD"/>
    			<input type="text" name="overdueDD1" id="overdueDD1" style="width:50px;" value="<c:out value='${overdueDD1}'/>"/>
    			-
    			<input type="text" name="overdueDD2" id="overdueDD2" style="width:50px;" value="<c:out value='${overdueDD2}'/>"/>
    			</td>
    	<td>
		<input type="button" class="btn btnSmall colors" value="<fmt:message key='Search'/>" onclick="search()"/>
		</td>
	</tr>
</table>
</form>
<table class="dataTable table-striped table-hover">
	<thead>
		<tr>
			<th><fmt:message key ='Operation'/></th>
			<th><fmt:message key ='CaseSumNew.businessPartnerName'/></th>
		    <th><fmt:message key ='contractNo'/></th>
		    <th><fmt:message key ='overdueDD'/></th>
		    <th><fmt:message key ='CaseSum.totalOdAmt'/></th>
		    <th><fmt:message key ='cityName'/></th>
		    <th><c:out value='${lable4TaskuserId}'/></th>
		    <th><fmt:message key ='ptpTime'/></th>
		    <th><fmt:message key ='PortfolioStatus'/></th>
	    </tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
		<td><a href="javascript:goPage('<c:out value="${_row['taskId']}" />','<c:out value="${_row['caseId']}" />','<c:out value="${_row.taskCategoryId}" />','<c:out value="${_row['contractNo']}" />','<c:out value="${_row.contractId}" />', <c:out value="${portfolioType}" />)">
		<fmt:message key='View'/></a></td>
	 	<td><c:out value="${_row['bpsNme']}" /></td>
	 	<td><c:out value="${_row['contractNo']}" /></td>
	 	<td><c:out value="${_row['dueday']}" /></td>
	 	<td><c:out value="${_row['amt']}" /></td>
	 	<td><c:out value="${_row['cityname']}" /></td>
	 	<td><c:out value="${_row['repPerson']}" /></td>
	 	<td><c:out value="${_row['ptpTime']}" /></td>
		<td>
		
	 	<c:if test="${_row['status']=='A'}">
	 	<span style="background-color: red">
		<fmt:message key="PortfolioStatusA"/>
		</span>
		</c:if>
		<c:if test="${_row['status']=='B'}">
		<span style="background-color: red">
		<fmt:message key="PortfolioStatusB"/>
		</span>
		</c:if>
		<c:if test="${_row['status']=='C'}">
		<span style="background-color: red">
		<fmt:message key="PortfolioStatusC"/>
		</span>
		</c:if>
		<c:if test="${_row['status']=='D'}">
		<span style="background-color: red">
		<fmt:message key="PortfolioStatusD"/>
		</span>
		</c:if>
		<c:if test="${_row['status']=='E'}">
		<span style="background-color: red">
		<fmt:message key="PortfolioStatusE"/>
		</span>
		</c:if>
		<c:if test="${_row['status']=='F'}">
		<span style="background-color: red">
		<fmt:message key="PortfolioStatusF"/>
		</span>
		</c:if>
		<c:if test="${_row['status']=='G'}">
		<span style="background-color: red">
		<fmt:message key="PortfolioStatusG"/>
		</span>
		</c:if>
		<c:if test="${_row['status']=='N'}">
		<fmt:message key="PortfolioStatusN"/>
		</c:if>
		</td>
	 	</tr>
	 </c:forEach>
</tbody>
</table>
<c:if test="${power=='N'}">
<fmt:message key='PortfolioPower'/>
</c:if>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

