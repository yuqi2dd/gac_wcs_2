<fmt:message key="totalCount"/>:
 <c:out value="${pageModel.totalNum}"/>
<fmt:message key="CurrentPage"/>:
<c:out value="${pageModel.pageNo}"/>&nbsp;&nbsp;&nbsp;<fmt:message key="TotalPage"/>
<c:out value="${pageModel.totalPage}"/> <fmt:message key="GotoPage"/>
<input id="moveToPage" type="text" style="width:60px;" value="1" />
<input name="Go" type="button" class="btn btnSmall colors" value="Go" 
onclick="javascript:if(GotoPage(<c:out value="${pageModel.totalPage}"/>,<c:out value="${pageModel.pageNo}"/>)) page(document.getElementById('moveToPage').value)"/>
<input name="Submit" type="button" class="btn btnSmall colors" value="<fmt:message key="PreviousPage"/>"
onclick="this.disabled=true;if(PreviousPage(<c:out value="${pageModel.totalPage}"/>,<c:out value="${pageModel.pageNo}"/>)) page(<c:out value="${pageModel.pageNo}"/>-1);"/>
<input name="Submit2" type="button" class="btn btnSmall colors" value="<fmt:message key="NextPage"/>"
onclick="this.disabled=true;if(NextPage(<c:out value="${pageModel.totalPage}"/>,<c:out value="${pageModel.pageNo}"/>)) page(<c:out value="${pageModel.pageNo}"/>+1);"/>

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
function page(pageNo){
	form1.action=form1.action+"&moveToPage="+pageNo;
	form1.submit();
}
</script>