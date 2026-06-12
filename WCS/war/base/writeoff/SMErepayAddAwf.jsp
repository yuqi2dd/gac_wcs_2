<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<link rel="StyleSheet" href="<%=basePath%>ui/scripts/ctree/tree.css" type="text/css" />
  <script type="text/javascript" src="<%=basePath%>ui/scripts/ctree/cTree.js"></script>
  <script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script language="javascript">

	jQuery(function(){
		$("#repaymenttype").change(function(){ 
			jQuery('option:selected', this).each(function(){ 
				if(this.value=="00035"){
					$("#repaymentaccountId").show();
				}else{
					$("#repaymentaccountId").hide();
				}
			}); 
		}); 
	})
	function getReturnData(rDiag){
		submitform();
		rDiag.type="SUBMIT";
	}
	function submitform()
	{		
		var rules = {
 				  formName:'form1',
 				  repaymentAmt:{minLength: 1,maxLength:13,type:"money"},
 				  repaymentPnme:{minLength: 1,maxLength:255,type:"string"},
 				  repaymentaccount:{minLength: 0,maxLength:50,type:"string"},
 				 repayEntryTime:{minLength: 1,maxLength:25,type:"string"}
			  };
		validateForm(rules,"","");  
	
	}

</script>
</head>

<body>
<form name="form1" id="form1" action="<%=basePath%>base/writeoff/SMErepayAddAwf.jsp?objectName=SMERepayEntryWriteOff&objectEvent=Save" method="post">
<input type="hidden" id="caseId" name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden" id="contractNo" name="contractNo" value="<c:out value="${contractNo}"/>"/>

<!-- BEGIN Category Title-->
<div class="portlet-row">
	
<table class="dataTable table-striped table-hover table-border">
	<tbody>
		<tr>
			<td width=20%><fmt:message key="CaseSum.contractNo"/></td>
			<td>
			<c:out value="${contractNo}"/>
			</td>
		</tr>
	
		<tr>
			<td><fmt:message key="repaymentAmt"/></td>
			<td>
			<input type="text" name="repaymentAmt" id="repaymentAmt"/><font color="red">*</font>
			</td>
		</tr>
		<tr>
		<td><fmt:message key="repaymentPerson"/></td>
		<td>
			<input type="text" name="repaymentPnme" id="repaymentPnme"/><font color="red">*</font>
		</td>
		</tr>
		<tr>
		<td><fmt:message key="repayEntryTime"/></td>
		<td>
			<input type="text" name="repayEntryTime" id="repayEntryTime" class="Wdate" onfocus="WdatePicker({startDate:'%y-%M-%d %H:%m%s',dateFmt:'yyyy-MM-dd HH:mm:ss'})"/><font color="red">*</font>
		</td>
		</tr>
		<tr>
			<td><fmt:message key="repaymenttype"/></td>
			<td>
				<select name="repaymenttype" id="repaymenttype">
			  		<option value="00035"><fmt:message key="repaymenttype1" /></option>
			    </select>
			</td>
		</tr>
		<tr id="repaymentaccountId" style="display: none">
			<td><fmt:message key="repaymentaccount"/></td>
			<td>
			  	<input type="text" name="repaymentaccount" id="repaymentaccount" maxlength="50"/>
			</td>
		</tr>
		<tr>
			<td><fmt:message key="checkUser"/></td>
			<td>
				<select name="checkUser" id="checkUser">
			    <c:forEach items="${userList}" var="user">
			    	<c:if test="${sessionScope.username != user.userId}">
			    		<option value="<c:out value="${user.userId}"/>"><c:out value="${user.userId}"/></option>
			    	</c:if>
			    </c:forEach>
			    </select>
			</td>
		</tr>
		<tr>
			<td><fmt:message key="memo"/></td>
			<td>
				<textarea rows="4" cols="50" name="remark" id="remark"></textarea>
			</td>
		</tr>
	</tbody>
	</table>

</div>
</form>
 <script>
      jQuery(document).ready(function() {    
  
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
        	 var page = "SMErepayEntryList.jsp?objectName=SMECase&objectEvent=ViewWriteoffinfo&caseId=<c:out value="${caseId}"/>&contractNo=<c:out value="${contractNo}"/>&isCaseView=1";
        	 parent.closeDialogRefresh(page);
         }
      });
    </script> 
</body>
</html>
