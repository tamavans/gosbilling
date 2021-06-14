package es.gossan.excel.render.decoradores;

import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import es.gossan.excel.exception.WriterExcelException;

public class DecoradorExcelResultados extends DecoradorExcelWriter {

    /**
     * {@inheritDoc}
     */
    public HSSFWorkbook escribeDatos() throws WriterExcelException {
        HSSFWorkbook libro = super.escribeDatos();
        if (this.getHoja() != null && this.getHoja().getNombre() != null) {
            if (libro != null && libro.getSheet(this.getHoja().getNombre()) != null && libro.getSheet(this.getHoja().getNombre()).getRow(0) != null) {
                HSSFSheet hojaExce = libro.getSheet(this.getHoja().getNombre());

                HSSFRow fila = hojaExce.getRow(0);
                // Equivale a un alto de 60 desde la Excel.
                fila.setHeight((short) 540);
            }
        }
        return libro;
    }
}
