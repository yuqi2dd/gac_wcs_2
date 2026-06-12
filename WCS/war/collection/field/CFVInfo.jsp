<%@ include file="/basepage/module/datalist_header.jsp"%>

<script language="JavaScript" src="<%=basePath%>collection/dialog/lhgdialog.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<style>
	#bottomNav { background-color:#D2E0F2; z-index:999; position:fixed; bottom:0; left:0; width:100%; _position:absolute; 
	 _top: expression(documentElement.scrollTop + documentElement.clientHeight-this.offsetHeight);overflow:visible;
	 height:30px;border-top:solid 1px #99BBE8;
	 }
	#bottomNav ul{list-style:none;margin: 0px; padding: 0px;width: auto;
	margin-left:10px;
	}
	#bottomNav ul li{float:left;line-height:30px;}
	#bottomNav ul li a, #bottomNav ul li a:visited{
	 color:#000000;display:block;
	 line-height:20px;
	 text-decoration:none;white-space: nowrap;
	 margin-top:5px;
	 margin-left:2px;
	 background:url(<%=basePath%>AjaxExt/resources/icons/privateActions/withdrawCase.png);
	 background-repeat:no-repeat;
	 background-position:0px 3px;
	 padding-left:18px;
	 padding-right:2px;
	}
	#bottomNav ul li a:hover{
	 border:solid 1px #AABDCE;
	 text-decoration: none;
	}
	#bottomNav ul li a:active{  
	 text-decoration: none;
	}
	.btnSave {margin: 10px 0}
	.btnSave button {width:200px; height: 30px;}
	.dataTable {margin-bottom:5px;}
	input.address {width:80%}
	textarea.fiveoo{width:80%;}
</style>
<script>
var TABLE_NAME = "<fmt:message key="cfvInfo"/>";

$(document).ready(function(){  
    $("#ptpDueDate").attr("value", "<c:out value='${ptpDueDate}'/>");
});
	
function doValidation(){
  var rules={
		   odAmountWhenAlloc:{minLength: 0,maxLength:18,type:"money"},
		   odDaysWhenAlloc:{minLength: 0,maxLength:6,type:"int"},
		   addrOtherInfo:{minLength: 0,maxLength:512,type:"string"},
		   peopleInFamily:{minLength: 0,maxLength:3,type:"int"},
		   aplcSalary:{minLength: 0,maxLength:8,type:"money"},
		   coAplcSalary:{minLength: 0,maxLength:8,type:"money"},
		   monthlyOutgo4OtherLoan:{minLength: 0,maxLength:18,type:"money"},
		   monthlyAvaiIncome:{minLength: 0,maxLength:8,type:"money"},
		   monthlyOutgo4Gsafc:{minLength: 0,maxLength:8,type:"money"},
		   ptpAmount:{minLength: 0,maxLength:8,type:"money"},
		   days3rdPartyCtrlCar:{minLength: 0,maxLength:6,type:"int"},
		   cfvConfirmedCarLctn:{minLength: 0,maxLength:128,type:"string"},
		   cfvConfirmedCarKcode:{minLength: 0,maxLength:64,type:"string"},
		   detailOfNotPay:{minLength: 0,maxLength:512,type:"string"}
    };
		
	if(!validateField(rules)){
	   alert("<fmt:message key='inputErrorPlsCheck'/>!");
	   return false;
	}
	
	return true;
}

function submitForm(){
  if(doValidation()){
    form1.submit();
  }
}

function addCfvRecord(){
    $("#act4JS").attr("value", "addCfvRecord");
	var url="<%=basePath%>collection/field/editCfvRecord.jsp?objectName=cfvInfo&objectEvent=PreAddCfvRecord&caseId=<c:out value='${caseSum.caseId}'/>&cfvRecordId="+"&act4JS='addCfvRecord'";
	parent.parent.showDialog(window,600,470,'<fmt:message key="Add"/><fmt:message key="cfv_record"/>',url);
}

