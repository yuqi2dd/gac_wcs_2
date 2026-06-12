<%@include file="/base/IncludeTop.jsp" %>
<%@page import="java.util.Date"%>
<%@page import="workbench.core.services.EntityManager"%>
<%@page import="workbench.entities.generated.User"%>


<!-- -------------------Calendar Test Start----------------------------- -->

<link rel="stylesheet" type="text/css" media="all" href="/styles/calendar/skins/aqua/theme.css"/>

<!-- import the calendar script -->
<script type="text/javascript" src="styles/calendar/calendar.js"></script>
<script type="text/javascript" src="base/js/datePicker/WdatePicker.js"></script>
<!-- import the language module -->
<script type="text/javascript" src="styles/calendar/lang/calendar-en.js"></script>

<script src="/workbench/base/js/date.js"></script>

<script src="/workbench/base/js/cal.js" ></script>


<%@ include file="/base/tooltips.jsp"%>

<!-- -------------------显示实体名称----------------------------- -->
<form name="form1" action="<c:out value="${$engineURL.push}&objectEvent=Update"/>" method="post" onsubmit="return Validator.Validate(this,2)">
<table border="0" width="100%" cellspacing="0" cellpadding="0">
<input type = "hidden" name="userID" value="<c:out value='${username}'/>"/>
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
<tr><td colspan="2">
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder">
<c:set var="i" value="1"/>
   <c:forEach items="${thisObj.dsMeta.showForEditFields}" var="field">
   
   <c:choose>
   <c:when test="${i==1}">
       <tr>
		<td width="10%" class="tableTitle1 "><c:out value="${field.showName}" /></td>
		<td width="40%" class="tableContent">	
			<c:if test="${field.updatable}">
				<%@ include file="field_updator.inc" %>
			<!--  	<c:if test="${not field.nullable}"><span class="style1">      *</span></c:if>-->
			</c:if>
			<c:if test="${field.updatable == false}">
			 <div id="<c:out value='${field.name}' />">   <%@ include file="field_viewer.inc" %></div>
			</c:if>
			<c:if test="${thisObj.dsMeta.name=='User'}">
		     <c:if test="${field.name=='password'}">
		     	<script>this.disabled="true"</script>
		       <input type="checkbox" name="changePwd" unchecked onClick="isChangePwd(this,'repeate','password')"/><fmt:message key="changePWD"/>
		    </c:if>
		    <c:if test="${field.name=='loginS'}">
		    <fmt:message key="RightDate"/>:0-24
		    </c:if>
		    <c:if test="${field.name=='loginE'}">
		    <fmt:message key="RightDate"/>:0-24
		    </c:if>
		    </c:if>						
		</td>
		<c:set var="i" value="${i+1}"/>
	</c:when>
	<c:otherwise>
		<td width="10%" class="tableTitle1 "><c:out value="${field.showName}" /></td>
		<td width="40%" class="tableContent">	
			<c:if test="${field.updatable}">
				<%@ include file="field_updator.inc" %>
			<!-- 	<c:if test="${not field.nullable}"><span class="style1">      *</span></c:if> -->
			</c:if>
			<c:if test="${field.updatable == false}">
			 <div id="<c:out value='${field.name}' />">   <%@ include file="field_viewer.inc" %></div>
			</c:if>
			<c:if test="${thisObj.dsMeta.name=='User'}">
		     <c:if test="${field.name=='password'}">
		       <input type="checkbox" id="changePwd" name="changePwd" unchecked onClick="isChangePwd(this,'repeate','password')"/><fmt:message key="changePWD"/>
		    </c:if>
		    <c:if test="${field.name=='loginS'}">
		    <fmt:message key="RightDate"/>:0-24
		    </c:if>
		    <c:if test="${field.name=='loginE'}">
		    <fmt:message key="RightDate"/>:0-24
		    </c:if>
		    </c:if>						
		</td>
		</tr>
		<c:set var="i" value="${i-1}"/>
	</c:otherwise>
	</c:choose>	
	</c:forEach>
	<c:if test="${thisObj.dsMeta.name=='User'}">
		<tr>
		   <td width="20%" class="tableTitle1 "><fmt:message key="RepeatPassword" /></td>
		   <td class="tableContent"><input type="password" name="repeate" id="repeate" maxlength="20"  ></td>
		</tr>
	</c:if>
	
	<input type="hidden" name="metaName" id="metaName" value="<c:out value="${thisObj.dsMeta.name}"/>">
