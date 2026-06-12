<%@ include file="/base/IncludeTop.jsp"%>

<script> 
 function submitPWD(userID)
 {
    
  
	  if(userID==undefined||userID.length==0)
        { 
				  window.alert(Message.getMessage("PleaseLogin"));
				  window.close();
				}        
	   else
		  {
		     window.name="changePOP";
		     document.form1.submit(); 
		    }
 }
</script>

<body>

<form name="form1" action="/workbench/base/common/changePWDResult.jsp?objectName=ChangePWD&objectEvent=ChangePWD" target="changePOP"  method="post">
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder">
  <tr class="tableTitle1">
    <td width="165" ><fmt:message key="UserID"/></td>
    <td width="152" ><c:out value="${username}"/><input type = "hidden" name="userID" value="<c:out value='${username}'/>"/></td>
  </tr>
  <tr class="tableContent">
    <td><fmt:message key="InputOldPWD"/>:</td>
    <td><input name="oldPWD" type="password" id="oldPWD" dataType="Require"  maxlength="20">
      <span class="style1">    *</span></td>
  </tr>
  <tr class="tableContent">
    <td><fmt:message key="InputNewPWD"/>:</td>
    <td><input name="newPWD1" type="password" dataType="SafeString"  id="newPWD1" maxlength="20">
      <span class="style1">      *</span></td>
  </tr>
  <tr class="tableContent">
    <td><fmt:message key="InputNewPWDSecond"/>:</td>
    <td><input name="newPWD2" type="password" dataType="Repeat" to="newPWD1"  id="newPWD2" maxlength="20">
      <span class="style1">      *</span></td>
  </tr>
    <tr class="tableContent">
    <td colspan="2" align="center"><input name="button" type="button" class="button" value="<fmt:message key="Submit"/>" onClick="Javascript:if(Validator.Validate(document.forms[0],4)) submitPWD('<c:out value="${username}"/>');">
      <input name="reset" type="reset" class="button" value="<fmt:message key="Reset"/>">
    <input name="cancel" type="button" class="button" value="<fmt:message key="Ok"/>" onClick="window.close();var tmp =parent.Ext.getCmp('infoWindow');tmp.hide();"></td>
    </tr>
</table>
</form>
</body>

