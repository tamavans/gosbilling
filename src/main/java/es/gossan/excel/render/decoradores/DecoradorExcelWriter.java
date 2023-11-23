package es.gossan.excel.render.decoradores;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.Date;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.util.CellRangeAddress;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.excel.dto.CeldaExcelDTO;
import es.gossan.excel.dto.FilaExcelDTO;
import es.gossan.excel.dto.HojaExcelDTO;
import es.gossan.excel.estilos.IEstilosFacade;
import es.gossan.excel.estilos.TipoEstilo;
import es.gossan.excel.exception.EstiloException;
import es.gossan.excel.exception.WriterExcelException;

public abstract class DecoradorExcelWriter implements IExcelWriter {

    /**
     * Servicio para obtener los estilos de las celdas.
     */
    private IEstilosFacade estilosFacade;

    /**
     * Atributo writer que contiene los decoradores anidados.
     */
    private IExcelWriter writer;
    /**
     * Atributo hoja excel del decorador.
     */
    private HojaExcelDTO hoja;

    private EnumMap<TipoEstilo, HSSFCellStyle> cacheEstilos;

    /**
     * Método que rellena una excel un objeto LibroExcel.
     * 
     * @throws WriterExcelException
     * @return HSSFWorkbook
     */
    public HSSFWorkbook escribeDatos() throws WriterExcelException {

        // Cada decorador llamara al método esbribeDatos del decorador o
        // componente que tiene como atributo para anidar la escritura de una
        // hoja a otra.
        HSSFWorkbook ws = null;
        if (this.getWriter() != null) {
            ws = this.getWriter().escribeDatos();

            // Nos creamos la hoja que vamos a construir, nueva o a partir de
            // plantilla.
            HSSFSheet hojaExcel = null;
            if (this.getHoja() != null) {
                if (isTemplate()) {
                    hojaExcel = ws.getSheet(this.getHoja().getNombre());
                } else {
                    hojaExcel = ws.createSheet(this.getHoja().getNombre());
                }
            }

            if (hojaExcel != null) {
                // Zoom de la hoja al 100%.
                hojaExcel.setZoom(4, 4);

                // Guardamos en una variable el numero de columnas escritas para esta hoja.
                int numColumnasTotal = 0;
                int nct = 0;

                if (this.hoja != null && hoja.getFilas() != null && !hoja.getFilas().isEmpty()) {
                    cacheEstilos = new EnumMap<>(TipoEstilo.class);
                    Map<Integer, Integer> mapaBloqueo = new HashMap<>();
                    // Recorremos las filas de la hoja excel.
                    for (int fila = 0; fila < hoja.getFilas().size(); fila++) {

                        nct = construirFilas(hojaExcel, mapaBloqueo, fila, numColumnasTotal);

                        if (nct > numColumnasTotal) {
                            numColumnasTotal = nct;
                        }
                    }
                }

                // Metodo privado que redimensiona el ancho de las columnas en
                // función
                // de la celda mas ancha de todas las filas para esa columna.
                ajustarColumnas(hojaExcel, numColumnasTotal);
            }
        }

        return ws;
    }

    /**
     * @param hojaExcel
     * @param numColumnasTotal
     */
    private void ajustarColumnas(HSSFSheet hojaExcel, int numColumnasTotal) {
        // Ajustamos el ancho de la columna al contenido, a partir del
        // indice de la columna.
        if (hojaExcel != null && hojaExcel.getRow(0) != null) {
            for (int i = 0; i <= numColumnasTotal; i++) {
                int anchoActualColumna = hojaExcel.getColumnWidth(i);
                hojaExcel.autoSizeColumn(i);
                if (hojaExcel.getColumnWidth(i) < anchoActualColumna) {
                    hojaExcel.setColumnWidth(i, anchoActualColumna);
                }

            }
        }
    }