function editCfvRecord(cfvRecordId){
	    $("#act4JS").attr("value", "updateCfvRecord");
	    $("#theRowID4JS").attr("value", cfvRecordId);
		var url="<%=basePath%>collection/field/editCfvRecord.jsp?objectName=cfvInfo&objectEvent=PreEditCfvRecord&caseId=<c:out value='${caseSum.caseId}'/>&cfvRecordId="+cfvRecordId+"&act4JS='updateCfvRecord'";
		parent.parent.showDialog(window,600,470,'<fmt:message key="Edit"/><fmt:message key="cfv_record"/>',url);
}

function deleteCfvRecord(cfvRecordId){
		if(confirm("<fmt:message key="Delete"/>?")){
			var url = "<%=basePath%>collection/field/editCfvRecord.jsp?objectName=cfvInfo&objectEvent=RemoveCfvRecord&cfvRecordId="+cfvRecordId;
		   
		    $.ajax({
			  type: 'POST',
			  url: url,
			  success: function(result){
				var theRowID4JS ="#"+cfvRecordId;
				$(theRowID4JS).remove();
		      },
			});			
	   }
}
		
function handleAddOrEditCfvRecord(retData, act4JS){  
       var cfvRecord = eval("("+retData+")");
       
       var newRow =
			'<td style="text-align:center;">' + cfvRecord.contactedBfVisit + "</td>" +
			'<td style="text-align:center;">' + cfvRecord.visitDate + "</td>" +
			'<td style="text-align:center;">' + cfvRecord.visitType + "</td>" +
			'<td style="text-align:center;">' + cfvRecord.odAmountWhenVisit + "</td>" +
			'<td style="text-align:center;">' + cfvRecord.nextAction + "</td>" +
			'<td style="text-align:center;">' + cfvRecord.detailOfNextAction + "</td>" +			
			'<td style="text-align:center;">' + cfvRecord.nextReviewDate + "</td>" +
			'<td align="center">'  +
				'<a href="javascript:editCfvRecord(\'' + cfvRecord.cfvRecordId + '\')"><fmt:message key="Edit"/></a>' + 
				"&nbsp;|&nbsp;" +
				'<a href=\"javascript:deleteCfvRecord(\'' + cfvRecord.cfvRecordId + '\')"><fmt:message key="Delete"/></a>'+
			"</td>";
		    
	   if(act4JS=="addCfvRecord"){  
		    newRow = "<tr id='" + cfvRecord.cfvRecordId +"'>" + newRow + "</tr>";
	        $("#cfvRecordTable tr:last").after(newRow);
       }
       else if(act4JS=="updateCfvRecord"){
          var theRowID4JS ="#"+$("#theRowID4JS").attr("value");
          $(theRowID4JS).html(newRow);
       }
}

function handleReturnData(retData){
    if(retData==undefined || retData==""){
       return;
    }
     
    var act4JS = $("#act4JS").attr("value");
    if(act4JS=="addCfvRecord" || act4JS=="updateCfvRecord"){
       handleAddOrEditCfvRecord(retData,act4JS);
    }
	
	parent.parent.closeDialog();
 }
</script>

<c:set var="language">
	<c:choose>
		<c:when test="${sessionScope.language=='zh_CN'}">zh-cn</c:when>
		<c:when test="${sessionScope.language=='zh_TW'}">zh-tw</c:when>
		<c:when test="${sessionScope.language=='en_EN'}">en</c:when>
	</c:choose>
