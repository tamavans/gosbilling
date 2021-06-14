function CheckTracking(trackingId) {
    this.trackingId = trackingId;
    this.blocked=false;
    
    return  function() {
        if (!blocked){
            
            var nowId=getCookie('tracking_id');
            
            if (trackingId != nowId){
                PF('sessionTimeOutDialog').show();
                this.blocked=true;
            }
        }
    }
}

function getCookie(name){
    var result = document.cookie.split(';').map( c => c.trim().split('=')).filter( c => c[0] === name && c[1] != null && c[1] != 'null' && c[1].trim().length>0);
    console.log(result);
    if (result.length>0 && result[result.length-1].length>1){
        return result[result.length-1][1];
    }
    return null;
}
 
function settracking(trackingId){
    if (trackingId!=null && trackingId.trim().length>0)
        setInterval( CheckTracking(trackingId), 5000);
}

function stoptracking(){
    document.cookie='tracking_id=; expires = Thu, 01 Jan 1970 00:00:00 GMT';
}