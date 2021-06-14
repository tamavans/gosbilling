package es.gossan.excel.estilos;

import org.apache.poi.hssf.usermodel.HSSFCell;

public interface IEstilo {

    /**
     * Método que aplica estilos a una celda, segun el tipo indicado por un enumerado.
     * 
     * @param celda
     * @return Celda con los estilos aplicados
     */
    HSSFCell aplicarEstilos(HSSFCell celda);

}
