<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script>
 	var TABLE_NAME =  "<fmt:message key="commissionSettlement"/>";;
 	
</script>	
<script type="text/javascript">
jQuery(function(){
	$("#commissionSettlementApply").click(function() {
		var settleDate =$("#settleMonth").val();
		if(settleDate==""){
			alert("<fmt:message key='AgemtCommissionFee.settlementMonth'/>"+"<fmt:message key='NotNull'/>");
			return;
		}
		
		var url= "collection/agentcommission/commissionapply.jsp?objectName=AgentCommissionFee&objectEvent=PreApply&settleDate="+settleDate;
		openWin( "<fmt:message key="commissionSettlementApply"/>",url);
			
	});
	
	$("#commissionSettlementExp").click(function (){
		var contractNo = $("#contractNo").val();
		var settleState =$("#settleState").val();
		var settleDate =$("#settleDate").val();
		var url = "<%=basePath%>base/blank.jsp?objectName=AgentCommissionFee&objectEvent=ExportCommissionFee&type=1&contractNo="+contractNo+"&settleState="+settleState+"&settleDate="+settleDate;
		window.open(url );
	});
});
function checkAll(obj,target){
	var val = obj.checked;
	var selIndex = document.getElementsByName(target);
    var sel = false;
    for(var i=0;i<selIndex.length;i++){
    	selIndex[i].checked = val;
    }
}

function openWin(name,url){
	parent.showDialog(window,700,300,name,url);
}

</script>

<form name="form1" action="commissionfeelist.jsp?objectName=AgentCommissionFee&objectEvent=QueryCommission" method="post">
<table  class="dataTable table-striped table-hover table-border" >

	<tr>
		<td align="right"><fmt:message key="CaseSum.contractNo"/>:</td>
		<td align="left"><input type="text" name="contractNo" id="contractNo" value="<c:out value="${contractNo}"/>" maxlength="10" onblur="validInput_CharAndNum(this)">
		<input id="settleState" type="hidden" value="N">
		</td>
		<!-- 
		<td align="right"><fmt:message key="AgemtCommissionFee.settlementState"/>:</td>
		<td  align="left">
		  <select id="settleState" name ="settleState">
		        <option  value="" text="" >-</option>
				<option <c:if test="${ settleState=='N'}">selected="selected"</c:if> value="N" text="未结算" >未结算</option>
				<option <c:if test="${ settleState=='P'}">selected="selected"</c:if> value="P" text="申请结算" >申请结算</option>
				<option <c:if test="${ settleState=='C'}">selected="selected"</c:if> value="C" text="已复核" >已复核</option>
				<option <c:if test="${ settleState=='Y'}">selected="selected"</c:if> value="Y" text="已归档" >已归档</option>
				<option <c:if test="${ settleState=='T'}">selected="selected"</c:if> value="T" text="已归档" >申请调整</option>
			</select>
		</td>
		 -->
		<td align="right"><fmt:message key="AgemtCommissionFee.settlementDate"/>:</td>
		<td  align="left" >
		  <input type="text" name="settleDate" id="settleDate" style="width:100px;" value="<c:out value='${settleDate }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M',dateFmt:'yyyy-MM'})"/>
   		
   		</td>
   		
		<td ><input type="submit" class="btn btnSmall colors" value="<fmt:message key='Query'/>"/>
	   </td>
	</tr>
</table>
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<!-- <th style="width:1.5%" align="center"><input type="checkbox" class="noBorder" value="1" onclick="checkAll(this,'feeIdList');" /></th>
		 -->
	<th width="16%">
		<fmt:message key="AgentName" />
	</th>
    <th width="6%">
   		<fmt:message key="casesumnew.contract_no" />
    </th>
    <th width="7%">
    	<fmt:message key="AgentType" />
    </th>
    <th width="8%">
    	<fmt:message key="AssignOverdueDD" />
    </th>
    <th width ="6%">
      <fmt:message key="OutsourceCase.placDate" />
	</th>
	<th width ="6%">
	<fmt:message key="AgemtCommissionFee.paymentDate" />
	</th>
	 <th width ="6%">
	 <fmt:message key="AgemtCommissionFee.settlementDate" />
	</th>
	 <th width ="5%">
	 <fmt:message key="AgemtCommissionFee.paymentAmt" />
	</th>
	 <th width ="5%">
	 <fmt:message key="AgemtCommissionFee.settlementDays" />
	</th>
	 <th width ="4%">
	 <fmt:message key="COMMISSION_RATE" />
	</th>
	 <th width ="5%">
	 <fmt:message key="COMMISSION_PAID" />
	</th>
	 <th width ="4%">
	 <fmt:message key="AgemtCommissionFee.settlementState" />
	</th>
	</thead>	
	<c:forEach var="commissionFee" items="${thisObj.pager.pageData}" varStatus="vt" >
    <tr  <c:if test="${commissionFee.settle_type eq 'T'}">style="background-color: red"</c:if>  >
    <!-- 
       <td align="center">
		  <input type='checkbox' name='feeIdList' title="<c:out value="${commissionFee.id}"/>" alt="<c:out value="${commissionFee.settle_state}"/>" value="<c:out value="${commissionFee.id}" />">
		</td>
		 -->
       <td>
        <c:out value="${commissionFee.agent_name}" />
       </td>
        <td>
        <c:out value="${commissionFee.contract_no}" />
       </td>
       <td>
         <c:if test="${commissionFee.plac_Type eq 'A'}">外包收全款</c:if>
         <c:if test="${commissionFee.plac_Type eq 'C'}">外包收车</c:if>
		 <c:if test="${commissionFee.plac_Type eq 'O'}">外包收逾期款</c:if>
	   </td>
	   <td>
        <c:out value="${commissionFee.assign_overdue_dd}" />
       </td>
       <td>
        <c:out value="${commissionFee.plac_date}" />
       </td>
       <td>
        <c:out value="${commissionFee.payment_date}" />
       </td>
       <td>
        <c:out value="${commissionFee.settle_date}" />
       </td>
       <td>
        <c:out value="${commissionFee.payment_amt}" />
       </td>
       <td>
        <c:out value="${commissionFee.settle_days}" />
       </td>
        <td>
        <c:out value="${commissionFee.commission_rate}" />%
       </td>
        <td>
        <c:out value="${commissionFee.commission}" />
       </td>
        <td>
          <c:if test="${commissionFee.settle_state eq 'N'   and commissionFee.adjust_state eq 'N' }">  
       	  未结算
		 </c:if>
         <c:if test="${commissionFee.adjust_state eq 'P' }">  
       	  <fmt:message key="Apply" /><fmt:message key="Adjust" />
		   
		 </c:if>
		
        <c:if test="${commissionFee.settle_state eq 'P' and commissionFee.adjust_state eq 'N'}">  
       	   <fmt:message key="commissionSettlementApply" />
		 </c:if>
		
		 <c:if test="${commissionFee.settle_state eq 'Y'}">  
       	  已归档
		 </c:if>
		  <c:if test="${commissionFee.settle_state eq 'C'}">  
       	  已复核
		 </c:if>
       </td>
      </tr>
	</c:forEach>			
</table>		
</form>			
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<fmt:message key="AgemtCommissionFee.settlementMonth" />:
<input type="text" name="settleMonth" id="settleMonth" style="width:100px;" value="<c:out value='${settleMonth}'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M',dateFmt:'yyyy-MM'})"/>

<button id="commissionSettlementApply" type="button" class="btn default"><fmt:message key="commissionSettlementApply"/></button>
<button id="commissionSettlementExp" type="button" class="btn default"><fmt:message key="export"/></button>