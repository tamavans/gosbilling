package es.gossan.excel.estilos;

import org.apache.poi.hssf.usermodel.HSSFCell;

import es.gossan.excel.exception.EstiloException;

public interface IEstilosFacade {
    /**
     * Método que aplica estilos a una celda, segun el tipo indicado por un enumerado.
     * 
     * @param tipo
     * @param celda
     */
    void aplicarEstilos(TipoEstilo tipo, HSSFCell celda) throws EstiloException;
}
