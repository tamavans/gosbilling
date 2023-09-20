
/**
 * falso si se ha pulsado intro. SU principalidad utilidad será evitar el auto submti en los formularios.
 * @param e
 * @returns {Boolean}
 */
function checkEnter(e) {
    return ((e.keyCode || e.which || e.charCode || 0) !== 13) || e.target.type === "textarea";
}

/**
 * Controla que sólo se pulsen números
 * @param event
 */
function mascaraNumeroTelefono(evt){
    var value = (evt.keyCode || evt.which || evt.charCode || 0);
           // suprimir -                                               - tab                                                      - borrar   - izq       -   dch
    return (evt.keyCode ==46 && evt.which == 0 && evt.charCode ==0) || (evt.keyCode ==9 && evt.which == 0 && evt.charCode ==0) || value == 8 || value == 37 || (evt.keyCode ==39 && evt.which == 0 && evt.charCode ==0)
        // espacio  -  mas          -    menos     -  coma - pto y coma - digitos
        || value == 32  || value == 43 || value == 45  || value == 44 || value == 59 || (value>= 48 && value <=57);
}


function cambiarPuntosPorComa(oThis) {
    oThis.value=oThis.value.split('.').join(',' );
}

function openNewURLTab(url) {
	if (url) {
        document.getElementById("divOpenNewTab").innerHTML =" <a id ='openNewTab' target='_blank' href='"+url+"'>oTab</a>";
        document.getElementById("openNewTab").click();
	}
}
function openNewTab(xhr, status, args) {
   
    openNewURLTab(args.urlOpen);
//    if (args.urlOpen) {
//         document.getElementById("divOpenNewTab").innerHTML =" <a id ='openNewTab' target='_blank' href='"+args.urlOpen+"'>oTab</a>";
//         document.getElementById("openNewTab").click();
//       if (jQuery.browser.webkit) {
//          var params = [
//                        'height='+screen.height,
//                        'width='+screen.width,
//                        'fullscreen=yes' 
//                    ].join(',');
//           window.open(args.urlOpen,'_blank',params);
//       }else {
//           window.open(args.urlOpen,'_blank');
//       }
    //}
}


function inspeccionar(obj)
{
  var msg = '';
 
  for (var property in obj)
  {
    if (typeof obj[property] == 'function')
    {
      var inicio = obj[property].toString().indexOf('function');
      var fin = obj[property].toString().indexOf(')')+1;
      var propertyValue=obj[property].toString().substring(inicio,fin);
      msg +=(typeof obj[property])+' '+property+' : '+propertyValue+' ;\n';
    }
    else if (typeof obj[property] == 'unknown')
    {
      msg += 'unknown '+property+' : unknown ;\n';
    }
    else
    {
      msg +=(typeof obj[property])+' '+property+' : '+obj[property]+' ;\n';
    }
  }
  return msg;
}

function sleep(ms){
	return new Promise(resolve => setTimeout(resolve, ms));
};