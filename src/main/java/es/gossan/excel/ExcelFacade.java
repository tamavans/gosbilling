package es.gossan.excel;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.UUID;

import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.excel.dto.LibroExcelDTO;
import es.gossan.excel.exception.ExcelException;
import es.gossan.excel.parser.IParser;
import es.gossan.excel.parser.ParserFactory;
import es.gossan.excel.render.Renderer;

public class ExcelFacade implements IExcelFacade {

    private static final String CONTENT_TYPE = "application/vnd.ms-excel";
    private static final String EXTENSION = ".xls";

    /**
     * ParserFactory.
     */
    private ParserFactory parserFactory;

    /**
     * Renderer.
     */
    private Renderer renderer;

    /**
     * {@inheritDoc}
     */
    public StreamedContent exportarExcel(RequestExcel request) throws ExcelException {
        IParser iparser = null;
        StreamedContent resource = null;

        if (request == null) {
            throw new ExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }

        iparser = parserFactory.obtenerParse(request.getTipo());
        if (iparser != null) {
            iparser.init(request);
            LibroExcelDTO librosExcel = iparser.parse();
            if (librosExcel != null) {
                resource = getResource(renderer.generarExcel(librosExcel), request.getNameFile() != null ? request.getNameFile() + EXTENSION : UUID
                        .randomUUID().toString() + EXTENSION);
            }
        }
        return resource;
    }

    private StreamedContent getResource(final ByteArrayOutputStream excel, String name) {
        return new DefaultStreamedContent(new ByteArrayInputStream(excel.toByteArray()), CONTENT_TYPE, name);
    }

    /**
     * @return the parserFactory
     */
    public ParserFactory getParserFactory() {
        return parserFactory;
    }

    /**
     * @param parserFactory
     *            the parserFactory to set
     */
    public void setParserFactory(ParserFactory parserFactory) {
        this.parserFactory = parserFactory;
    }

    /**
     * @return the renderer
     */
    public Renderer getRenderer() {
        return renderer;
    }

    /**
     * @param renderer
     *            the renderer to set
     */
    public void setRenderer(Renderer renderer) {
        this.renderer = renderer;
    }

}
