function handleFileSelect(evt) {
    var total = 0;
    var files = evt.target.files;

    var reader = new FileReader();
    reader.onload = function(e) {
        parser = new DOMParser();
        xmlDoc = parser.parseFromString(reader.result, "text/xml");
        xmlDoc.async = false;

        var header = xmlDoc.getElementsByTagName("GrpHdr")[0];
        document.getElementById('impTotal').innerHTML = header.getElementsByTagName("CtrlSum")[0].childNodes[0].nodeValue;
        total = header.getElementsByTagName("NbOfTxs")[0].childNodes[0].nodeValue;
        document.getElementById('numOperaciones').innerHTML = total;
        document.getElementById('idRemesa').innerHTML = header.getElementsByTagName("MsgId")[0].childNodes[0].nodeValue;
        document.getElementById('fechCre').innerHTML = header.getElementsByTagName("CreDtTm")[0].childNodes[0].nodeValue;
        var table = document.getElementById('tbody');

        var presentador = header.getElementsByTagName("InitgPty")[0];
        header = null;
        document.getElementById('nmpresentador').innerHTML = presentador.getElementsByTagName("Nm")[0].childNodes[0].nodeValue;
        document.getElementById('idpresentador').innerHTML = presentador.getElementsByTagName("OrgId")[0].getElementsByTagName("Id")[0].childNodes[0].nodeValue;
        presentador = null;

        var acreedores = xmlDoc.getElementsByTagName("PmtInf");
        var tipo = null;
        var modo = null;
        var importe = null;
        var name = null;
        var ccc = null;
        var out = [];
        var contador = 0;
        var procesadosNodo = document.getElementById("procesados");
        var content = [];
        var obsNode = null;
		
		for (var i = 0; i < acreedores.length; i++) {
			modo = acreedores[i].getElementsByTagName("LclInstrm")[0].childNodes[1].childNodes[0].nodeValue;
			tipo = acreedores[i].getElementsByTagName("SeqTp")[0].childNodes[0].nodeValue;
			document.getElementById('fechCob').innerHTML = acreedores[i].getElementsByTagName("ReqdColltnDt")[0].childNodes[0].nodeValue;

			cobros = acreedores[i].getElementsByTagName("DrctDbtTxInf");
			for (var j = 0; j < cobros.length; j++) {
				out = [];
				try {
					name = cobros[j].getElementsByTagName("Dbtr")[0].childNodes[1].childNodes[0].nodeValue;
				} catch (err) {
					alert(j + ': ' + cobros[j].nodeName + " [ " + err + " ]");
				}
				try {
					importe = cobros[j].getElementsByTagName("InstdAmt")[0].childNodes[0].nodeValue;
				} catch (err) {
					alert(j + ': ' + cobros[j].nodeName + " [ " + err + " ]");
				}
				try {
					ccc = cobros[j].getElementsByTagName("DbtrAcct")[0].childNodes[1].childNodes[1].childNodes[0].nodeValue;

					if (!IBAN.isValid(ccc)) {
						ccc = "ERROR: " + ccc;
					}
				} catch (err) {
					alert(j + ': ' + cobros[j].nodeName + " [ " + err + " ]");
				}
				try {
					obsNode = cobros[j].getElementsByTagName("Ustrd");
					if (obsNode && obsNode.length > 0)
						obs = obsNode[0].childNodes[0].nodeValue;
					else
						obs = "";
				} catch (err) {
					alert(j + ': ' + cobros[j].nodeName + " [ " + err + " ]");
				}
				out.push('<tr>', '<td>', i, '</td>', '<td>', name, '</td>', '<td>', obs, '</td>', '<td>', importe, '</td>', '<td>', ccc, '</td>', '<td>', tipo, '</td>', '<td>', modo, '</td>', '</tr>');
				content.push(out.join(''));
				contador++;
				procesadosNodo.innerHTML = contador;
			}
			table.innerHTML = content.join('');
		}
    }
    reader.readAsText(files[0]);
}