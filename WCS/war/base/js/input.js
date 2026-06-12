function ResetValue()
{
 // alert(window.parent.input.document.forms[0].name);
   document.forms[0].reset();
}
function CommitValue()
{
   var formObj= document.forms[0];
   var checkResult=Validator.Validate2(formObj,2);
  
  if(!checkResult&&canPass)
      {
        if(!confirm(Message.getMessage('willToSubmit')))
          return false;
      }
  else if(!checkResult&&!canPass)
      return false;
   formObj.submit();
   return true;
}