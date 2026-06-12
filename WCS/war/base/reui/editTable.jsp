<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ page contentType="text/html;charset=GBK" %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script language="javascript">
var TABLE_NAME = "<fmt:message key='EditDecisionTable'/>- <c:out value="${tableNote}" />";
var pasteSeq;
var pasteKey;
var copyKey;
function view(){
	scrolltop=document.body.scrollTop;
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=ViewTable&scrolltop="+scrolltop+"#panel";
	form1.submit();   
}
function add(){
	scrolltop=document.body.scrollHeight;
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=AddRow#panel";
	var rs = validFormElements();
	if(rs == 0) {
		return false;
	}
	form1.submit();   
}
function editView(key){
	scrolltop=document.body.scrollTop;
	clientx=window.event.clientX;
	clienty=window.event.clientY;
	divY=clienty+scrolltop+25;
	var destination = "ROW" + key;
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=EditRowView&rowKey="+key+"&clientX="+clientx+"&divY="+divY+"#"+destination;
	form1.submit();   
}
function edit(key){
	scrolltop=document.body.scrollTop;
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=EditRow&rowKey="+key+"&scrolltop="+scrolltop+"#panel";
	var rs = validFormElements();
	if(rs == 0) {
		return false;
	}
	form1.submit();   
}
function remove(key){
	scrolltop=document.body.scrollTop;
	if(!confirm('<fmt:message key='delete'/>?')) return;
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=RemoveRow&rowKey="+key+"&scrolltop="+scrolltop+"#panel";
	form1.submit();   
}
function moveTo(key){
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=MoveTo&rowKey="+key+"#panel";
	var rs = validFormElements();
	if(rs == 0) {
		return false;
	}
	form1.submit();   
}
function up(key){
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=RowUp&rowKey="+key+"#panel";
	var rs = validFormElements();
	if(rs == 0) {
		return false;
	}
	form1.submit();   
}
function down(key){
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=RowDown&rowKey="+key+"#panel";
	var rs = validFormElements();
	if(rs == 0) {
		return false;
	}
	form1.submit();   
}
function rtn(){
	document.form1.action="./editRule.jsp?objectName=RuleSetEdit&objectEvent=ViewRuleDetail";
	form1.submit();   
}
function local(){
	window.location="#panel";
}
function modifyTableName(){
	var str = document.form1.tableNote.value;
	if(str == null || str == '')
		alert('<fmt:message key='EnterTableName'/>!');
	else
	{
		document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=ModifyTableName";
		form1.submit();  
	}
}

