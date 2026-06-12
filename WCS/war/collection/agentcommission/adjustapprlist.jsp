<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script>
 	var TABLE_NAME =  "<fmt:message key="AgemtCommissionFee.settlementAdjust"/>"+"<fmt:message key="Apply"/>";
 	
</script>	
<script type="text/javascript">
function checkAll(obj,target){
	var val = obj.checked;
	var selIndex = document.getElementsByName(target);
    var sel = false;
    for(var i=0;i<selIndex.length;i++){
    	selIndex[i].checked = val;
    }
}
function viewApply(applyId){
	
	var url ="<%=basePath %>collection/agentcommission/adjustinfo.jsp?objectName=AgentCommissionFee&objectEvent=ViewAdjustApply&id="+applyId;
	openWin("<fmt:message key="Apply"/>",url);
}
function openWin(name,url){
	parent.showDialog(window,1100,400,name,url);
}

</script>

<form name="form1" action="adjustapprlist.jsp?objectName=AgentCommissionFee&objectEvent=QueryAdjustCommission&init=false" method="post">
<table  class="dataTable table-striped table-hover table-border" >

	<tr>
		<td align="right"><fmt:message key="applyDd"/>:</td>
		<td  align="left" >
		  <input type="text" name="adjustDate1" id="adjustDate1" style="width:100px;" value="<c:out value='${adjustDate1 }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M',dateFmt:'yyyy-MM-dd'})"/>
   		  <fmt:message key="To"/>
   		   <input type="text" name="adjustDate2" id="adjustDate2" style="width:100px;" value="<c:out value='${adjustDate2 }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M',dateFmt:'yyyy-MM-dd'})"/>
   		  
   		</td>
		<td align="right"><fmt:message key="contractNo"/>:</td>
		<td  align="left" >
			<input type="text" name="contractNo" id="contractNo" style="width:100px;" value="<c:out value='${contractNo}'/>" maxlength="10" onblur="validInput_CharAndNum(this)"/>
		</td>
		<td align="right"><fmt:message key="AgentInfomation.agentId"/>:</td>
		<td  align="left">
			<select id="agentId" name ="agentId">
				<option  value="" text="" >-</option>
				<c:forEach var="ai" items="${agentInfoMap}">
					<option <c:if test="${agentId==ai.key}">selected</c:if> value="<c:out value="${ai.key}"/>"><c:out value="${ai.value}"/></option>
				</c:forEach>
			</select>
		</td>
		<td align="right"><fmt:message key="AgemtCommissionFee.applyState"/>:</td>
		<td  align="left">
			<select id="adjustState" name ="adjustState">
				<option  value="" text="" >-</option>
				<option <c:if test="${ adjustState=='P'}">selected="selected"</c:if> value="P" text="´ý¸´ºË" >´ý¸´ºË</option>
				<option <c:if test="${ adjustState=='T'}">selected="selected"</c:if> value="T" text="ÒÑ¸´ºË" >ÒÑ¸´ºË</option>
				<option <c:if test="${ adjustState=='N'}">selected="selected"</c:if> value="N" text="¾Ü¾ø" >¾Ü¾ø</option>
			</select>
		</td>
		<td ><input type="submit" class="btn btnSmall colors" value="<fmt:message key='Query'/>"/>
		</td>
	</tr>
</table>
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<!-- <th style="width:1.5%" align="center"><input type="checkbox" class="noBorder" value="1" onclick="checkAll(this,'feeIdList');" /></th>
		 -->
	<th width="6%">
		<fmt:message key="applyMan" />
	</th>
	<th width="6%">
		<fmt:message key="Type" />
	</th>
	<th width="8%">
		<fmt:message key="applyDd" />
	</th>
	<th width="6%">
		<fmt:message key="AgemtCommissionFee.applyState" />
	</th>
	<th width="22%">
		<fmt:message key="AgentInfomation.agentId" />
	</th>
	<th>
		<fmt:message key="ApprovalMemo" />
	</th>
	<th width="8%">
		<fmt:message key="Operation" />
	</th>
	
	</thead>	
	<c:forEach var="apply" items="${thisObj.pager.pageData}" varStatus="vt" >
    <tr  >
    <!-- 
       <td align="center">
		  <input type='checkbox' name='feeIdList' title="<c:out value="${commissionFee.id}"/>" alt="<c:out value="${commissionFee.settle_state}"/>" value="<c:out value="${commissionFee.id}" />">
		</td>
		 -->
       <td>
        <c:out value="${apply.adjuster}" />
       </td>
        <td>
         <c:if test="${apply.adjust_type eq 'T'}">µ÷Õû</c:if>
         <c:if test="${apply.adjust_type eq 'A'}">Ôö¼Ó</c:if>
        </td>
        <td>
        <c:out value="${apply.adjust_date}" />
       </td>
      
       <td>
         <c:if test="${apply.adjust_state eq 'P'}">´ý¸´ºË</c:if>
         <c:if test="${apply.adjust_state eq 'T'}">ÒÑ¸´ºË</c:if>
		 <c:if test="${apply.adjust_state eq 'N'}">¾Ü¾ø</c:if>
	   </td>
		<td>
			<c:out value="${agentInfoMap[apply.adjust_agent_code]}"/>
		</td>
       <td>
        <c:out value="${apply.adjust_memo}" />
       </td>
       <td>
      <c:if test="${apply.adjust_state eq 'P'}">
        <a href="<%=basePath %>collection/agentcommission/adjustapprove.jsp?objectName=AgentCommissionFee&objectEvent=ViewAdjustApply&id=<c:out value="${apply.id}"/>" >      
			<fmt:message key="Approve" /></a>&nbsp;|&nbsp;
       </c:if>
		 <a href="#" onclick="viewApply('<c:out value="${apply.id}"/>')">      
			<fmt:message key="View" /></a>
       </td>
       
      </tr>
	</c:forEach>			
</table>		
</form>			
<%@ include file="/basepage/module/datalist_footer.jsp" %>