</c:set>
<div style="color:red" align="center"><c:out value="${errorMsg}"/></div>
<form name="form1" id="form1" method="post" onsubmit="return doValidation();" action="<%=basePath%>collection/field/CFVInfo.jsp?objectName=cfvInfo&objectEvent=SaveCfvInfo">
<input type="hidden" name="caseId" id="caseId" value="<c:out value='${caseSum.caseId}'/>"/>
<input type="hidden" name="taskId" id="taskId" value="<c:out value='${taskId}'/>"/>
<input type="hidden" id="act4JS"/>
<input type="hidden" id="theRowID4JS"/>
<!--一般信息 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="cfv_sctn_general_info"/></th>
	</tr>
	</thead>
	<tr>
		<td width="10%" class="tdTitle"><fmt:message key="cfv_cfvname"/></td>
		<td width="15%"><c:out value="${cfvUser}"/></td>
		<td width="15%" class="tdTitle"><fmt:message key="cfv_borrower_name"/></td>
		<td width="20%"><c:out value="${caseSum.bpMain.businessPartnerNme}"/></td>
		<td width="10%" class="tdTitle"><fmt:message key="cfv_contract_no"/></td>
		<td><c:out value="${caseSum.contractNo}"/></td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_has_co_applicant"/></td>
		<td>
		   <c:choose>
		      <c:when test="${coborrowerName==null}"><fmt:message key="No"/></c:when>
		      <c:otherwise><fmt:message key="Yes"/></c:otherwise>
		   </c:choose>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_has_guarantor"/></td>
		<td>
		   <c:choose>
		      <c:when test="${guarantee==null}"><fmt:message key="No"/></c:when>
		      <c:otherwise><fmt:message key="Yes"/></c:otherwise>
		   </c:choose>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_allocation_date"/></td>
		<td>	
		  <c:out value="${allocationDate}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_od_amount_when_alloc"/></td>
		<td><input type="text" name="odAmountWhenAlloc" id="odAmountWhenAlloc" maxlength="18" value="<c:out value="${cfvResult.odAmountWhenAlloc}"/>"/></td>
		<td class="tdTitle"><fmt:message key="cfv_od_days_when_alloc"/></td>
		<td colspan="3"><input type="text" name="odDaysWhenAlloc" id="odDaysWhenAlloc" maxlength="6" value="<c:out value="${cfvResult.odDaysWhenAlloc}"/>"/></td>		
	</tr>
</table>


<!-- 电话号码信息-->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="cfv_sctn_phonel_info"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="17%" class="tdTitle"><fmt:message key="cfv_cust_mobile_verify_rslt"/></td>
		<td width="17%">
			<select name="custMobileVerifyRslt" id="custMobileVerifyRslt">
			   <c:forEach var="items" items="${phoneVerifyMap0}">
				 <option <c:if test="${cfvResult.custMobileVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td width="17%" class="tdTitle"><fmt:message key="cfv_cust_hm_phone_verify_rslt"/></td>
		<td>
			<select name="custHmPhoneVerifyRslt" id="custHmPhoneVerifyRslt">
			  <c:forEach var="items" items="${phoneVerifyMap0}">
				 <option <c:if test="${cfvResult.custHmPhoneVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_cust_wk_phone_verify_rslt"/></td>
		<td>
			<select name="custWkPhoneVerifyRslt" id="custWkPhoneVerifyRslt">
			   <c:forEach var="items" items="${phoneVerifyMap0}">
				 <option <c:if test="${cfvResult.custWkPhoneVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_co_aplc_mobile_verify_rslt"/></td>
		<td>
			<select name="coAplcMobileVerifyRslt" id="coAplcMobileVerifyRslt">
			  <c:forEach var="items" items="${phoneVerifyMap1}">
				 <option <c:if test="${cfvResult.coAplcMobileVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_co_aplc_hm_phone_verify_rslt"/></td>
		<td>
			<select name="coAplcHmPhoneVerifyRslt" id="coAplcHmPhoneVerifyRslt">
			   <c:forEach var="items" items="${phoneVerifyMap1}">
				 <option <c:if test="${cfvResult.coAplcHmPhoneVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_co_aplc_wk_phone_verify_rslt"/></td>
		<td >
			<select name="coAplcWkPhoneVerifyRslt" id="coAplcWkPhoneVerifyRslt">
			  <c:forEach var="items" items="${phoneVerifyMap1}">
				 <option <c:if test="${cfvResult.coAplcWkPhoneVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_guarantor_mobile_verify_rslt"/></td>
		<td >
			<select name="guarantorMobileVerifyRslt" id="guarantorMobileVerifyRslt">
			   <c:forEach var="items" items="${phoneVerifyMap2}">
				 <option <c:if test="${cfvResult.guarantorMobileVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_guarantor_hm_phone_verify_rslt"/></td>
		<td >
			<select name="guarantorHmPhoneVerifyRslt" id="guarantorHmPhoneVerifyRslt">
			  <c:forEach var="items" items="${phoneVerifyMap2}">
				 <option <c:if test="${cfvResult.guarantorHmPhoneVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_guarantor_wk_phone_verify_rslt"/></td>
		<td >
			<select name="guarantorWkPhoneVerifyRslt" id="guarantorWkPhoneVerifyRslt">
			   <c:forEach var="items" items="${phoneVerifyMap2}">
				 <option <c:if test="${cfvResult.guarantorWkPhoneVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
	   <td class="tdTitle"><fmt:message key="cfv_parent_mobile_verify_rslt"/></td>
		<td >
			<select name="parentMobileVerifyRslt" id="parentMobileVerifyRslt">
			  <c:forEach var="items" items="${phoneVerifyMap0}">
				 <option <c:if test="${cfvResult.parentMobileVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_parent_hm_phone_verify_rslt"/></td>
		<td >
			<select name="parentHmPhoneVerifyRslt" id="parentHmPhoneVerifyRslt">
			   <c:forEach var="items" items="${phoneVerifyMap0}">
				 <option <c:if test="${cfvResult.parentHmPhoneVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_parent_wk_phone_verify_rslt"/></td>
		<td >
			<select name="parentWkPhoneVerifyRslt" id="parentWkPhoneVerifyRslt">
			  <c:forEach var="items" items="${phoneVerifyMap0}">
				 <option <c:if test="${cfvResult.parentWkPhoneVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	
	<tr>
	   <td class="tdTitle"><fmt:message key="cfv_other_mobiles_verify_rslt"/></td>
		<td >
			<select name="otherMobilesVerifyRslt" id="otherMobilesVerifyRslt">
			  <c:forEach var="items" items="${phoneVerifyMap0}">
				 <option <c:if test="${cfvResult.otherMobilesVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_other_hm_phone_verify_rslt"/></td>
		<td >
			<select name="otherHmPhoneVerifyRslt" id="otherHmPhoneVerifyRslt">
			   <c:forEach var="items" items="${phoneVerifyMap0}">
				 <option <c:if test="${cfvResult.otherHmPhoneVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_other_wk_phone_verify_rslt"/></td>
		<td >
			<select name="otherWkPhoneVerifyRslt" id="otherWkPhoneVerifyRslt">
			  <c:forEach var="items" items="${phoneVerifyMap0}">
				 <option <c:if test="${cfvResult.otherWkPhoneVerifyRslt==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	</tbody>
