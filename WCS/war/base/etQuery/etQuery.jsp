<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ page language="java" pageEncoding="GBK"%>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ include file="/base/Validate.jsp"%>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript">
 			var TABLE_NAME = "<fmt:message key="etQuery"/>";
function submitform()
{		
	var rules = {
 				  formName:'form1',
				  contractNo:{minLength: 1,maxLength:10,type:"id"},
				  clientDate:{minLength:1,type:"string"},
				  cushionDays:{minLength:1,maxLength:4,type:"string"},
				  etChargePct:{minLength:1,maxLength:4,type:"string"},
				  isChargeWaive:{minLength:1,maxLength:4,type:"string"},
				  isPenaltyWaive:{minLength:1,maxLength:4,type:"string"},
				  memo:{maxLength:255,type:"string"}
			  };

		validateForm(rules,"","contractNo");
		
}

$( 
  function() {
   var isInsurance="<c:out value="${isInsurance}"/>";
   var cushionDays="<c:out value="${cushionDays}"/>";
     var returnBack="<c:out value="${returnBack}"/>";
     var clientDate="<c:out value="${clientDate}"/>";
	var etChargePct="<c:out value="${etChargePct}"/>";
   if(isInsurance=='1'){
  	 $("[name = isInsurance]:checkbox").attr("checked", true);   
	}
	if(cushionDays==null||cushionDays==''){
		$('#cushionDays').val('4');
	}
	if(etChargePct==null||etChargePct==''){
		$('#etChargePct').val('3');
	}
	if(returnBack!=""&&returnBack!=null){
		alert(returnBack);
	}
	if(clientDate!=""&&clientDate!=null){
		$('#clientDate').val(clientDate);
	}
  }
 );
 
</script>
<div style="height:250px; width:100%;float:left;">
<form name="form1" id="form1" action="<%=basePath%>base/etQuery/etQuery.jsp?objectName=ETQuery&objectEvent=View"  method="post" onsubmit="return Validator.Validate(this,2)">
		<div style="width:10%;float:left;" ><font color="red">*</font><fmt:message key="CaseSum.contractNo"/>:</div>
		 <div style="width:40%;float:left;"><input type="text" id="contractNo" name="contractNo" value="<c:out value="${contractNo}"/>" maxlength="10" onblur="validInput_CharAndNum(this)"/></div>
		<div style="width:10%;float:left;" ><font color="red">*</font><fmt:message key="clientDate"/>:</div> 
		<div style="width:40%;float:left;">
		
		<input type="text" name="clientDate" id="clientDate" onfocus="WdatePicker({startDate:'%y-%M-%d',dateFmt:'yyyy-MM-dd',maxDate:'%y-%M-#{%d+180}'})" class="Wdate"/>
		</div>	
		<div style="width:100%;float:left;height:15px;"></div>
		
		<div style="width:10%;float:left;"><font color="red">*</font><fmt:message key="cushionDays"/>:</div> 
		<div style="width:40%;float:left;"><input type="text" id="cushionDays"  name="cushionDays" 
		value="<c:out value="${cushionDays}"/>" 
		maxLength="4" onkeypress="if (event.keyCode < 45 || event.keyCode > 57) event.returnValue = false;">
		</div>
		
		<div style="width:10%;float:left;"><font color="red">*</font><fmt:message key="etChargePct"/>:
		</div> <div style="width:30%;float:left;">
		<input type="text" id="etChargePct"  
		name="etChargePct" value="<c:out value="${etChargePct}" />" 
		maxLength="4" onkeypress="if (event.keyCode < 45 || event.keyCode > 57) event.returnValue = false;"
		>
		</div>
		<div style="width:100%;float:left;height:15px;"></div>
		
		
		<div style="width:10;float:left;"><font color="red">*</font><fmt:message key="isChargeWaive"/>:</div>
		<div style="width:40%;float:left;">
		<select id="isChargeWaive" name="isChargeWaive" size="1" style="width:33%;">
		   <option value=""></option>
		   <c:forEach items="${chargeWaiveList}" var="list">
		   		<c:if test="${list['selected']!=''}" >
		   			<option selected="true" value="<c:out value="${list['id']}"/>"  >
		   			<c:out value="${list['value']}" /></option>
		   			</c:if>
		   		<c:if test="${list['selected']!='selected'}" >
		   			<option  value="<c:out value="${list['id']}"/>"  >
		   			<c:out value="${list['value']}" /></option>
		   		</c:if>
					
			</c:forEach>
		 </select>
		</div>
		<div style="width:10%;float:left;"><font color="red">*</font><fmt:message key="isPenaltyWaive"/>:</div> 
		<div style="width:40%;float:left;">
		<select id="isPenaltyWaive" name="isPenaltyWaive" size="1" style="width:33%;">
		   <option value=""></option>
		   <c:forEach items="${penaltyWaiveList}" var="list">
		   		<c:if test="${list['selected']!=''}" >
		   			<option selected="true" value="<c:out value="${list['id']}"/>"  >
		   			<c:out value="${list['value']}" /></option>
		   			</c:if>
		   		<c:if test="${list['selected']!='selected'}" >
		   			<option  value="<c:out value="${list['id']}"/>"  >
		   			<c:out value="${list['value']}" /></option>
		   		</c:if>
					
			</c:forEach>
		 </select>
		</div>
		<div style="width:100%;float:left;height:15px;"></div>
		
		
		<div style="width:10%;float:left;">
		<input type="checkbox" name="isInsurance" id="isInsurance" value="1"/>
		<fmt:message key="isInsurance"/>
		</div> <div style="width:40%;float:left;">&nbsp;</div>
		<div style="width:10%;float:left;"><fmt:message key="memo"/>:</div> 
		<div style="width:40%;float:left;">
		<input type="text" id="memo"  name="memo" value="<c:out value="${memo}"/>" >
		</div>
		
		<div style="width:100%;float:left;height:25px;"></div>
		<div style="width:100%;float:left;text-align:center;">
			<input type="button" width="100" value="<fmt:message key="Query"/>" class="button" onclick="submitform();"/>
			<input type="Reset" width="100" value="<fmt:message key="Reset"/>" class="button"/>
		</div>
