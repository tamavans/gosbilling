package es.gossan.excel;

import org.primefaces.model.StreamedContent;

import es.gossan.excel.exception.ExcelException;

public interface IExcelFacade {

    /**
     * Dado un cojunto de datos contenidos en un request genera un fichero excel
     * 
     * @param request
     * @return
     * @throws ExcelException
     */
    StreamedContent exportarExcel(RequestExcel request) throws ExcelException;

}
