<%@ include file="/basepage/module/datalist_header.jsp" %>

<%@page contentType="text/html;charset=GBK" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>

<script>
 	
	function getReturnData(){
 		if(validateForm()==false){
 			return false;
 		}
 		if(validateForm()==true){
 			form1.submit();
		}
 	}
 	function validateForm(){
	   var rules = {
 				  formName:'form1',
				  parkingFee:{minLength:0,maxLength:500,type:"money"},
				  tollFee:{minLength:0,maxLength:500,type:"money"},
				  hotelFee:{minLength:0,maxLength:500,type:"money"},
				  refuelingFee:{minLength:0,maxLength:500,type:"money"},
				  otherFee:{minLength:0,maxLength:500,type:"money"},
				  feeDemo:{minLength: 1,maxLength:500,type:"string"},
			  };
		if(!validateField(rules)){
		   return false;
		}
		
		return true;
	 }
</script>

<form id="form1" action="cfvfeelist.jsp?objectName=CfvFeeManager&objectEvent=FillCfvFee" method="post">

<input type="hidden" id="feeId" name="feeId" value="<c:out value='${cfvFee.id}'/>" />
<input type="hidden" id="routeId" name="routeId" value="<c:out value='${appRoute.id}'/>"/>
<table class="dataTable table-striped table-hover table-border">
	 <tbody>
	<tr>
		<td><fmt:message key='cfvFee.startPoint'/></td>
		<td colspan='5'>
		<c:out value="${startAddress}" />
		</td>
	</tr>
	<tr>
		<td><fmt:message key='cfvFee.endPoint'/></td>
		<td colspan='5'>
		<c:out value="${endAddress}" />
		</td>
	</tr>
	<tr>
		<td><fmt:message key='cfvFee.feeDate'/></td>
		<td colspan='5'>
		<fmt:formatDate value="${appRoute.createDate}" pattern="yyyy-MM-dd" />
		</td>
	</tr>
	<tr>
		<td><fmt:message key='cfvFee.feeType'/></td>
		<td><fmt:message key='cfvFee.parkingFee'/></td>
		<td><fmt:message key='cfvFee.tollFee'/></td>
		<td><fmt:message key='cfvFee.hotelFee'/></td>
		<td><fmt:message key='cfvFee.refuelingFee'/></td>
		<td><fmt:message key='cfvFee.otherFee'/></td>
	</tr>
	<tr>
		<td><fmt:message key='cfvFee.feeAmt'/></td>
		<td><input type= "text" id="parkingFee" name="parkingFee" value="<c:out value="${cfvFee.parkingFee}"/>" size="10" /></td>
		<td><input type= "text" id="tollFee" name="tollFee" value="<c:out value="${cfvFee.tollFee}"/>" size="10" /></td>
		<td><input type= "text" id="refuelingFee" name="refuelingFee" value="<c:out value="${cfvFee.refuelingFee}" />" size="10" /></td>
		<td><input type= "text" id="hotelFee" name="hotelFee" value="<c:out value="${cfvFee.hotelFee}" />" size="10" /></td>
		<td><input type= "text" id="otherFee" name="otherFee" value="<c:out value="${cfvFee.otherFee}" />" size="10" /></td>
	</tr>
	<tr>
		<td><fmt:message key='cfvFee.feeDemo'/></td>
		<td colspan='5'>
		<textarea rows="5" cols="60" name="feeDemo" id="feeDemo" ><c:out value="${cfvFee.feeDemo}" /></textarea>
		</td>
	</tr>
	</tbody>
	
</table>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
