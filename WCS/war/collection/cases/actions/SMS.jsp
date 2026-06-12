<%@page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<title>Workbench Collection System Home</title>
	
	<!-- <title><fmt:message key="BandOwner" />-<fmt:message key="SMSTemplate" /></title> -->
	
	<script language="Javascript">
	$(document).ready(function() {
		$("#templateName").change(function(){
			var templateId = $("#templateName").val();
			var receiver = $("#receiver").val();
			$.ajax({
	             type: "POST",
	             url: "<%=basePath%>base/ajaxpage.jsp?objectName=CCSMS&objectEvent=ChangeUser&r="+Math.random(),
	             data: {contentTemplateId:templateId, receiver:receiver,caseId:'<c:out value="${param.caseId}"/>'},
	             dataType: "text",
	             success: function(data){
	            	$("#smsContent").val($.trim(data));
	             }
	        });
		});
		$("#receiver").change(function(){
			var templateId = $("#templateName").val();
			var receiver = $("#receiver").val();
			$.ajax({
	             type: "POST",
	             url: "<%=basePath%>base/ajaxpage.jsp?objectName=CCSMS&objectEvent=ChangeUser&r="+Math.random(),
	             data: {contentTemplateId:templateId, receiver:receiver,caseId:'<c:out value="${param.caseId}"/>'},
	             dataType: "text",
	             success: function(data){
	            	$("#smsContent").val($.trim(data));
	             }
	        });
		});
 	});
	function getReturnData(rDiag){
		var memo=$("#smsContent").val();
		var msgReceiverNum=$("#msgReceiverNum").val();//自定义的手机号
		var msgReceiver=$('input:radio[name=msgReceiver]:checked').val();//单选的值
		
	    if (memo.length==0){
	      	alert('<fmt:message key="AddSMSContent"/>');
	    	return false;
	    } 
	    if (memo.replace(/[^\x00-\xff]/g, '__').length>1000){
	      	alert('<fmt:message key="SMSContentLimit"/>');
	    	return false;
	    }
	    
	    if(msgReceiver == '1' && msgReceiverNum == ''){
	    	alert('手机号码不能为空！');
	    	$("#msgReceiverNum").focus();
	    	return false;
	    }
	    
	    if(msgReceiver == '1' && false == checkMobile(msgReceiverNum)){
    		alert('<fmt:message key="PhoneNumError"/>');
    		$("#msgReceiverNum").focus();
	    	return false;
	    }
	    
		form1.submit();
		alert("短信发送成功！");
		rDiag.type="SUBMIT";
	}
	
	function checkMobile(str) {
	    var re = /^1\d{10}$/;
	    if (re.test(str)) {
	        return true;
	    } else {
	        return false;
	    }
	}
     var curTag='<c:out value="${param['tag']}"/>';
         var tempDoc=new Array();  
     var tempIds=new Array(); 
     var indexs=new Array();
     var currentIndex=0;
     var selected=-1;
     var smsServiceAvailable=true;
     
     function submitTemplate()
     {
     	var submitFlag=parent.submitFlag;
        var index = window.form1.templateName.selectedIndex;  
     	var tempVaule = window.form1.templateName.options[index].text;
     if(confirm('<fmt:message key="send sms confirm" />'+tempVaule+'<fmt:message key="send confirm2" />')){
     	
    	 form1.submit();
         if(!smsServiceAvailable){
     		alert('<fmt:message key="SMSServiceNotAvailable" />');
     		return false;
     	}
     	
         if(Validator.Validate(form1,2))
         {
        	 /** 
      		 * Colin add the following to inhance the token validation. 2008-7-15
      		 * modify start
      		 */ 
      		 /*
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
      		}*/
      	//modify end
             window.name = "popup";
             form1.target = "popup";
             showWait(true);
             document.getElementById("smsContentCopy").value = window.form1.smsContent.value;
             form1.submit();
         }
     }else{
     	parent.submitFlag=!submitFlag;  //When click 'cancel',set the submitFlag to false, if not, the subimit button cannot commit again-jayce 
     }
     
     	
}  //end function submitTemplate
     function isExist(index){
        for(var i=0;i<indexs.length;i++)
        {
          if(indexs[i]==index)
             return i;
        }
        return -1;
     }
     function isNeedRefresh(){
	  /**
       M:MainPage
       CU:Customer
       CI:CaseInfo
       AI:AcountInfo
       H:History
       CF:CaseField
       MH:ModifyHistory
     **/

	   if(curTag=='CI'||curTag=='CU'||curTag=='AI'||curTag=='MH'||curTag=='CF'){
	     return 'close';
	     }
	    else
	     return 'refresh';
	}
    
    
     function initTempDoc(){
     <c:set var="i" value="0"/>
              <c:forEach  items = "${templatelist}" var = "template">
                 tempIds[<c:out value="${i}"/>]='<c:out value ="${template.contentTemplateId}"/>';
                 <c:set var="i" value="${i+1}"/>
               </c:forEach>
     }
       initTempDoc();   
       
	function showWait(show)
	{
		top.startWaitWindow();
		//var cmd='getNextTask';
		var cmd='close';
		var tabArray=new Array();
		//top.window.document.getElementById('mainFrm').contentWindow.document.getElementById('content').contentWindow.setPrivateAction(cmd,tabArray);
		top.setPrivateAction(cmd,tabArray);
	}	
	function checkRadio(flag){
		$("#msgReceiver"+flag).attr("checked","checked");
	}
