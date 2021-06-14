package es.gossan.excel.render.decoradores;

import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import es.gossan.excel.exception.WriterExcelException;

public class DecoradorExcelGrafica extends DecoradorExcelWriter {

    /**
     * {@inheritDoc}
     */
    public HSSFWorkbook escribeDatos() throws WriterExcelException {
        HSSFWorkbook libro = super.escribeDatos();
        if (this.getHoja() != null && this.getHoja().getNombre() != null && libro != null) {
            HSSFSheet hojaExce = libro.getSheet(this.getHoja().getNombre());
            // sin cuadricula.
            hojaExce.setDisplayGridlines(false);
        }
        return libro;
    }

}
