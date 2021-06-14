package es.gossan.excel;

import es.gossan.excel.dto.LibroExcelDTO;
import es.gossan.excel.parser.TipoParser;

public class RequestExcel {

    /**
     * Tipo de parser
     */
    private TipoParser tipo;
    /**
     * libro a generar
     */
    private LibroExcelDTO libro;

    /**
     * nombre del archivo generado.
     */
    private String nameFile;

    public RequestExcel() {
    }

    public RequestExcel(TipoParser tipo, LibroExcelDTO libro) {
        this.tipo = tipo;
        this.libro = libro;
    }

    /**
     * @return the tipo
     */
    public TipoParser getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(TipoParser tipo) {
        this.tipo = tipo;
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

    /**
     * @return the nameFile
     */
    public String getNameFile() {
        return nameFile;
    }

    /**
     * @param nameFile
     *            the nameFile to set
     */
    public void setNameFile(String nameFile) {
        this.nameFile = nameFile;
    }

}
