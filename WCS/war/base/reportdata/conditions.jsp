<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
</head>
<%--<SCRIPT language=javascript src="<%=basePath%>base/js/cal.js"></SCRIPT>
--%><SCRIPT language=javascript src="<%=basePath%>base/js/datePicker/WdatePicker.js"></SCRIPT>
<script>
	var todayDate;
	
	var monthParamStore = new Array();
	
	//initialize the year,month,date
	function initailSelect(today)
	{
	   var todays=today.split("-",3);
	   var d=new Date(todays[0],todays[1]-1,todays[2]);
	   //var d=new Date(todays[0],11,todays[2]);
	   todayDate=d;
     	var year = todays[0];
     	var tempMonth = todays[1];
     	if(tempMonth.indexOf('0')== 0 ){
     		tempMonth =  tempMonth.replace('0','');
     	}
	   var month= parseInt(tempMonth);
	   var day = todays[2];
	   
	   var options;
    	
	   var monthObj = document.getElementById('month');
	   var yearAddLast = false;
	   var n=0;
	   for(var i=0;i<5;i++)
	   {
				//alert("i="+i);
	    	var j = i-5;
	    	var m = (month+1+j <1) ? (month+1+j+12) : (month+1+j);
	    	//alert("m="+m);
	    	//alert("month="+month);
	    	options=document.createElement("OPTION"); 
	      options.text=m;
	      options.value=m;
 	      
		    monthParamStore[i] = options;
 	      
	    	if((m >1) && (month+j+1<1))
	    	  yearAddLast = true;  	 	
	    	
	    	if(m==month+1){
					monthObj.options.add(options); 
					n = n+1;
					monthObj[n-1].selected=true;
	      }else if(!yearAddLast){
					monthObj.options.add(options);
					n = n+1;
	    	}else if(m>0 && m<month+1){
					monthObj.options.add(options);
					n = n+1;
	    	}
				
						
	    }
	    
	    var yearObj=document.getElementById('year');

      options=document.createElement("OPTION"); 
      options.text=year;
	    options.value=year;
 	    yearObj.options.add(options);
	    if(yearAddLast == true){
	        var yearOpt=document.createElement("OPTION"); 
	        yearOpt.text=year-1;
	       	yearOpt.value=year-1;
 	        yearObj.options.add(yearOpt);
	    }
	    
	    for(var i=0;i<yearObj.length;i++){
	    	if(yearObj[i].text == year){
	       		yearObj[i].selected=true;
			}
			

		}
		
	}
	
	function validate(){
	
		var yearObject = document.getElementById('year');
		
		if(yearObject.length == 1)
			return;
			
		var yearSelect = yearObject.options[yearObject.selectedIndex];
		
		var isMin = true;
		for(var i=0;i<yearObject.length;i++){
			if(yearSelect.value > yearObject[i].value)
				isMin = false;
		}
		
		var monthObj = document.getElementById('month');
		for(var i=0;i<monthObj.length;){
			monthObj.options[i].removeNode(true);
		}
		
		if(isMin== true)
		{
			for(var i=0;i<monthParamStore.length;i++){
			
				var monthValue = monthParamStore[i].value;
				if(monthValue > 6){
					var monthOpt=document.createElement("OPTION"); 
		      		monthOpt.text=monthParamStore[i].text;
		      	 	monthOpt.value=monthParamStore[i].value;
	 	      	    monthObj.options.add(monthOpt);
	 	        }
			}
		}
		
		else{
			for(var i=0;i<monthParamStore.length;i++){
			
				var monthValue = monthParamStore[i].value;
				if(monthValue > 0 && monthValue < 6){
					var monthOpt=document.createElement("OPTION"); 
		      		monthOpt.text=monthParamStore[i].text;
		      	 	monthOpt.value=monthParamStore[i].value;
	 	      	    monthObj.options.add(monthOpt);
	 	        }
			}
		
		}
		
	}
	
	//change div by period
	function changePeriod(){
		var tag = jQuery("#report").val();
		//var period = document.getElementById('report')[0];
		//alert(period.options.selectedIndex);
		//var tag = period.options[period.options.selectedIndex].name;
		//var selvalue= sel.options[sel.options.selectedIndex].value
		var  ss = tag.substr(0, 1); 
		if(ss == '-1'){
			document.getElementById('dailyDiv').style.display ='none';
			document.getElementById('weeklyDiv').style.display = 'none';
			document.getElementById('monthlyDiv').style.display = 'none';
			alert(Message.getMessage('ReportError2'));
		}
		if(ss == '0'){
			document.getElementById('dailyDiv').style.display ='block';
			document.getElementById('weeklyDiv').style.display = 'none';
			document.getElementById('monthlyDiv').style.display = 'none';
		}else if(ss == '1'){
			document.getElementById('dailyDiv').style.display ='none';
			document.getElementById('weeklyDiv').style.display = 'block';
			document.getElementById('monthlyDiv').style.display = 'none';
			
		}else if(ss == '2'){
			document.getElementById('dailyDiv').style.display ='none';
			document.getElementById('weeklyDiv').style.display = 'none';
			document.getElementById('monthlyDiv').style.display = 'block';
		}else if(ss == '3'){
			document.getElementById('dailyDiv').style.display ='none';
			document.getElementById('weeklyDiv').style.display = 'block';
			document.getElementById('monthlyDiv').style.display = 'none';
			document.getElementById("endDate").value = "";
			document.getElementById("beginDate").value = "";
		}
	}
	
 	//submit form1
	function doCheck(obj){
		var tag = jQuery("#report").val();
		var  ss = tag.substr(0, 1); 
		if(ss == ''){
			alert('<fmt:message key="frequence" /><fmt:message key="NotNull" />');
			return;
		}
		var se = tag.substr(2, tag.lenth);
		if (ss == 3){
			if(form1.beginDate.value == '' || form1.endDate.value == ''){
				alert(Message.getMessage('ReportDateError2'));
				return;
			}
			var startDate = form1.beginDate.value;
			var endDate = form1.endDate.value;
			var arr=startDate.split("-");
			var starttime=new Date(arr[0],arr[1],arr[2]);
			var starttimes=starttime.getTime();

			var arrs=endDate.split("-");
			var lktime=new Date(arrs[0],arrs[1],arrs[2]);    
			var lktimes=lktime.getTime();
			if(starttimes>=lktimes)
			{
				alert('<fmt:message key="dateCompareMess" />');
				return;   
			}
		}
		if(tag == '-1'){
			alert(Message.getMessage('ReportError2'));
		}else if(tag == '0' && form1.queryDate.value == ''){
			alert(Message.getMessage('ReportDateError2'));
		}else{
		    form1.target='_blank';
			form1.action = '<%=basePath%>web_engine.do?objectName=Report&objectEvent=QueryReport&period='+ss+'&reportId='+se+'&showType='+obj.name;
			if(obj.name == 'pdf'){
				//form1.target = 'detail';
				form1.target='_blank';
			}else if(obj.name == 'html'){
				form1.target = '_blank';
			}
			form1.submit();
		}
	}
	

	function changeWeekly(){
	    var period = '<c:out value="${period}"/>';
		var checkDate = document.getElementsByName('checkDate')[0].value;
		var d = new Date(checkDate.replace(/-/g,"/"));
	    var year = d.getYear();
	    var month = d.getMonth()+1;
	    var date = d.getDate();
	    var dayOfWeek = d.getDay()==0?7:d.getDay();
	    var beginDate;
	    var endDate;
	    //modify by jayce 20120524
	   // alert("dayOfWeek:"+dayOfWeek+"checkDate:"+checkDate);	    
	    endDate = new Date(d.getTime()+6*24*60*60*1000);
	    beginDate = new Date(d.getTime());
	    document.getElementsByName('beginDate')[0].value = beginDate.getFullYear()+"-"+(beginDate.getMonth()+1)+"-"+beginDate.getDate();
	    document.getElementsByName('endDate')[0].value = endDate.getFullYear()+"-"+(endDate.getMonth()+1)+"-"+endDate.getDate();
	    /*
	    if(dayOfWeek == period){
	    	beginDate = new Date(d.getTime()-6 * 24*60 * 60 * 1000);
	    	endDate = d;
	    	document.getElementsByName('beginDate')[0].value = beginDate.getFullYear()+"-"+(beginDate.getMonth()+1)+"-"+beginDate.getDate();
	    	document.getElementsByName('endDate')[0].value = endDate.getFullYear()+"-"+(endDate.getMonth()+1)+"-"+endDate.getDate();
	    }else{
	    	endDate = new Date(d.getTime()+(period - dayOfWeek)*24*60*60*1000);
	    	beginDate = new Date(endDate - 6 * 24* 60 * 60 * 1000);
	    	document.getElementsByName('beginDate')[0].value = beginDate.getFullYear()+"-"+(beginDate.getMonth()+1)+"-"+beginDate.getDate();
	    	document.getElementsByName('endDate')[0].value = endDate.getFullYear()+"-"+(endDate.getMonth()+1)+"-"+endDate.getDate();
	    }*/
	    
	}
	