</table>

<!--地址状态 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="cfv_sctn_addr_info"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td class="tdTitle" style="width:8%;"><fmt:message key="cfv_addtnl_status_on_gmap"/></td>
		<td style="width:8%;">
			<select name="addtnlStatusOnGmap" id="addtnlStatusOnGmap">
			   <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.addtnlStatusOnGmap==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle" style="width:8%;"><fmt:message key="cfv_cust_addr_confirmed_on_phone"/></td>
		<td style="width:8%;">
			<select name="custAddrConfirmedOnPhone" id="custAddrConfirmedOnPhone">
			  <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.custAddrConfirmedOnPhone==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle" style="width:12%;"><fmt:message key="cfv_cust_addr_confirmed_on_cfv"/></td>
		<td style="width:22%;">
			<select name="custAddrConfirmedOnCfv" id="custAddrConfirmedOnCfv">
			  <c:forEach var="items" items="${addrVerifyMap0}">
				 <option <c:if test="${cfvResult.custAddrConfirmedOnCfv==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td class="tdTitle" ><fmt:message key="cfv_cust_lives_in_the_addr"/></td>
		<td >
			<select name="custLivesInTheAddr" id="custLivesInTheAddr">
			   <c:forEach var="items" items="${livingAddrMap}">
				 <option <c:if test="${cfvResult.custLivesInTheAddr==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_met_cust_at_the_addr"/></td>
		<td >
			<select name="metCustAtTheAddr" id="metCustAtTheAddr">
			  <c:forEach var="items" items="${meetingStatusMap}">
				 <option <c:if test="${cfvResult.metCustAtTheAddr==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_cust_lived_in_the_addr"/></td>
		<td >
			<select name="custLivedInTheAddr" id="custLivedInTheAddr">
			  <c:forEach var="items" items="${commonMap1}">
				 <option <c:if test="${cfvResult.custLivedInTheAddr==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_aplc_wk_addr_confirmed_on_cfv"/></td>
		<td >
			<select name="aplcWkAddrConfirmedOnCfv" id="aplcWkAddrConfirmedOnCfv">
			  <c:forEach var="items" items="${addrVerifyMap1}">
				 <option <c:if test="${cfvResult.aplcWkAddrConfirmedOnCfv==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_co_aplc_wk_addr_cfm_on_cfv"/></td>
		<td >
			<select name="coAplcWkAddrCfmOnCfv" id="coAplcWkAddrCfmOnCfv">
			 <c:forEach var="items" items="${addrVerifyMap3}">
				 <option <c:if test="${cfvResult.coAplcWkAddrCfmOnCfv==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_aplc_parent_hm_addr_collected"/></td>
		<td >
			<select name="aplcParentHmAddrCollected" id="aplcParentHmAddrCollected">
			  <c:forEach var="items" items="${addrVerifyMap0}">
				 <option <c:if test="${cfvResult.aplcParentHmAddrCollected==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_aplc_parent_wk_addr_collected"/></td>
		<td >
			<select name="aplcParentWkAddrCollected" id="aplcParentWkAddrCollected">
			  <c:forEach var="items" items="${addrVerifyMap1}">
				 <option <c:if test="${cfvResult.aplcParentWkAddrCollected==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_co_aplc_parent_hm_addr_clct"/></td>
		<td >
			<select name="coAplcParentHmAddrClct" id="coAplcParentHmAddrClct">
			   <c:forEach var="items" items="${addrVerifyMap2}">
				 <option <c:if test="${cfvResult.coAplcParentHmAddrClct==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_co_aplc_parent_wk_addr_clct"/></td>
		<td >
			<select name="coAplcParentWkAddrClct" id="coAplcParentWkAddrClct">
			   <c:forEach var="items" items="${addrVerifyMap3}">
				 <option <c:if test="${cfvResult.coAplcParentWkAddrClct==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
	    <td class="tdTitle"><fmt:message key="cfv_guarantor_wk_addr_confirmed"/></td>
		<td >
			<select name="guarantorWkAddrConfirmed" id="guarantorWkAddrConfirmed">
			   <c:forEach var="items" items="${addrVerifyMap5}">
				 <option <c:if test="${cfvResult.guarantorWkAddrConfirmed==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_guarantor_hm_addr_confirmed"/></td>
		<td >
			<select name="guarantorHmAddrConfirmed" id="guarantorHmAddrConfirmed">
			   <c:forEach var="items" items="${addrVerifyMap4}">
				 <option <c:if test="${cfvResult.guarantorHmAddrConfirmed==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_guarantor_contacted"/></td>
		<td >
			<select name="guarantorContacted" id="guarantorContacted">
			   <c:forEach var="items" items="${commonMap2}">
				 <option <c:if test="${cfvResult.guarantorContacted==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
	    <td class="tdTitle"><fmt:message key="cfv_other_contacts_hm_addr_clct"/></td>
		<td >
			<select name="otherContactsHmAddrClct" id="otherContactsHmAddrClct">
			   <c:forEach var="items" items="${addrSureMap}">
				 <option <c:if test="${cfvResult.otherContactsHmAddrClct==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_other_contacts_wk_addr_clct"/></td>
		<td >
			<select name="otherContactsWkAddrClct" id="otherContactsWkAddrClct">
			   <c:forEach var="items" items="${addrSureMap}">
				 <option <c:if test="${cfvResult.otherContactsWkAddrClct==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_addr_other_info"/></td>
		<td >
			<textarea name="addrOtherInfo" id="addrOtherInfo" rows="5" class="fiveoo"><c:out value="${cfvResult.addrOtherInfo}"/></textarea>
		</td>
		
	</tr>
	
	</tbody>
