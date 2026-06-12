<!--Author : lihuijuan -->
<%@ include file="/base/IncludeTop.jsp"%>


<link href="<%=basePath%>ui/css/style.css" rel="stylesheet" type="text/css"/>
<link href="<%=basePath%>ui/css/gray.css" path="<%=basePath%>" rel="stylesheet" type="text/css" id="style_color"/>
<link href="<%=basePath%>ui/css/font-awesome.min.css" rel="stylesheet" type="text/css"/>
<script src="<%=basePath%>ui/scripts/jquery-min.js" type="text/javascript"></script>
<script src="<%=basePath%>ui/scripts/home.js" type="text/javascript"></script>

<script language="Javascript">
	function getReturnData(rDiag){
		form1.submit();
		rDiag.type="SUBMIT";
	}
	function selectTemplate()
	{
	       //var index = window.form1.templateName.selectedIndex;
	       
	       //window.form1.content.value = window.form1.templateName[index].value;
	}
  	function submitTemplate()
  	{  

    var submitFlag=parent.submitFlag;
     //alert(submitFlag);
  	var index = window.form1.templateName.selectedIndex;  
  	var tempVaule = window.form1.templateName.options[index].text;
  	var str='';
  	str+='send Letter [';
   if(confirm('<fmt:message key="send letter confirm" />'+tempVaule+'<fmt:message key="send confirm2" />')){
   //alert(submitFlag);
   //showWait(true);
   form1.submit();
   //window.close();
   	  if(Validator.Validate(form1,2))
       {
    	   /** 
     		 * Colin add the following to inhance the token validation. 2008-7-15
     		 * modify start
     		 */
     		/**yuanjun,2010-6-28
     		var url="<%=basePath%>base/checkIdResult.jsp?objectName=CCPrivateAction&objectEvent=ValidateToken&token=<c:out value="${param.token}"/>&caseId=<c:out value="${param.caseId}"/>";
     		var xmlhttp = new ActiveXObject("Msxml2.XMLHTTP");
     		xmlhttp.Open("POST",url,false);
     		xmlhttp.send(null);
     		if(xmlhttp.status == 200){
     			var rs = xmlhttp.responseText;
     			var str = rs.replace(/(^\s+)|(\s+$)/g, "");
     			if(str != 1){
     				alert('<fmt:message key="case.err_repeat_request" />');
     				return false;
     			}
     		}else{
     			alert('errror code:'+xmlhttp.status + ',<fmt:message key="case.err_network" />');
     			return false;
     		}
     		*/
 /*    	
     	 var card = document.getElementsByName("cards");
     	 var sign = true;
     	 for(i=0;i<card.length;i++){
     	 	if(card[i].checked){
     	 		sign=false;
     	 		break;
     	 	}
     	 }
     	 if(sign){
     	 	alert(Message.getMessage("card.notnull"));
     	 	return false;
     	 } 
*/
     	  //modify end
           //window.name="popup";
           //form1.target = "popup";
           
           showWait(true);
           form1.submit();
           window.close();
       }
     }else{
     //alert(submitFlag);
     	parent.submitFlag=!submitFlag;  //When click 'cancel',set the submitFlag to false, if not, the subimit button cannot commit again-jayce 
     }
  }
  function showWait(show)
	{
		top.startWaitWindow();
		//var cmd='getNextTask';
		var cmd='close';
		var tabArray=new Array();
		//top.window.document.getElementById('mainFrm').contentWindow.document.getElementById('content').contentWindow.setPrivateAction(cmd,tabArray);
		top.setPrivateAction(cmd,tabArray);
	}	
</script>


<html>
<head>
<title><fmt:message key="lastsendletter_template" /></title>
</head>

<body>
<!-- 
<form name="form1" method="post"
	action="<%=basePath%>collection/cases/actions/ChannelApply.jsp?objectName=CCLetter&objectEvent=PreApply">
 -->
 <form name="form1" method="post" action="Letter.jsp?objectName=CCLetter&objectEvent=SendLetter">
 <input type="hidden"
	name="taskId" id="taskId" value="<c:out value="${param['taskId']}"/>">
<input type="hidden" name="caseId"
	value="<c:out value="${param['caseId']}"/>"> 
	<!--   ==============the tag, displaying the title of the table ===================== -->
	<!-- 
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder" align="center">
			<tr class="tableTitle1 " ><td colspan="6">
				<font color="red"><fmt:message key="lastsendletter_title" /></font>
			</td></tr>
	<tr class="tableContent">
			<td width="120">
				<div align="center"><fmt:message key="lastsendtime" /></div>
				</td>
			<td class="tableTitlegrey">
				<div align="center"><c:if test="${lastSendInfo != null}"><fmt:formatDate value="${lastSendInfo.lastTime}" pattern="yyyy-MM-dd HH:mm:ss" />&nbsp;</c:if></div>
			</td>
						<td width="120">
				<div align="center"><fmt:message key="lastsendletter_template" /></div>
				</td>
			<td class="tableTitlegrey">
				<div align="center"><c:if test="${lastSendInfo != null}"><c:out value="${lastSendInfo.lastTmp}"/>&nbsp;</c:if></div>
			</td>
						<td width="120">
				<div align="center"><fmt:message key="lastsend_User" /></div>
				</td>
			<td class="tableTitlegrey">
				<div align="center"><c:if test="${lastSendInfo != null}"><c:out value="${lastSendInfo.lastUser}"/>&nbsp;</c:if></div>
			</td>
	</tr>
	
