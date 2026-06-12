

   function show(groupName,show)  
   {
      var group = document.getElementById(groupName);
   //show is a boolean, if it's true, then the group will display,
   // otherwise, the group will be hidden;
      if(show)
      {     
          
          group.style.display = "block";
          group.style.visibility = "visible";
      }
      else
      {
          group.style.display = "none";
          group.style.visibility = "hidden";
      }
         
   }
   function showOrHide(radio,groupName1,groupName2)
   {
                show(groupName1,true)
                show(groupName2,false);
    
   }