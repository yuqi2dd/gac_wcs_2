<%@page contentType="text/html;charset=GBK" %>
<%@include file="/base/IncludeTop.jsp"%>




<!-- -------------------Calendar Test Start----------------------------- -->

<link rel="stylesheet" type="text/css" media="all" href="/styles/calendar/skins/aqua/theme.css"/>

<!-- import the calendar script -->
<script type="text/javascript" src="styles/calendar/calendar.js"></script>
<script type="text/javascript" src="base/js/datePicker/WdatePicker.js"></script>
<!-- import the language module -->
<script type="text/javascript" src="styles/calendar/lang/calendar-en.js"></script>



<script src="/workbench/base/js/cal.js" ></script>

</script>
<!-- other languages might be available in the lang directory; please check
your distribution archive. -->

<!-- helper script that uses the calendar -->
<script type="text/javascript">
function isChangePwd(obj, repeateId,pwdId)
{
    //alert("change");
    var repeate = document.getElementById(repeateId);
    var pwd = document.getElementById(pwdId);
    if(repeate== null)
    { 
        alert(repeateId + "is not exist!")
        return false;
    }
    if(obj.checked == true)
    {
       // alert("checked");
        repeate.disabled = false;
        pwd.disabled = false;
    }
    else 
    {
         repeate.disabled = true;
         pwd.disabled = true;
    }
    
}

function submitform()
{   
    
     if(document.form1.metaName.value=="UserInfo")
     {
          if(document.getElementById("changePwd").checked == true)
          {
          //alert(document.form1.password.value);
          //alert(document.form1.repeate.value);
             if(document.form1.password.value != document.form1.repeate.value)
             {
                alert("The two password are not the same!");
                 return false;
             }
           }
     }        
     if(document.form1.metaName.value=="ModelExclusion")
     {
     	if(document.form1.modelId!=undefined&&document.form1.modelId.value == document.form1.excludeModelId.value)
     	{
     		var message = Message.getMessage('modelexclusion');
     		alert(message);
     		return false;
     	}
     }
     if( Validator.Validate(form1,2))
         {
          showWait(true);
           form1.submit();
           }
     
}
     
function showWait(show)
	{
		if(show)
		{
			//alert(show);
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
	}
</script>
<%@ include file="/base/tooltips.jsp"%>

<!-- -------------------显示实体名称----------------------------- -->
<form name="form1" action="<c:out value="${$engineURL.push}&objectEvent=Update"/>" method="post" onsubmit="return Validator.Validate(this,2)">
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



<!-- ------------------------------实体修改部分字段显示--------------------------------- -->
<jsp:useBean id="now" class="java.util.Date" />
<fmt:formatDate value="${now}" pattern="yyyy-MM-dd hh:mm:ss" var="riqi" />
  
<tr><td colspan="2">
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder">
   <c:forEach items="${thisObj.dsMeta.showForEditFields}" var="field">
       <tr>
		<td width="20%" class="tableTitle1 "><c:out value="${field.showName}" /></td>
		<td class="tableContent">
			<c:if test="${field.updatable}">
				
				<!-- Add by jayce -->
				<c:choose>
					<c:when test="${field.name=='modifyUser'}">
						<input type="hidden" name="modifyUser" id="modifyUser"  value="<c:out value="${username}"/>" >  
		    				<c:out value="${username}"/>
					</c:when>
					<c:when test="${field.name=='modifyDatetime'}">
						<input type="hidden" name="modifyDatetime" id="modifyDatetime" value="<c:out value="${riqi}"/>">
							<c:out value="${riqi}"/>
					</c:when>
					<c:otherwise>
						<%@ include file="field_updator.inc" %> 
					</c:otherwise> 
				</c:choose>
			<!-- Add by jayce - end -->
				
			</c:if>
			<c:if test="${field.updatable == false}">
				<div id="<c:out value='${field.name}' />"> <%@include file="field_viewer.inc" %></div>
			</c:if>
			<c:if test="${thisObj.dsMeta.name=='UserInfo'}">
		     <c:if test="${field.name=='password'}">
		       <input type="checkbox" name="changePwd"  checked onClick="isChangePwd(this,'repeate','password')"/><fmt:message key="changePWD"/>
		    </c:if>
		    </c:if>			
		    
		</td>		
		</tr>		
	</c:forEach>
	<c:if test="${thisObj.dsMeta.name=='UserInfo'}">
		<tr>
		   <td width="20%" class="tableTitle1 "><fmt:message key="InputNewPWD" /></td>
		   <td class="tableContent"><input type="password" name="repeate" id="repeate"></td>
		</tr>
	</c:if>
	<input type="hidden" name="metaName" id="metaName" value="<c:out value="${thisObj.dsMeta.name}"/>">
</table>
</td>
<td width="11" background="/workbench/base/images/common/titledot01.gif"><img src="/workbench/base/images/common/titledot01.gif" width="11" height="4"></td>
</tr>
<!-- ---------------------------------------------------------------------------------- -->
<input type="hidden" name="<c:out value='${thisObj.dsMeta.pkField}' />"
   value="<c:out value='${pkValue}' />" />
   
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
<!-- ----------------------------------显示操作动作-------------------------------------- -->
<table align="right">
	<tr>		
		<td><input type="button" width="100" value="<fmt:message key="Submit"/>" class="button" onclick="submitform()"/></td>
	    <td><input type="Reset" width="100" value="<fmt:message key="Reset"/>" class="button"/></td>	
	    <td><input type="button" value="<fmt:message key="goBack"/>" class="button" onclick="history.go(-1)" /></td>
	</tr>
</table>
<!-- ------------------------------------------------------------- -->
<div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%"> 
<table width="100%" height="100%"> 
 <tr align="center" valign="middle"> 
   <td> 
     <table width="300" height="400" bgcolor="#ffff80" style="FILTER: Alpha(Opacity=75);width: 169px; height: 62px"> 
       <tr align="center" valign="middle"> 
         <td><fmt:message key="PleaseWaiting"/></td> 
       </tr> 
     </table> 
    </td> 
 </tr> 
</table> 
</div> 
</form>