</table>
 -->

<input type="hidden" name="caseId" value="<c:out value="${param['caseId']}"/>">
<table border="0"  class="dataTable table-striped table-hover table-border">
	<tr>
<%-- 		<td width="9"><img
			src="<%=basePath%>base/images/common/titlesingle01.gif" width="9"
			height="21"></td>
		<td valign="bottom"
			background="<%=basePath%>base/images/common/titlesinglebg.gif"><fmt:message
			key="lastsendletter_template" /></td>
		<td width="9"><img
			src="<%=basePath%>base/images/common/titlesingle02.gif" width="9"
			height="21"></td> --%>
			<fmt:message key="lastsendletter_template" />
	</tr>
</table>
<table border="1" width="100%" class="dataTable table-striped table-hover table-border">
	<tr class="tableContent">
		<td height="31" >
		<div align="center"><span><fmt:message key="contractNo" /></span></div>
		</td>
		<td height="31" colspan="3"><c:out value="${contractNbr}"/></td>
	</tr>
	<tr class="tableContent">
		<td height="31" width="20%">
		<div align="center"><span><fmt:message key="SelectTemplate" /></span></div>
		</td>
		<td height="31" colspan="3"><select id="templateName"
			name="templateName" style="width:200px" size="1"
			onChange="selectTemplate()">
			<c:forEach items="${templatelist}" var="template">
				<option value="<c:out value="${template.templateCde}"/>"
					selected><c:out value="${template.templateNme}" /></option>
			</c:forEach>

		</select></td>
		<!-- 
		<td height="31" >
		<div align="center"><span><fmt:message key="postmode" /></span></div>
		</td>
		<td height="31" colspan="3"><select id="postmode"
			name="postmode" style="width:160px" size="1">
			<c:forEach items="${postlist}" var="posttemplate">
				<option value='<c:out value="${posttemplate[0]}"/>' selected>
				<c:out value="${posttemplate[1]}" /></option>
			</c:forEach>
		</select></td>		
		 -->
	</tr>
	<tr class="tableContent">
		<td height="31" >
		<div align="center"><span><fmt:message key="custmaddr" /></span></div>
		</td>
		<td height="31" colspan="3">
			 <c:forEach items="${receiverList}" var="_receiver">
				<input type="radio" name="receiver" id="receiver" value="<c:out value ="${_receiver.roleCode}"/>,<c:out value ="${_receiver.roleDsc}"/>,<c:out value ="${_receiver.bpId}"/>,<c:out value ="${_receiver.bpName}"/>,<c:out value ="${_receiver.countryName}"/>,<c:out value ="${_receiver.provinceName}"/>,<c:out value ="${_receiver.cityName}"/>,<c:out value ="${_receiver.buildingName}"/>,<c:out value ="${_receiver.postalCde}"/>,<c:out value ="${_receiver.addressType}"/>" checked><c:out value ="${_receiver.roleDsc}"/>&nbsp;<c:out value ="${_receiver.bpName}"/>&nbsp;
				<%--<fmt:message key="addressType.${_receiver.addressType}" /> --%>
				&nbsp;<c:out value ="${_receiver.provinceName}"/>&nbsp;<c:out value ="${_receiver.cityName}"/><c:out value ="${_receiver.buildingName}"/>&nbsp;&nbsp;<fmt:message key="PostCode" />:<c:out value ="${_receiver.postalCde}"/>
			    <br/>
			</c:forEach>
		</td>
	</tr>
</table>
<!-- 
<c:set var="meta" value="${custMeta}" /> 
<c:set var="layouts" value="${meta.layouts}" />
<c:set var="layout" value="${layouts['letter.custInfo']}" />
<c:set var="record" value="${customer}" />
<%@include file="/base/std/channel_viewer.inc"%> 

<table border="0" align="right">
	<tr>
		<td></td>
		<td width="20%">		
			<input type="button" name="commit" class="button" value="<fmt:message key = "Submit"/>" onClick="submitTemplate()" />		
		</td>
		<td width="20%">
			<input type="button" name="cancel" class="button" 	value="<fmt:message key = "Cancel"/>" 
			onClick="window.top.returnValue = 'close';window.close();var tmp =parent.Ext.getCmp('infoWindow');tmp.close();" />
		</td>
	</tr>
</table>
-->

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
<script>
  jQuery(document).ready(function() {    
     var t = "<c:out value="${type}"/>";
     if(t=="saved"){
     	parent.closeDialog();
     }
  });
</script>
</body>
</html>