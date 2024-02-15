package es.gossan.excel.estilos.basic;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;

import es.gossan.excel.estilos.EstiloCeldaDecorador;
import es.gossan.excel.estilos.EstilosConstantes;

public class EstiloCabecera extends EstiloCeldaDecorador {

    /**
     * Método que aplica estilos a una celda, segun el tipo indicado por un enumerado.
     * 
     * @param celda
     * @return HSSFCell
     */
    @Override
    public HSSFCell aplicarEstilos(HSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setAlignment(HorizontalAlignment.CENTER);
        estilo.setVerticalAlignment(VerticalAlignment.CENTER);
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // replacing the standard color with freebsd.org red
        celda.getSheet().getWorkbook().getCustomPalette().setColorAtIndex(HSSFColor.HSSFColorPredefined.CORAL.getIndex(), (byte) 128, (byte) 128,
                (byte) 128);
        estilo.setFillForegroundColor(HSSFColor.HSSFColorPredefined.CORAL.getIndex());

        HSSFFont fuenteBase = obtenerFuenteCabecera(celda);

        if (fuenteBase == null) {
            crearFuenteCabecera(celda);
        } else {
            estilo.setFont(fuenteBase);
        }
        return celda;
    }

    /**
     * @param celda
     * @return
     */
    public HSSFFont obtenerFuenteCabecera(HSSFCell celda) {
        return celda.getSheet().getWorkbook().findFont(true, HSSFColor.HSSFColorPredefined.WHITE.getIndex(), EstilosConstantes.TAMANIO_FUENTE_10,
                EstilosConstantes.TIPO_FUENTE_VERDANA, EstilosConstantes.NON_ITALIC, EstilosConstantes.NON_STRIKEOUT, EstilosConstantes.TYPE_OFFSET_0,
                EstilosConstantes.NON_UNDERLINE);
    }

    /**
     * Crea una única vez la fuente Dato.
     * 
     * @param celda
     */
    public void crearFuenteCabecera(HSSFCell celda) {

        Font fuenteCabecera = celda.getSheet().getWorkbook().createFont();
        fuenteCabecera.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        fuenteCabecera.setFontHeightInPoints((short) 10);
        fuenteCabecera.setColor(HSSFColor.HSSFColorPredefined.WHITE.getIndex());

        celda.getCellStyle().setFont(fuenteCabecera);
    }
}
