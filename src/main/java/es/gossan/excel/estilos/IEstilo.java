package es.gossan.excel.estilos;

import org.apache.poi.xssf.usermodel.XSSFCell;

public interface IEstilo {

    /**
     * Método que aplica estilos a una celda, segun el tipo indicado por un enumerado.
     */
    XSSFCell aplicarEstilos(XSSFCell celda);
}
