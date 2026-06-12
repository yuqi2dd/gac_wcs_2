<%@page contentType="text/html;charset=GBK"%>
<%@ include file="/basepage/module/datalist_header.jsp"%>
<!-- “˝»ÎÀÆ”°π¶ƒ‹ -->
<%@include file="/basepage/module/watermark.jsp"%>
<!-- “˝»ÎÕ—√Ù–°—€æ¶–¸∏°◊Èº˛ -->
<%@include file="/basepage/module/desensitization_eye.jsp"%>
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
	var TABLE_NAME = "<fmt:message key='lawsuit.lawinfo'/>";
	// Œ™Õ—√Ùƒ£øÈ…Ë÷√contractNo±‰¡ø
	var contractNo = "<c:out value='${caseSum.contractNo}'/>";

	function saveLawCase(caseId){
	
    	
    	
/* 		if(!validateField(rules)){
		   return false; */
	
		//if(confirm("<fmt:message key="lawsuit.saveLawCase"/>?")){
		
		var rules = {
	   		formName:'form1',
	   		caseNbrFst:{minLength:0,maxLength: 30,type:"string"},
	   		caseNbrSec:{minLength:0,maxLength: 30,type:"string"},
	   		caseNbrRetrial:{minLength:0,maxLength: 30,type:"string"},
	   		retrialAppellor:{minLength:0,maxLength: 30,type:"string"},
	   		executeCaseNbr:{minLength:0,maxLength: 30,type:"string"},
	   		appellor :{minLength:0,maxLength: 30,type:"string"},
	   		operatorLawyerName:{minLength:0,maxLength: 10,type:"string"},
	   		operatorLawyerAssistantName:{minLength:0,maxLength: 10,type:"string"},
	   		operatorSpecialistName:{minLength:0,maxLength: 10,type:"string"},
	   		courtOpenAddressFst:{minLength:0,maxLength: 50,type:"string"},
	   		courtOpenAddressFst2:{minLength:0,maxLength: 50,type:"string"},
	   		courtOpenAddressSec:{minLength:0,maxLength: 50,type:"string"},
	   		courtOpenAddressSec2:{minLength:0,maxLength: 50,type:"string"},
	   		courtOpenAddressRetrial:{minLength:0,maxLength: 50,type:"string"},
	   		courtOpenAddressRetrial2:{minLength:0,maxLength: 50,type:"string"},
	   		applyPropertyProtectStatus:{minLength:0,maxLength: 100,type:"string"},
	   		advocateResult:{minLength:0,maxLength: 500,type:"string"},
	   		judgmentResult:{minLength:0,maxLength: 1000,type:"string"},
	   		adjustResult:{minLength:0,maxLength: 1000,type:"string"},
	   		executeAdjustContent:{minLength:0,maxLength: 500,type:"string"},
	   		executeResult:{minLength:0,maxLength: 500,type:"string"},
	   		otherArbitrationResult:{minLength:0,maxLength: 50,type:"string"},
	   		arbitrationResultSec:{minLength:0,maxLength:1000,type:"string"},
	   		arbitrationResultRetrial:{minLength:0,maxLength: 500,type:"string"},
	   		operatorNote:{minLength:0,maxLength: 1000,type:"string"},
	   		arbitrationResultFst:{minLength:0,maxLength: 1000,type:"string"},
	   		
	   		arbitrationMoney:{minLength:0,maxLength: 13,type:"money"},
	   		arbitrationPrincipal:{minLength:0,maxLength: 13,type:"money"},
	   		arbitrationInterest:{minLength:0,maxLength: 13,type:"money"},
	   		arbitrationPenalty:{minLength:0,maxLength: 13,type:"money"},
	   		arbitrationFee:{minLength:0,maxLength: 13,type:"money"},
	   		feeReturnedAfterJudgment:{minLength:0,maxLength: 13,type:"money"},
	   		abamMyNoteFee:{minLength:0,maxLength: 13,type:"money"},
	   		abamMyEvaluateFee:{minLength:0,maxLength: 13,type:"money"},
	   		abamMyJudgementFee:{minLength:0,maxLength: 13,type:"money"},
	   		abamMyNoteFee:{minLength:0,maxLength: 13,type:"money"},
	   		abamMyEvaluateFee:{minLength:0,maxLength: 13,type:"money"},
	   		abamMyJudgementFee:{minLength:0,maxLength: 13,type:"money"},
	   		abamMyAPF:{minLength:0,maxLength: 13,type:"money"},
	   		abamMyHoldFee:{minLength:0,maxLength: 13,type:"money"},
	   		abamMyOtherFee:{minLength:0,maxLength: 13,type:"money"},
	   		abamMyExecuteFee:{minLength:0,maxLength: 13,type:"money"},
	   		abamMyWinFee:{minLength:0,maxLength: 13,type:"money"},
	   		paymentAmount:{minLength:0,maxLength: 13,type:"money"},
	   		
	   		paymentReturnDays:{minLength:0,maxLength: 5,type:"int"},
	   		operatorLawyerTel:{minLength:0,maxLength: 20,type:"int"},
	   		operatorLawyerAssistantTel:{minLength:0,maxLength: 20,type:"int"},
	   		operatorSpecialistTel:{minLength:0,maxLength: 20,type:"int"},
    	};
    	 
    	if(validateField(rules,"","")){
    		if(confirm("<fmt:message key="lawsuit.saveLawCase"/>?"))
    			form1.submit();
    			return true;
    	}else{
    		alert("<fmt:message key='inputErrorPlsCheck'/>!");
    		return false;
   		};
		
		return false;
	}
	function addFee(){
	    $("#act4JS").attr("value", "addFee");
		var url="<%=basePath%>collection/lawsuit/fee.jsp?objectName=LitigaDetail&objectEvent=PreAddFee&contractNo=<c:out value='${caseSum.contractNo}'/>&caseId=<c:out value='${lawsuit.caseId}'/>";
		parent.parent.showDialog(window,600,470,'<fmt:message key="Add"/><fmt:message key="lawsuit.lawfee"/>',url);
	}
	function editFee(feeId){
	    $("#act4JS").attr("value", "updateFee");
	    $("#theRowID4JS").attr("value", feeId);
		var url="<%=basePath%>collection/lawsuit/fee.jsp?objectName=LitigaDetail&objectEvent=PreEditFee&contractNo=<c:out value='${caseSum.contractNo}'/>&caseId=<c:out value='${lawsuit.caseId}'/>"+"&feeId="+feeId;
		parent.parent.showDialog(window,600,470,'<fmt:message key="Edit"/><fmt:message key="lawsuit.lawfee"/>',url);
	}
	function deleteFee(feeId){
		if(confirm("<fmt:message key="Delete"/>?")){
			var url = "<%=basePath%>collection/lawsuit/lawcase.jsp?objectName=LitigaDetail&objectEvent=RemoveFee&"
				+"caseId=<c:out value='${lawsuit.caseId}'/>&feeId="+feeId;
			
			$.ajax({
			  type: 'POST',
			  url: url,
			  success: function(result){
				var theRowID4JS ="#"+feeId;
				$(theRowID4JS).remove();
		      },
			});	
		}
	}
	function addEstimate(){
	     $("#act4JS").attr("value", "addEstimate");
		var url="<%=basePath%>collection/lawsuit/estimate.jsp?objectName=LitigaDetail&objectEvent=PreAddEstimate&caseId=<c:out value='${lawsuit.caseId}'/>&contractNo=<c:out value='${caseSum.contractNo}'/>";
		parent.parent.showDialog(window,600,430,'<fmt:message key="Add"/><fmt:message key="lawsuit.estimateList"/>',url);
	}
	function editEstimate(estimateId){
	    $("#act4JS").attr("value", "updateEstimate");
	    $("#theRowID4JS").attr("value", estimateId);
		var url="<%=basePath%>collection/lawsuit/estimate.jsp?objectName=LitigaDetail&objectEvent=PreEditEstimate&caseId=<c:out value='${lawsuit.caseId}'/>&contractNo=<c:out value='${caseSum.contractNo}'/>"+"&estimateId="+estimateId;
		parent.parent.showDialog(window,600,430,'<fmt:message key="Edit"/><fmt:message key="lawsuit.estimateList"/>',url);
	}
	function deleteEstimate(estimateId){
		if(confirm("<fmt:message key="Delete"/>?")){
			var url = "<%=basePath%>collection/lawsuit/lawcase.jsp?objectName=LitigaDetail&objectEvent=RemoveEstimate&caseId=<c:out value='${lawsuit.caseId}'/>&estimateId="+estimateId;
			
			$.ajax({
			  type: 'POST',
			  url: url,
			  success: function(result){
				var theRowID4JS ="#"+estimateId;
				$(theRowID4JS).remove();
		      },
			});	
		}
	}
	function addCourt(){
	    $("#act4JS").attr("value", "addCourt");
		var url="<%=basePath%>collection/lawsuit/court.jsp?objectName=LitigaDetail&objectEvent=PreAddCourt&caseId=<c:out value='${lawsuit.caseId}'/>&contractNo=<c:out value='${caseSum.contractNo}'/>";
		parent.parent.showDialog(window,600,430,'<fmt:message key="Add"/><fmt:message key="lawsuit.courtInfo"/>',url);
	}
	function editCourt(courtId){
	    $("#act4JS").attr("value", "updateCourt");
	    $("#theRowID4JS").attr("value", courtId);
		var url="<%=basePath%>collection/lawsuit/court.jsp?objectName=LitigaDetail&objectEvent=PreEditCourt&caseId=<c:out value='${lawsuit.caseId}'/>&contractNo=<c:out value='${caseSum.contractNo}'/>"+"&courtId="+courtId;
		parent.parent.showDialog(window,600,430,'<fmt:message key="Edit"/><fmt:message key="lawsuit.courtInfo"/>',url);
	}
	function deleteCourt(courtId){
		if(confirm("<fmt:message key="Delete"/>?")){
			var url = "<%=basePath%>collection/lawsuit/lawcase.jsp?objectName=LitigaDetail&objectEvent=RemoveCourt&caseId=<c:out value='${lawsuit.caseId}'/>&courtId="+courtId;
		   
		    $.ajax({
			  type: 'POST',
			  url: url,
			  success: function(result){
				var theRowID4JS ="#"+courtId;
				$(theRowID4JS).remove();
		      },
			});			
	   }
	}

    function handleAddOrEditCourt(retData, act4JS){
       var theCourt = eval("("+retData+")");
       
       var newRow =
			'<td style="text-align:center;">' + theCourt.courtName + "</td>" +
			'<td style="text-align:center;">' + theCourt.courtType + "</td>" +
			'<td style="text-align:center;">' + theCourt.justice + "</td>" +
			'<td style="text-align:center;">' + theCourt.phone + "</td>" +
			'<td style="text-align:center;">' + theCourt.courtAddress + "</td>" +
			'<td style="text-align:center;">' + theCourt.city + "</td>" +
			'<td style="text-align:center;">' + theCourt.district + "</td>" +
			'<td style="text-align:center;">' + theCourt.enterUserId + "</td>" +
			'<td style="text-align:center;">' + theCourt.enterTime+ "</td>" +
			'<td align="center">'  +
				'<a href="javascript:editCourt(\'' + theCourt.courtId + '\')"><fmt:message key="Edit"/></a>' + 
				"&nbsp;&nbsp;|&nbsp;&nbsp;" +
				'<a href=\"javascript:deleteCourt(\'' + theCourt.courtId + '\')"><fmt:message key="Delete"/></a>'+
			"</td>";
		    
	   if(act4JS=="addCourt"){
		    newRow = "<tr id='" + theCourt.courtId +"'>" + newRow + "</tr>";
	        $("#courtTable tr:last").after(newRow);
       }
       else if(act4JS=="updateCourt"){
          var theRowID4JS ="#"+$("#theRowID4JS").attr("value");
          $(theRowID4JS).html(newRow);
       }
    }

    function handleAddOrEditFee(retData, act4JS){
       var theFee = eval("("+retData+")");
       
       var newRow =
			'<td style="text-align:center;">' + theFee.feeType + "</td>" +
			'<td style="text-align:center;">' + theFee.feeAmount + "</td>" +
			'<td style="text-align:center;">' + theFee.feeDate + "</td>" +
			'<td style="text-align:center;">' + theFee.paymentUser + "</td>" +
			'<td style="text-align:center;">' + theFee.invoiceReimbursementStatus + "</td>" +
			'<td style="text-align:center;">' + theFee.enterUserId + "</td>" +
			'<td align="center">'  +
				'<a href="javascript:editFee(\'' + theFee.feeId + '\')"><fmt:message key="Edit"/></a>' + 
				"&nbsp;|&nbsp;" +
				'<a href=\"javascript:deleteFee(\'' + theFee.feeId + '\')"><fmt:message key="Delete"/></a>'+
			"</td>";
		    
	   if(act4JS=="addFee"){
		    newRow = "<tr id='" + theFee.feeId +"'>" + newRow + "</tr>";
	        $("#feeTable tr:last").after(newRow);
       }
       else if(act4JS=="updateFee"){
          var theRowID4JS ="#"+$("#theRowID4JS").attr("value");
          $(theRowID4JS).html(newRow);
       }
    }
    
    function handleAddOrEditEstimate(retData, act4JS){
       var theEstimate = eval("("+retData+")");
       
       var newRow =
			'<td style="text-align:center;">' + theEstimate.orgName + "</td>" +
			'<td style="text-align:center;">' + theEstimate.agencyProperty + "</td>" +
			'<td style="text-align:center;">' + theEstimate.orgAddress + "</td>" +
			'<td style="text-align:center;">' + theEstimate.linkman + "</td>" +
			'<td style="text-align:center;">' + theEstimate.phone + "</td>" +
			'<td style="text-align:center;">' + theEstimate.estimateTime + "</td>" +			
			'<td style="text-align:center;">' + theEstimate.estimateAmount + "</td>" +
			'<td style="text-align:center;">' + theEstimate.enterUserId + "</td>" +
			'<td style="text-align:center;">' + theEstimate.enterTime + "</td>" +
			'<td align="center">'  +
				'<a href="javascript:editEstimate(\'' + theEstimate.estimateId + '\')"><fmt:message key="Edit"/></a>' + 
				"&nbsp;|&nbsp;" +
				'<a href=\"javascript:deleteEstimate(\'' + theEstimate.estimateId + '\')"><fmt:message key="Delete"/></a>'+
			"</td>";
		    
	   if(act4JS=="addEstimate"){  
		    newRow = "<tr id='" + theEstimate.estimateId +"'>" + newRow + "</tr>";
	        $("#estimateTable tr:last").after(newRow);
       }
       else if(act4JS=="updateEstimate"){
          var theRowID4JS ="#"+$("#theRowID4JS").attr("value");
          $(theRowID4JS).html(newRow);
       }
    }
    
	function handleReturnData(retData){
	    if(retData==undefined || retData==""){
	       return;
	    }
	     
	    var act4JS = $("#act4JS").attr("value");
	    if(act4JS=="addCourt" || act4JS=="updateCourt"){
	       handleAddOrEditCourt(retData,act4JS);
	    }
		else if(act4JS=="addFee" || act4JS=="updateFee"){
		   handleAddOrEditFee(retData,act4JS);
		}
		else if(act4JS=="addEstimate" || act4JS=="updateEstimate"){
		   handleAddOrEditEstimate(retData,act4JS);
		}
		
		parent.parent.closeDialog();
    }
    
    function getReturnData(){
    	var rules = {
    		formName:'form1',
    		caseNbrFst:{minLength:1,maxLength: 30,type:"string"},
    	};
		if(!validateField(rules)){
		   return false;
		}else{
		   saveLawCase();
	    }    
    }
