package es.gossan.excel.estilos;

import org.apache.poi.xssf.usermodel.XSSFCell;

import es.gossan.excel.exception.EstiloException;

public interface IEstilosFacade {

    void aplicarEstilos(TipoEstilo tipo, XSSFCell celda) throws EstiloException;
}
