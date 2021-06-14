package es.gossan.excel.render.decoradores;

import java.io.ByteArrayOutputStream;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import es.gossan.excel.dto.HojaExcelDTO;
import es.gossan.excel.exception.WriterExcelException;

public interface IExcelWriter {

    /**
     * Método que rellena una excel un objeto LibroExcel.
     * 
     * @throws WriterExcelException
     * @return HSSFWorkbook
     */
    HSSFWorkbook escribeDatos() throws WriterExcelException;

    /**
     * Método que setea la hoja asociada al decorador.
     * 
     * @param hoja
     */
    void establecerHojaTrabajo(HojaExcelDTO hoja);

    /**
     * Método que indica si el libro excel tiene o no plantilla.
     * 
     * @return boolean
     */
    boolean isTemplate();

    /**
     * Devuelve la excel generada como un ByteArrayOutputStream.
     * 
     * @return InputStream
     * @throws WriterExcelException
     */
    ByteArrayOutputStream obtenerExcel() throws WriterExcelException;
}