</script>

</head>
<body >
<!-- <div class="page-content" style="padding:0px;"> -->
<form name="form1" method="post"
	action="SMS.jsp?objectName=CCSMS&objectEvent=SendSMS">
<input type="hidden" name="taskId" id="taskId"
	value="<c:out value="${param['taskId']}"/>"> <input type="hidden"
	name="caseId" value="<c:out value="${param['caseId']}"/>">
<table class="dataTable table-striped table-hover table-border">
	<tr>
		<%-- <td width="9"><img
			src="<%=basePath%>base/images/common/titlesingle01.gif" width="9"
			height="21"></td>
		<td valign="bottom"
			background="<%=basePath%>base/images/common/titlesinglebg.gif"><fmt:message
			key="SMSTemplate" /></td>
		<td width="9"><img
			src="<%=basePath%>base/images/common/titlesingle02.gif" width="9"
			height="21"></td> --%>
			<fmt:message
			key="SMSTemplate" />
	</tr>
</table>
<c:choose>
	<c:when test="${noTemplate=='Y'}" >
		<table border="0" width="100%" cellpadding="2" cellspacing="1" 	class="tableBoder" align="center">
			<tr class="tableContent"><td height=50 align="center"><font color="red"><fmt:message key="noTemplate" /></font></td></tr>
		</table>
	</c:when>
	<c:when test="${empty receiverList }" >
		<table border="0" width="100%" cellpadding="2" cellspacing="1" 	class="tableBoder" align="center">
			<tr class="tableContent"><td height=50 align="center"><font color="red"><fmt:message key="noPhoneNbr" /></font></td></tr>
		</table>
	</c:when>
	<c:otherwise>
<table border="0" width="100%" 
	class="dataTable table-striped table-hover table-border">

	<!-- define a select to display SMS template name -->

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
		<td height="31" colspan="3">
		<select id="templateName"
			name="templateName" style="width:250px" size="1">
			<c:forEach items="${templatelist}" var="template">
				<option value="<c:out value ="${template.contentTemplateId}"/>"
					<c:if test = "${empty defaultdoc}">  <c:set var = "defaultdoc" value = "1"/>    selected</c:if>>
				<c:out value="${template.contentTemplateName}" /></option>
			</c:forEach>
		</select>
		</td>
	</tr>
	<tr class="tableContent">
		<td height="31">
		<div align="center"><span><fmt:message key="SelectCellPhoneNbr" /></span></div>
		</td>
		<td height="31" colspan="3">
		<input type="radio" name="msgReceiver" id="msgReceiver0" value="0" checked="checked"/>
		
		<select id="receiver" name="receiver" style="width:250px" size="1" onclick="checkRadio('0');">
			<c:forEach items="${receiverList}" var="_receiver">
				<option value="<c:out value ="${_receiver.roleCode}"/>,<c:out value ="${_receiver.roleDsc}"/>,<c:out value ="${_receiver.bpId}"/>,<c:out value ="${_receiver.bpName}"/>,<c:out value ="${_receiver.phoneNbr}"/>">
				(<c:out value="${_receiver.roleDsc}" /> <c:out value="${_receiver.bpName}" />)<c:out value="${_receiver.phoneNbr}" /></option>
			</c:forEach>
		</select>
		
		<input type="radio" name="msgReceiver" id="msgReceiver1" value="1"/>
		<input type="text" name="msgReceiverNum" id="msgReceiverNum" onclick="checkRadio('1')"/>
		
		</td>
	</tr>
</table>

<table border="0" width="100%" cellpadding="2" cellspacing="1" class="dataTable table-striped table-hover table-border" align="center">
	<!-- the selected template content displays here  -->
	<tr class="tableContent">
	   <td height="74" width="20%">                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         
		   <div align="center"><span class="style2"><fmt:message key="ContentItem" /></span></div>
	   </td>
	   <td height="74" colspan="3">
		   <textarea id="smsContent" name="smsContent" cols="60" rows="8" ><c:out value="${content}" /></textarea>
	  	   <input type="hidden" id="smsContentCopy" name="smsContentCopy" value=""/>
	   </td>
	</tr>
</table>
<!---------- change by jayce - end ---------->
</c:otherwise>
</c:choose>


<!-- 
<table width="100%" border="0" align="right">
	<tr>
		<td></td>
		<td width="20%"><input type="button" name="commit" class="button"
			value="<fmt:message key = "Submit"/>" onClick="submitTemplate()" /></td>

		<td width="20%"><input type="button" name="cancel" class="button"
			value="<fmt:message key = "Cancel"/>"
			onClick="window.top.returnValue = 'close';window.close();var tmp =parent.Ext.getCmp('infoWindow');tmp.close();" /></td>
	</tr>
</table>
 -->
</form>
<div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%"> 
<table width="100%" height="100%"> 
 <tr align="center" valign="middle"> 
   <td> 
     <table width="300" height="400" bgcolor="#ffff80" style="FILTER: Alpha(Opacity=75);width: 169px; height: 62px"> 
       <tr align="center" valign="middle"> 
         <td>6<fmt:message key="PleaseWaiting"/></td> 
       </tr> 
     </table> 
    </td> 
 </tr> 
</table> 
</div> 
<!-- </div>  -->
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


