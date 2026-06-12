<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/win.js"></script> 
<script language="Javascript">
function getReturnData(rDiag){
 var strawbuyerIdNumber=$("#strawbuyerIdNumber").val();
 var strawbuyerContactPhone=$("#strawbuyerContactPhone").val();
  var re=/[^\x00-\xff]/g;
 if(re.test(strawbuyerIdNumber)==true){
 alert("<fmt:message key="StrawbuyerIDNumber" /><fmt:message key="FormatIsIncorrect"/>");
  return false;
 } 
  if(re.test(strawbuyerContactPhone)==true){
 alert("<fmt:message key="StrawbuyerContactNumber" /><fmt:message key="FormatIsIncorrect"/>");
  return false;
 } 
  	var rules = {
 				  formName:'form1',
				  strawbuyerName:{minLength:0,maxLength: 50,type:"string"},
				  strawbuyerIdNumber:{minLength:0,maxLength: 50,type:"string"},
                  strawbuyerContactPhone:{minLength:0,maxLength: 50,type:"string"},
                  strawbuyerResidentialAddress:{minLength:0,maxLength: 100,type:"string"},
                  strawbuyerWorkAddress:{minLength:0,maxLength: 100,type:"string"},
                  strawbuyerUnitAddress:{minLength:0,maxLength: 100,type:"string"}
			  };

		validateForm(rules);
		if(!validateForm())return false;{
		form1.submit();
		} 
	
}


</script>
<script language="Javascript">

	function selectChanged(){
	    
	    var index = window.form1.hasStrawbuyer.selectedIndex;
	    var text = window.form1.hasStrawbuyer.options[index].text;
	    if(text=="F"){
	       window.form1.strawbuyerName.value="";
	       window.form1.strawbuyerName.disabled=true;
	       window.form1.strawbuyerIdNumber.value="";
	       window.form1.strawbuyerIdNumber.disabled=true;
	       window.form1.strawbuyerContactPhone.value="";
	       window.form1.strawbuyerContactPhone.disabled=true;
	       window.form1.strawbuyerResidentialAddress.value="";
	       window.form1.strawbuyerResidentialAddress.disabled=true;
	       window.form1.strawbuyerWorkAddress.value="";
	       window.form1.strawbuyerWorkAddress.disabled=true;
	       window.form1.strawbuyerUnitAddress.value="";
	       window.form1.strawbuyerUnitAddress.disabled=true;
	       
	    }
	    	    
	    else if(text=="T"){
	       window.form1.strawbuyerName.disabled=false;
	       window.form1.strawbuyerIdNumber.disabled=false;
	       window.form1.strawbuyerContactPhone.disabled=false;
	       window.form1.strawbuyerResidentialAddress.disabled=false;
	       window.form1.strawbuyerWorkAddress.disabled=false;
	       window.form1.strawbuyerUnitAddress.disabled=false;
	       
	    }
	}	
</script>

<script language="javascript" for="window" event="onload">   
    function checkFlag(){
	    var text2="<c:out value="${Straw.hasStrawbuyer}"/>";
	
	    if(text2=="F"||text2==""){
	       window.form1.strawbuyerName.value="";
	       window.form1.strawbuyerName.disabled=true;
	       window.form1.strawbuyerIdNumber.value="";
	       window.form1.strawbuyerIdNumber.disabled=true;
	       window.form1.strawbuyerContactPhone.value="";
	       window.form1.strawbuyerContactPhone.disabled=true;
	       window.form1.strawbuyerResidentialAddress.value="";
	       window.form1.strawbuyerResidentialAddress.disabled=true;
	       window.form1.strawbuyerWorkAddress.value="";
	       window.form1.strawbuyerWorkAddress.disabled=true;
	       window.form1.strawbuyerUnitAddress.value="";
	       window.form1.strawbuyerUnitAddress.disabled=true;

	    }
	    	    else if(text2=="T"){
	       window.form1.strawbuyerName.disabled=false;
	       window.form1.strawbuyerIdNumber.disabled=false;
	       window.form1.strawbuyerContactPhone.disabled=false;
	       window.form1.strawbuyerResidentialAddress.disabled=false;
	       window.form1.strawbuyerWorkAddress.disabled=false;
	       window.form1.strawbuyerUnitAddress.disabled=false;

	    }

}   ;  
    if(document.readyState=="complete"){  
        checkFlag();  
   }    
