<%@page contentType="text/html;charset=GBK" %>
<%@include file="/base/IncludeTop.jsp" %>

<script src="/workbench/base/js/cal.js" ></script>
<script language="JavaScript" src="/workbench/base/js/checkId.js"></script>
<script type="text/javascript" src="base/js/datePicker/WdatePicker.js"></script>

<script language="javascript">
function submitform()
{

     if(document.form1.metaName.value=="UserInfo")
     {
          //alert(document.form1.password.value);
          //alert(document.form1.repeate.value);
          if(document.form1.password.value != document.form1.repeate.value)
          {
              alert("The two password are not the same!");
              return false;
          }
     }    
     if(document.form1.metaName.value=="ModelExclusion")
     {
     	if(document.form1.modelId.value == document.form1.excludeModelId.value)
     	{
     		var message = Message.getMessage('modelexclusion');
     		alert(message);
     		return false;
     	}
     	if( Validator.Validate(form1,2))
            {
              var keyId="<c:out value='${thisObj.dsMeta.pkField}'/>";
            
              checkIdJs.checkPKResult_new(keyId,"<c:out value='${thisObj.dsMeta.entityclass}'/>");
             
             //form1.submit();
            }
            return false;
     }
     if( Validator.Validate(form1,2))
            {
              var keyId="<c:out value='${thisObj.dsMeta.pkField}'/>";
              var keyNullable="<c:out value='${thisObj.dsMeta.pkNullable}'/>";
              
              var keyValue=document.getElementsByName(keyId);
              if(keyNullable=="true"){
            	  form1.submit();
              }else{
            	  
              	if(keyValue!=undefined&&keyValue[0]!=undefined)
                	keyValue[0].focus();
              	checkIdJs.checkPKResult_new(keyId,"<c:out value='${thisObj.dsMeta.entityclass}'/>");
              }
             
              //checkIdJs.checkResult(keyValue[0].value,"<c:out value='${thisObj.dsMeta.entityclass}'/>");
             //form1.submit();
            }
     
       
}
     


</script>

<form name="form1" action="<c:out value="${$engineURL.push}&objectEvent=Add&$ops=c"/>"  method="post" onsubmit="return Validator.Validate(this,2)">
<table border="0" width="100%" cellspacing="0" cellpadding="0">
	<tr>
		<td>
			<table width="100%" border="0" cellspacing="0" cellpadding="0">
	  		  <tr>
         		<td width="9" align="left"><img src="/workbench/base/images/common/titlesingle01.gif" width="10" height="21"></td>
         		<td valign="bottom" background="/workbench/base/images/common/titlesinglebg.gif"><c:out value="${thisObj.dsMeta.showName}" /></td>
         		<td width="9" align="left"><img src="/workbench/base/images/common/titlesingle02.gif" width="9" height="21"></td>
        		</tr>
			</table>
		</td>
		<td width="30%" background="/workbench/base/images/common/tabbg.gif"><img src="/workbench/base/images/common/tabdot.gif" width="17" height="21"></td>
     	<td width="11" align="right" background="/workbench/base/images/common/tabbg.gif"><img src="/workbench/base/images/common/tabconer.gif" width="11" height="21"></td>
      		  
	</tr>
<jsp:useBean id="now" class="java.util.Date" />
<fmt:formatDate value="${now}" pattern="yyyy-MM-dd hh:mm:ss" var="riqi" />

	<tr><td colspan="2">	
		<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder">
   		<c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field">
   		<!-- change by jayce -->
   				<c:choose>
					<c:when test="${field.name=='modifyUser'}">
						<input type="hidden" name="modifyUser" id="modifyUser"  value="<c:out value="${username}"/>" >  
		    				<!-- <<c:out value="${username}"/> -->
					</c:when>
					<c:when test="${field.name=='modifyDatetime'}">
						<input type="hidden" name="modifyDatetime" id="modifyDatetime" value="<c:out value="${riqi}"/>">
							<!--<c:out value="${riqi}"/>-->
					</c:when>
					<c:otherwise>
						<tr class="tableContent">
							<td width="20%" class="tabletitle1 "><c:out value="${field.showName}"/></td>
							<td><%@ include file="field_inputor.inc" %></td>
						</tr>
					</c:otherwise> 
				</c:choose>					
		</c:forEach>
		
		<c:if test="${thisObj.dsMeta.name =='UserInfo'}">
		   <tr class="tableContent">
				<td width="20%" class="tabletitle1 "><fmt:message key="RepeatPassword"/></td>
				<td>	
					<input type="password" name="repeate" id="repeate" value="">
				</td>
			</tr>
		</c:if>
		<input type="hidden" name="metaName" id="metaName" value="<c:out value="${thisObj.dsMeta.name}"/>">
		</table>
		</td>
		<td width="11" background="/workbench/base/images/common/titledot01.gif"><img src="/workbench/base/images/common/titledot01.gif" width="11" height="4"></td>
	</tr>
	
	<tr><td colspan="2">
	<table width="100%" border="0" cellspacing="0" cellpadding="0">
		<tr> 
          <td width="14" background="/workbench/base/images/common/titledot04.gif"><img src="/workbench/base/images/common/titledot05.gif" width="14" height="26"></td>
          <td align="right" background="/workbench/base/images/common/titledot04.gif">&nbsp;</td>
          <td width="26" align="right" background="/workbench/base/images/common/titledot04.gif"><img src="/workbench/base/images/common/titledot03.gif" width="16" height="26"></td>
        </tr>

	</table>
  </td>
  <td width="11"><img src="/workbench/base/images/common/titledot02.gif" width="11" height="26"></td>
</tr>
</table>
<table align="right">
	<tr>		
		<td><input type="button" width="100" value="<fmt:message key="Add"/>" class="button" onclick="submitform()"/></td>
		<td><input type="Reset" width="100" value="<fmt:message key="Reset"/>" class="button"/></td>	
	 	<td><input type="button" value="<fmt:message key="goBack"/>" onclick="history.go(-1)" class="button"/></td>
	</tr>
</table>

</form>
