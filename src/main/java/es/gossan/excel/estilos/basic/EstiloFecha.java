package es.gossan.excel.estilos.basic;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.ss.usermodel.CellStyle;

import es.gossan.core.utils.UtilsEnum;
import es.gossan.excel.estilos.EstiloCeldaDecorador;

public class EstiloFecha extends EstiloCeldaDecorador {

    /**
     * Método que aplica estilos a una celda, segun el tipo indicado por un enumerado.
     * 
     * @param celda
     * @return HSSFCell
     */
    @Override
    public HSSFCell aplicarEstilos(HSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setDataFormat(celda.getSheet().getWorkbook().createDataFormat().getFormat(UtilsEnum.DATE_FORMAT));
        celda.setCellStyle(estilo);
        return celda;
    }

}