    /**
     * Recorre las filas de una excel para generar sus celdas.
     * 
     * @param hojaExcel
     * @param mapaBloqueo
     * @param fila
     * @param numTotalColumnas
     * @return int
     * @throws WriterExcelException
     */
    private int construirFilas(HSSFSheet hojaExcel, Map<Integer, Integer> mapaBloqueo, int fila, int numTotalColumnas) throws WriterExcelException {
        FilaExcelDTO filaExcParse = hoja.getFilas().get(fila);

        int columna = 0;
        boolean celdaVacia = false;

        // Nos creamos una fila en el documento excel.
        HSSFRow filaExcel = null;
        if (hojaExcel.getRow(fila) == null) {
            filaExcel = hojaExcel.createRow(fila);
        } else {
            filaExcel = hojaExcel.getRow(fila);
        }

        // Si la fila no es nula, y tiene datos, pintamos las celdas.
        if (filaExcParse != null && filaExcParse.getCeldas() != null && !filaExcParse.getCeldas().isEmpty()) {
            columna = 0;

            // Recorremos las celdas de la fila.
            for (CeldaExcelDTO celda : filaExcParse.getCeldas()) {

                if (celda != null && celda.getEstilo() != null
                        && (TipoEstilo.EMPTY.equals(celda.getEstilo()) || TipoEstilo.EMPTY_DATOS.equals(celda.getEstilo()))) {
                    celdaVacia = true;
                }

                if ((celda != null //
                        && celda.getValor() != null //
                        && ((celda.getValor() instanceof String //
                                || celda.getValor() instanceof Number //
                                || celda.getValor() instanceof Date //
                                || celda.getValor() instanceof Boolean)
                                || (celda.getEstilo() != null //
                                        && celda.getEstilo().equals(TipoEstilo.IMAGEN) //
                                ))) //
                        || celdaVacia //
                ) {

                    boolean pintado = false;

                    while (!pintado) {
                        if (mapaBloqueo.get(columna) == null || mapaBloqueo.get(columna) == 0) {

                            // Calculamos la ultima columna a bloquear, sumando a la columna
                            // en
                            // la que estamos el numero de columnas que ocupa la celda.
                            int ultimaPosColumna = columna + celda.getTamX() > 0 ? celda.getTamX() - 1 : 0;

                            // Bloqueamos las posiciones en el mapa
                            // de bloqueo.
                            for (int pos = columna; pos <= ultimaPosColumna; pos++) {
                                mapaBloqueo.put(pos, celda.getTamY() > 0 ? celda.getTamY() : 0);
                            }

                            // Creo la celda.
                            HSSFCell celdaExcel = filaExcel.createCell(columna);

                            // Comprueba si tiene formulas y el valor de la celda.
                            if (celda.isFormula() != null && celda.isFormula()) {
                                celdaExcel.setCellFormula(String.valueOf(celda.getValor()));
                            } else {
                                asignarValorCelda(celda, celdaExcel);
                            }

                            // informar el estilo
                            aplicarEstilosCelda(celda, celdaExcel, hojaExcel);

                            // Si tiene mas de una columna o mas de
                            // una fila, haremos un merged.
                            if (celda.getTamX() > 1 || celda.getTamY() > 1) {
                                columna = construirCeldaCombinada(hojaExcel, fila, celda, columna);
                            }
                            pintado = true;
                        } else {
                            columna++;
                        }
                    }
                    columna++;
                } else {
                    throw new WriterExcelException(BusinessErrorCode.ERROR_INTERNO.getCode());
                }
                celdaVacia = false;
            }
            // Guardamos la ultima columna para saber el tamaño de las columnas
            // de nuestra hoja.
            numTotalColumnas = numTotalColumnas < columna ? columna : numTotalColumnas;
        }

        // decrementa en 1 todas las posiciones del mapa de bloqueo
        for (int i = 0; i < numTotalColumnas; i++) {
            if (mapaBloqueo.get(i) == null) {
                continue;
            }
            mapaBloqueo.put(i, mapaBloqueo.get(i) - 1 > 0 ? mapaBloqueo.get(i) - 1 : null);
        }

        return numTotalColumnas;
    }

    /**
     * @param hojaExcel
     * @param fila
     * @param celda
     * @throws WriterExcelException
     */
    private int construirCeldaCombinada(HSSFSheet hojaExcel, int fila, CeldaExcelDTO celda, int columna) throws WriterExcelException {
        // Establecemos el ancho necesario para la columna.
        hojaExcel.autoSizeColumn(columna);

        // Decrementamos en 1 el numero de filas
        int filaM = celda.getTamY() > 0 ? celda.getTamY() - 1 : 0;
        // Decrementamos en 1 el numero de columnas
        int columnasM = celda.getTamX() > 0 ? celda.getTamX() - 1 : 0;

        // Añadimos la region indicando desde la fila y columna en la
        // que estamos hasta la columna y fila fin.
        CellRangeAddress region = new CellRangeAddress(fila, fila + filaM, columna, columna + columnasM);
        // Para cada una de las celdas combinadas aplicamos los
        // estilos.
        for (int filaComb = region.getFirstRow(); filaComb <= region.getLastRow(); filaComb++) {
            for (int columnaComb = region.getFirstColumn(); columnaComb <= region.getLastColumn(); columnaComb++) {
                HSSFRow rowComb = null;
                if (hojaExcel.getRow(filaComb) == null) {
                    rowComb = hojaExcel.createRow(filaComb);
                } else {
                    rowComb = hojaExcel.getRow(filaComb);
                }
                HSSFCell cellBomb = null;
                if (rowComb.getCell(columnaComb) == null) {
                    // Creo la celda.
                    cellBomb = hojaExcel.getRow(filaComb).createCell(columnaComb);
                } else {
                    cellBomb = hojaExcel.getRow(filaComb).getCell(columnaComb);
                }
                // Creamos en el libro un estilo nuevo, y se lo
                // asignamos a la
                // celda.
                aplicarEstilosCelda(celda, cellBomb, hojaExcel);
            }
        }
        // Añadimos la región a la excel.
        hojaExcel.addMergedRegion(region);

        // Actualizamos la posicion de la columna la siguiente despues
        // del Merge
        return region.getLastColumn();
    }

