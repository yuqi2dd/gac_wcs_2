<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>

<script>
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:Position:${user.userId}" />";
</script>

<form  action="userpositionview.jsp?objectName=User&objectEvent=UpdatePosition&userId=<c:out value="${user.userId}"/>" method="post">
<table class="dataTable ">
	<thead>
		<tr>
		    
			<th>Contain</th>
			<th>Action</th>
			<th>Not Contain</th>
		</tr>
	</thead>
	<tbody>
		<tr>
			
			<td>
				 <select id="toList" name="list1" multiple="true"  size="30" class="selectsize2"> 
				  <c:forEach var="position" items="${user.positions}" varStatus="vt">
				 
                 <option  value=<c:out  value= "${position.positionId}"/> ><c:out value="${position.positionName}" /> </option>  
                  
                 </c:forEach> 
                
                 </select>
			</td>
			<td>
				<button type="button" class="btn1" onclick="addOne()"><<-</button>
				<button type="button" class="btn1" onclick="deleteOne()">->></button>
			</td>
			<td>
				<select id="fromList" name="list2" multiple="true"  size="30" class="selectsize2"> 
				 <c:forEach var="positionlist" items="${positionlist}" varStatus="vt1" >
				 
                 <option  value=<c:out  value= "${positionlist.positionId}"/> ><c:out value="${positionlist.positionName}" /> </option>
                 
                 </c:forEach> 
				</select>
			</td>
		</tr>
</tbody>
</table>
	<div class="form-actions">
    <button type="submit" class="btn blue" onclick="saveAll()"><fmt:message key="Save"/></button>
			<button type="button" onclick="window.location.href='userpositionview.jsp?objectName=User&objectEvent=ViewPosition&userId=<c:out value="${user.userId}"/>'"  class="btn default"><fmt:message key="Back"/><fmt:message key="Position"/></button>
			</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
  <script>
      jQuery(document).ready(function() {    
      
         $("#table_title").text(TABLE_NAME);
      });
 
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
       // alert(y.text);
       var k=document.getElementById("toList");
       if(y.value==""){}else{
        var x=document.getElementById("fromList");
        x.add(y,null); 
        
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
        ///alert(b+r);
        return y;
 }
      function addOne(){
        var y ;
        y= this.getntoListdata();
        if(y.value==""){}else{
        var x=document.getElementById("toList");
        x.add(y,null); 
        var k=document.getElementById("fromList");
        k.remove(k.selectedIndex);
       }}

function saveAll(){
  var k=document.getElementById("toList");
         for(var i=0;i<k.length;i++){
             k.options[i].selected = true;
            
       }   
       
   
}
</script>