package es.gossan.excel.render;

import es.gossan.excel.dto.HojaExcelDTO;
import es.gossan.excel.exception.WriterExcelException;
import es.gossan.excel.render.decoradores.DecoradorExcelWriter;

public interface IExcelWriterFactoria {
    /**
     * Método que obtiene la instancia de un Writer a partir de la factoria, en base al tipo de hoja excel.
     * 
     * @param hoja
     * @return DecoradorExcelWriter
     */
    DecoradorExcelWriter obtenerWriter(HojaExcelDTO hoja) throws WriterExcelException;
}
