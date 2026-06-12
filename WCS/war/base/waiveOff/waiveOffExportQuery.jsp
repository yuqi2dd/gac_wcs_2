<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<%
	String TABLE_COLOR= "blue"; //green red blue yellow purple
%>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
	var TABLE_NAME = "费用减免查询";
	function downRsFile(){
		var url = "<%=basePath%>base/blank.jsp?objectName=FeeWaiveoff&objectEvent=ExportQueryRs";
		window.open(url);
	}

	function getReturnData(){
		$("#form1").submit();
	}
</script>
<form id="form1" action="<%=basePath%>base/waiveOff/waiveOffExportQuery.jsp?objectName=FeeWaiveoff&objectEvent=Query" method="post">
	<table>
		<input type="hidden" name="realQuery" value="Y">
		<tr>
			<td><fmt:message key="contractNo"/></td>
			<td><input type="text" name="contractNo" id="contractNo" style="width:100px;"  value="<c:out value="${param.contractNo}"/>"></td>
			<td><fmt:message key="jlFlag"/></td>
			<td>
				<select style="width:100px;" id="jlFlag" name="jlFlag">
					<option value="" <c:if test="${jlFlag=='' }">selected</c:if>></option>
					<option value="Y" <c:if test="${jlFlag=='Y' }">selected</c:if>>Y</option>
					<option value="N" <c:if test="${jlFlag=='N' }">selected</c:if>>N</option>
				</select></td>
			<td><fmt:message key="applyMan"/></td>
			<td><input type="text" name="applyMan" id="applyMan" style="width:100px;"  value="<c:out value="${param.applyMan}"/>"></td>
			<td><fmt:message key="applyTime"/></td>
			<td>
				<input type="text" name="applyTime1" id="applyTime1" style="width:100px;" value="<c:out value='${param.applyTime1}'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd' })"/>
				-
				<input type="text" name="applyTime2" id="applyTime2" style="width:100px;" value="<c:out value='${param.applyTime2}'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd' })"/>

			</td>

			<td>&nbsp;
				<input type="button" class="btn btnSmall colors" value="<fmt:message key='Query'/>" onclick="getReturnData()"/>
			</td>
			<td>
				<input type="button" class="btn btnSmall colors" value="<fmt:message key='export'/>" onclick="downRsFile()"/>
			</td>
		</tr>
	</table>
</form>
<table class="dataTable table-striped table-hover table-border">
	<thead class="flip-content">
	<th>合同号</th>
	<th>姓名</th>
	<th>联合贷标识</th>
	<th>合作银行</th>
	<th>出资比例</th>
	<th>减免类型</th>
	<th>减免金额</th>
	<th>减免百分比</th>
	<th>月供期数</th>
	<th>审批状态</th>
	<th>申请人</th>
	<th>申请时间</th>
	</thead>
	<tbody>
	<c:forEach var="waiveOff" items="${thisObj.pager.pageData}">
		<tr>
			<td><c:out value="${waiveOff['CONTRACT_NO']}"/></td>
			<td><c:out value="${waiveOff['CLINET_NAME']}"/></td>
			<td><c:out value="${waiveOff['JL_FLAG']}"/></td>
			<td><c:out value="${waiveOff['BANK_NAME']}"/></td>
			<td><c:out value="${waiveOff['JNT_FINC_SHRG_PCNT']}"/></td>
			<td><c:out value="${waiveOff['WAIVE_TYPE']}"/></td>
			<td><c:out value="${waiveOff['WAIVE_AMT']}"/></td>
			<td><c:out value="${waiveOff['WAIVE_PERCENT']}"/></td>
			<td><c:out value="${waiveOff['WAIVE_RENTAL']}"/></td>
			<td><c:out value="${waiveOff['IS_APPROVE']}"/></td>
			<td><c:out value="${waiveOff['PROPOSER']}"/></td>
			<td><c:out value="${waiveOff['CREATE_DT']}"/></td>
		</tr>
	</c:forEach>
	</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
