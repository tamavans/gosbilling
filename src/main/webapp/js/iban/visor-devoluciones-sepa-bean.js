var debug = null;

function getValor(nodo, path, evalResult, err_info = true) {
    valor = '';
    try {
        valor = nodo.getElementsByTagName(path);
        if (evalResult) {
            valor = eval(evalResult);
        } else {
            valor = valor[0].childNodes[0].nodeValue;
        }

    } catch (err) {
        //alert(" [ "+err+" ]");
        if (err_info)
            valor = err;
        else
            valor = '';
    }
    return valor;
}

function handleFileSelect(evt) {
    var total = 0;
    var files = evt.target.files;

    var reader = new FileReader();
    reader.onload = function(e) {
        parser = new DOMParser();
        xmlDoc = parser.parseFromString(reader.result, "text/xml");
        xmlDoc.async = false;

        //Orgtr/NM
        debug = xmlDoc;
        var empresa = getValor(xmlDoc, "InitgPty", "valor[0].getElementsByTagName(\"Nm\")[0].childNodes[0].nodeValue", false);
        if (empresa.trim().length == 0) {
			empresa = getValor(xmlDoc, "Orgtr", "valor[0].getElementsByTagName(\"Nm\")[0].childNodes[0].nodeValue", false);
		}
		if (empresa.trim().length == 0) {
			empresa = getValor(xmlDoc, "Cdtr", "valor[0].getElementsByTagName(\"Nm\")[0].childNodes[0].nodeValue", false);
		}
            
        document.getElementById("nmEmpresa").innerHTML = empresa;
        document.getElementById("impTotal").innerHTML = getValor(xmlDoc, "OrgnlCtrlSum");
        document.getElementById("fecha").innerHTML = getValor(xmlDoc, "CreDtTm");

        var clientes = xmlDoc.getElementsByTagName("TxInfAndSts");
        var codigo = null;
        var importe = null;
        var name = null;
        var ccc = null;
        var obs = null;
        var ref = null;

        var out = [];
        var contador = 0;
        var procesadosNodo = document.getElementById("procesados");
        var content = [];
        for (var i = 0; i < clientes.length; i++) {
            out = [];
            name = getValor(clientes[i], "Dbtr", "valor[0].getElementsByTagName(\"Nm\")[0].childNodes[0].nodeValue");
            importe = getValor(clientes[i], "InstdAmt");
            codigo = getValor(clientes[i], "OrgnlEndToEndId");
            ccc = getValor(clientes[i], "DbtrAcct", "valor[0].getElementsByTagName(\"IBAN\")[0].childNodes[0].nodeValue");
            obs = getValor(clientes[i], "Ustrd", "valor[0].childNodes[0].nodeValue",
                false);
            ref = getValor(clientes[i], "MndtId");
            estado = getValor(clientes[i], "TxSts");
            motivo = getValor(clientes[i], "StsRsnInf", "valor[0].getElementsByTagName(\"Cd\")[0].childNodes[0].nodeValue");
            out.push('<tr>', '<td>', ref, '</td>', '<td> ', name, '</td>', '<td>', obs, '</td>', '<td>', importe, '</td>', '<td>', ccc, '</td>', '<td>', codigo,'</td>', '<td>', estado, '</td>', '<td>', motivo, '</td>','</tr>');
            content.push(out.join(''));
            contador++;
            procesadosNodo.innerHTML = contador;
        }
        document.getElementById("tbody").innerHTML = content.join('');
    }
    reader.readAsText(files[0]);
}