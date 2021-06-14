package es.gossan.excel.parser;

import java.util.Map;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.excel.exception.ParserExcelException;

public class ParserFactory implements IParserFactory {

    /**
     * factoria de writers.
     */
    private Map<TipoParser, IParser> factories;

    public IParser obtenerParse(TipoParser tipoParser) throws ParserExcelException {
        if (tipoParser != null) {
            IParser parser = getFactories().get(tipoParser);
            if (parser != null) {
                return parser;
            } else {
                throw new ParserExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
            }
        } else {
            throw new ParserExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }
    }

    /**
     * @param factories
     *            the factories to set
     */
    public void setFactories(Map<TipoParser, IParser> factories) {
        this.factories = factories;
    }

    /**
     * @return the factories
     */
    public Map<TipoParser, IParser> getFactories() {
        return factories;
    }

}
