var encodeClass=
{
    encodePlus : function(encodeStr)
    {
     if(encodeStr!=null)
       return encodeStr.replace("+","%2B"); 
     else
       return "";
    }
}