<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ include file="/base/Validate.jsp"%>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript">
 			var TABLE_NAME = "<fmt:message key="DDAcountQuery"/>";
function submitform()
{
	var contractNo=$('#contractNo').val();
	var memo=$('#memo').val();
	if(contractNo==null||contractNo==''){
		/*alert("输入信息不完整，请重新输入！");*/
		alert("<fmt:message key="alertMsg"/>");

		
	}else{
	var	url=form1.action+"&contractNo="+contractNo+"&comment="+memo;
	url=encodeURI(url); 
	url=encodeURI(url); 
	form1.action=url;
		//if( Validator.Validate(form1,2))
	   //  {
	    	 form1.submit();
	    // }
	}
}

$( 
  function() {
   var returnBack="<c:out value="${returnBack}"/>";
	if(returnBack!=""&&returnBack!=null){
		alert(returnBack);
	}
  }
 );
 
</script>
<div style="height:150px; width:100%;float:left;">
<form name="form1" action="<%=basePath%>base/DDAccountQuery/DDAccountQuery.jsp?objectName=DDAccountQuery&objectEvent=View"  method="post" onsubmit="return Validator.Validate(this,2)">
		<div style="width:16%;float:left;" ><fmt:message key="CaseSum.contractNo"/>:</div> <div style="width:16%;float:left;"><input type="text" id="contractNo" name="contractNo" value="<c:out value="${contractNo}"/>" maxlength="10" onblur="validInput_CharAndNum(this)"/><font color="red">*</font></div>
		
		<div style="width:16%;float:left;"><fmt:message key="memo"/>:</div> 
		<div style="width:16%;float:left;">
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
			<th><fmt:message key="requestNo"/></th>
	    	<th><fmt:message key="CaseSum.contractNo"/></th>
			<th><fmt:message key="bankName"/></th>
			<th><fmt:message key="branchName"/></th>
			<th><fmt:message key="bankcode"/></th>
			<th><fmt:message key="bsbCode"/></th>
			<th><fmt:message key="accountNo"/></th>
			<th><fmt:message key="accountName"/></th>
			<th><fmt:message key="accountNameNative"/></th>
			<th><fmt:message key="agreementNo"/></th>
			<th><fmt:message key="result"/></th>
			<th><fmt:message key="memo"/></th>
		</tr>
	</thead>
	<tbody>
		<tr>
			<td><c:out value="${returnInfo.requestNo}"/></td>
			<td><c:out value="${returnInfo.contractNo}"/></td>
			<td><c:out value="${returnInfo.bankName}"/></td>
			<td><c:out value ="${returnInfo.branchName}"/></td>
			<td><c:out value="${returnInfo.bankCode}"/></td>
			<td><c:out value="${returnInfo.bsbCode}"/></td>
			<td><c:out value="${returnInfo.accountNo}"/></td>
			<td><c:out value ="${returnInfo.accountName}"/></td>
			<td><c:out value="${returnInfo.accountNameNative}"/></td>
			<td><c:out value="${returnInfo.agreementNo}"/></td>
			<td><c:out value ="${returnInfo.result}"/></td>
			<td><c:out value ="${returnInfo.message}"/></td>
		</tr>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>