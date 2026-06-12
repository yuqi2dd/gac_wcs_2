<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script>
 	var TABLE_NAME =  "<fmt:message key="commissionSettlement"/>";;
 	
</script>	
<script type="text/javascript">
function adjustApply(id ,type){
	var tab = (type == 'T'?"<fmt:message key="AgemtCommissionFee.settlementAdjust"/>":"<fmt:message key="AgemtCommissionFee.settlementAdd"/>")
	var url ="<%=basePath %>collection/agentcommission/adjust.jsp?objectName=AgentCommissionFee&objectEvent=PreAdjust&applyId="+id+"&adjustType="+type;
	openWin(tab,url);
}
function feeCheck(id){
	if(confirm('<fmt:message key="IsCheck"/>')){
		window.location ="<%=basePath%>process.jsp?objectName=AgentCommissionFee&objectEvent=FeeCheck&feeId="+id
	}
}

function checkAll(obj,target){
	var val = obj.checked;
	var selIndex = document.getElementsByName(target);
    var sel = false;
    for(var i=0;i<selIndex.length;i++){
    	selIndex[i].checked = val;
    }
}
function openWin(name,url){
	parent.showDialog(window,700,400,name,url);
}
jQuery(function(){
 $("#commissionSettlementExp").click(function (){
	var contractNo = $("#contractNo").val();
	var agentCode =$("#agentCode").val();
	var settleDate1 =$("#settleDate1").val();
	var settleDate2 =$("#settleDate2").val();
	var settleState =$("#settleState").val();
	
	var url = "<%=basePath%>base/blank.jsp?objectName=AgentCommissionFee&objectEvent=ExportCommissionFee&type=2&contractNo="+contractNo+"&agentCode="+agentCode+"&settleDate1="+settleDate1+"&settleDate2="+settleDate2+"&settleState="+settleState;
	window.open(url );
 });
 $("#commissionSettlementCke").click(function (){
		var contractNo = $("#contractNo").val();
		var chk = document.getElementsByName("feeIdList"); 
		var chkStatus=false;
		for(var i=0;i<chk.length;i++){
    		if(chk[i].checked ==true){
    			chkStatus=true;
    			break;
    		}
    	}
		if(chkStatus==true){
			if(confirm('<fmt:message key="IsCheck"/>')){
				var url = "<%=basePath%>process.jsp?objectName=AgentCommissionFee&objectEvent=BatchFeeCheck";
				form1.action = url;
				form1.submit();
			}
		}else{
			alert("<fmt:message key="SelectCheckRecord"/>");
		}
	});


});
</script>

<form name="form1" action="adjustlist.jsp?objectName=AgentCommissionFee&objectEvent=QueryAdjust" method="post">
<table  class="dataTable table-striped table-hover table-border" >

	<tr>
	    <td align="right"><fmt:message key="AgentName"/>:</td>
		<td  align="left" >
		<select id="agentCode" name="agentCode">
					<option  value="" text="" >-</option>
		  <c:forEach var="p" items="${angentList}" varStatus="vt">
		  <c:out value="${p.agentCode}"/> <c:out value="${p.agentName}"/>
						<option value="<c:out value="${p.agentCode}"/>"   <c:if test="${p.agentCode ==  agentCode}">selected="selected"</c:if> /><c:out value="${p.agentName}"/></option>
		  </c:forEach>
		  </select>
   		</td>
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
		<td align="right"><fmt:message key="CaseSum.contractNo"/>:</td>
		<td align="left"><input type="text" name="contractNo" id="contractNo" value="<c:out value="${contractNo}"/>" maxlength="10" onblur="validInput_CharAndNum(this)"></td>
		
		<td align="right"><fmt:message key="AgemtCommissionFee.settlementDate"/>:</td>
		<td  align="left" >
		  <input type="text" name="settleDate1" id="settleDate1" style="width:100px;" value="<c:out value='${settleDate1 }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd'})"/> - <input type="text" name="settleDate2" id="settleDate2" style="width:100px;" value="<c:out value='${settleDate2 }'/>" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd'})"/>
   		
   		</td>
   		
		<td >
		   <input type="submit" class="btn btnSmall colors" value="<fmt:message key='Query'/>"/>
		   <button id="commissionSettlementExp" type="button" class="btn btnSmall colors"><fmt:message key="export"/></button>
	   </td>
	</tr>
