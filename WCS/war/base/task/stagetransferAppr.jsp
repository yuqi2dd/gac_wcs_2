<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
 	var TABLE_NAME = '<fmt:message key="approvalList"/>';
 	function reject(){
 		if(window.confirm('<fmt:message key="Reject"/>?')){
 		    form1.action="<%=basePath%>process.jsp?objectName=StageTransfer&objectEvent=Reject";
 			form1.submit();
 		}
 	}
 	
 	function approve(){
 		if(window.confirm('<fmt:message key="Approve"/>?')){

 			form1.action="<%=basePath%>process.jsp?objectName=StageTransfer&objectEvent=Approve";
 			form1.submit();
 		}
 	}
 	
 	function viewCaseInfo(caseId,contractNo){
 	
	   var url = "<%=basePath%>base/collectionCaseQuery/caseview.jsp?objectName=Case&objectEvent=CaseView";
      // window.location = url + "&caseId="+caseId +"&contractNo="+contractNo;
      	url = url + "&caseId="+caseId +"&contractNo="+contractNo;
       parent.showDialog(window,1100,600,"caseInfo",url);
    }

	function saveCollection(){
		var ac = document.getElementById("ac");
		if(ac.value==""){
			return false;
		}
		form1.action = "<%=basePath%>process.jsp?objectName=CustCollection&objectEvent=Save";
		form1.submit();
	}
</script>
<form name="form1" action="" method="post">
<input type="hidden" name="procInstId" value="<c:out value="${procInst.procInstId}"/>"/>
<input type="hidden" name="caseId" value="<c:out value="${procInst.caseId}"/>"/>
<input type="hidden" name="taskId" value="<c:out value="${apply.taskId}"/>"/>
<input type="hidden" name="contractNo" value="<c:out value="${procInst.contractNo}"/>"/>
<input type="hidden" name="contractId" value="<c:out value="${contractId}"/>"/>
<input type="hidden" id="REDIRECT_URL" name="REDIRECT_URL" value="<%=basePath+request.getServletPath()+"?"+request.getQueryString()%>"/>
<!-- <input tyle="hidden" -->
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td width="200" align="right"><fmt:message key="caseId"/>:</td>
			<td>&nbsp;<a  href="javascript:viewCaseInfo('<c:out value="${procInst.caseId}"/>', '<c:out value="${procInst.contractNo}"/>')"><c:out value="${procInst.caseId}"/></a></td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="CurrCollectionStage"/>:</td>
			<td>&nbsp;<c:out value="${apply.currentStage}"/></td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="TargetStage"/>:</td>
			<td>&nbsp;<c:out value="${apply.targetStage}"/></td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="Approver"/>:</td>
			<td>&nbsp;<c:out value="${procInst.currentUser}"/></td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="FinalTargetStage"/>:</td>
			<td>&nbsp;<input type="radio" name="stage" <c:if test="${apply.targetStage=='FIELD_COLL'}">checked="checked"</c:if> value="FIELD_COLL" }/><fmt:message key="field"/>
			&nbsp;<input type="radio" name="stage" <c:if test="${apply.targetStage=='OUTSR_COLL'}">checked="checked"</c:if> value="OUTSR_COLL"/><fmt:message key="outsourcing"/>
			&nbsp;<input type="radio" name="stage" <c:if test="${apply.targetStage=='LITIG_COLL'}">checked="checked"</c:if> value="LITIG_COLL"/><fmt:message key="pendingLitigation"/>
			&nbsp;<input type="radio" name="stage" <c:if test="${apply.targetStage=='PRE-WRTOFF'}">checked="checked"</c:if> value="PRE_WRTOFF" /><fmt:message key="pendingwriteOff"/>
			&nbsp;<input type="radio" name="stage" <c:if test="${apply.targetStage=='INF_REPAIR'}">checked="checked"</c:if> value="INF_REPAIR" /><fmt:message key="infoRepair"/>
            </td>
		</tr>
		<tr>
			<td width="200" align="right"><fmt:message key="ApprovalMemo"/>:</td>
			<td>&nbsp;<textarea name="ApprovalMemo" rows="10" cols="45" id="ApprovalMemo"></textarea> </td>
		</tr>