function validFormElements(){
	//alert("in");
	var errorMsg = "";
	var divf = document.getElementById("floater");
	var tdList = divf.getElementsByTagName("td");
	//alert(inputList.length);
	var condition;
	for(objIndex = 0;objIndex<tdList.length;objIndex++){
		//if(objIndex == 0)
		var tde = tdList[objIndex];
		var seList = tde.getElementsByTagName("select");
		if(seList.length == 1){
			var se = seList[0];
			if("undifined" != typeof(se)){
				var seValue;
				seValue = se.value;
				if(seValue != "Others"){
				    //alert(se.selectedIndex);
					var inputList = tde.getElementsByTagName("input");
					for(inputIndex = 0; inputIndex<inputList.length;inputIndex++){
						var element = inputList[inputIndex];
						if("text" == element.type && "date" == element.dataType && chkdate(element.value) == 0){
								element.style.color ="red";
								errorMsg += "类型：" + element.dataType + "  值:" + element.value +"不合法!! \r\n"
						}
						
						if(element.type=="text"){ 							
						   var pattern=/.*Number.*/;
						   if(pattern.test(element.dataType)){
						     if(!checkNumber(element.value)){
						       element.style.color ="red";
							   errorMsg +=element.dataType + "  值:" + element.value +"不合法!! \r\n"
						    }
						   }						  
						}
					}
				}
			}
		}
	}
	if(errorMsg.length!=0){
		  alert(errorMsg);
		  return 0;
	  }
	  return 1;
	//alert(inputList.length);
}
//校验表单数字输入
function checkNumber(str){
   var reg=/^\d+[\.\d]?\d{0,2}$/;
   
   if(reg.test(str)){
      return true;
   }
   return false;
}
//函数名：chkdate
//功能介绍：检查是否为日期
//参数说明：要检查的字符串
//返回值：0：不是日期  1：是日期
function chkdate(datestr)
{
 var lthdatestr
 if (datestr != "")
  lthdatestr= datestr.length ;
 else
  lthdatestr=0;
  
 var tmpy="";
 var tmpm="";
 var tmpd="";
 //var datestr;
 var status;
 status=0;
 if ( lthdatestr== 0)
  return 0

 for (i=0;i<lthdatestr;i++)
 { if (datestr.charAt(i)== '-')
  {
   status++;
  }
  if (status>2)
  {
   //alert("Invalid format of date!");
   return 0;
  }
  if ((status==0) && (datestr.charAt(i)!='-'))
  {
   tmpy=tmpy+datestr.charAt(i)
  }
  if ((status==1) && (datestr.charAt(i)!='-'))
  {
   tmpm=tmpm+datestr.charAt(i)
  }
  if ((status==2) && (datestr.charAt(i)!='-'))
  {
   tmpd=tmpd+datestr.charAt(i)
  }
 }
 year=new String (tmpy);
 month=new String (tmpm);
 day=new String (tmpd)
 //tempdate= new String (year+month+day);
 //alert(tempdate);
 if ((tmpy.length!=4) || (tmpm.length>2) || (tmpd.length>2))
 {
  //alert("Invalid format of date!");
  return 0;
 }
 if (!((1<=month) && (12>=month) && (31>=day) && (1<=day)) )
 {
  //alert ("Invalid month or day!");
  return 0;
 }
 if (!((year % 4)==0 && year % 100 != 0 || year % 400 == 0) && (month==2) && (day==29))
 {
  //alert ("This is not a leap year!");
  return 0;
 }
 if ((month<=7) && ((month % 2)==0) && (day>=31))
 {
  //alert ("This month is a small month!");
  return 0;
 
 }
 if ((month>=8) && ((month % 2)==1) && (day>=31))
 {
  //alert ("This month is a small month!");
  return 0;
 }
 if ((month==2) && (day==30))
 {
  //alert("The Febryary never has this day!");
  return 0;
 }
 
 return 1;
}

var   MzElement={};   
MzElement.body=function() 
{ 
    var   W,   H,   SL,   ST; 
    var   w=window,   d=document,   dd=d.documentElement; 

    if(w.innerWidth)   W=w.innerWidth; 
    else   if(dd&&dd.clientWidth)   W=dd.clientWidth; 
    else   if(d.body)   W=d.body.clientWidth; 

    if(w.innerHeight)   H=w.innerHeight; 
    else   if(dd&&dd.clientHeight)   H=dd.clientHeight;   
    else   if(d.body)   H=d.body.clientHeight; 

    if(w.pageXOffset)   SL=w.pageXOffset; 
    else   if(dd&&dd.scrollLeft)   SL=dd.scrollLeft; 
    else   if(d.body)   SL=d.body.scrollLeft; 

    if(w.pageYOffset)   ST=w.pageYOffset; 
    else   if(dd&&dd.scrollTop)   ST=dd.scrollTop; 
    else   if(d.body)   ST=d.body.scrollTop; 

    return   { "scrollTop":ST, "scrollLeft":SL, "clientWidth":W, "clientHeight":H}; 
} 

function copyRow(key){
	copyKey=key;
}
function recoverRow(key){
	scrolltop=document.body.scrollTop;
	clientx=window.event.clientX;
	clienty=window.event.clientY;
	divY=clienty+scrolltop;
	var destination = "ROW" + key;
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=RecoverRow&rowKey="+key+"&clientX="+clientx+"&divY="+divY+"#"+destination;
	form1.submit();   
}
function pasteRow(seq,key){
	oldRowKey=document.getElementById("copyRowKey").value;
	scrolltop=document.body.scrollTop;
	pasteKey=key;
	pasteSeq=seq;
	if(copyKey==null&&oldRowKey==""){
		alert("<fmt:message key='choosecopy'/>");
		return false;
	}
	if(copyKey!=null){
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=CopyRow&copyKey="+copyKey+"&pasteKey="+pasteKey+
	"&pasteSeq="+pasteSeq+"&scrolltop="+scrolltop+"#panel";
	form1.submit();
	}
	if(copyKey==null&&oldRowKey!=""){
	document.form1.action="./editTable.jsp?objectName=RuleSetEdit&objectEvent=CopyRow&copyKey="+oldRowKey+"&pasteKey="+pasteKey+
	"&pasteSeq="+pasteSeq+"&scrolltop="+scrolltop+"#panel";
	form1.submit(); 
	}
}
</script>
<link href="../css/styles/style.css" rel="stylesheet" type="text/css"> 
<link href="../css/workbench.css" rel="stylesheet" type="text/css" />

