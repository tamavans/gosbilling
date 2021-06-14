package es.gossan.excel.parser;

import es.gossan.excel.RequestExcel;
import es.gossan.excel.dto.LibroExcelDTO;
import es.gossan.excel.exception.ParserExcelException;

public interface IParser {

    /**
     * transorma los datos de entrada en LibroExcelDTO
     * 
     * @return LibroExcelDTO
     * @throws ParserExcelException
     */
    LibroExcelDTO parse() throws ParserExcelException;

    /**
     * valida e inicializa los datos.
     * 
     * @param request
     *            RequestExcel
     * @throws ParserExcelException
     */
    void init(RequestExcel request) throws ParserExcelException;
}
