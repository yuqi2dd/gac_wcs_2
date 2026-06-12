<%@ page contentType="text/html;charset=GBK" %>
<%@ include file="/base/IncludeTop.jsp"%>

</head> 
<script language="vbscript">
Function str2asc(strstr) 
 str2asc = hex(asc(strstr)) 
End Function 
Function asc2str(ascasc) 
 asc2str = chr(ascasc) 
End Function
</script> 
<script>

function UrlEncode(str){ 
  var ret=""; 
  var strSpecial="!\"#$%&'()*+,/:;<=>?[]^`{|}~%"; 
  var tt= "";

  for(var i=0;i<str.length;i++){ 
   var chr = str.charAt(i); 
    var c=str2asc(chr); 
    tt += chr+":"+c+"n"; 
    if(parseInt("0x"+c) > 0x7f){ 
      ret+="%"+c.slice(0,2)+"%"+c.slice(-2); 
    }else{ 
      if(chr==" ") 
        ret+="+"; 
      else if(strSpecial.indexOf(chr)!=-1) 
        ret+="%"+c.toString(16); 
      else 
        ret+=chr; 
    } 
  } 
  return ret; 
} 
function UrlDecode(str){ 
  var ret=""; 
  for(var i=0;i<str.length;i++){ 
   var chr = str.charAt(i); 
    if(chr == "+"){ 
      ret+=" "; 
    }else if(chr=="%"){ 
     var asc = str.substring(i+1,i+3); 
     if(parseInt("0x"+asc)>0x7f){ 
      ret+=asc2str(parseInt("0x"+asc+str.substring(i+4,i+6))); 
      i+=5; 
     }else{ 
      ret+=asc2str(parseInt("0x"+asc)); 
      i+=2; 
     } 
    }else{ 
      ret+= chr; 
    } 
  } 
  return ret; 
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
	
function NextPage(totalpage,curpage){
    if(totalpage==0||curpage==-1||totalpage==curpage)
      {
        //alert("It is already the last page!");
        alert(Message.getMessage('LastPage'));
        return false;
      }
   return true;
}
function PreviousPage(totalpage,curpage){
   if(totalpage==0||curpage==-1||curpage==1)
     {
      //alert("It is already the first page!");
      alert(Message.getMessage('FirstPage'));
      return false;
      }
 
   return true;
}
function deleteRow(url){
  if(confirm(Message.getMessage('DeleteConfirm')))
     window.location.replace(url);
}
function GotoPage(totalpase,curpage){
   var cp=document.getElementById('moveToPage').value;
   var cmp=/^[-\+]?\d+(\.\d+)?$/;
   if(!cmp.test(cp))
   {
    alert(Message.getMessage("pageNumError")) ;
    return false;
    }
   if(totalpase<cp||cp<1)
      {
       alert(Message.getMessage("pageNumError")) ;
       return false;
      }
    else if(curpage==cp)
    {
      return false;
    }
    else
     return true;
}

function goPage(pageURL,taskId,otherParams)
{
   var str;
   var locationStr=pageURL;
   if(locationStr==null||locationStr.length==0)
    {   
         locationStr=str+taskId;
         window.parent.content.location=locationStr;
         return;   
    }
   //locationStr="/workbench/aps/FirstInput/FirstInput.jsp?objectName=ApsCase&objectEvent=FirstInputDetail";
   if(taskId!=null&&taskId.length>0)
      locationStr=locationStr+"&taskId="+taskId;
   if(otherParams!=null&&otherParams.length>0)
     locationStr=locationStr+"&"+otherParams;
    // alert(locationStr);
   if(locationStr==null||locationStr.length==0)
       locationStr=str+taskId;
     window.parent.content.location=locationStr;
}

function deleteconfirm(filePath){
  var url="/workbench/base/checkIdResult.jsp?";
  url=url+"objectName=GetDataLoadLog&objectEvent=DelFile&ID=";
  var fileName=filePath.substr(filePath.lastIndexOf("%5C")+3);
  //alert(url + filePath);
  if(confirm(Message.getMessage('DeleteConfirm')+":"+UrlDecode(fileName))){
  	showWait(true);
     //window.location.replace(url+filePath);
     var myAjax = new Ajax.Request(url + filePath, {method: 'post', onComplete: changeOk});
  }
}

function changeOk(t){
  var str = t.responseText.replace(/(^\s+)|(\s+$)/g, "");
  //alert(str);
  if(str=='N')
    {  
      alert("Fail to delete file");
    }
      window.location.replace('/workbench/base/general/logExport/dataLoadLogExport.jsp?objectName=GetDataLoadLog&objectEvent=View');
      window.close();
    showWait(false);
}

</script>
<BR>
<BODY>
<!-- <input type="hidden" name ="taskTypeId" value="<c:out value="${taskTypeId}"/>"> -->
<form name="form1" method="post">
<table border="0" width="80%" cellspacing="0" cellpadding="0" align="center">
	<tr>
	<td>
		<table width="100%" border="0" cellspacing="0" cellpadding="0">
  		  <tr>
       		<td width="9" align="left"><img src="/workbench/base/images/common/titlesingle01.gif" width="10" height="21"></td>
       		<td valign="bottom" background="/workbench/base/images/common/titlesinglebg.gif"><fmt:message key="dataLoadLogManage"/></td>
       		<td width="9" align="left"><img src="/workbench/base/images/common/titlesingle02.gif" width="9" height="21"></td>
   		  </tr>
		</table>
	</td>
	</tr>
	<!-- --------------------------------Display column's Name and Content--------------------------- -->

	<tr>
		<td colspan="2">
		<table width="100%" border="0" cellpadding="2" cellspacing="1"
			class="tableBoder">
			<thead>
				<tr class="tableTitle1 ">
						<td width="10%">
						<!-- we should have many of thease -->
						<div align="center"><fmt:message key="caseTypeId"></fmt:message></div>
						</td>
						<td width="10%">
						<div align="center"><fmt:message key="logType"/></div>
						</td>
						<td width="10%">
						<div align="center"><fmt:message key="fileName"/></div>
						</td>
						<td width="10%">
						<div align="center"><fmt:message key="fileSize"/></div>
						</td>
						<td width="10%">
						<div align="center"><fmt:message key="createDate"/></div>
						</td>
						<td width="10%">
						<div align="center"><fmt:message key="operation"/></div>
						</td>
				</tr>
			<thead>
			<tbody>
				<c:forEach var="_row" items="${thisObj.pager.pageData}">
					<tr	class="tableContent">
					<td>
						<div align="center"><fmt:message key="${_row.caseTypeId}"/></div>
					</td>
					<td>
						<div align="center"><fmt:message key="${_row.logType}"/></div>
					</td>
					<td>
						<div align="center"><c:out value="${_row.fileName}"/></div>
					</td>
					<td>
						<div align="center"><c:out value ="${_row.fileSize}"/></div>
					</td>
					<td>
						<div align="center"><fmt:formatDate value="${_row.createDate}" pattern="yyyy-MM-dd HH:mm:ss"/></div>
					</td>
					<td>
					<std:urlencode var="_pkValue" value="${_row.filePath}" />
					<div align="center"><c:if test="${'Y' == _row.dlAble}"><a href="/workbench/base/blank.jsp?objectName=GetDataLoadLog&objectEvent=DownLoad&filePath=<c:out value='${_pkValue}'/>" target="_blank"><fmt:message key="downLoad"/></a>|&nbsp;</c:if>
					<a href="#" onclick="deleteconfirm('<c:out value='${_pkValue}'/>')"><fmt:message key="delete"/></a>
					</div></td>
					</tr>
				</c:forEach>
			</tbody>
		</table>
		</td>
		<td width="11"
			background="/workbench/base/images/common/titledot01.gif"><img
			src="/workbench/base/images/common/titledot01.gif" width="11"
			height="4"></td>
	</tr>
	<tr>
		<td colspan="2">
		<table width="100%" border="0" cellspacing="0" cellpadding="0">
			<tr>
				<td width="14"
					background="/workbench/base/images/common/titledot04a.GIF"><img
					src="/workbench/base/images/common/titledot05a.GIF" width="14"
					height="52"></td>                                                        <!-- Amend wangxin-->
				<td align="right"
					background="/workbench/base/images/common/titledot04a.GIF"><%@ include
					file="/base/std/otherpager_bar.inc"%></td>                               <!-- Amend wangxin-->
				<td width="16" align="right"
					background="/workbench/base/images/common/titledot04a.GIF"><img
					src="/workbench/base/images/common/titledot03a.GIF" width="16"
					height="52"></td>                                                        <!-- Amend wangxin-->
			</tr>
		</table>
		</td>
		<td width="11"><img src="/workbench/base/images/common/titledot02.gif"
			width="11" height="51"></td>
	</tr>
	
	<tr>
		<td colspan="6">
		<input type="button" value="<fmt:message key='Reflesh'/>" class="button"
		onclick="window.location='/workbench/base/general/logExport/dataLoadLogExport.jsp?objectName=GetDataLoadLog&objectEvent=View'" /></td>
	</tr>
	
</table>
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
</body>