</form>
</div>

<table class="dataTable table-striped table-hover table-border">
	<thead class="flip-content">
		<tr>
	    	<th><fmt:message key="CaseSum.contractNo"/></th>
	    	<th><fmt:message key="customerName"/></th>
			<th><fmt:message key="principalOsAmt"/></th>
			<th><fmt:message key="CaseSumNew.residueTotalAmt"/></th>
			<th><fmt:message key="interestReceivables"/></th>
			<th><fmt:message key="earlyPayoutCharges"/></th>
			<th><fmt:message key="earlyPayoutAmount"/></th>
			<th><fmt:message key="outStandingOverDueInterest"/></th>
			<th><fmt:message key="overdueInteres"/></th>
			<th><fmt:message key="sundryCharges"/></th>
			<th><fmt:message key="additionalCharges"/></th>
			<th><fmt:message key="etPenalty"/></th>
			<th><fmt:message key="lessunAllocatedAmount"/></th>
			<th><fmt:message key="netreceivableAmount"/></th>
			<th><fmt:message key="requestNo"/></th>
			<th><fmt:message key="requestDate"/></th>
			<th><fmt:message key="clientDate"/></th>
			<th><fmt:message key="terminationDate"/></th>
			<th><fmt:message key="overDueInterestDate"/></th>
			<th><fmt:message key="result"/></th>
			<th><fmt:message key="memo"/></th>
		</tr>
	</thead>
	<tbody>
		<tr>
			<td><c:out value="${returnInfo.contractNo}"/></td>
			<td><c:out value="${returnInfo.customerName}"/></td>
			<td><c:out value="${returnInfo.principalOutstanding}"/></td>
			<td><c:out value="${returnInfo.overDueRentals}"/></td>
			<td><c:out value ="${returnInfo.interestReceivables}"/></td>
			<td><c:out value="${returnInfo.earlyPayoutCharges}"/></td>
			<td><c:out value="${returnInfo.earlyPayoutAmount}"/></td>
			<td><c:out value="${returnInfo.outStandingOverDueInterest}"/></td>
			<td><c:out value ="${returnInfo.accruedOD}"/></td>
			<td><c:out value="${returnInfo.sundryCharges}"/></td>
			<td><c:out value="${returnInfo.additionalCharges}"/></td>
			<td><c:out value="${returnInfo.etPenalty}"/></td>
			<td><c:out value ="${returnInfo.lessunAllocatedAmount}"/></td>
			<td><font color="red"><c:out value ="${returnInfo.netreceivableAmount}"/></font></td>
			<td><c:out value="${returnInfo.requestNo}"/></td>
			<td><c:out value="${returnInfo.requestDate}"/></td>
			<td><c:out value="${returnInfo.clientDate}"/></td>
			<td><c:out value ="${returnInfo.terminationDate}"/></td>
			<td><c:out value ="${returnInfo.overDueInterestDate}"/></td>
			<td><c:out value ="${returnInfo.result}"/></td>
			<td><c:out value ="${returnInfo.message}"/></td>
		</tr>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>