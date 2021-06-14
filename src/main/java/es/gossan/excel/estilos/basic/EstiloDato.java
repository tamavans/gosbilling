package es.gossan.excel.estilos.basic;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;

import es.gossan.excel.estilos.EstiloCeldaDecorador;
import es.gossan.excel.estilos.EstilosConstantes;

public class EstiloDato extends EstiloCeldaDecorador {

    /**
     * Método que aplica estilos a una celda, segun el tipo indicado por un enumerado.
     * 
     * @param celda
     * @return HSSFCell
     */
    public HSSFCell aplicarEstilos(HSSFCell celda) {
        celda = this.getComponent().aplicarEstilos(celda);
        CellStyle estilo = celda.getCellStyle();
        estilo.setAlignment(CellStyle.ALIGN_CENTER);
        estilo.setVerticalAlignment(CellStyle.VERTICAL_CENTER);

        estilo = celda.getCellStyle();
        estilo.setBorderBottom(CellStyle.BORDER_THIN);
        estilo.setBorderLeft(CellStyle.BORDER_THIN);
        estilo.setBorderRight(CellStyle.BORDER_THIN);
        estilo.setBorderTop(CellStyle.BORDER_THIN);

        estilo.setBottomBorderColor(HSSFColor.CORAL.index);
        estilo.setLeftBorderColor(HSSFColor.CORAL.index);
        estilo.setRightBorderColor(HSSFColor.CORAL.index);
        estilo.setTopBorderColor(HSSFColor.CORAL.index);

        HSSFFont fuenteBase = obtenerFuentes(celda);

        if (fuenteBase == null) {
            crearFuenteDato(celda);
        } else {
            estilo.setFont(fuenteBase);
        }
        celda.setCellStyle(estilo);
        return celda;
    }

    /**
     * @param celda
     * @return
     */
    private HSSFFont obtenerFuentes(HSSFCell celda) {
        return celda
                .getSheet()
                .getWorkbook()
                .findFont(EstilosConstantes.BOLDWEIGHT_BOLD, EstilosConstantes.COLOR_FUENTE_RGB, EstilosConstantes.TAMANIO_FUENTE_10,
                        EstilosConstantes.TIPO_FUENTE_VERDANA, EstilosConstantes.NON_ITALIC, EstilosConstantes.NON_STRIKEOUT,
                        EstilosConstantes.TYPE_OFFSET_0, EstilosConstantes.NON_UNDERLINE);
    }

    /**
     * Crea una única vez la fuente Dato.
     * 
     * @param celda
     */
    private void crearFuenteDato(HSSFCell celda) {
        Font fuenteDato = celda.getSheet().getWorkbook().createFont();
        fuenteDato.setFontName(EstilosConstantes.TIPO_FUENTE_VERDANA);
        // fuenteDato.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
        fuenteDato.setFontHeightInPoints((short) 10);
        fuenteDato.setColor(HSSFColor.LEMON_CHIFFON.index);
        celda.getCellStyle().setFont(fuenteDato);
    }

}
