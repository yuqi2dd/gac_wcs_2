<%@ include file="/basepage/module/datalist_header.jsp"%>

<style>
	textarea.fiveoo{width:80%;}
	input[type=text]{width:80%;}
</style>

<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script language="javascript">
	var TABLE_NAME = "";
	$(":input").removeAttr("disabled");
	function getReturnData(){
		var reg = /\s+/g;
		var feeDate= $("#feeDate").val(); //document.getElementById("feeDate");
		var fd = feeDate.replace(reg,"");
		
		if(fd==""){
			alert('<fmt:message key="lawsuit.feedate"/><fmt:message key="NotNull"/>')
			return false;
		}
		
		var rules = {
		  	formName:'form1',
		  	feeAmount:{minLength:1,maxLength: 11,type:"money"},
		  	refundAmount:{minLength:0,maxLength: 11,type:"money"},
		  	paymentUser:{minLength:0,maxLength: 10,type:"string"},
		  	memo :{minLength:0,maxLength: 250,type:"string"},
	    };
	    
		if(!validateField(rules)){
		   return false;
		}
		
		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=LitigaDetail&objectEvent=<c:if test="${fee.feeId == null}">AddFee</c:if><c:if test="${fee.feeId != null}">EditFee</c:if>";
	  
	    var data={
	           caseId: '<c:out value="${param['caseId']}"/>',
	           contractNo: '<c:out value="${param['contractNo']}"/>',
	           feeId: '<c:out value="${fee.feeId}"/>',
	           accountFlag: '<c:out value="${fee.accountFlag}"/>',
	           feeType: $("#feeType").attr("value"),
	           feeAmount: $("#feeAmount").attr("value"),
	           feeDate: $("#feeDate").attr("value"),
	           paymentUser: $("#paymentUser").attr("value"),
	           paymentMethod: $("#paymentMethod").attr("value"),
	           invoiceReimbursementStatus: $('input[name="invoiceReimbursementStatus"]:checked').val(),
	           invoiceSubmitedStatus: $('input[name="invoiceSubmitedStatus"]:checked').val(),
	           invoice2FinanceDate: $("#invoice2FinanceDate").attr("value"),
	           refundStatus: $('input[name="refundStatus"]:checked').val(),
	           refundAmount: $("#refundAmount").attr("value"),
	           refundDate	 : $("#refundDate").attr("value"),
	           canReturnMoney  : $('input[name="canReturnMoney"]:checked').val(),  
	           memo      : $("#memo").attr("value")
	    };
	    
	    // initialize
	    $("#ajaxResult").attr("value", "");
	    $.ajax({
		  type: 'POST',
		  url: url,
		  data: data,
		  async:false,
		  contentType: "application/x-www-form-urlencoded; charset=utf-8", 
		  success: function(result){
			$("#ajaxResult").attr("value", result);
	      }
		});
		
		var retResult=$("#ajaxResult").attr("value");
	    return retResult;
	}
</script>

<c:set var="language">
	<c:choose>
		<c:when test="${sessionScope.language=='zh_CN'}">zh-cn</c:when>
		<c:when test="${sessionScope.language=='zh_TW'}">zh-tw</c:when>
		<c:when test="${sessionScope.language=='en_EN'}">en</c:when>
	</c:choose>
</c:set>

<form name="form1" id="form1" method="post" action="<%=basePath%>collection/lawsuit/fee.jsp?objectName=LitigaDetail&objectEvent=<c:if test="${fee.feeId == null}">AddFee</c:if><c:if test="${fee.feeId != null}">EditFee</c:if>">
<input type="hidden" name="caseId" value="<c:out value="${param['caseId']}"/>"/>
<input type="hidden" name="contractNo" value="<c:out value="${param['contractNo']}"/>"/>
<input type="hidden" name="feeId" value='<c:out value="${fee.feeId}"/>'/>
<input type="hidden" id="ajaxResult"/>