</script>
<body leftmargin="0">
<!-- <c:out value="${time}"/> -->
<form name="form1" method="post" action="" target="detail">
<table class="dataTable table-striped table-hover">
	<tr>
		<td colspan=5 align="center"><c:out value="${reportType.reportTypeNameI18N}" /></td>
	</tr>
	<tr>
		<td width="10%"><fmt:message key="frequence" />:</td>
		<td><select id="report" name="report" onchange=changePeriod()
			class="select">
			<option name="-1" selected></option>
			<c:forEach items="${reports}" var="report">
				<c:if test="${report.reportPeriod == '0'}">
					<option name="0" dir="1"
						value="0$<c:out value="${report.reportNumber}"/>"><fmt:message
						key="Day" /></option>
				</c:if>
				<c:if test="${report.reportPeriod == '1'}">
					<option name="1" dir="2"
						value="1$<c:out value="${report.reportNumber}"/>"><fmt:message
						key="Week" /></option>
				</c:if>
				<c:if test="${report.reportPeriod == '2'}">
					<option name="2" dir="3"
						value="2$<c:out value="${report.reportNumber}"/>"><fmt:message
						key="Month" /></option>
				</c:if>
				<c:if test="${report.reportPeriod == '3'}">
					<option name="3" dir="3"
						value="3$<c:out value="${report.reportNumber}"/>"><fmt:message
						key="duration" /></option>
				</c:if>
			</c:forEach>
		</select></td>
		<td id="dailyDiv" style="display:none"><fmt:message key="Date" />: <INPUT
			name="queryDate" type="text" value="<c:out value="${time}"/>"
			dataType="Date"
			onclick="WdatePicker({dateFmt:'yyyy-MM-dd'})"></td>
		<td id="monthlyDiv" style="display:none"><%--<select id="year" name="year"
			size="1" onChange="validate()">
		</select><fmt:message key="Year" /><select id="month" name="month"
			size="1" >
		</select><fmt:message key="Month" /> --%>
		<select id="monthRtpOpt" name="monthRtpOpt" size="1" ><c:out value="${monthRtpOpts}" escapeXml="false"/></select></td>
		<td id="weeklyDiv" style="display:none">
			<fmt:message key="WeeklyPeriod" />: <fmt:message key="From" />
			<input type="text" size="10" id="beginDate" name="beginDate" value="<c:out value="${beginDate}" />" onclick="WdatePicker({dateFmt:'yyyy-MM-dd'})" />
			<fmt:message key="To" />
			<input type="text" size="10" id="endDate" name="endDate" value="<c:out value="${endDate}" />" onclick="WdatePicker({dateFmt:'yyyy-MM-dd'})" />
		</td>
	</tr>
</table>
<br />
<table cellpadding="0" cellspacing="0" border="0"
	align="center">
	<tr align="center">
		<td width="40%" align="right"><input type="button" id="html" name="html"
			value="<fmt:message key="HTMLFormat"/>" onClick=doCheck(form1.html)
			class="button" /></td>
		<td width="20%"></td>
		<td width="40%" align="left"><input type="button" id="excel" name="excel"
			value="<fmt:message key="ExcelExport"/>" onClick=doCheck(form1.excel)
			class="button" /></td>
	</tr>
</table>
<iframe id="detail" name="detail" frameborder="0" width="100%"
	height="90%" style="overflow-x:yes;overflow-y:yes;"> </iframe></form>
</body>
<!-- END BODY -->
</html>