<!--  	<input type="hidden" name="pwdDateS" id="pwdDateS" value="<fmt:formatDate value="${pwdDteS}" pattern="yyyy-MM-dd" />">    -->
<!--  	<input type="hidden" name="pwdDateE" id="pwdDateE" value="<fmt:formatDate value="${pwdDteE}" pattern="yyyy-MM-dd" />">     -->
		
	<script>
	document.getElementById('password').disabled=true;
	document.getElementById('repeate').disabled=true;
	//document.getElementById('pwdDteSbutton').disabled=true;
//	document.getElementById('pwdDteS').readOnly=true;
	document.getElementsByName("changePwd")[0].checked=false;
//	var d1 = document.getElementById('pwdDteS').value;
//	var d2 = document.getElementById('pwdDteE').value;
	</script>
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
//      document.getElementById('pwdDteS').value=document.getElementById('pwdDateS').value;
//		document.getElementById('pwdDteE').value=document.getElementById('pwdDateE').value;
	
    }
    else 
    {
         repeate.disabled = true;
         pwd.disabled = true;
//         document.getElementById('pwdDteS').value='<c:out value='${pwdDteSS}'/>';
//         document.getElementById('pwdDteE').value='<c:out value='${pwdDteEE}'/>';
    }
    
}

function submitform()
{   
	if(document.form1.metaName.value=="User")
     {
		if(document.getElementsByName("changePwd")[0].checked == true)
		{
			if(document.form1.password.value != document.form1.repeate.value)
			{
				var message = Message.getMessage('Repeat');
            	alert(message);
                return false;
             }
              ///////////guiling 11.12.30

			var password=document.form1.password.value;
			var userId=document.form1.userId.value;
			var url="/workbench/base/checkPasswordResult.jsp?objectName=ChangePWD&objectEvent=VaildPWD&password="+password+"&time="+new Date().toString()+"&userId="+userId;
   			var xmlhttp = new ActiveXObject("Msxml2.XMLHTTP");
			xmlhttp.Open("POST",url,false);
			xmlhttp.send(null);
			if(xmlhttp.status == 200){
			var rs = xmlhttp.responseText;
			var str = rs.replace(/(^\s+)|(\s+$)/g, "");
			if(str != "0"){
				alert("password same to the password of the last three times");
				return false;
			}
		}else{
			alert('errror code:'+xmlhttp.status + ',password input error');
			return false;
		}
		//////////////guiling 11.12.30
	}else{
		//liukaijun 2012-02-22 set dataType=null to void Validator to validate the password when this operation do not change password
		document.form1.password.setAttribute('dataType',null);
	}
	var len=document.form1.loginS.value.length;
	if(len<2)
	{
		for(count=0;count<len;count++)
		{
			document.form1.loginS.value = ("0"+document.form1.loginS.value) ;
		}
	}
	len = document.form1.loginE.length;
	if(len<2)
	{
		for(count=0;count<len;count++)
		{
			document.form1.loginE.value = ("0" + document.form1.loginE.value);	
		}
	}
	if(document.form1.loginS.value > document.form1.loginE.value)
	{
		var message = Message.getMessage('ReportDateError1');
		alert(message);
		document.form1.loginS.style.color="red";
		document.form1.loginE.style.color="red";
		return false;
	}
	if (document.form1.joinDate.value != "" && document.form1.dimissionDate.value != "")
	{
		var date1 = getDateFromStr(document.form1.joinDate.value,'-');
		var date2 = getDateFromStr(document.form1.dimissionDate.value,'-');
	          
		if(date1.getTime()>date2.getTime())
		{
			var message = Message.getMessage('ReportDateError1');
			alert(message);
			document.form1.joinDate.style.color="red";
			document.form1.dimissionDate.style.color="red";
			return false;
		}
	}
/////guiling12.1.5         
//          var date1 = getDateFromStr(document.form1.pwdDteS.value,'-');
//          var date2 = getDateFromStr(document.form1.pwdDteE.value,'-');
//         if(date1.getTime()>date2.getTime())
//         {
//         	var message = Message.getMessage('ReportDateError1');
//        	alert(message);
//        	document.form1.pwdDteS.style.color="red";
//       	document.form1.pwdDteE.style.color="red";
//        	return false;
//        }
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