    /**
     * Método que setea el valor de la celda a partir del tipo de valor que le llega del parser.
     * 
     * @param celda
     * @param celdaExcel
     */
    private void asignarValorCelda(CeldaExcelDTO celda, HSSFCell celdaExcel) {
        if (celda.getValor() instanceof String) {
            String valor = (String) celda.getValor();
            // Si el estilo es del tipo cabecera, lo pasamos a mayusculas.
            if (celda.getEstilo() != null && (celda.getEstilo().equals(TipoEstilo.CABECERA))) {
                valor = valor.toUpperCase();
            }
            celdaExcel.setCellValue(valor);
        } else if (celda.getValor() instanceof Integer) {
            celdaExcel.setCellValue(Double.parseDouble(String.valueOf(celda.getValor())));
        } else if (celda.getValor() instanceof Long) {
            celdaExcel.setCellValue(Double.parseDouble(String.valueOf(celda.getValor())));
        } else if (celda.getValor() instanceof Double) {
            celdaExcel.setCellValue((Double) celda.getValor());
        } else if (celda.getValor() instanceof BigDecimal) {
            celdaExcel.setCellValue(((BigDecimal) celda.getValor()).doubleValue());
        } else if (celda.getValor() instanceof Date) {
            celdaExcel.setCellValue((Date) celda.getValor());
        } else if (celda.getValor() instanceof Boolean) {
            if (celda.getValor().equals(Boolean.TRUE)) {
                celdaExcel.setCellValue(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_SI));
            } else {
                celdaExcel.setCellValue(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_NO));
            }
        }
    }

    /**
     * Aplica un estilo a la celda, en funcion del tipo estilo definido en los parsers.
     * 
     * @param celda
     * @param celdaExcel
     * @throws WriterExcelException
     */
    private void aplicarEstilosCelda(CeldaExcelDTO celda, HSSFCell celdaExcel, HSSFSheet hojaExcel) throws WriterExcelException {
        try {
            if (celda.getEstilo() == null) {
                if (celda.getValor() instanceof String || celda.getValor() instanceof Boolean) {
                    celda.setEstilo(TipoEstilo.DATOS);

                } else if (celda.getValor() instanceof Number) {
                    celda.setEstilo(TipoEstilo.DATOS_NUMERICOS);
                    celdaExcel.setCellType(Cell.CELL_TYPE_NUMERIC);
                } else if (celda.getValor() instanceof Date) {
                    celda.setEstilo(TipoEstilo.DATOS_FECHA);
                }
            }

            switch (celda.getEstilo()) {
                case DATOS:
                    celdaExcel.setCellType(Cell.CELL_TYPE_STRING);
                    break;
                case DATOS_NUMERICOS:
                    celdaExcel.setCellType(Cell.CELL_TYPE_NUMERIC);
                    if (celda.getValor() instanceof Double || celda.getValor() instanceof Float) {
                        celda.setEstilo(TipoEstilo.DATOS_NUMERICOS_DECIMAL);
                    }
                    break;
                case DATOS_FECHA:
                    celdaExcel.setCellType(Cell.CELL_TYPE_STRING);
                    break;
                default:
                    // No hacemos nada
                    break;
            }

            if (cacheEstilos.containsKey(celda.getEstilo())) {
                celdaExcel.setCellStyle(cacheEstilos.get(celda.getEstilo()));
            } else {
                celdaExcel.setCellStyle(hojaExcel.getWorkbook().createCellStyle());
                estilosFacade.aplicarEstilos(celda.getEstilo(), celdaExcel);
                cacheEstilos.put(celda.getEstilo(), celdaExcel.getCellStyle());
            }
        } catch (EstiloException e) {
            throw new WriterExcelException(e.getMessage(), e);
        }
    }

    /**
     * {@inheritDoc}
     */
    public void establecerHojaTrabajo(HojaExcelDTO hoj) {
        this.setHoja(hoj);
    }

    /**
     * {@inheritDoc}
     */
    public boolean isTemplate() {
        return this.getWriter().isTemplate();
    }

    /**
     * {@inheritDoc}
     */
    public ByteArrayOutputStream obtenerExcel() throws WriterExcelException {
        return this.getWriter().obtenerExcel();
    }

    /**
     * @return the writer
     */
    public IExcelWriter getWriter() {
        return writer;
    }

    /**
     * @param writer
     *            the writer to set
     */
    public void setWriter(IExcelWriter writer) {
        this.writer = writer;
    }

    /**
     * @return the hoja
     */
    public HojaExcelDTO getHoja() {
        return hoja;
    }

    /**
     * @param hoja
     *            the hoja to set
     */
    public void setHoja(HojaExcelDTO hoja) {
        this.hoja = hoja;
    }

    /**
     * @return the estilosFacade
     */
    public IEstilosFacade getEstilosFacade() {
        return estilosFacade;
    }

    /**
     * @param estilosFacade
     *            the estilosFacade to set
     */
    public void setEstilosFacade(IEstilosFacade estilosFacade) {
        this.estilosFacade = estilosFacade;
    }
}
