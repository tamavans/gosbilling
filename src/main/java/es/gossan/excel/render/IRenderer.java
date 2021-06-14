package es.gossan.excel.render;

import java.io.ByteArrayOutputStream;

import es.gossan.excel.dto.LibroExcelDTO;
import es.gossan.excel.exception.WriterExcelException;

public interface IRenderer {
    /**
     * Método que genera una excel a partir de un objeto LibroExcel.
     * 
     * @param libro
     * @return InputStream
     * @throws WriterExcelException
     */
    ByteArrayOutputStream generarExcel(LibroExcelDTO libro) throws WriterExcelException;

}
