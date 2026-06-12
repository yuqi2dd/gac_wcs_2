<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>
var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}" />"+ ":" + "<c:out value="${position.positionId}" />";
var orgList = new Array();

</script>
<c:set var="pkValue" value="${position.positionId}" />
<form  action="userpositionlist.jsp?objectName=Position&objectEvent=UpdateUser&positionId=<c:out value="${pkValue}"/>" method="post">
<table class="dataTable ">
	<thead>
		<tr>
			<th><fmt:message key="Contain"/></th>
			<th><fmt:message key="Operation"/></th>
			<th><fmt:message key="NoContain"/></th>
		</tr>
	</thead>
	<tbody>
		<tr>
			
			<td>
				 <select id="toList" name="list1" multiple="true"  size="30"  class="selectsize2"> 
				  <c:forEach var="model" items="${models}" varStatus="vt">
				 
                 <option  value=<c:out  value= "${model.USERID}"/> ><c:out value="${model.USERNAMECN}" /> </option>  
                  
                 </c:forEach> 
                
                 </select>
			</td>
			<td>
				<button type="button" class="btn1" onclick="addOne()"><<-</button>
				<button type="button" class="btn1" onclick="deleteOne()">->></button>
			</td>
			<td>
				<select id="fromList" name="list2" multiple="true"  size="30" class="selectsize2"> 
				 <c:forEach var="userlists" items="${userlist}" varStatus="vt1" >
				 
                 <option  value=<c:out  value= "${userlists.userId}"/> ><c:out value="${userlists.userNameCn}" /> </option>
                 
                 </c:forEach> 
				</select>
			</td>
		</tr>
</tbody>
</table>
		<div class="form-actions">
  	 
		<button type="submit" class="btn blue" onclick="saveAll()"><fmt:message key="Save"/></button>
		<button type="button" onclick="window.location.href='userpositionlist.jsp?objectName=Position&%24ops=c&objectEvent=ViewUser&positionId=<c:out value="${pkValue}"/>'"  class="btn default"><fmt:message key="Back"/><fmt:message key="Model"/></button>
		<span style="float:right;">
    	<form name="sys_search_form" action="" method="post">
    		<select id="search" name="sys_query_field">
    		<option value="<c:out value="userId"/>" selected="selected"><fmt:message key="UserID"/></option>
    		<option value="<c:out value="userName"/>"><fmt:message key="userNameCn"/></option>
    		</select>
    		<input tyle="text" id="searchText" name="sys_query_value" value="" />
    		<input name="search" type="button" class="btn btnSmall colors" value="Search" onclick="sys_search()"/>
    	</form>
    	</span>	
			</div>
		
</form>
	</div>
    </div>
    <!-- BEGIN portlet -->
    <!-- END PAGE -->
   </div>
   <!-- END CONTAINER -->
  <script>
      jQuery(document).ready(function() {    
      	
         $("#table_title").text(TABLE_NAME);
         
      });
 
   </script>
   <script type="text/javascript">
        window.onload = function(){
        	var newOrgList=document.getElementById("fromList");
        	for(var i=0;i<newOrgList.length;i++){
        		orgList.push(newOrgList.options[i]);
        	}
        }
        
    </script>
   <script type="text/javascript">
    function gettoListdata(){
       var r=document.getElementById("toList").value;
       var k=document.getElementById("toList");
       var y=document.createElement('option');
         for(var i=0;i<k.length;i++){
           if(k.options[i].value == r){
             var b=k.options[i].text;
           }
       }  
        y.text=b;
        y.value=r;
        //alert(b+r);
        return y;
     }  
      
     function deleteOne(){
        var y ;
        y= this.gettoListdata();
       var k=document.getElementById("toList");
       if(y.value==""){}else{
        var x=document.getElementById("fromList");
        
        x.options.length = 0;
        for(var i=0;i<orgList.length;i++){
    		x.add(orgList[i]);
    	}
        x.add(y,null); 
        orgList.push(y);
        k.remove(k.selectedIndex);
        }
 }
 function getntoListdata(){
       var r=document.getElementById("fromList").value;
       var k=document.getElementById("fromList");
       var y=document.createElement('option');
         for(var i=0;i<k.length;i++){
           if(k.options[i].value == r){
             var b=k.options[i].text;
           }
       }  
        y.text=b;
        y.value=r;
       // alert(b+r);
        return y;
 }
      function addOne(){
    	  var y ;
          y= this.getntoListdata();
          var finalList = new Array();
          if(y.value==""){}else{
        	  var x=document.getElementById("toList");
        	  // x.add(y,null);
        	  x.add(y);
        	  if (orgList.length > 0) {
        		  for(var i=0;i<orgList.length;i++){
        		  		if (y.value==orgList[i].value) {
        		  		} else {
        		  			var newOption=document.createElement('option');
        		  			
        		  			var b=orgList[i].text;
        			        var value = orgList[i].value;
        			        newOption.text = b;
        			        newOption.value = value;
        			   		finalList.push(newOption); 
        		  		}
        		  	}
        		  	
        		  	var k=document.getElementById("fromList");
        		  	k.options.length=0;
        		  	orgList = new Array();
        		  	for(var i=0;i<finalList.length;i++){
        		  		k.add(finalList[i]);
        		  		orgList.push(finalList[i]);
        		  	}
        	  } else {
        		  var k=document.getElementById("fromList");
        	      k.remove(k.selectedIndex);
        	  }
          }
      }
     
function saveAll(){


  var k=document.getElementById("toList");
         for(var i=0;i<k.length;i++){
             k.options[i].selected = true;
            
       }   
       
   
}



function sys_search() {
	var r=document.getElementById("fromList").value;
	var selectedE = document.getElementById("search").value;
	var searchText = document.getElementById("searchText").value;
	var newFromList = new Array();
	if (selectedE == "userId") {
		for(var i=0;i<orgList.length;i++){
			console.log(orgList[i].value.toLowerCase());
			console.log(orgList[i].value.toLowerCase());
			console.log(orgList[i].value.toLowerCase().indexOf(searchText.toLowerCase()));
	        if(orgList[i].value.toLowerCase().indexOf(searchText.toLowerCase()) != -1){
	        	var y=document.createElement('option');
	            var b=orgList[i].text;
	            var value = orgList[i].value;
	            y.text = b;
	    		y.value = value;
	    		newFromList.push(y);
	        }
	    }
		
	} else {
		for(var i=0;i<orgList.length;i++){
	        if(orgList[i].text.toLowerCase().indexOf(searchText.toLowerCase()) != -1){
	        	var y=document.createElement('option');
	            var b=orgList[i].text;
	            var value = orgList[i].value;
	            y.text = b;
	    		y.value = value;
	    		newFromList.push(y);
	        }
	    }
	}
	var x=document.getElementById("fromList");
	x.options.length=0;
	for(var i=0;i<newFromList.length;i++){
		x.add(newFromList[i]);
	}
}
   </script>
</body>
<!-- END BODY -->