</table>
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<c:if test="${isCheck == 'Y' }">
	 <th style="width:1.5%" align="center"><input type="checkbox" class="noBorder" value="1" onclick="checkAll(this,'feeIdList');" /></th>
	</c:if>
	<th width="16%">
		<fmt:message key="AgentName" />
	</th>
    <th width="2%">
   		<fmt:message key="casesumnew.contract_no" />
    </th>
    <th width="4%">
    	<fmt:message key="AgentType" />
    </th>
    <th width="3%">
    	<fmt:message key="AssignOverdueDD" />
    </th>
    <th width ="4%">
      <fmt:message key="OutsourceCase.placDate" />
	</th>
	<th width ="4%">
	<fmt:message key="AgemtCommissionFee.paymentDate" />
	</th>
	 <th width ="4%">
	 <fmt:message key="AgemtCommissionFee.settlementDate" />
	</th>
	 <th width ="5%">
	 <fmt:message key="AgemtCommissionFee.paymentAmt" />
	</th>
	 <th width ="4%">
	 <fmt:message key="AgemtCommissionFee.settlementDays" />
	</th>
	 <th width ="4%">
	 <fmt:message key="COMMISSION_RATE" />
	</th>
	 <th width ="5%">
	 <fmt:message key="COMMISSION_PAID" />
	</th>
	 <th width ="2%">
	 <fmt:message key="Status" />
	</th>
	 <th width ="6%">
	 <fmt:message key="Operation" />
	</th>
	</thead>	
	<c:forEach var="commissionFee" items="${thisObj.pager.pageData}" varStatus="vt" >
    <tr  >
    <c:if test="${isCheck == 'Y' }">
       <td align="center">
       
        <c:if test="${commissionFee.settle_state eq 'P' and commissionFee.adjust_state eq 'N'}">
		  <input type='checkbox' name='feeIdList' title="<c:out value="${commissionFee.id}"/>" alt="<c:out value="${commissionFee.settle_state}"/>" value="<c:out value="${commissionFee.id}" />">
		</c:if>
		</td>
	</c:if>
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
		   <c:choose>
			   <c:when test="${commissionFee.settle_type eq 'C'}">
				   0
			   </c:when>
			   <c:otherwise>
				   <c:out value="${commissionFee.payment_amt}" />
			   </c:otherwise>
		   </c:choose>
       </td>
       <td>
        <c:out value="${commissionFee.settle_days}" />
       </td>
        <td>
			<c:choose>
				<c:when test="${commissionFee.settle_type eq 'C'}">
					0
				</c:when>
				<c:otherwise>
					<c:out value="${commissionFee.commission_rate}" />%
				</c:otherwise>
			</c:choose>
       </td>
        <td>
			<c:choose>
				<c:when test="${commissionFee.settle_type eq 'C'}">
					0
				</c:when>
				<c:otherwise>
					<c:out value="${commissionFee.commission}" />
				</c:otherwise>
			</c:choose>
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
       <td>
       <c:if test="${commissionFee.adjust_state eq 'N' }">  
          <c:if test="${commissionFee.settle_state eq 'P' or commissionFee.settle_state eq 'N' }">
       	  <a href="#" onclick="adjustApply('<c:out value="${commissionFee.id}"/>','T')">      
			<fmt:message key="Adjust" />
		  </a>
		  |
		  <a href="#" onclick="adjustApply('<c:out value="${commissionFee.id}"/>','A')">      
			<fmt:message key="Add" />
		  </a> 
		  </c:if>
		</c:if>
      
       </td>
      </tr>
	</c:forEach>			
</table>		
</form>			
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<c:if test="${isCheck == 'Y' }">
<button id="commissionSettlementCke" type="button" class="btn default"><fmt:message key="Check"/></button>
</c:if>