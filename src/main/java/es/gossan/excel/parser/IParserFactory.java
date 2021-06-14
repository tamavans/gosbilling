package es.gossan.excel.parser;

import es.gossan.excel.exception.ParserExcelException;

public interface IParserFactory {

    /**
     * Retorna el correspondiente parse.
     * 
     * @param tipoParser
     * @return IParser
     */
    IParser obtenerParse(TipoParser tipoParser) throws ParserExcelException;
}
