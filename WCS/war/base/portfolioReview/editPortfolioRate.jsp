<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@page contentType="text/html;charset=GBK" %>
<script>
 var TABLE_NAME = "portfolioReview提醒频率设置";
 	
 function validateForm(){
   var rules={
		   pflFreq:{minLength: 0,maxLength:3,type:"int"}
		};
		
	if(!validateField(rules)){
	   return false;
	}
	
	return true;
 }   
 
 function submitform(){
	 if(validateForm()){
		 form1.submit();
	 }
 }
</script>
<form name="form1" id="form1" action="portfolioRate.jsp?objectName=portfolio&objectEvent=UpdatePortfolioRate"  method="post" onsubmit="return validateForm();">
    <input type="hidden" name="caseTypeId" value="<c:out value="${caseTypeId}"/>"/>
	<table class="dataTable table-striped table-hover table-border">
			<tr>
				<td class="tdTitle">催收阶段</td>
				<td class="inputTexd"><c:out value="${caseTypeNameCn}"/></td>
		    </tr>
		    
		    <tr>
		      <td class="tdTitle">频率（天数）</td>
		      <td class="inputTexd"><input type="text" id="pflFreq" maxLength="3" name="pflFreq" value='<c:out value="${pflFreq}"/>'/></td>
		    </tr>
		    
		   
	</table>
	<div class="form-actions">
		<button type="button" onclick="submitform();"
			class="btn">
			<fmt:message key="Save" />
		</button>
		<button type="button"
			onclick="window.location.href='portfolioRate.jsp?objectName=portfolio&objectEvent=PortfolioRateList'"
			class="btn default">
			<fmt:message key="Back" />
		</button>
	</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp"%>