<STYLE type=text/css>
#floater {
 LEFT: 400px;  
 TOP: <c:if test="${scrolltop!=null}"><c:out value="${scrolltop}"/>px</c:if>
 	  <c:if test="${scrolltop==null}">120px</c:if>; 
 VISIBILITY: visible; WIDTH: 160px; Z-INDEX: 10
}
</STYLE>
<SCRIPT language=JavaScript>                              
self.onError=null;                              
currentX = currentY = 0;                               
whichIt = null;                                         
lastScrollX = 0; lastScrollY = 0;                              
NS = (document.layers) ? 1 : 0;                             
IE = (document.all) ? 1: 0;                              
<!-- STALKER CODE -->                              
function heartBeat() {                              
if(IE) { diffY = document.body.scrollTop; diffX = document.body.scrollLeft; }                             if(NS) { diffY = self.pageYOffset; diffX = self.pageXOffset; }           
if(diffY != lastScrollY) {            
percent = .1 * (diffY - lastScrollY);    
if(percent > 0) percent = Math.ceil(percent); 
else percent = Math.floor(percent);  
if(IE) document.all.floater.style.pixelTop += percent;  
if(NS) document.floater.top += percent;                 
lastScrollY = lastScrollY + percent;      
}                       
if(diffX != lastScrollX) {       
percent = .1 * (diffX - lastScrollX);     
if(percent > 0) percent = Math.ceil(percent);       
else percent = Math.floor(percent);                   
if(IE) document.all.floater.style.pixelLeft += percent;        
if(NS) document.floater.left += percent;       
lastScrollX = lastScrollX + percent;                     
}                           
}                         
<!-- /STALKER CODE -->              
<!-- DRAG DROP CODE -->              
function checkFocus(x,y) {         
stalkerx = document.floater.pageX;     
stalkery = document.floater.pageY;                        
stalkerwidth = document.floater.clip.width;              
stalkerheight = document.floater.clip.height;                         
if( (x > stalkerx && x < (stalkerx+stalkerwidth)) && (y > stalkery && y < (stalkery+stalkerheight))) return true;                      
else return false;        
}                     
function grabIt(e) {        
if(IE) {                            
whichIt = event.srcElement;
while (whichIt.id.indexOf("floater") == -1) {    
whichIt = whichIt.parentElement;                           
if (whichIt == null) { return true; }         
 }                            
whichIt.style.pixelLeft = whichIt.offsetLeft;                              
whichIt.style.pixelTop = whichIt.offsetTop;                          
currentX = (event.clientX + document.body.scrollLeft);                       
currentY = (event.clientY + document.body.scrollTop);                        
} else {                             
window.captureEvents(Event.MOUSEMOVE);    
if(checkFocus (e.pageX,e.pageY)) {                            
whichIt = document.floater;                              
stalkerTouchedX = e.pageX-document.floater.pageX;      
StalkerTouchedY = e.pageY-document.floater.pageY;          
}                              
}                            
return true;                        
}                            
function moveIt(e) {               
if (whichIt == null) { return false; }       
if(IE) {                             
newX = (event.clientX + document.body.scrollLeft);                           
newY = (event.clientY + document.body.scrollTop);                
distanceX = (newX - currentX);    distanceY = (newY - currentY);   
currentX = newX;    currentY = newY;                       
whichIt.style.pixelLeft += distanceX;                          
whichIt.style.pixelTop += distanceY;                      
if(whichIt.style.pixelTop < document.body.scrollTop) whichIt.style.pixelTop = document.body.scrollTop;    if(whichIt.style.pixelLeft < document.body.scrollLeft) whichIt.style.pixelLeft = document.body.scrollLeft; if(whichIt.style.pixelLeft > document.body.offsetWidth - document.body.scrollLeft - whichIt.style.pixelWidth - 20) whichIt.style.pixelLeft = document.body.offsetWidth - whichIt.style.pixelWidth - 20;
if(whichIt.style.pixelTop > document.body.offsetHeight + document.body.scrollTop - whichIt.style.pixelHeight - 5) whichIt.style.pixelTop = document.body.offsetHeight + document.body.scrollTop - whichIt.style.pixelHeight - 5;  
event.returnValue = false;  
} else {   
whichIt.moveTo(e.pageX-StalkerTouchedX,e.pageY-StalkerTouchedY); 
if(whichIt.left < 0+self.pageXOffset) whichIt.left = 0+self.pageXOffset; 
if(whichIt.top < 0+self.pageYOffset) whichIt.top = 0+self.pageYOffset;  
if( (whichIt.left + whichIt.clip.width) >= (window.innerWidth+self.pageXOffset-17)) whichIt.left = ((window.innerWidth+self.pageXOffset)-whichIt.clip.width)-17; 
if( (whichIt.top + whichIt.clip.height) >= (window.innerHeight+self.pageYOffset-17)) whichIt.top = ((window.innerHeight+self.pageYOffset)-whichIt.clip.height)-17; 
return false;} 
return false;  
}   
function dropIt() {     
whichIt = null;     
if(NS) window.releaseEvents (Event.MOUSEMOVE);  
return true;             
 }                     
