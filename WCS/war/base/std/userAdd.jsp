<%@include file="/base/IncludeTop.jsp"%>
<script src="/workbench/base/js/cal.js"></script>
<script src="/workbench/base/js/date.js" ></script>
<script src="/workbench/base/js/checkId.js"></script>
<script type="text/javascript" src="base/js/datePicker/WdatePicker.js"></script>
<script language="javascript">
function submitform()
{

     if(document.form1.metaName.value=="User")
     {
          //alert(document.form1.password.value);
          //alert(document.form1.repeate.value);
          if(document.form1.password.value != document.form1.repeate.value)
          {
          	var message = Message.getMessage('Repeat');
            alert(message);
            return false;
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
          if(document.form1.loginS.value<0)
          {
          	var message = Message.getMessage('loginTimeError');
          	alert(message);
          	document.form1.loginS.style.color="red";
          	return false;
          }
          if(document.form1.loginE.value>24)
          {
          	var message = Message.getMessage('loginTimeError');
          	alert(message);
          	document.form1.loginE.style.color="red";
          	return false;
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
	          	var message = Message.getMessage('ReportDateError4');
	          	alert(message);
	          	document.form1.joinDate.style.color="red";
	          	document.form1.dimissionDate.style.color="red";
	          	return false;
	          }
          }
          //////////guiling 12.1.3
        /*  var date1 = getDateFromStr(document.form1.pwdDteS.value,'-');
          var date2 = getDateFromStr(document.form1.pwdDteE.value,'-');
          
          if(date1.getTime()>date2.getTime())
          {
          	var message = Message.getMessage('ReportDateError1');
          	alert(message);
          	document.form1.pwdDteS.style.color="red";
          	document.form1.pwdDteE.style.color="red";
          	return false;
          }*/ 
           //////////guiling 12.1.3
     }    
     if( Validator.Validate(form1,2))
           {
               var keyId="<c:out value='${thisObj.dsMeta.pkField}'/>";
              var keyValue=document.getElementsByName(keyId);
               keyValue[0].focus();
              checkIdJs.checkPKResult_new(keyValue[0].value,"<c:out value='${thisObj.dsMeta.entityclass}'/>");
             
              // checkIdJs.checkResult(keyValue[0].value,"<c:out value='${thisObj.dsMeta.entityclass}'/>");
             //form1.submit();
            }
             //window.location = url;
     
}
     


</script>