</table>

<!-- 家访情况 -->
<table class="dataTable table-striped table-hover table-border" id = "cfvRecordTable">
	<thead>
	<tr>
		<th colspan="8">
		    <span style="float:right;margin-right:10px;"><c:if test="${readonly=='false'}"><a href="javascript:addCfvRecord()"><fmt:message key="Add"/></a></c:if></span>
			<fmt:message key="cfv_sctn_visit_info"/>
		</th>
	</tr>
	</thead>
	<tr style="background-color:#F0F5FC;">
		<td style="text-align:center;"><fmt:message key="cfv_contacted_bf_visit"/></td>
		<td style="text-align:center;"><fmt:message key="cfv_visit_date"/></td>
		<td style="text-align:center;"><fmt:message key="cfv_visit_type"/></td>
		<td style="text-align:center;"><fmt:message key="cfv_od_amount_when_visit"/></td>
		<td style="text-align:center;"><fmt:message key="cfv_next_action"/></td>
		<td style="text-align:center;"><fmt:message key="cfv_detail_of_next_action"/></td>
		<td style="text-align:center;"><fmt:message key="cfv_next_review_date"/></td>
		<td style="width:80px;text-align:center;"><fmt:message key="Operation"/></td>
	</tr>
<c:forEach var="cfvRecord" items="${cfvRecords}">
	<tr>
		<td style="text-align:center;"><c:out value="${cfvRecord.contactedBfVisit}"/></td>
		<td style="text-align:center;"><fmt:formatDate value="${cfvRecord.visitDate}" pattern="yyyy-MM-dd HH:mm"/></td>
		<td style="text-align:center;"><c:out value="${visitAddrTypeMap[cfvRecord.visitType]}"/></td>
		<td style="text-align:center;"><c:out value="${cfvRecord.odAmountWhenVisit}"/></td>
		<td style="text-align:center;"><c:out value="${cfvNextActionMap[cfvRecord.nextAction]}"/></td>
		<td style="text-align:center;"><c:out value="${cfvRecord.detailOfNextAction}"/></td>
		<td style="text-align:center;"><fmt:formatDate value="${cfvRecord.nextReviewDate}" pattern="yyyy-MM-dd"/></td>
		<td style="text-align:center;">
		  <c:if test="${readonly=='false'}">
			<a href="javascript:editCfvRecord('<c:out value="${cfvRecord.cfvRecordId}"/>')"><fmt:message key="Edit"/></a>
			&nbsp;|&nbsp;<a href="javascript:deleteFee('<c:out value="${cfvRecord.cfvRecordId}"/>')"><fmt:message key="Delete"/></a>
		   </c:if>
		</td>
	</tr>