</script>

<c:set var="language">
	<c:choose>
		<c:when test="${sessionScope.language=='zh_CN'}">zh-cn</c:when>
		<c:when test="${sessionScope.language=='zh_TW'}">zh-tw</c:when>
		<c:when test="${sessionScope.language=='en_EN'}">en</c:when>
	</c:choose>
</c:set>

<form name="form1" id="form1" method="post" action="<%=basePath%>collection/lawsuit/lawcase.jsp?objectName=LitigaDetail&objectEvent=SaveLawCase"">
<input type="hidden" name="caseId" id="caseId" value="<c:out value='${lawsuit.caseId}'/>"/`>
<input type="hidden" name="taskId" id="taskId" value="<c:out value='${taskId}'/>"/`>
<input type="hidden" name="redirectUrl" id="redirectUrl" value="<%=basePath%>collection/lawsuit/lawcase.jsp?objectName=LitigaDetail&objectEvent=ViewCase&caseId=<c:out value="${lawsuit.caseId}"/>&"/>
<input type="hidden" id="act4JS"/>
<input type="hidden" id="theRowID4JS"/>
<!-- ÂÆ¢Êà∑Âü∫Êú¨‰ø°ÊÅØ -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="custBasicInfo"/></th>
	</tr>
	</thead>
	<tr>
		<td width="13%"><fmt:message key="customName"/></td>
		<td width="14%">
			<!--Õ—√Ù◊÷∂Œ-->
			<span class="desensitized-field"
				  data-field-type="name"
				  data-enable-toggle="true">
                  <c:out value="${caseSum.bpMain.businessPartnerNme}"/>
            </span>
		</td>
		<td width="15%"><fmt:message key="contractNo"/></td>
		<td width="20%"><c:out value="${caseSum.contractNo}"/></td>
		<td width="12%"><fmt:message key="lawsuit.lawsuitSn"/></td>
		<td><c:out value="${lawsuit.lawsuitSn}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="CustomerIdNbr"/></td>
		<td>
			<!--Õ—√Ù◊÷∂Œ-->
			<span class="desensitized-field"
				  data-field-type="idCard"
				  data-enable-toggle="true">
                  <c:out value="${caseSum.bpMain.businessPartnerNbr}"/>
            </span>
		</td>
		<td><fmt:message key="Contract.coborrowerName"/></td>
		<td>
			<!--Õ—√Ù◊÷∂Œ-->
			<span class="desensitized-field"
				  data-field-type="name"
				  data-enable-toggle="true">
                  <c:out value="${coborrowerName}"/>
            </span>
		</td>
		<td><fmt:message key="lawsuit.lawstep"/></td>
		<td>	
		<select name="lawStep" id="lawStep">
			<c:forEach var="ft" items="${lawStepMap}">
				<option <c:if test="${lawsuit.lawStep==ft.key}">selected</c:if> value="<c:out value="${ft.key}"/>"><c:out value="${ft.value}"/></option>
			</c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="Contract.internalContractNbr"/></td>
		<td><c:out value="${internalContractNbr}"/></td>
		<td><fmt:message key="Contract.coborrowerIdNbr"/></td>
		<td>
			<!--Õ—√Ù◊÷∂Œ-->
			<span class="desensitized-field"
				  data-field-type="idCard"
				  data-enable-toggle="true">
                  <c:out value="${coborrowerIdNbr}"/>
            </span>
		</td>
		<td><fmt:message key="Contract.guarantee"/></td>
		<td>
			<!--Õ—√Ù◊÷∂Œ-->
			<span class="desensitized-field"
				  data-field-type="name"
				  data-enable-toggle="true">
                  <c:out value="${guarantee}"/>
            </span>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="Contract.guaranteeIdNbr"/></td>
		<td>
			<!--Õ—√Ù◊÷∂Œ-->
			<span class="desensitized-field"
				  data-field-type="idCard"
				  data-enable-toggle="true">
                  <c:out value="${guaranteeIdNbr}"/>
            </span>
		</td>
		<td><fmt:message key="stateCde"/></td>
		<td><c:out value="${caseSum.stateNme}"/></td>
		<td><fmt:message key="regionName"/></td>
		<td><c:out value="${regionName}"/></td>
	</tr>
	<tr>
		<td><fmt:message key="CaseSumNew.vehicleRegNbr"/></td>
		<td><c:out value="${vehicleRegNbr}"/></td>
		<td><fmt:message key="agent.agentStartDate"/></td>
		<td><fmt:formatDate value="${agentStartDate}" pattern="yyyy-MM-dd"/></td>
		<td><fmt:message key="lawsuit.outsourcingevent"/></td>
		<td>
		<select name="outsourcingEvent" id="outsourcingEvent">
			<c:forEach var="ft" items="${outsourcingEventMap}">
				<option <c:if test="${lawsuit.outsourcingEvent==ft.key}">selected</c:if> value="<c:out value="${ft.key}"/>"><fmt:message key="${ft.value}"/></option>
			</c:forEach>
			</select></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.customterHouseInfo"/></td>
		<td colspan="5"><c:out value="${property_type_dsc}"/></td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="lawsuit.hasContractOrig"/></td>
		<td>
			<input type="radio" name="hasContractOrig" value="Y"<c:if test="${lawsuit.hasContractOrig == 'Y'}"> checked="checked"</c:if>/> <fmt:message key="Yes"/>
			<input type="radio" name="hasContractOrig" value="N"<c:if test="${lawsuit.hasContractOrig == 'N'}"> checked="checked"</c:if>/> <fmt:message key="No"/>
		</td>
		<td class="tdTitle"><fmt:message key="lawsuit.hasContractCopy"/></td>
		<td>
			<input type="radio" name="hasContractCopy" value="Y"<c:if test="${lawsuit.hasContractCopy == 'Y'}"> checked="checked"</c:if>/> <fmt:message key="Yes"/>
			<input type="radio" name="hasContractCopy" value="N"<c:if test="${lawsuit.hasContractCopy == 'N'}"> checked="checked"</c:if>/> <fmt:message key="No"/>
		</td>
		<td class="tdTitle"><fmt:message key="lawsuit.hasTransferVoucher"/></td>
		<td>
			<input type="radio" name="hasTransferVoucher" value="Y"<c:if test="${lawsuit.hasTransferVoucher == 'Y'}"> checked="checked"</c:if>/> <fmt:message key="Yes"/>
			<input type="radio" name="hasTransferVoucher" value="N"<c:if test="${lawsuit.hasTransferVoucher == 'N'}"> checked="checked"</c:if>/> <fmt:message key="No"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><fmt:message key="lawsuit.hasVehicleCertOrig"/></td>
		<td>
			<input type="radio" name="hasVehicleCertOrig" value="Y"<c:if test="${lawsuit.hasVehicleCertOrig == 'Y'}"> checked="checked"</c:if>/> <fmt:message key="Yes"/>
			<input type="radio" name="hasVehicleCertOrig" value="N"<c:if test="${lawsuit.hasVehicleCertOrig == 'N'}"> checked="checked"</c:if>/> <fmt:message key="No"/>
		</td>
		<td class="tdTitle"><fmt:message key="lawsuit.hasVehicleCertCopy"/></td>
		<td colspan="3">
			<input type="radio" name="hasVehicleCertCopy" value="Y"<c:if test="${lawsuit.hasVehicleCertCopy == 'Y'}"> checked="checked"</c:if>/> <fmt:message key="Yes"/>
			<input type="radio" name="hasVehicleCertCopy" value="N"<c:if test="${lawsuit.hasVehicleCertCopy == 'N'}"> checked="checked"</c:if>/> <fmt:message key="No"/>
		</td>
	</tr>
