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

   var assessPrice=$("#assessPrice").val();
   var assessTime=$("#assessTime").val();

   if(assessTime.length==0){
    alert("<fmt:message key="lawsuit.estimateDate"/><fmt:message key="NotNull"/>"); 
    return false;
   }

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
<form id="form1" name="form1" action="SMEAddAssess.jsp?objectName=SMEReposs&objectEvent=AddEstimate" method="post">
	<input type="hidden" name="caseId" value="<c:out value="${caseId }"></c:out>"/>
	<input type="hidden" name="contractNo" value="<c:out value="${contractNo }"></c:out>"/>
	<table class="dataTable table-striped table-hover table-border">
		<tr>
			<td  align="left" width=20%><div><fmt:message key="assessCompany"/></div></td>
			<td  >
 			<select id="assessCompany" name="assessCompany">
		   <c:forEach var="assess" items="${assessCompany}" >
				     <option value="<c:out value='${assess.company}'/>"><c:out value="${assess.company}"/> </option>
					
		   </c:forEach>
		    <option value="Red BooK" >Red BooK</option>
			</select> 
		
			</td>
		</tr>
		<tr>
			<td><div ><fmt:message key="AssessPrice"/></div></td>
			<td><input id="assessPrice" type="text" name="assessPrice"/></td>
		</tr>
		<tr>
			<td><div><fmt:message key="lawsuit.estimateDate"/></div></td>
			<td><input id="assessTime" name="assessTime" type="text" size="10" onfocus="WdatePicker({dateFmt:'yyyy-MM-dd'})" class="Wdate"   readonly> </td>
		</tr>
		<tr>
			<td><div><fmt:message key="AssessRecord"/></div></td>
			<td>
				<input id="assessRecord" type="radio" name="assessRecord" value="Y"/><fmt:message key="Yes"/>
				<input id="assessRecord" type="radio" name="assessRecord" value="N"/><fmt:message key="No"/>
			</td>
		</tr>
		<tr>
			<td><div><fmt:message key="AssessMode"/></div></td>
			<td>
				<select id="assessMode" name="assessMode">
					<option value="现场评估"><fmt:message key="SiteAssess"/></option>
					<option value="网络评估"><fmt:message key="NetAssess"/></option>
					<option value="基于相片评估"><fmt:message key="PhotoAssess"/></option>
					<option value="其他"><fmt:message key="Other"/></option>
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