</c:forEach>
</table>

<!--家庭状况 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="cfv_sctn_family_info"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_marital_status"/></td>
		<td >
			<select name="maritalStatus" id="maritalStatus">
			  <c:forEach var="items" items="${maritalStatusMap}">
				 <option <c:if test="${cfvResult.maritalStatus==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_people_in_family"/></td>
		<td >
			<input type="text" name="peopleInFamily" id="peopleInFamily" value="<c:out value="${cfvResult.peopleInFamily}"/>" />
		</td>
		<td class="tdTitle"><fmt:message key="cfv_customer_situation"/></td>
		<td >
			<select name="customerSituation" id="customerSituation">
			   <c:forEach var="items" items="${customerStatusMap}">
				 <option <c:if test="${cfvResult.customerSituation==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	</tbody>
</table>

<!-- 财务状况-->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="cfv_sctn_finance_info"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_aplc_salary"/></td>
		<td >
			<input type="text" name="aplcSalary" id="aplcSalary" value="<c:out value="${cfvResult.aplcSalary}"/>"/>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_co_aplc_salary"/></td>
		<td >
			<input type="text" name="coAplcSalary" id="coAplcSalary" value="<c:out value="${cfvResult.coAplcSalary}"/>"/>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_housing_status"/></td>
		<td >
			<select name="housingStatus" id="housingStatus">
			   <c:forEach var="items" items="${housingStatusMap}">
				 <option <c:if test="${cfvResult.housingStatus==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_monthly_outgo_4_other_loan"/></td>
		<td >
			<input type="text" name="monthlyOutgo4OtherLoan" id="monthlyOutgo4OtherLoan" value="<c:out value="${cfvResult.monthlyOutgo4OtherLoan}"/>"/>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_monthly_avai_income"/></td>
		<td >
			<input type="text" name="monthlyAvaiIncome" id="monthlyAvaiIncome" value="<c:out value="${cfvResult.monthlyAvaiIncome}"/>"/>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_monthly_outgo_4_gsafc"/></td>
		<td >
			<input type="text" name="monthlyOutgo4Gsafc" id="monthlyOutgo4Gsafc" value="<c:out value="${cfvResult.monthlyOutgo4Gsafc}"/>"/>
		</td>
	</tr>
	</tbody>