</table>


<!-- ÂÄ∫ÊùÉ‰∏ªÂº†¬† -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.advocate"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="17%"><fmt:message key="lawsuit.advocateTime"/></td>
		<td width="17%">
			<input type="text" name="advocateTime" id="advocateTime" value="<c:out value="${lawsuit.advocateTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td width="17%"><fmt:message key="lawsuit.advocateResultTime"/></td>
		<td>
			<input type="text" name="advocateResultTime" id="advocateResultTime" value="<c:out value="${lawsuit.advocateResultTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.collDocTime"/></td>
		<td>
			<input type="text" name="collDocTime" id="collDocTime" value="<c:out value="${lawsuit.collDocTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.fee2MyAccountTime"/></td>
		<td>
			<input type="text" name="fee2MyAccountTime" id="fee2MyAccountTime" value="<c:out value="${lawsuit.fee2MyAccountTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.fee2SystemTime"/></td>
		<td>
			<input type="text" name="fee2SystemTime" id="fee2SystemTime" value="<c:out value="${lawsuit.fee2SystemTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.advocateResult"/></td>
		<td colspan="5">
			<textarea name="advocateResult" id="advocateResult" rows="5" class="fiveoo"><c:out value="${lawsuit.advocateResult}"/></textarea>
		</td>
	</tr>
	</tbody>
</table>

<!-- ‰∏?ÂÆ?/‰ª≤Ë£Å -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.arbitrationFst"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td><fmt:message key="lawsuit.appointArbitration"/></td>
		<td colspan="2">
			<input type="radio" name="appointArbitration" value="Y"<c:if test="${lawsuit.appointArbitration == 'Y'}"> checked="checked"</c:if>/> <fmt:message key="Yes"/>
			<input type="radio" name="appointArbitration" value="N"<c:if test="${lawsuit.appointArbitration == 'N'}"> checked="checked"</c:if>/> <fmt:message key="No"/>
		</td>
		<td><fmt:message key="lawsuit.caseNbrFst"/></td>
		<td colspan="2">
			<input type="text" maxlength="30" name="caseNbrFst" id="caseNbrFst" value="<c:out value="${lawsuit.caseNbrFst}"/>"/>
		</td>
	</tr>
	<tr>
		<td colspan="2"><fmt:message key="lawsuit.docs2CourtTime"/></td>
		<td>
			<input type="text" name="docs2CourtTime" id="docs2CourtTime" value="<c:out value="${lawsuit.docs2CourtTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.arbitrationMoney"/></td>
		<td colspan="2">
			<input type="text" name="arbitrationMoney" id="arbitrationMoney" value="<c:out value="${lawsuit.arbitrationMoney}"/>"/>
		</td>
	</tr>
	<tr>
		<td width="13%"><fmt:message key="lawsuit.arbitrationPrincipal"/></td>
		<td>
			<input type="text" name="arbitrationPrincipal" id="arbitrationPrincipal" value="<c:out value="${lawsuit.arbitrationPrincipal}"/>"/>
		</td>
		<td width="13%"><fmt:message key="lawsuit.arbitrationInterest"/></td>
		<td>
			<input type="text" name="arbitrationInterest" id="arbitrationInterest" value="<c:out value="${lawsuit.arbitrationInterest}"/>"/>
		</td>
		<td width="13%"><fmt:message key="lawsuit.arbitrationPenalty"/></td>
		<td>
			<input type="text" name="arbitrationPenalty" id="arbitrationPenalty" value="<c:out value="${lawsuit.arbitrationPenalty}"/>"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.arbitrationFee"/></td>
		<td>
			<input type="text" name="arbitrationFee" id="arbitrationFee" value="<c:out value="${lawsuit.arbitrationFee}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.caseDataTime"/></td>
		<td>
			<input type="text" name="caseDataTime" id="caseDataTime" value="<c:out value="${lawsuit.caseDataTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.caseAcceptedTime"/></td>
		<td>
			<input type="text" name="caseAcceptedTime" id="caseAcceptedTime" value="<c:out value="${lawsuit.caseAcceptedTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeFst"/></td>
		<td>
		<input type="text" name="courtOpentimeFst" id="courtOpentimeFst" 
		      value="<fmt:formatDate value="${lawsuit.courtOpentimeFst}" pattern="yyyy-MM-dd HH:mm:ss" />" 
			onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss'})"/>
		</td>
		<td><fmt:message key="lawsuit.courtOpenAddressFst"/></td>
		<td colspan="3">
			<input type="text" name="courtOpenAddressFst" id="courtOpenAddressFst" value="<c:out value="${lawsuit.courtOpenAddressFst}"/>" class="address"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeFst2"/></td>
		<td>
			<input type="text" name="courtOpentimeFst2" id="courtOpentimeFst2" 
			value="<fmt:formatDate value="${lawsuit.courtOpentimeFst2}" pattern="yyyy-MM-dd HH:mm:ss" />" 
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss'})"/>
		</td>
		<td><fmt:message key="lawsuit.courtOpenAddressFst2"/></td>
		<td colspan="3">
			<input type="text" name="courtOpenAddressFst2" id="courtOpenAddressFst2" value="<c:out value="${lawsuit.courtOpenAddressFst2}"/>" class="address"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.judgmentTime"/></td>
		<td>
			<input type="text" name="judgmentTime" id="judgmentTime" value="<c:out value="${lawsuit.judgmentTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.adjustTime"/></td>
		<td>
			<input type="text" name="adjustTime" id="adjustTime" value="<c:out value="${lawsuit.adjustTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.otherArbitrationTime"/></td>
		<td>
			<input type="text" name="otherArbitrationTime" id="otherArbitrationTime" value="<c:out value="${lawsuit.otherArbitrationTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.judgmentResult"/></td>
		<td>
			<textarea name="judgmentResult" id="judgmentResult" rows="5" class="fiveoo"><c:out value="${lawsuit.judgmentResult}"/></textarea>
		</td>
		<td><fmt:message key="lawsuit.adjustResult"/></td>
		<td>
			<textarea name="adjustResult" id="adjustResult" rows="5" class="fiveoo"><c:out value="${lawsuit.adjustResult}"/></textarea>
		</td>
		<td><fmt:message key="lawsuit.otherArbitrationResult"/></td>
		<td>
			<textarea name="otherArbitrationResult" id="otherArbitrationResult" rows="5" class="fiveoo"><c:out value="${lawsuit.otherArbitrationResult}"/></textarea>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.adjustFinalPaymentTime"/></td>
		<td>
			<input type="text" name="adjustFinalPaymentTime" id="adjustFinalPaymentTime" value="<c:out value="${lawsuit.adjustFinalPaymentTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.adjustFirstPaymentTime"/></td>
		<td colspan="3">
			<input type="text" name="adjustFirstPaymentTime" id="adjustFirstPaymentTime" value="<c:out value="${lawsuit.adjustFirstPaymentTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.fileEffectTime"/></td>
		<td>
			<input type="text" name="fileEffectTime" id="fileEffectTime" value="<c:out value="${lawsuit.fileEffectTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.fileSignedTime"/></td>
		<td colspan="3">
			<input type="text" name="fileSignedTime" id="fileSignedTime" value="<c:out value="${lawsuit.fileSignedTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.arbitrationResultFst"/></td>
		<td colspan="5">
			<textarea name="arbitrationResultFst" id="arbitrationResultFst" rows="5" class="fiveoo"><c:out value="${lawsuit.arbitrationResultFst}"/></textarea>
		</td>
	</tr>
	</tbody>
</table>

<!-- ‰∫åÂÆ°Áõ∏ÂÖ≥‰ø°ÊÅØ -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.arbitrationSec"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="12%"><fmt:message key="lawsuit.caseNbrSec"/></td>
		<td width="20%">
			<input type="text" maxlength="30" name="caseNbrSec" id="caseNbrSec" value="<c:out value="${lawsuit.caseNbrSec}"/>"/>
		</td>
		<td width="12%"><fmt:message key="lawsuit.appellor"/></td>
		<td colspan="3">
			<input type="text" name="appellor" id="appellor" value="<c:out value="${lawsuit.appellor}"/>"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.appellatePetitionSubmitedTime"/></td>
		<td>
			<input type="text" name="appellatePetitionSubmitedTime" id="appellatePetitionSubmitedTime" value="<c:out value="${lawsuit.appellatePetitionSubmitedTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.appellatePetitionReceivedTime"/></td>
		<td colspan="3">
			<input type="text" name="appellatePetitionReceivedTime" id="appellatePetitionReceivedTime" value="<c:out value="${lawsuit.appellatePetitionReceivedTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeSec"/></td>
		<td>
		<input type="text" name="courtOpentimeSec" id="courtOpentimeSec" 
		      value="<fmt:formatDate value="${lawsuit.courtOpentimeSec}" pattern="yyyy-MM-dd HH:mm:ss" />" 
			onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss'})"/>
		</td>
		<td><fmt:message key="lawsuit.courtOpenAddressSec"/></td>
		<td colspan="3">
			<input type="text" name="courtOpenAddressSec" id="courtOpenAddressSec" value="<c:out value="${lawsuit.courtOpenAddressSec}"/>" class="address"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeSec2"/></td>
		<td>
			<input type="text" name="courtOpentimeSec2" id="courtOpentimeSec2" 
			value="<fmt:formatDate value="${lawsuit.courtOpentimeSec2}" pattern="yyyy-MM-dd HH:mm:ss" />" 
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss'})"/>
		</td>
		<td><fmt:message key="lawsuit.courtOpenAddressSec2"/></td>
		<td colspan="3">
			<input type="text" name="courtOpenAddressSec2" id="courtOpenAddressSec2" value="<c:out value="${lawsuit.courtOpenAddressSec2}"/>" class="address"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.fileEffectTimeSec"/></td>
		<td>
			<input type="text" name="fileEffectTimeSec" id="fileEffectTimeSec" value="<c:out value="${lawsuit.fileEffectTimeSec}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.fileSignedTimeSec"/></td>
		<td colspan="3">
			<input type="text" name="fileSignedTimeSec" id="fileSignedTimeSec" value="<c:out value="${lawsuit.fileSignedTimeSec}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.arbitrationResultSec"/></td>
		<td colspan="5">
			<textarea name="arbitrationResultSec" id="arbitrationResultSec" rows="5" class="fiveoo"><c:out value="${lawsuit.arbitrationResultSec}"/></textarea>
		</td>
	</tr>
	</tbody>
</table>

<!-- ÂÜçÂÆ°Áõ∏ÂÖ≥‰ø°ÊÅØ -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.arbitrationRetrial"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td><fmt:message key="lawsuit.caseNbrRetrial"/></td>
		<td>
			<input type="text" maxlength="30" name="caseNbrRetrial" id="caseNbrRetrial" value="<c:out value="${lawsuit.caseNbrRetrial}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.retrialAppellor"/></td>
		<td>
			<input type="text" name="retrialAppellor" id="retrialAppellor" value="<c:out value="${lawsuit.retrialAppellor}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.retrialAppellatePetitionSubmitedTime"/></td>
		<td>
			<input type="text" name="retrialAppellatePetitionSubmitedTime" id="retrialAppellatePetitionSubmitedTime" value="<c:out value="${lawsuit.retrialAppellatePetitionSubmitedTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeRetrial"/></td>
		<td>
		<input type="text" name="courtOpentimeRetrial" id="courtOpentimeRetrial" 
		      value="<fmt:formatDate value="${lawsuit.courtOpentimeRetrial}" pattern="yyyy-MM-dd HH:mm:ss" />" 
			onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss'})"/>
		</td>
		<td><fmt:message key="lawsuit.courtOpenAddressRetrial"/></td>
		<td colspan="3">
			<input type="text" name="courtOpenAddressRetrial" id="courtOpenAddressRetrial" value="<c:out value="${lawsuit.courtOpenAddressRetrial}"/>" class="address"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.courtOpentimeRetrial2"/></td>
		<td>
			<input type="text" name="courtOpentimeRetrial2" id="courtOpentimeRetrial2" 
			value="<fmt:formatDate value="${lawsuit.courtOpentimeRetrial2}" pattern="yyyy-MM-dd HH:mm:ss" />" 
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss'})"/>
		</td>
		<td><fmt:message key="lawsuit.courtOpenAddressRetrial2"/></td>
		<td colspan="3">
			<input type="text" name="courtOpenAddressRetrial2" id="courtOpenAddressRetrial2" value="<c:out value="${lawsuit.courtOpenAddressRetrial2}"/>" class="address"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.fileEffectTimeRetrial"/></td>
		<td>
			<input type="text" name="fileEffectTimeRetrial" id="fileEffectTimeRetrial" value="<c:out value="${lawsuit.fileEffectTimeRetrial}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.fileSignedTimeRetrial"/></td>
		<td colspan="3">
			<input type="text" name="fileSignedTimeRetrial" id="fileSignedTimeRetrial" value="<c:out value="${lawsuit.fileSignedTimeRetrial}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.arbitrationResultRetrial"/></td>
		<td colspan="5">
			<textarea name="arbitrationResultRetrial" id="arbitrationResultRetrial" rows="5" class="fiveoo"><c:out value="${lawsuit.arbitrationResultRetrial}"/></textarea>
		</td>
	</tr>
	</tbody>
</table>

<!-- Ë£ÅÂÜ≥ÁªìÊûú -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.arbitramentResult"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td><fmt:message key="lawsuit.abamMyNoteFee"/></td>
		<td>
			<input type="text" name="abamMyNoteFee" id="abamMyNoteFee" value="<c:out value="${lawsuit.abamMyNoteFee}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.abamMyEvaluateFee"/></td>
		<td>
			<input type="text" name="abamMyEvaluateFee" id="abamMyEvaluateFee" value="<c:out value="${lawsuit.abamMyEvaluateFee}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.abamMyJudgementFee"/></td>
		<td>
			<input type="text" name="abamMyJudgementFee" id="abamMyJudgementFee" value="<c:out value="${lawsuit.abamMyJudgementFee}"/>"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.abamMyAPF"/></td>
		<td>
			<input type="text" name="abamMyAPF" id="abamMyAPF" value="<c:out value="${lawsuit.abamMyAPF}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.abamMyHoldFee"/></td>
		<td>
			<input type="text" name="abamMyHoldFee" id="abamMyHoldFee" value="<c:out value="${lawsuit.abamMyHoldFee}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.abamMyOtherFee"/></td>
		<td>
			<input type="text" name="abamMyOtherFee" id="abamMyOtherFee" value="<c:out value="${lawsuit.abamMyOtherFee}"/>"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.abamMyExecuteFee"/></td>
		<td>
			<input type="text" name="abamMyExecuteFee" id="abamMyExecuteFee" value="<c:out value="${lawsuit.abamMyExecuteFee}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.abamMyWinFee"/></td>
		<td colspn="3">
			<input type="text" name="abamMyWinFee" id="abamMyWinFee" value="<c:out value="${lawsuit.abamMyWinFee}"/>"/>
		</td>
	</tr>
	</tbody>
</table>

<!-- Ë¥¢‰∫ß‰øùÂÖ®Áõ∏ÂÖ≥‰ø°ÊÅØ --> 
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.propertyProtect"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td><fmt:message key="lawsuit.applyPropertyProtectTime"/></td>
		<td>
			<input type="text" name="applyPropertyProtectTime" id="applyPropertyProtectTime" value="<c:out value="${lawsuit.applyPropertyProtectTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.propertyProtectType"/></td>
		<td>
			<input type="radio" name="propertyProtectType" value="1"<c:if test="${lawsuit.propertyProtectType == 1}"> checked="checked"</c:if>/> <fmt:message key="lawsuit.ppLitPre"/>
			<input type="radio" name="propertyProtectType" value="2"<c:if test="${lawsuit.propertyProtectType == 2}"> checked="checked"</c:if>/> <fmt:message key="lawsuit.ppLitDoing"/>
		</td>
		<td><fmt:message key="lawsuit.takePropertyProtectTime"/></td>
		<td>
			<input type="text" name="takePropertyProtectTime" id="takePropertyProtectTime" value="<c:out value="${lawsuit.takePropertyProtectTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.propertyProtectCarUnderControl"/></td>
		<td>
			<input type="radio" name="propertyProtectCarUnderControl" value="Y"<c:if test="${lawsuit.propertyProtectCarUnderControl == 'Y'}"> checked="checked"</c:if>/> <fmt:message key="Yes"/>
			<input type="radio" name="propertyProtectCarUnderControl" value="N"<c:if test="${lawsuit.propertyProtectCarUnderControl == 'N'}"> checked="checked"</c:if>/> <fmt:message key="No"/>
		</td>
		<td><fmt:message key="lawsuit.propertyProtectStartTime"/></td>
		<td>
			<input type="text" name="propertyProtectStartTime" id="propertyProtectStartTime" value="<c:out value="${lawsuit.propertyProtectStartTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.propertyProtectEndTime"/></td>
		<td >
			<input type="text" name="propertyProtectEndTime" id="propertyProtectEndTime" value="<c:out value="${lawsuit.propertyProtectEndTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.applyPropertyProtectStatus"/></td>
		<td colspan="5">
			<input type="text" name="applyPropertyProtectStatus" id="applyPropertyProtectStatus" value="<c:out value="${lawsuit.applyPropertyProtectStatus}"/>" class="address"/>
		</td>
	</tr>
	</tbody>
</table>

<!-- ÊâßË°åÁõ∏ÂÖ≥‰ø°ÊÅØ --> 
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.caseExecute"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td><fmt:message key="lawsuit.executeCaseNbr"/></td>
		<td>
			<input type="text" maxlength="30" name="executeCaseNbr" id="executeCaseNbr" value="<c:out value="${lawsuit.executeCaseNbr}"/>"/>
		</td>
		<td width="20%"><fmt:message key="lawsuit.executeMoney2AccountTime"/></td>
		<td>
			<input type="text" name="executeMoney2AccountTime" id="executeMoney2AccountTime" value="<c:out value="${lawsuit.executeMoney2AccountTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td width="20%"><fmt:message key="lawsuit.executeArbitrationForceTime"/></td>
		<td>
			<input type="text" name="executeArbitrationForceTime" id="executeArbitrationForceTime" value="<c:out value="${lawsuit.executeArbitrationForceTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.executeJudgementTime"/></td>
		<td>
			<input type="text" name="executeJudgementTime" id="executeJudgementTime" value="<c:out value="${lawsuit.executeJudgementTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.executeAdjustPaymentTime"/></td>
		<td>
			<input type="text" name="executeAdjustPaymentTime" id="executeAdjustPaymentTime" value="<c:out value="${lawsuit.executeAdjustPaymentTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.executePayment2BorrowerAccountTime"/></td>
		<td>
			<input type="text" name="executePayment2BorrowerAccountTime" id="executePayment2BorrowerAccountTime" value="<c:out value="${lawsuit.executePayment2BorrowerAccountTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.executeAdjustContent"/></td>
		<td colspan="5">
			<textarea name="executeAdjustContent" id="executeAdjustContent" rows="5" class="fiveoo"><c:out value="${lawsuit.executeAdjustContent}"/></textarea>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.executeResult"/></td>
		<td colspan="5">
			<textarea name="executeResult" id="executeResult" rows="5" class="fiveoo"><c:out value="${lawsuit.executeResult}"/></textarea>
		</td>
	</tr>
	</tbody>
</table>

<!-- ËøòÊ¨æÊÉÖÂÜµ -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.paymentStatus"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td width="10%"><fmt:message key="lawsuit.paymentTime"/></td>
		<td width="20%">
			<input type="text" name="paymentTime" id="paymentTime" value="<c:out value="${lawsuit.paymentTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td width="10%"><fmt:message key="lawsuit.paymentAmount"/></td>
		<td width="20%">
			<input type="text" name="paymentAmount" id="paymentAmount" value="<c:out value="${lawsuit.paymentAmount}"/>"/>
		</td>
		<td width="10%"><fmt:message key="lawsuit.paymentReturnDays"/></td>
		<td>
			<input type="text" name="paymentReturnDays" id="paymentReturnDays" value="<c:out value="${lawsuit.paymentReturnDays}"/>"/>
		</td>
	</tr>
	</tbody>
</table>

<!-- ÁªèÂäû‰∫∫Âëò‰ø°ÊÅØ -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.operatorInfo"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td><fmt:message key="lawsuit.operatorLawyerName"/></td>
		<td>
			<input type="text" name="operatorLawyerName" id="operatorLawyerName" value="<c:out value="${lawsuit.operatorLawyerName}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.operatorLawyerTel"/></td>
		<td>
			<input type="text" name="operatorLawyerTel" id="operatorLawyerTel" value="<c:out value="${lawsuit.operatorLawyerTel}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.operatorLawyerAssistantName"/></td>
		<td>
			<input type="text" name="operatorLawyerAssistantName" id="operatorLawyerAssistantName" value="<c:out value="${lawsuit.operatorLawyerAssistantName}"/>"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.operatorLawyerAssistantTel"/></td>
		<td>
			<input type="text" name="operatorLawyerAssistantTel" id="operatorLawyerAssistantTel" value="<c:out value="${lawsuit.operatorLawyerAssistantTel}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.operatorSpecialistName"/></td>
		<td>
			<input type="text" name="operatorSpecialistName" id="operatorSpecialistName" value="<c:out value="${lawsuit.operatorSpecialistName}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.operatorSpecialistTel"/></td>
		<td>
			<input type="text" name="operatorSpecialistTel" id="operatorSpecialistTel" value="<c:out value="${lawsuit.operatorSpecialistTel}"/>"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="memo"/></td>
		<td colspan="5">
			<textarea name="operatorNote" id="operatorNote" rows="5" class="fiveoo"><c:out value="${lawsuit.operatorNote}"/></textarea>
		</td>
	</tr>
	</tbody>
</table>

<!-- ÈÄ?Ë¥π‰ø°ÊÅ? -->
<table class="dataTable table-striped table-hover table-border">
	<thead>
	<tr>
		<th colspan="6"><fmt:message key="lawsuit.feeReturned"/></th>
	</tr>
	</thead>
	<tbody>
	<tr>
		<td><fmt:message key="lawsuit.feeReturnedAfterJudgment"/></td>
		<td>
			<input type="text" name="feeReturnedAfterJudgment" id="feeReturnedAfterJudgment" value="<c:out value="${lawsuit.feeReturnedAfterJudgment}"/>"/>
		</td>
		<td><fmt:message key="lawsuit.feeReturnedDoc2CourtTime"/></td>
		<td>
			<input type="text" name="feeReturnedDoc2CourtTime" id="feeReturnedDoc2CourtTime" value="<c:out value="${lawsuit.feeReturnedDoc2CourtTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
		<td><fmt:message key="lawsuit.fee2AccountTime"/></td>
		<td>
			<input type="text" name="fee2AccountTime" id="fee2AccountTime" value="<c:out value="${lawsuit.fee2AccountTime}"/>"
				onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})"/>
		</td>
	</tr>
	</tbody>
</table>

<input type="hidden" id="txtContentCount" name="txtContentCount" value="<c:out value="${contentCount}"/>"/>

<!-- Ë¥πÁî®ÂàóË°® -->
<table class="dataTable table-striped table-hover table-border" id="feeTable">
	<thead>
	<tr>
		<th colspan="7">
			<span style="float:right;margin-right:10px;"><a href="javascript:addFee()"><fmt:message key="Add"/></a></span>
			<fmt:message key="lawsuit.feeList"/>
		</th>
	</tr>
	</thead>
	<tr style="background-color:#F0F5FC;">
		<td style="text-align:center;"><fmt:message key="lawsuit.feetype"/></td>
		<td style="text-align:center;"><fmt:message key="amount"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.feedate"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.paymentUser"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.invoiceReimbursementStatus"/></td>
		<td style="width:130px;text-align:center;"><fmt:message key="EnterUser"/></td>
		<td style="width:80px;text-align:center;"><fmt:message key="Operation"/></td>
	</tr>
<c:forEach var="fee" items="${lawsuit.lawFees}">
	<tr id='<c:out value="${fee.feeId}"/>'>
		<td style="text-align:center;"><fmt:message key="${feeMap[fee.feeType]}"/></td>
		<td style="text-align:center;"><c:out value="${fee.feeAmount}"/></td>
		<td style="text-align:center;"><c:out value="${fee.feeDate}"/></td>
		<td style="text-align:center;"><c:out value="${fee.paymentUser}"/></td>
		<td style="text-align:center;"><c:out value="${fee.invoiceReimbursementStatus}"/></td>
		<td style="text-align:center;"><c:out value="${fee.enterUserId}"/></td>
		<td style="text-align:center;">
			<a href="javascript:editFee('<c:out value="${fee.feeId}"/>')"><fmt:message key="Edit"/></a>
			<c:if test="${fee.accountFlag!='Y'}">
				|&nbsp;<a href="javascript:deleteFee('<c:out value="${fee.feeId}"/>')"><fmt:message key="Delete"/></a>
			</c:if>
		</td>
	</tr>
</c:forEach>
</table>

<!-- ÊãçÂçñËØÑ‰º∞Êú∫ÊûÑ‰ø°ÊÅØ-->
<table class="dataTable table-striped table-hover table-border" id="estimateTable">
	<thead>
	<tr>
		<th colspan="10">
			<span style="float:right;margin-right:10px;"><a href="javascript:addEstimate()"><fmt:message key="Add"/></a></span>
			<fmt:message key="lawsuit.estimateList"/>
		</th>
	</tr>
	</thead>
	<tr style="background-color:#F0F5FC;">
		<td style="text-align:center;"><fmt:message key="lawsuit.estimate"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.agencyProperty"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.Address"/></td>
		<td style="text-align:center;"><fmt:message key="contactPerson"/></td>
		<td style="text-align:center;"><fmt:message key="telphoneNo"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.estimateDate"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.estimateAmount"/></td>
		<td style="text-align:center;"><fmt:message key="EnterUser"/></td>
		<td style="text-align:center;"><fmt:message key="EnterDate"/></td>
		<td style="text-align:center;"><fmt:message key="Operation"/></td>
	</tr>
<c:forEach var="es" items="${lawsuit.lawEstimates}">
	<tr id='<c:out value="${es.estimateId}"/>'>
		<td style="text-align:center;"><c:out value="${es.orgName}"/></td>
		<td style="text-align:center;"><c:out value="${agencyPropertyMap[es.agencyProperty]}"/></td>
		<td style="text-align:center;"><c:out value="${es.orgAddress}"/></td>
		<td style="text-align:center;"><c:out value="${es.linkman}"/></td>
		<td style="text-align:center;"><c:out value="${es.phone}"/></td>
		<td style="text-align:center;"><fmt:formatDate value="${es.estimateTime}" pattern="yyyy-MM-dd" /></td>
		<td style="text-align:center;"><c:out value="${es.estimateAmount}"/></td>
		<td style="text-align:center;"><c:out value="${es.enterUserId}"/></td>
		<td style="text-align:center;"><fmt:formatDate value="${es.enterTime}" pattern="yyyy-MM-dd HH:mm:ss" /></td>
		<td align="center">
			<a href="javascript:editEstimate('<c:out value="${es.estimateId}"/>')"><fmt:message key="Edit"/></a>
			&nbsp;|&nbsp;<a href="javascript:deleteEstimate('<c:out value="${es.estimateId}"/>')"><fmt:message key="Delete"/></a>
		</td>
	</tr>
</c:forEach>
</table>

<!-- Ê≥ïÈô¢Áõ∏ÂÖ≥‰ø°ÊÅØ  -->
<table class="dataTable table-striped table-hover table-border" id="courtTable">
	<thead>
	<tr>
		<th colspan="10">
			<span style="float:right;margin-right:10px;"><a href="javascript:addCourt()"><fmt:message key="Add"/></a></span>
			<fmt:message key="lawsuit.courtlist"/>
		</th>
	</tr>
	</thead>
	<tr style="background-color:#F0F5FC;">
		<td style="text-align:center;"><fmt:message key="lawsuit.courtName"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.courtType"/></td>
		<td style="text-align:center;"><fmt:message key="lawsuit.justice"/></td>
		<td style="text-align:center;"><fmt:message key="telphoneNo"/></td>
		<td style="text-align:center;"><fmt:message key="Address"/></td>
		<td style="text-align:center;"><fmt:message key="cityName"/></td>
		<td style="text-align:center;"><fmt:message key="regionName"/></td>
		<td style="text-align:center;"><fmt:message key="EnterUser"/></td>
		<td style="text-align:center;"><fmt:message key="EnterDate"/></td>
		<td style="text-align:center;"><fmt:message key="Operation"/></td>
	</tr>
<c:forEach var="cr" items="${lawsuit.lawCourts}">
	<tr id='<c:out value="${cr.courtId}"/>'>
		<td style="text-align:center;"><c:out value="${cr.courtName}"/></td>
		<td style="text-align:center;"><c:out value="${courtMap[cr.courtType]}"/></td>
		<td style="text-align:center;"><c:out value="${cr.justice}"/></td>
		<td style="text-align:center;"><c:out value="${cr.phone}"/></td>
		<td style="text-align:center;"><c:out value="${cr.courtAddress}"/></td>
		<td style="text-align:center;"><c:out value="${cr.city}"/></td>
		<td style="text-align:center;"><c:out value="${cr.district}"/></td>
		<td style="text-align:center;"><c:out value="${cr.enterUserId}"/></td>
		<td style="text-align:center;"><fmt:formatDate value="${cr.enterTime}" pattern="yyyy-MM-dd HH:mm:ss" /></td>
		<td align="center">
			<a href="javascript:editCourt('<c:out value="${cr.courtId}"/>')"><fmt:message key="Edit"/></a>
			&nbsp;|&nbsp;
			<a href="javascript:deleteCourt('<c:out value="${cr.courtId}"/>')"><fmt:message key="Delete"/></a>
		</td>
	</tr>
</c:forEach>
</table>

<br/><br/>
<!-- button bar -->
<div id="bottomNav">
  <ul>
  	<li><a href="#" onclick="return saveLawCase('<c:out value="${lawsuit.caseId}"/>')"><fmt:message key="lawsuit.saveLawCase"/></a></li>
  	<li><a href="#" onclick="closeCaseApply('<c:out value="${lawsuit.caseId}"/>')"><fmt:message key="lawsuit.lawClose"/></a></li>
  	<li><a href="#" onclick="exportDoc('<c:out value="${lawsuit.caseId}"/>')"><fmt:message key="exportDoc"/></a></li>
  </ul>
</div>
</form>
<div style="height:120px;"></div>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>