</script> 
	<body topmargin="0" leftmargin="0" onload="checkFlag()">
		<form id="form1" name="form1" action="<%=basePath%>collection/cases/actions/StrawBuyerInfoMaintain.jsp?objectName=StrawBuyerInfo&objectEvent=Update" method="post">
		<input type="hidden" name="caseId" id="caseId" value="<c:out value="${caseId}"/>">
		<input type="hidden" name="strawbuyerId" id="strawbuyerId" value="<c:out value="${Straw.strawbuyerId}"/>">
			<table width="100%" border="0" cellpadding="2" cellspacing="1"
				class="tableBoder" align="center">

			<tr>
				<td class="tableTitle1 " align="right"><fmt:message key="StrawBuyerFlag" /> : </td>
				<td class="tableContent" align="left">
				<select style="width:160px" id="hasStrawbuyer" name="hasStrawbuyer" size=1 onchange="javascript:selectChanged();">
					<c:if test="${not empty Straw.hasStrawbuyer}">
							<c:set var="_hasStrawbuyer" value="${Straw.hasStrawbuyer}" />
				    </c:if>
				    <c:if test="${empty Straw.hasStrawbuyer}">
					        <c:set var="_hasStrawbuyer" value="F" />
				     </c:if>			   
				     <option value="T" <c:if test="${_hasStrawbuyer == 'T'}">selected</c:if>>T</option>
					 <option value="F" <c:if test="${_hasStrawbuyer == 'F'}">selected</c:if>>F</option>
				 </select>
				</td>
			</tr>
			 <br> 
			<tr class="tableContent">
						<td align="right" class="tabletitle1 ">
							<fmt:message key="StrawBuyerName" /> :
						</td>
						<td align="left">
							<input size="60"  type="text" id="strawbuyerName" name="strawbuyerName"  value="<c:out value="${Straw.strawbuyerName}"/>" 
						</td>
			</tr>

			<!--  add strawbuyerID -->
			<tr class="tableContent">
						<td align="right" class="tabletitle1 ">
						<fmt:message key="StrawbuyerIDNumber" /> :
						</td>
						<td align="left">
							<input size="60" type="text" id="strawbuyerIdNumber" name="strawbuyerIdNumber"   value="<c:out value="${Straw.strawbuyerIdNumber}"/>" 
						</td>
			</tr>
			<!--  add strawbuyer contact number -->
			<tr class="tableContent">
						<td align="right" class="tabletitle1 ">
							<fmt:message key="StrawbuyerContactNumber" /> :
						</td>
						<td align="left">
							<input size="60"  type="text" id="strawbuyerContactPhone" name="strawbuyerContactPhone"  value="<c:out value="${Straw.strawbuyerContactPhone}"/>" 
						</td>
						<!--  add strawbuyer ResidentialAddress -->
			</tr>
						<tr class="tableContent">
						<td align="right" class="tabletitle1 ">
							<fmt:message key="StrawbuyerResidentialAddress" /> :
						</td>
						<td align="left">
							<input size="60"  type="text" id="strawbuyerResidentialAddress"  name="strawbuyerResidentialAddress" value="<c:out value="${Straw.strawbuyerResidentialAddress}"/>" 
						</td>
			</tr>
									<!--  add strawbuyer workAddress -->
			</tr>
						<tr class="tableContent">
						<td align="right" class="tabletitle1 ">
							<fmt:message key="StrawbuyerWorkAddress" /> :
						</td>
						<td align="left">
							<input size="60"  type="text"  id="strawbuyerWorkAddress" name="strawbuyerWorkAddress" value="<c:out value="${Straw.strawbuyerWorkAddress}"/>" 
						</td>
			</tr>
									<!--  add strawbuyer UnitAddress -->
			</tr>
						<tr class="tableContent">
						<td align="right" class="tabletitle1 ">
							<fmt:message key="StrawbuyerUnitAddress" /> :
						</td>
						<td align="left">
							<input size="60" type="text" id="strawbuyerUnitAddress" name="strawbuyerUnitAddress"  value="<c:out value="${Straw.strawbuyerUnitAddress}"/>" 
						</td>
			</tr>
			</table>

<script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	parent.handleReturn("Refresh");
         }
      });
    </script>

	</body>
</html>
