package es.gossan.excel.estilos.basic;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.xssf.usermodel.XSSFCell;

import es.gossan.core.utils.Constantes;
import es.gossan.excel.estilos.EstiloCeldaDecorador;

public class EstiloFecha extends EstiloCeldaDecorador {

    @Override
    public XSSFCell aplicarEstilos(XSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setDataFormat(celda.getSheet().getWorkbook().createDataFormat().getFormat(Constantes.DateFormat.SHORT));
        celda.setCellStyle(estilo);
        return celda;
    }

}