<form name="form1"
	action="<c:out value="${$engineURL.push}&objectEvent=Add&$ops=c"/>"
	method="post" onsubmit="return Validator.Validate(this,2)">
	<table border="0" width="100%" cellspacing="0" cellpadding="0">
		<tr>
			<td>
				<table width="100%" border="0" cellspacing="0" cellpadding="0">
					<tr>
						<td width="9" align="left">
							<img src="/workbench/base/images/common/titlesingle01.gif"
								width="10" height="21">
						</td>
						<td valign="bottom"
							background="/workbench/base/images/common/titlesinglebg.gif">
							<c:out value="${thisObj.dsMeta.showName}" />
						</td>
						<td width="9" align="left">
							<img src="/workbench/base/images/common/titlesingle02.gif"
								width="9" height="21">
						</td>
					</tr>
				</table>
			</td>
			<td width="30%" background="/workbench/base/images/common/tabbg.gif">
				<img src="/workbench/base/images/common/tabdot.gif" width="17"
					height="21">
			</td>
			<td width="11" align="right"
				background="/workbench/base/images/common/tabbg.gif">
				<img src="/workbench/base/images/common/tabconer.gif" width="11"
					height="21">
			</td>

		</tr>

		<tr>
			<td colspan="2">
				<table width="100%" border="0" cellpadding="2" cellspacing="1"
					class="tableBoder">
					<c:set var="i" value="1" />
					<c:forEach items="${thisObj.dsMeta.visibleAddableFields}"
						var="field">
						<c:choose>
							<c:when test="${i==1}">
								<tr class="tableContent">
									<td width="20%" class="tabletitle1 ">
										<c:out value="${field.showName}" />
									</td>
									<td>
										<%@ include file="field_inputor.inc"%>
										<c:if test="${thisObj.dsMeta.name=='User'}">
											<c:if test="${field.name=='loginS'}">
												<fmt:message key="RightDate" />:00-24
				    </c:if>
											<c:if test="${field.name=='loginE'}">
												<fmt:message key="RightDate" />:00-24
				    </c:if>
										</c:if>
								<!-- 		<c:if test="${not field.nullable}">
											<span class="style1"> *</span>
										</c:if> -->
									</td>
									<c:set var="i" value="${i+1}" />
							</c:when>
							<c:when test="${i==2}">
								<td width="20%" class="tabletitle1 ">
									<c:out value="${field.showName}" />
								</td>
								<td>
									<%@ include file="field_inputor.inc"%>
									<c:if test="${thisObj.dsMeta.name=='User'}">
										<c:if test="${field.name=='loginS'}">
											<fmt:message key="RightDate" />:00-24
				    </c:if>
										<c:if test="${field.name=='loginE'}">
											<fmt:message key="RightDate" />:00-24
				    </c:if>
									</c:if>
								<!-- 	<c:if test="${not field.nullable}">
										<span class="style1"> *</span>
									</c:if> -->
								</td>
								<c:set var="i" value="${i-1}" />
							</c:when>
						</c:choose>
					</c:forEach>
					<c:if test="${thisObj.dsMeta.name =='User'}">
						<tr class="tableContent">
							<td width="20%" class="tabletitle1 ">
								<fmt:message key="RepeatPassword" />
							</td>
							<td>
								<input type="password" name="repeate" id="repeate" value=""
									maxlength="20">
							</td>
						</tr>
					</c:if>
					<input type="hidden" name="metaName" id="metaName"
						value="<c:out value="${thisObj.dsMeta.name}"/>">
						<!-- guiling 12.1.03 -->
		<!-- 			<input type="hidden" name="pwdDateS" id="pwdDateS"
						value="<fmt:formatDate value="${currDate}" pattern="yyyy-MM-dd" />">
					<input type="hidden" name="pwdDateE" id="pwdDateE"
						value="<fmt:formatDate value="${pwdDteE}" pattern="yyyy-MM-dd" />">
						
		-->
					<script>
						<!-- guiling 12.1.03 -->
	/*	document.getElementById('pwdDteS').readOnly=true;
		document.getElementById('pwdDteS').value=document.getElementById('pwdDateS').value;
		document.getElementById('pwdDteE').value=document.getElementById('pwdDateE').value;*/
		</script>
				</table>
			</td>
			<td width="11"
				background="/workbench/base/images/common/titledot01.gif">
				<img src="/workbench/base/images/common/titledot01.gif" width="11"
					height="4">
			</td>
		</tr>

		<tr>
			<td colspan="2">
				<table width="100%" border="0" cellspacing="0" cellpadding="0">
					<tr>
						<td width="14"
							background="/workbench/base/images/common/titledot04.gif">
							<img src="/workbench/base/images/common/titledot05.gif"
								width="14" height="26">
						</td>
						<td align="right"
							background="/workbench/base/images/common/titledot04.gif">
							&nbsp;
						</td>
						<td width="26" align="right"
							background="/workbench/base/images/common/titledot04.gif">
							<img src="/workbench/base/images/common/titledot03.gif"
								width="16" height="26">
						</td>
					</tr>

				</table>
			</td>
			<td width="11">
				<img src="/workbench/base/images/common/titledot02.gif" width="11"
					height="26">
			</td>
		</tr>
	</table>
	<table align="right">
		<tr>
			<td>
				<input type="button" width="100" value="<fmt:message key="Add"/>"
					class="button" onclick="submitform()" />
			</td>
			<td>
				<input type="Reset" width="100" value="<fmt:message key="Reset"/>"
					class="button" />
			</td>
			<td>
				<input type="button" value="<fmt:message key="goBack"/>"
					onclick="history.go(-1)" class="button" />
			</td>
		</tr>
	</table>
</form>
<script>
document.form1.loginS.value = "00";
document.form1.loginE.value = "24";
</script>