</table>

<!--PTP承诺还款-->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="cfv_sctn_ptp_info"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_cust_type_4_ph_ptp"/></td>
		<td >
			<select name="custType4PhPtp" id="custType4PhPtp">
			   <c:forEach var="items" items="${customerTypeMap}">
				 <option <c:if test="${cfvResult.custType4PhPtp==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_cust_ptp_on_phone"/></td>
		<td >
			<select name="custPtpOnPhone" id="custPtpOnPhone">
			  <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.custPtpOnPhone==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_cust_type_4_cfv_ptp"/></td>
		<td >
			<select name="custType4CfvPtp" id="custType4CfvPtp">
			   <c:forEach var="items" items="${customerTypeMap}">
				 <option <c:if test="${cfvResult.custType4CfvPtp==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_cust_ptp_on_cfv"/></td>
		<td >
			<select name="custPtpOnCfv" id="custPtpOnCfv">
			  <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.custPtpOnCfv==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_cust_refused_to_pay"/></td>
		<td >
			<select name="custRefusedToPay" id="custRefusedToPay">
			   <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.custRefusedToPay==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_ptp_due_date"/></td>
		<td >
			<input type="text" name="ptpDueDate" id="ptpDueDate" value="<c:out value="${ptpDueDate}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_ptp_amount"/></td>
		<td >
			<input type="text" name="ptpAmount" id="ptpAmount" value="<c:out value="${cfvResult.ptpAmount}"/>" />
		</td>
	</tr>
	</tbody>
</table>

<!--车辆情况 --> 
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="cfv_sctn_car_info"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_car_at_hm_addr"/></td>
		<td >
			<select name="carAtHmAddr" id="carAtHmAddr">
			  <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.carAtHmAddr==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_car_at_wk_addr"/></td>
		<td >
			<select name="carAtWkAddr" id="carAtWkAddr">
			   <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.carAtWkAddr==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_car_is_in_hand_of_debtor"/></td>
		<td >
			<select name="carIsInHandOfDebtor" id="carIsInHandOfDebtor">
			  <c:forEach var="items" items="${commonMap1}">
				 <option <c:if test="${cfvResult.carIsInHandOfDebtor==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_car_situation"/></td>
		<td >
			<select name="carSituation" id="carSituation">
			  <c:forEach var="items" items="${carStatusMap}">
				 <option <c:if test="${cfvResult.carSituation==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_days_3rd_party_ctrl_car"/></td>
		<td >
			<input type="text" name="days3rdPartyCtrlCar" id="days3rdPartyCtrlCar" value="<c:out value="${cfvResult.days3rdPartyCtrlCar}"/>" />
		</td>
		<td class="tdTitle"><fmt:message key="cfv_located_car"/></td>
		<td >
			<select name="cfvLocatedCar" id="cfvLocatedCar">
			  <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.cfvLocatedCar==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_cfm_stick_gps"/></td>
		<td >
			<select name="cfvCfmStickGps" id="cfvCfmStickGps">
			  <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.cfvCfmStickGps==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_confirmed_car_lctn"/></td>
		<td >
			<input type="text" name="cfvConfirmedCarLctn" id="cfvConfirmedCarLctn" value="<c:out value="${cfvResult.cfvConfirmedCarLctn}"/>"  />
		</td>
		<td class="tdTitle"><fmt:message key="cfv_confirmed_car_kcode"/></td>
		<td >
			<input type="text" name="cfvConfirmedCarKcode" id="cfvConfirmedCarKcode" value="<c:out value="${cfvResult.cfvConfirmedCarKcode}"/>" />
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_time_located_car"/></td>
		<td >
			<input type="text" name="timeLocatedCar" id="timeLocatedCar" value="<c:out value="${timeLocatedCar}"/>" 
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd HH:mm'})"/>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_cust_car_evaluation"/></td>
		<td >
			<select name="custCarEvaluation" id="custCarEvaluation">
			   <c:forEach var="items" items="${carEvalMarkMap}">
				 <option <c:if test="${cfvResult.custCarEvaluation==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_car_evaluation"/></td>
		<td >
			<select name="cfvCarEvaluation" id="cfvCarEvaluation">
			  <c:forEach var="items" items="${carEvalMarkMap}">
				 <option <c:if test="${cfvResult.cfvCarEvaluation==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	</tbody>
