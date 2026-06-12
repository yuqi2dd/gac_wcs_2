<%@include file="/base/IncludeTop.jsp" %>

<title><fmt:message key="ChangePWDResult"/></title>


<script lanaguage="javascript">
  function goBack()
  {
    window.name="popup1";
    form1.target="popup1";
    form1.submit();
  }
</script>
<body align="center">
<c:set var="result" value="${result}"/>
<form name="form1" method="post" action="/workbench/base/common/changePWD.jsp" >
<table width="278" border="0" cellpadding="2" cellspacing="1" class="tableBoder" align="center">
  <tr class="tableContent">
     <c:choose>
    <c:when test="${empty reason}">
     <td width="268" align="center"><fmt:message key="PWDChgSuc"/></td> 
    </c:when> 
    <c:otherwise>
    <td width="268" align="center"><span class="style1"> <fmt:message key="PWDChgFai"/></span></td>
    </tr>
    <tr class="tablecontent">
    <td ><span class="style1"><fmt:message key="FailureReason"/>:<c:out value="${reason}"/></span></td>
    </c:otherwise>
    </c:choose>
  </tr>
   <tr class="tableTitle1" align="center">
    <td>
      <!-- <input type="button" class="button" name="close" value="<fmt:message key="closeWindow"/>" onClick="window.close()">
      -->
      <c:choose>
        <c:when test="${not empty reason}">
          <input type="button" class="button"  name="back" value="<fmt:message key="goBackReset"/>" onClick="goBack();">
        </c:when> 
      </c:choose>
   </td>
  </tr>
</table>
 </form>
</body>
