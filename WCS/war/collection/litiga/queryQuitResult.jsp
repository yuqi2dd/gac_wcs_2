<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key='LitigaCaseQuit'/>";
 	
 	var selectValue;
function selectAllCheckBox(obj){
   
     if(obj.checked){
          selectValue=obj.value;
          var checkboxObjs=document.getElementsByName("_check_box_");
	     for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=true;
	        // form1.sendData.value=form1.sendData.value+obj.id+":"+obj.value;      
	    }
     }
}
function deSelectAllCheckBox(){
	selectValue=null;
       var checkboxObjs=document.getElementsByName("_check_box_");
	   for(var i=0;i<checkboxObjs.length;i++){
	         checkboxObjs[i].checked=false;
	    }
}
function quitMit(buttonObj){
    
    setData();
    var sendDataValue=form1.sendData.value;
    //var reasonId=form1.reasonId.value;
    if(selectValue!='_page' && selectValue!='_all'&&(sendDataValue==null||sendDataValue==''))
           return ;
    showWait(true);
    buttonObj.disabled=true;
   

    var url=formURLForExport("txt");
 	var windowFeatures = "resizable=yes,width=450px,height=90px,toolbar=no,directies=no,location=no,menubar=no";
    
      //url=url+"&reasonId="+reasonId;
      if(sendDataValue!=null&&sendDataValue!=''&&selectValue!='_all'){
           url=url+"&sendData="+sendDataValue;
        }
      if(selectValue!=null){
         url=url+"&selectAll="+selectValue;
      }
   
	 //var myAjax = new Ajax.Request(url, {method: 'post', onComplete: showSuccess});	
	 
	 form1.action=url;
	 form1.submit(); 
    
}

function showSuccess(){
  //alert(Message.getMessage("OperationSuccess")) ;
  document.getElementById("addTag").disabled=false;
  deSelectAllCheckBox();
  showWait(false);
}

function formURLForExport(ExportType){
		 var url="<%=basePath%>collection/litiga/litigaCaseQuitQuery.jsp?objectName=LitigaCaseQuit&objectEvent=LitigaCaseQuit";
		 url = url+"&queryType=LitigaCase&searchFunction=batchTransmit";
		 return url;
}

function setData(){
	
	   var checkboxObjs=document.getElementsByName("_check_box_");
	   
	   for(var i=0;i<checkboxObjs.length;i++){
	      var obj=checkboxObjs[i];
	      if(obj.checked)
	         form1.sendData.value=form1.sendData.value+obj.value+";";      
	   }
}

function showWait(show)
{
		if(show)
		{
			document.getElementById("wait").style.visibility ="visible";
			document.getElementById("wait").style.cursor = "wait";
		}
		else
		{
			document.getElementById("wait").style.visibility = "hidden";
		}
}	
 	
</script>
<form name="form1" id="form1" method="post">
 <table width="100%">
   	   <tr>
   	    <td><input type="radio" class="noBorder" name="selectAll" value="_page" onclick="selectAllCheckBox(this)"/><fmt:message key='selectAllInpage'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_all" onclick="selectAllCheckBox(this)"/><fmt:message key='SelectAll'/>
   	   <input type="radio" class="noBorder" name="selectAll" value="_cancel" onclick="deSelectAllCheckBox(this)"/><fmt:message key='Cancel'/><fmt:message key='SelectAll'/></td>
   	    <input type="hidden" name="sendData" value="">
   	    <td align="right">
   	    &nbsp;&nbsp;
   	    <input type="button" id="addTag" value="<fmt:message key='LitigaCaseQuit'/>" class="Button" onclick="quitMit(this)"/>
   	    </td>
   	   </tr>
</table>
</form>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <th style="width: 120px"><fmt:message key="selectOp"/></th>
	    <c:set var="_fields" value="${resultFields}" />
   	    <c:set var="agentIndex" value="" />
	    <c:forEach var="_hdr" items="${_fields}" varStatus="rowLine"  begin="2">
	    	<c:choose>
	    		<c:when test="${_hdr=='LitigaCase.agentCode'}">
	    			<c:set var="agentIndex" value="${rowLine.index }"/>
 				    <th style="width: 325px;"><fmt:message key="Agent"/></th>
    			</c:when>
    			<c:otherwise>
    				<th style="width: 325px;"><fmt:message key="${_hdr}"/></th>
   				</c:otherwise>
 			</c:choose>
		</c:forEach>  
		</tr>
	</thead>
	<tbody>
    <c:set var="url" value="../userview/user-view.re?uid="/>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<td>
		     <input type="checkBox" name="_check_box_" 
			id="<c:out value='${_row[0]}'/>" value="<c:out value='${_row[0]}'/>" 
			class="noBorder" />
		     </td>
		<c:forEach var="_hdr" items="${_row}" varStatus="rowLine" begin="2">		
	 	<c:if test="${rowLine.index>=0}">
		  <td >
		   <div title="<c:out value="${_hdr}"/>" 
								<c:if test="${rowLine.index==9}"> 
									style="white-space:nowrap;width:60px;overflow:hidden;text-overflow:ellipsis;"
								</c:if>>
								<c:choose>
							   		<c:when test="${rowLine.index==agentIndex}"><c:out value="${agentMap[_hdr]}"/></c:when>
							   		<c:otherwise><c:out value="${_hdr}"/></c:otherwise>
						   		</c:choose>
			  			</div>
		  </td>
		  </c:if>
		</c:forEach>
		</tr>
	</c:forEach>
	
</tbody>
</table>
</br>
<a class="btn blue" href="<%=basePath %>collection/litiga/litigaCaseQuitQuery.jsp?objectName=LitigaCaseQuit&objectEvent=View&queryType=LitigaCase"><span class="fa-plus"></span><fmt:message key="returnBackCaseQuery"/></a>
</br>
<%@ include file="/basepage/module/datalist_footer.jsp" %>

<script language = "javascript"> 
function del(){
if (!confirm("Are you sure delete?")) {
            window.event.returnValue = false;
        }
  
}
</script>
<div id="wait" style="visibility:hidden;z-index:9;left:0px;width:100%;cursor:wait;position:absolute;top:0px;height:100%"> 
<table width="100%" height="100%"> 
 <tr align="center" valign="middle"> 
   <td> 
     <table width="169" height="62" bgcolor="#ffff80" style="FILTER: Alpha(Opacity=75);width: 169px; height: 62px"> 
       <tr align="center" valign="middle"> 
         <td><fmt:message key="PleaseWaiting"/></td> 
       </tr> 
     </table> 
    </td> 
 </tr> 
</table> 
</div> 

