<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
	var TABLE_NAME = "<fmt:message key='addAssess'/>";
	
	 jQuery(document).ready(function() {    
	      
         $("#table_title").text(TABLE_NAME);
      });
</script>

<script language="javascript">
function getReturnData(rDiag){
/* 		form1.submit();
		rDiag.type="SUBMIT"; */
   var assessTime=$("#assessTime").val();

   

   if(assessTime.length==0){
    alert("<fmt:message key="lawsuit.estimateDate"/><fmt:message key="NotNull"/>"); 
    return false;
   }
   var assessPrice=$("#assessPrice").val();
    if (assessPrice>99999999.99){
        alert("<fmt:message key="AmountSoBig"/>"); 
    	return false;
    }
			var rules = {
 				  formName:'form1',
				  assessPrice:{minLength:1,maxLength: 11,type:"money"}

				 
			  };
		validateForm(rules);
		if(!validateForm())return false;{
		form1.submit();
		rDiag.type="SUBMIT"; 
		}

	}

</script>
</head>

<body>
<form id="form1" name="form1" action="SMEUpdateAssess.jsp?objectName=SMEReposs&objectEvent=UpdateEstimate" method="post">
	<input type="hidden" name="caseId" value="<c:out value="${caseId }"></c:out>"/>
	<input type="hidden" name="estimateId" value="<c:out value="${estimateId }"></c:out>"/>
	<input type="hidden" name="contractNo" value="<c:out value="${contractNo }"></c:out>"/>
	
	<table class="dataTable table-striped table-hover table-border">
		<tr>
			<td  align="left" width=20%><div><fmt:message key="assessCompany"/></div></td>
			<td  >
		   <c:out value="${estimate.assessCompany}" />
			</td>
		</tr>
		<tr>
			<td><div ><fmt:message key="AssessPrice"/></div></td>
			<td><input id="assessPrice" type="text" name="assessPrice" value=" <c:out value='${estimate.assessPrice}' />"/></td>
		</tr>
		<tr>
			<td><div><fmt:message key="lawsuit.estimateDate"/></div></td>
			<td><input id="assessTime" name="assessTime" type="text" size="10" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate" value=" <fmt:formatDate value="${estimate.estimateDate}" pattern="yyyy-MM-dd"/>"  readonly> </td>
		</tr>
		<tr>
			<td><div><fmt:message key="AssessRecord"/></div></td>
			<td>
			<c:if test="${estimate.assessRecord=='Y'}">
				    <input type="radio" checked="checked" value='Y' name="assessRecord"/><fmt:message key="Yes"/>       
				    <input type="radio" value='N' name="assessRecord"/><fmt:message key="No"/>
				</c:if> 
				<c:if test="${estimate.assessRecord=='N'}">      
				    <input type="radio"  value='Y' name="assessRecord"/><fmt:message key="Yes"/>     
				    <input type="radio"  checked="checked" value='N' name="assessRecord"/><fmt:message key="No"/>
				</c:if>
				<c:if test="${empty estimate.assessRecord}">
				    <input type="radio" name="assessRecord" value="Y"/><fmt:message key="Yes"/>
					<input type="radio" name="assessRecord" value="N"/><fmt:message key="No"/>
				</c:if>
			</td>
		</tr>
		<tr>
			<td><div><fmt:message key="AssessMode"/></div></td>
			<td>
				<select name="assessMode">
					<c:if test="${not empty estimate.assessMode}">
					<c:set var="assessMode" value="${estimate.assessMode}" />
				    </c:if>		   
				     <option value="现场评估" <c:if test="${assessMode == '现场评估'}">selected</c:if> ><fmt:message key="SiteAssess"/></option>
					 <option value="网络评估" <c:if test="${assessMode == '网络评估'}">selected</c:if> ><fmt:message key="NetAssess"/></option>
					 <option value="基于相片评估" <c:if test="${assessMode == '基于相片评估'}">selected</c:if> ><fmt:message key="PhotoAssess"/></option>
					 <option value="其他" <c:if test="${assessMode == '其他'}">selected</c:if> ><fmt:message key="Other"/></option>				
				</select>

			</td>
		</tr>

	</table>
</form>
<script>
      jQuery(document).ready(function() {    

         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	parent.parent.handleReturn("Refresh");
         }
      });
    </script> 
</body>
</html>