<table class="dataTable table-striped table-hover table-border">
	
	<tr>
		<td style="width:140px;"><fmt:message key="lawsuit.feetype"/></td>
		<td>
			<select name="feeType" id="feeType">
			<c:forEach var="ft" items="${feeMap}">
				<c:choose >
					
					<c:when test="${ft.key==fee.feeType}">
						<option value="<c:out value="${ft.key}"/>" selected><fmt:message key="${ft.value}"/></option>
					</c:when>
					<c:otherwise>
						<option value="<c:out value="${ft.key}"/>" ><fmt:message key="${ft.value}"/></option>
					</c:otherwise>
				</c:choose>
				
			</c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td style="width:80px;"><fmt:message key="amount"/></td>
		<td>
		<c:choose>
			<c:when test="${fee.accountFlag=='Y'}">
				<input type="text" name="feeAmount" id="feeAmount" des="<fmt:message key="Amount"/>" maxlength="12" readonly="readonly" value="<c:out value="${fee.feeAmount}"/>"/><fmt:message key="currency_yuan"/>
			</c:when>
			<c:otherwise>
				<input type="text" name="feeAmount" id="feeAmount" des="<fmt:message key="Amount"/>" maxlength="12" value="<c:out value="${fee.feeAmount}"/>"/><fmt:message key="currency_yuan"/>
			</c:otherwise>
		</c:choose>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.feedate"/></td>
		<td><input readonly="readonly" type="text" name="feeDate" id="feeDate" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})" des="<fmt:message key="lawsuit.feedate"/>" value="<c:out value="${fee.feeDate}"/>" /></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.paymentUser"/></td>
		<td><input type="text" name="paymentUser" id="paymentUser" value="<c:out value="${fee.paymentUser}"/>"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.paymentMethod"/></td>
		<td>
			<select name="paymentMethod" id="paymentMethod">
			<c:forEach var="ft" items="${paymentMethodMap}">
				<c:choose >
					
					<c:when test="${ft.key==fee.paymentMethod}">
						<option value="<c:out value="${ft.key}"/>" selected><fmt:message key="${ft.value}"/></option>
					</c:when>
					<c:otherwise>
						<option value="<c:out value="${ft.key}"/>" ><fmt:message key="${ft.value}"/></option>
					</c:otherwise>
				</c:choose>
				
			</c:forEach>
			</select>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.invoiceReimbursementStatus"/></td>
		<td>
			<input type="radio" name="invoiceReimbursementStatus" id="" value="Y"<c:if test="${fee.invoiceReimbursementStatus == 'Y'}"> checked="checked"</c:if>/> <fmt:message key="Yes"/>
			<input type="radio" name="invoiceReimbursementStatus" id="" value="N"<c:if test="${fee.invoiceReimbursementStatus == 'N'}"> checked="checked"</c:if>/> <fmt:message key="No"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.invoiceSubmitedStatus"/></td>
		<td>
			<input type="radio" name="invoiceSubmitedStatus" id="" value="Y"<c:if test="${fee.invoiceSubmitedStatus == 'Y'}"> checked="checked"</c:if>/> <fmt:message key="Yes"/>
			<input type="radio" name="invoiceSubmitedStatus" id="" value="N"<c:if test="${fee.invoiceSubmitedStatus == 'N'}"> checked="checked"</c:if>/> <fmt:message key="No"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.invoice2FinanceDate"/></td>
		<td><input type="text" name="invoice2FinanceDate" id="invoice2FinanceDate" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})" value="<c:out value="${fee.invoice2FinanceDate}"/>"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.refundStatus"/></td>
		<td>
			<input type="radio" name="refundStatus" id="" value="Y"<c:if test="${fee.refundStatus == 'Y'}"> checked="checked"</c:if>/> <fmt:message key="Yes"/>
			<input type="radio" name="refundStatus" id="" value="N"<c:if test="${fee.refundStatus == 'N'}"> checked="checked"</c:if>/> <fmt:message key="No"/>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.refundAmount"/></td>
		<td>
		<c:choose>
			<c:when test="${fee.accountFlag=='Y'}">
				<input type="text" name="refundAmount" id="refundAmount" readonly="readonly" value="<c:out value="${fee.refundAmount}"/>"/>
			</c:when>
			<c:otherwise>
				<input type="text" name="refundAmount" id="refundAmount" value="<c:out value="${fee.refundAmount}"/>"/>
			</c:otherwise>
		</c:choose>
		</td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.refundDate"/></td>
		<td><input type="text" name="refundDate" id="refundDate" onFocus="WdatePicker({lang:'<c:out value="${language}"/>',dateFmt:'yyyy-MM-dd'})" value="<c:out value="${fee.refundDate}"/>"/></td>
	</tr>
	<tr>
		<td><fmt:message key="lawsuit.canReturnMoney"/></td>
		<td>
			<input type="radio" name="canReturnMoney" id="" value="Y"<c:if test="${fee.canReturnMoney == 'Y'}"> checked="checked"</c:if>/> <fmt:message key="Yes"/>
			<input type="radio" name="canReturnMoney" id="" value="N"<c:if test="${fee.canReturnMoney == 'N'}"> checked="checked"</c:if>/> <fmt:message key="No"/>
		</td>
	</tr>
 	<tr>
		<td><fmt:message key="memo"/></td>
		<td colspan="5">
			<textarea name="memo" id="memo" rows="5" class="fiveoo"><c:out value="${fee.memo}"/></textarea>
		</td>
	</tr>

</table>

<script>
  jQuery(document).ready(function() {    
     var t = "<c:out value="${type}"/>";
     if(t=="saved"){
     	parent.closeDialog();
     	parent.parent.handleReturn("Refresh");
     }
  });
</script>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>