<!-- DRAG DROP CODE -->  
if(NS) {    
window.captureEvents(Event.MOUSEUP|Event.MOUSEDOWN);
window.onmousedown = grabIt;
window.onmousemove = moveIt; 
window.onmouseup = dropIt; 
}              
if(IE) {                     
document.onmousedown = grabIt;    
document.onmousemove = moveIt;   
document.onmouseup = dropIt;          
 }                         
</SCRIPT>

<form name="form1" method="post" action="">
<input type="hidden" name="copyRowKey" id="copyRowKey" value="<c:out value='${copyRowKey}'/>"/>
  <BR>
  <table class="dataTable table-striped table-hover table-border">
    <tr class="tableTitle1">
      <th colspan="<c:out value="${colSize+1}" />" scope="col" ><div align="left"> &nbsp;(<fmt:message key='ruleeditcolors'/>)</div></th>
    </tr>
    <tr>
      <td width="5%" style="background-color: #D8DFE8"><div align="center"></div></td>
	  <c:forEach items="${condDefs}" var="item" >
	  	<td style="background-color: #E9E0A8"><div align="center" ><fmt:message key="${item.attribute.note}" /></div></td>
	  </c:forEach>
	  <c:forEach items="${results}" var="item" >
	    <td style="background-color: #E3D36D"><div align="center" ><fmt:message key="${item.note}" /></div></td>
	  </c:forEach>	 
	   <td style="background-color: #E3D36D"><div align="center" ></div></td>
	  <!-- TD width="15%"><div align="center">操作</div></TD -->
    </tr>
    <c:forEach items="${rows}" var="rows" >
    
    
    <tr <c:if test="${rows.row.statusCode!='delete'}">ONDBLCLICK="editView('<c:out value="${rows.row.key}" />')" </c:if>
    ><a name="ROW<c:out value="${rows.row.key}" />"></a>
      <td
      	<c:choose>
			<c:when test="${editRow != null && editRow.row.key == rows.row.key}">
				bgcolor='#FF0000'
			</c:when>
			<c:otherwise>
				class="tableContentlist1"
			</c:otherwise>
		</c:choose>
      width="5%"><div align="center"><c:out value="${rows.row.seq}" /></div></td>
	  <c:forEach items="${rows.conditionList}" var="condition" >
	  	<td style="<c:if test="${rows.row.statusCode==null}">background-color: #E9E0A8</c:if>
	  	<c:if test="${rows.row.statusCode=='modify'}">background-color: red</c:if>
	  	<c:if test="${rows.row.statusCode=='create'}">background-color: #a0ca4e</c:if>
	  	<c:if test="${rows.row.statusCode=='newAndUpdate'}">background-color: yellow</c:if>
	  	<c:if test="${rows.row.statusCode=='delete'}">background-color: lightgrey</c:if>
	  	<c:if test="${condition.invalidVal}">background-color: #FF6600</c:if>" <c:if test="${not empty condition.title}">title="<c:out value="${condition.title}" escapeXml="false"/>"</c:if>><div align="center" >
	  		<c:out value="${condition.value}" escapeXml="false"/>
	  		</div></td>
	  </c:forEach>
	  <c:forEach items="${rows.resultList}" var="result" >
	    <td style="<c:if test="${rows.row.statusCode==null}">background-color: #E3D36D</c:if>
	  	<c:if test="${rows.row.statusCode=='modify'}">background-color: red</c:if>
	  	<c:if test="${rows.row.statusCode=='create'}">background-color: #a0ca4e</c:if>
	  	<c:if test="${rows.row.statusCode=='newAndUpdate'}">background-color: yellow</c:if>
	  	<c:if test="${rows.row.statusCode=='delete'}">background-color: lightgrey</c:if>
	    <c:if test="${result.invalidVal}">background-color: #FF6600</c:if>" <c:if test="${not empty result.title}">title="<c:out value="${result.title}" escapeXml="false"/>"</c:if>><div align="center" >
	    	<c:out value="${result.value}" escapeXml="false"/>
	    </div></td>
	  </c:forEach>
	  
	  <td style="background-color: #E3D36D">
	  <div align="center" >
	  <c:if test="${rows.row.statusCode!='delete'}">
	  <input type="button" class="button" value="<fmt:message key='copy'/>" onclick="javascript:copyRow('<c:out value="${rows.row.key}" />')"/>
	  <input type="button" class="button" value="<fmt:message key='paste'/>" onclick="javascript:pasteRow('<c:out value="${rows.row.seq}" />','<c:out value="${rows.row.key}" />')"/>
	  </c:if>
	  <c:if test="${rows.row.statusCode=='delete'}">
	  <input type="button" class="button" value="<fmt:message key='recover'/>" onclick="javascript:recoverRow('<c:out value="${rows.row.key}" />')"/>
	  </c:if>
	    </div></td>
	    
	  <!-- td>
		  <div align="center"><a href="javascript:remove('<c:out value="${rows.row.key}" />')">删除</a> | <a href="javascript:up('<c:out value="${rows.row.key}" />')">上移</a> | <a href="javascript:down('<c:out value="${rows.row.key}" />')">下移</a></div>
	  </td -->
    </tr>
    </c:forEach>
    
  </table>
   <table class="dataTable table-striped table-hover table-border">
    <tr>
      <td><div align="right">
        <!--input name="ruleKey" type="hidden" value="<c:out value="${ruleKey}" />"-->
        <input name="tableName" type="hidden" value="<c:out value="${tableName}" />">
    	<fmt:message key='TableName'/>: 
		<input type="text" name="tableNote"> 
	    <input name="Submit" type="button" class="button" value="<fmt:message key='ModifyTableName'/>" onClick="modifyTableName()"> 
       	<input name="button1" type="button" class="button" value="<fmt:message key='Add'/>" <c:if test="${editRow != null}">disabled</c:if> onClick="floater.style.visibility=floater.style.visibility=='visible'?'hidden':'visible';local()">
        <input name="button2" type="button" class="button" value="<fmt:message key='Back'/>" onClick="rtn()">
      </div></td>
    </tr>
   </table>
   