</tbody>
</table>
	<div class="form-actions">
		<%-- <button type="button" class="btn colors" onclick="window.location.href='orgnew.jsp?objectName=Org&objectEvent=PreAdd&parentOrgId=<c:out value="${record.orgId}"/>'"><fmt:message key="Add"/></button>   --%>
		<button type="submit" onclick="approve();" class="btn colors"><fmt:message key="Approve"/></button>
		<button type="button" onclick="reject();" class="btn colors"><fmt:message key="Reject"/></button>
		<a class="btn colors" href="<%=basePath %>base/wf/procinstlist.jsp?objectName=ProcessInst&objectEvent=Query"><fmt:message key="Back"/></a>
	</div>
	<div>
		<table class="dataTable table-striped table-hover table-border">
			<thead>
			<tr>
				<th><fmt:message key="NodeName"/></th>
				<th><fmt:message key="UserID"/></th>
				<th><fmt:message key="ApproveDate"/></th>
				<th><fmt:message key="memo"/></th>
			</tr>
			</thead>
			<tbody>
			<c:forEach var="trace" items="${traceList}" varStatus="vt">
				<tr>
					<td><c:out value="${trace.nodeDefName }"/></td>
					<td><c:out value="${trace.handleUser}"/></td>
					<td><c:out value="${trace.handleTime}"/></td>
					<td><c:out value="${trace.comments}"/></td>
				</tr>
			</c:forEach>
			</tbody>
		</table>
	</div>
	<br>
	<div class="taskOpe">
		<table style="width:100%;border:solid 0px blue;" cellpadding="0" cellspacing="0">
			<tr>
				<td style="width:450px;vertical-align:top;">
					<div class="taskOpeLine">
						<span class="title"><fmt:message key="ActionCode"/></span><select style="width:370px;" id="ac" class="easyui-combobox" name="collectionCode" data-options="onSelect:onCollectionSelect">
						<option value=""></option>
						<c:forEach var="cc" items="${collectionCodes}" varStatus="vt">
							<option value="<c:out value="${cc.collectionCodeId}"/>;<c:out value="${cc.isPtpAmount}"/>;<c:out value="${cc.appointmentDay}"/>;"><c:out value="${cc.collectionCodeName}"/> <c:out value="${cc.collectionCodeComment}"/></option>
						</c:forEach>
					</select>
					</div>
					<div class="taskOpeLine">
						<span class="title"><fmt:message key="CommitAmount"/></span><input style="width:150px;" type="text" name="ptpAmount" id="ptpAmount" disabled="disabled" maxlength="13"/>
						<span class="title"><fmt:message key="CommitDate"/></span><input style="width:150px;" type="text" name="ptpDate" id="ptpDate" disabled="disabled" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd HH:mm:ss',minDate:'<c:out value="${businessDate}"/>',maxDate:'%y-%M-#{%d+30}'})" class="Wdate"/>
					</div>
					<div class="taskOpeLine">
						<span class="title"><fmt:message key="contactPerson"/></span><select style="width:140px;" name="linkMan">
						<c:forEach items="${linkMan}" var="row">
							<option value="<c:out value="${row['id']}"/>"><c:out value="${row['value']}" /></option>
						</c:forEach>
					</select>
						<span  class="title"><fmt:message key="ContactType"/></span><select style="width:150px;" name="linkMethod">
						<c:forEach items="${linkMethod}" var="row">
							<option value="<c:out value="${row['id']}"/>"><c:out value="${row['value']}" /></option>
						</c:forEach>
					</select>
					</div>
					<div class="taskOpeLine">
						<span class="title"><fmt:message key="NotifyTime"/></span><input style="width:370px;" id="notifyDate" name="notifyDate" type="text" value="<c:out value="${bdate}"/>" onfocus="WdatePicker({startDate:'<c:out value="${bdate}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss',minDate:'<c:out value="${businessDate}"/>',maxDate:'%y-%M-#{%d+30}'})" class="Wdate"/>
					</div>
				</td>
				<td style="width:60px;text-align:right;vertical-align:top;padding-top:5px;"><fmt:message key="memo"/></td>
				<td style="text-align:right;">
					<div class="taskActionMemo">
						<textarea style="height:80px;width:98%" cols="60" id="memo" name="memo"></textarea>
					</div>
				</td>
			</tr>
			<tr>
				<td colspan="3" style="text-align:center;">
					<input type="button" onclick="saveCollection()" class="btn colors" value="<fmt:message key="collectOK"/>"/>
				</td>
			</tr>
		</table>
	</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>