</table>

<!--逾期原因  --> 
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="cfv_sctn_od_reason"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td class="tdTitle" style="width:14%;"><fmt:message key="cfv_cust_reason_of_not_pay"/></td>
		<td style="width:10%;">
			<select name="custReasonOfNotPay" id="custReasonOfNotPay">
			   <c:forEach var="items" items="${reasonNotPayMap}">
				 <option <c:if test="${cfvResult.custReasonOfNotPay==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle" style="width:14%;"><fmt:message key="cfv_reason_of_not_pay"/></td>
		<td style="width:10%;">
			<select name="cfvReasonOfNotPay" id="cfvReasonOfNotPay">
			   <c:forEach var="items" items="${reasonNotPayMap}">
				 <option <c:if test="${cfvResult.cfvReasonOfNotPay==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle" style="width:14%;"><fmt:message key="cfv_detail_of_not_pay"/></td>
		<td style="width:38%;">
			<textarea name="detailOfNotPay" id="detailOfNotPay" rows="5" class="fiveoo"><c:out value="${cfvResult.detailOfNotPay}"/></textarea>
		</td>
	</tr>
	</tbody>
</table>

<!--地方仲裁 -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="2"><fmt:message key="cfv_sctn_local_juris"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
	    <td class="tdTitle"><fmt:message key="cfv_signed_agr_chg_jrdtn"/></td>
		<td width="70%">
			<select name="signedAgrChgJrdtn" id="signedAgrChgJrdtn">
			   <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.signedAgrChgJrdtn==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	</tbody>
</table>

<!--欺诈  -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="cfv_sctn_fraud"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_fraud_flag"/></td>
		<td >
			<select name="fraudFlag" id="fraudFlag">
			  <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.fraudFlag==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_fraud_type"/></td>
		<td >
			<select name="fraudType" id="fraudType">
			  <c:forEach var="items" items="${fraudTypeMap}">
				 <option <c:if test="${cfvResult.fraudType==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_fraud_objects"/></td>
		<td >
			<select name="fraudObjects" id="fraudObjects" multiple="multiple" size="6">
			   <c:forEach var="items" items="${fraudObjMap}">
				 <option <c:if test="${selFraudObjectsMap[items.key]==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
			<fmt:message key="cfv_multi_selection"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_borrower_wk_unit_fake"/></td>
		<td>
			<select name="borrowerWkUnitFake" id="borrowerWkUnitFake">
			  <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.borrowerWkUnitFake==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_fake_addr_in_aplcn_form"/></td>
		<td colspan="3">
			<select name="fakeAddrInAplcnForm" id="fakeAddrInAplcnForm">
			  <c:forEach var="items" items="${commonMap0}">
				 <option <c:if test="${cfvResult.fakeAddrInAplcnForm==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	</tbody>
</table>

<!--紧急程度-->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="cfv_sctn_emgncy_lvl"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td class="tdTitle"><fmt:message key="cfv_confidence_level"/></td>
		<td >
			<select name="confidenceLevel" id="confidenceLevel">
			  <c:forEach var="items" items="${confidenceLvlMap}">
				 <option <c:if test="${cfvResult.confidenceLevel==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
		<td class="tdTitle"><fmt:message key="cfv_emergency_level"/></td>
		<td colspan="3">
			<select name="emergencyLevel" id="emergencyLevel">
			   <c:forEach var="items" items="${emergencyLvlMap}">
				 <option <c:if test="${cfvResult.emergencyLevel==items.key}">selected</c:if> value="<c:out value="${items.key}"/>"><c:out value="${items.value}"/></option>
			   </c:forEach>
			</select>
		</td>
	</tr>
	</tbody>
</table>   
<div align="center"><input type="button" value="<fmt:message key="Save"/>" onclick="submitForm()" <c:if test="${readonly!='false'}">disabled</c:if> /></div>
</form>
<%-- 用于显示调节 --%>
<div style="height:30%">
 </div>
   
<div style="height:160px;"></div>
<br/>
<br/>
<br/>
<br/>
<br/>
<br/>
<br/>
<br/>
<br/>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>