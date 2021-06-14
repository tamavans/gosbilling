package es.gossan.excel.parser.billing;

import java.util.Arrays;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.jsf.converter.InformesConsultasConverter;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.excel.RequestExcel;
import es.gossan.excel.billing.request.RequestInformesConsultas;
import es.gossan.excel.dto.CeldaExcelDTO;
import es.gossan.excel.dto.FilaExcelDTO;
import es.gossan.excel.dto.HojaExcelDTO;
import es.gossan.excel.dto.LibroExcelDTO;
import es.gossan.excel.dto.TipoHojaEnum;
import es.gossan.excel.estilos.TipoEstilo;
import es.gossan.excel.exception.ParserExcelException;
import es.gossan.excel.parser.IParser;
import es.gossan.excel.parser.ParserUtils;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class ParserInformeConsultas implements IParser {

    private RequestInformesConsultas request = null;

    @Override
    public void init(RequestExcel request) throws ParserExcelException {
        if (request != null && request instanceof RequestInformesConsultas) {
            this.request = (RequestInformesConsultas) request;
        } else {
            throw new ParserExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }
    }

    @Override
    public LibroExcelDTO parse() throws ParserExcelException {
        LibroExcelDTO libro = new LibroExcelDTO();
        HojaExcelDTO hojaDatos = new HojaExcelDTO();

        if (request.getList() != null && !request.getList().isEmpty() && request.getQueryInfo() != null) {
            hojaDatos = volcarDatos();
        }

        libro.setTemplate(false);
        libro.setUrl(StringUtils.EMPTY);
        libro.setListaHojas(Arrays.asList(hojaDatos));
        return libro;
    }

    private void crearCabecera(HojaExcelDTO hojaDatos) {
        FilaExcelDTO fila = new FilaExcelDTO();

        String[] field = request.getQueryInfo().getTxtField().split(",");
        if (field != null) {
            for (String item : field) {
                fila.addCelda(new CeldaExcelDTO(item.trim(), TipoEstilo.CABECERA));
            }
        }

        hojaDatos.addFila(fila);
    }

    private HojaExcelDTO volcarDatos() {
        HojaExcelDTO hojaDatos = new HojaExcelDTO();
        FilaExcelDTO fila = null;

        hojaDatos.setTipo(TipoHojaEnum.DECORADOR_RESULTADOS);
        crearCabecera(hojaDatos);
        hojaDatos.setNombre(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_DATOS));

        String[] field = request.getQueryInfo().getTxtField().split(",");

        for (Map<String, String> item : request.getList()) {
            fila = new FilaExcelDTO();

            if (field != null) {
                for (String ele : field) {
                    try {
                        ParserUtils.instance.insertarCelda(fila, Long.parseLong(item.get(ele.trim())));
                    } catch (Exception ex) {
                        try {
                            ParserUtils.instance.insertarCelda(fila, Double.parseDouble(item.get(ele.trim())));
                        } catch (Exception exc) {
                            ParserUtils.instance.insertarCelda(fila,
                                    StringUtils.replace(item.get(ele.trim()), InformesConsultasConverter.TOKEN_STRING, ""));
                        }
                    }
                }
            }

            hojaDatos.addFila(fila);
        }

        return hojaDatos;
    }

}
