package es.gossan.excel.render.decoradores;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import es.gossan.excel.dto.HojaExcelDTO;
import es.gossan.excel.dto.LibroExcelDTO;
import es.gossan.excel.exception.WriterExcelException;

public class ExcelWriter implements IExcelWriter {

    /**
     * Atributo libro excel.
     */
    private LibroExcelDTO libro;
    /**
     * Atributo libro excel de la libreria POI.
     */
    private HSSFWorkbook wb;

    /**
     * Constructor de la clase.
     * 
     * @param libro
     */
    public ExcelWriter(LibroExcelDTO libro) {
        this.libro = libro;
    }

    /**
     * Método que rellena una excel un objeto LibroExcel.
     * 
     * @throws WriterExcelException
     * @return HSSFWorkbook
     */
    public HSSFWorkbook escribeDatos() throws WriterExcelException {
        // Pintamos la excel en función de si lleva plantilla o no.
        try {
            if (isTemplate()) {
                wb = new HSSFWorkbook(obtenerPlantilla(), false);
            } else {
                wb = new HSSFWorkbook();
            }
            return wb;
        } catch (IOException e) {
            throw new WriterExcelException(e.getMessage(), e);
        }
    }

    /**
     * Método que setea la hoja asociada al decorador.
     * 
     * @param hoja
     */
    public void establecerHojaTrabajo(HojaExcelDTO hoja) {
        // La implementación de este método tiene que estar vacia.
    }

    /**
     * Método que indica si el libro excel tiene o no plantilla.
     * 
     * @return boolean
     */
    public boolean isTemplate() {
        return libro.isTemplate();
    }

    /**
     * Devuelve la excel generada como un ByteArrayOutputStream.
     * 
     * @return InputStream
     * @throws WriterExcelException
     */
    public ByteArrayOutputStream obtenerExcel() throws WriterExcelException {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        if (this.getWb() != null) {
            try {
                this.getWb().write(result);
            } catch (IOException e) {
                throw new WriterExcelException(e.getMessage(), e);
            }
        }
        return result;
    }

    /**
     * Obtiene la plantilla Excel para usarla como base en la generación del informe.
     * 
     * @return Flujo de datos Excel.
     * @throws WriterExcelException
     */
    private InputStream obtenerPlantilla() throws WriterExcelException {
        InputStream is = this.getClass().getResourceAsStream(this.libro.getUrl());
        if (is == null) {
            is = this.getClass().getClassLoader().getResourceAsStream(this.libro.getUrl());
            if (is == null) {
                is = Thread.currentThread().getContextClassLoader().getResourceAsStream(this.libro.getUrl());
            }
        }
        return is;
    }

    /**
     * @return the wb
     */
    public HSSFWorkbook getWb() {
        return wb;
    }

    /**
     * @param wb
     *            the wb to set
     */
    public void setWb(HSSFWorkbook wb) {
        this.wb = wb;
    }

    /**
     * @return the libro
     */
    public LibroExcelDTO getLibro() {
        return libro;
    }

    /**
     * @param libro
     *            the libro to set
     */
    public void setLibro(LibroExcelDTO libro) {
        this.libro = libro;
    }

}
