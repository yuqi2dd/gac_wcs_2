<fmt:message key="totalCount"/>:
 <c:out value="${thisObj.pager.totalCount}"/>
<fmt:message key="CurrentPage"/>:
<c:out value="${thisObj.pager.currentPage}"/>&nbsp;&nbsp;&nbsp;<fmt:message key="TotalPage"/>
<c:out value="${thisObj.pager.pageCount}"/> <fmt:message key="GotoPage"/>
<input name="moveToPage" id="moveToPage" type="text" style="width:60px;" value="1" onchange="setPageNoVal(this.value);"/>
<input name="Go" type="button" class="btn btnSmall colors" value="Go" 
onclick="javascript:if(GotoPage(<c:out value="${thisObj.pager.pageCount}" default='0'/>,<c:out value="${thisObj.pager.currentPage}" default='0'/>)) page('PageMoveTo',document.getElementById('moveToPage').value)"/>
<input name="Submit" type="button" class="btn btnSmall colors" value="<fmt:message key="PreviousPage"/>"
onclick="this.disabled=true;if(PreviousPage(<c:out value="${thisObj.pager.pageCount}" default='0'/>,<c:out value="${thisObj.pager.currentPage}" default='0'/>)) page('PageMovePrev');"/>
<input name="Submit2" type="button" class="btn btnSmall colors" value="<fmt:message key="NextPage"/>"
onclick="this.disabled=true;if(NextPage(<c:out value="${thisObj.pager.pageCount}" default='0'/>,<c:out value="${thisObj.pager.currentPage}" default='0'/>)) page('PageMoveNext');"/>

<script>
String.prototype.getQuery = function(name)
{
	var reg = new RegExp("(^|&)"+ name +"=([^&]*)(&|$)");
	var r = this.substr(this.indexOf("\?")+1).match(reg);
	if (r!=null) return unescape(r[2]); return null;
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
function page(action, pageNo){
	var search = window.location.search;
	var objectEvent = search.getQuery("objectEvent");
    if(objectEvent != null)
      search = search.replace("objectEvent=" + objectEvent,"objectEvent="+action);
    else
      search = search + "&objectEvent="+action;
     
    if(typeof(beforeGoPage) != "undefined"){
    	search = beforeGoPage(search);
    }
    if(pageNo !=null){
	    var page = search.getQuery("moveToPage");
	    if(page != null)
	      search = search.replace("moveToPage=" + page,"moveToPage="+pageNo);
	    else
	      search = search + "&moveToPage="+pageNo;
    }
    window.location.href = window.location.pathname + search;
    //moveToPage
}

function setPageNoVal(value){
	var moveToPageObj = document.getElementsByName("moveToPage");
	for(var i=0;i<moveToPageObj.length;i++){
		moveToPageObj[i].value = value;
	}
}
</script>