<c:if test="${editRow == null}">
<div style="Z-INDEX: 1; BORDER-BOTTOM: #000000 1px solid; POSITION: absolute; BORDER-LEFT: #000000 1px solid; WIDTH: 602px; BACKGROUND: #ffffff; HEIGHT: min-height:100px; VISIBILITY: hidden; BORDER-TOP: #000000 1px solid; BORDER-RIGHT: #000000 1px solid; ; TOP: expression(((form1.offsetHeight)/2); LEFT: 301px; ; LEFT: expression((document.body.clientWidth-this.offsetWidth)/2); #FFFFFF;filter: Alpha(Opacity=100);" id=floater> 
  <a name=panel></a>
  <table class="dataTable table-striped table-hover table-border" style="width: 600px;border:1px;">
 	<tr>
  		<th colspan="2" scope="col" style="background-color:#1C86EE;height: 30px"><div align="left">>><fmt:message key='Add'/></div></th>
	</tr>
	<c:forEach items="${condInputs}" var="condInputs" >
    <tr style="background-color: #E9E0A8">
		<td width="60px">
			<div align="center">
    			<fmt:message key="${condInputs.conditionDef.attribute.note}"/>
    			<input type="hidden" value="<fmt:message key="${condInputs.conditionDef.attribute.note}"/>"/>
    		</div>
    	</td>
		<td style="background-color: #E9E0A8" width="70%">
    		<div align="left">
      			<c:out value="${condInputs.selectBox.htmlForm}" escapeXml="false"/>
			    <c:out value="${condInputs.inputBox.htmlForm}" escapeXml="false" />
      		</div>
        </td>
    </tr>
    </c:forEach>
    <c:forEach items="${resultInputs}" var="resultInputs" >
    <tr style="background-color: #E3D36D">
		<td width="30%"><div align="center">
    		<fmt:message key="${resultInputs.resultDef.note}" /></div>
		</td>
		<td class="tableBoderremark2" width="70%"><div align="left">
      		<c:out value="${resultInputs.inputBox.htmlForm}" escapeXml="false" />
		</div></td>
    </tr>
    </c:forEach>
  </table>
     <table class="dataTable table-striped table-hover table-border">
    <tr>
      <td><div align="center">
        <input name="Submit" type="button" class="button" value="<fmt:message key='Add'/>" onClick="add();" >
        <input name="Submit" type="button" class="button" value="<fmt:message key='Cancel'/>" onClick="floater.style.visibility=floater.style.visibility=='visible'?'hidden':'visible';">
      </div></td>
    </tr>
   </table>
  </div>
  </c:if>
  
  <c:if test="${editRow != null}">
  <div  id="floater"  style="position:absolute;left:expression(<c:out value="${clientX}"/>);top:expression(<c:out value="${divY}"/>); width:602px;BACKGROUND: #ffffff; min-height:100px; z-index:1; border:1px  solid  #000000; visibility:visible; background:transparent; background-color: #FFFFFF;filter: Alpha(Opacity=100);"> 
  <a name=panel></a>
  <table class="dataTable table-striped table-hover table-border" >
  	<tr style="background-color: #DAE9FC">
  		<th colspan="2" scope="col" style="background-color:#1C86EE;height: 30px"><div align="left">>><fmt:message key='Edit'/>:<c:out value="${editRow.row.seq}"/></div></th>
  	</tr>
    <c:forEach items="${editRow.conditionList}" var="condition" >
    <tr style="background-color: #E9E0A8">
		<td>
			<div  align="center">
    			<fmt:message key="${condition.conditionDef.attribute.note}"/>
    		</div>
    	</td>
		<td style="background-color: #E9E0A8">
    		<div align="left">
      			<c:out value="${condition.selectBox.htmlForm}" escapeXml="false"/>
      			<c:out value="${condition.inputBox.htmlForm}" escapeXml="false"/>
      		<c:if test="${condition.inputBox.invalidVal == true}">
      			<font color="FF0000">Invalid Value!</font>
      		</c:if>
      		</div>
        </td>
    </tr>
    </c:forEach>
    <c:forEach items="${editRow.resultList}" var="result" >
    <tr style="background-color: #E9E0A8">
		<td width="20%"><div align="center">
    		<fmt:message key="${result.resultDef.note}" /></div>
		</td>
		<td style="background-color: #E3D36D"><div align="left">
      		<c:out value="${result.inputBox.htmlForm}" escapeXml="false" />
      		
			<c:if test="${result.inputBox.invalidVal == true}">
      			<font color="FF0000">Invalid Value!</font>
      		</c:if>
      		
		</div></td>
    </tr>
    </c:forEach>
  </table>
     <table class="dataTable table-striped table-hover table-border">
      <tr>
      <td><div align="center">
	      <fmt:message key='rule.rowNumber'/>: <input name="targetRowNum" type="text"> <input name="Submit" type="button" class="button" value="<fmt:message key='rule.moveTo'/>" onClick="moveTo('<c:out value="${editRow.row.key}" />')">
      </div></td>
    </tr>
    <tr>
      <td><div align="center">
        <input name="Submit" type="button" class="button" value="<fmt:message key='OK'/>" onClick="edit('<c:out value="${editRow.row.key}" />')">
        <input name="Submit" type="button" class="button" value="<fmt:message key='Up'/>" onClick="up('<c:out value="${editRow.row.key}" />')">
     	<input name="Submit" type="button" class="button" value="<fmt:message key='Down'/>" onClick="down('<c:out value="${editRow.row.key}" />')">
   	    <input name="Submit" type="button" class="button" value="<fmt:message key='delete'/>" onClick="remove('<c:out value="${editRow.row.key}" />')">
        <input name="Submit" type="button" class="button" value="<fmt:message key='Cancel'/>" onClick="floater.style.visibility=floater.style.visibility=='visible'?'hidden':'visible';view()">
      </div></td>
    </tr>
   </table>
  </div>
  </c:if>
  <p>
  <p>
  <p>
  
  <input name="ruleType" type="hidden" value="<c:out value="${ruleType}" />">
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
