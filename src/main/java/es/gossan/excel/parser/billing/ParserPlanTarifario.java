package es.gossan.excel.parser.billing;

import java.util.Arrays;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.excel.RequestExcel;
import es.gossan.excel.billing.request.RequestPlanTarifario;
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
public class ParserPlanTarifario implements IParser {

    private RequestPlanTarifario request = null;

    private static enum FIELDS {
        codigo, codTipllamada, codTarifa, codFranHorariaAsociada, descfranHorariaAsociada, fecVigencia, impFraccion, numPorcentVenta, codVigencia, CodTipImporte;
    }

    @Override
    public void init(RequestExcel request) throws ParserExcelException {
        if (request != null && request instanceof RequestPlanTarifario) {
            this.request = (RequestPlanTarifario) request;
        } else {
            throw new ParserExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }
    }

    @Override
    public LibroExcelDTO parse() throws ParserExcelException {
        LibroExcelDTO libro = new LibroExcelDTO();
        HojaExcelDTO hojaDatos = new HojaExcelDTO();

        if (request.getList() != null && !request.getList().isEmpty()) {
            hojaDatos = volcarDatos();
        }

        libro.setTemplate(false);
        libro.setUrl(StringUtils.EMPTY);
        libro.setListaHojas(Arrays.asList(hojaDatos));
        return libro;
    }

    private void crearCabecera(HojaExcelDTO hojaDatos) {
        FilaExcelDTO fila = new FilaExcelDTO();

        for (FIELDS item : FIELDS.values()) {
            fila.addCelda(new CeldaExcelDTO(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_EXPORTAR_PLAN_TARIFARIO_FIELD
                    + item.name()), TipoEstilo.CABECERA));
        }

        hojaDatos.addFila(fila);
    }

    private HojaExcelDTO volcarDatos() {
        HojaExcelDTO hojaDatos = new HojaExcelDTO();
        FilaExcelDTO fila = null;

        hojaDatos.setTipo(TipoHojaEnum.DECORADOR_RESULTADOS);
        crearCabecera(hojaDatos);
        hojaDatos.setNombre(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_DATOS));

        for (RequestPlanTarifario.PlanTarifExcel item : request.getList()) {
            fila = new FilaExcelDTO();

            // codigo, codTipllamada, codTarifa, codFranHorariaAsociada, descfranHorariaAsociada, fecVigencia,
            ParserUtils.instance.insertarCelda(fila, item.getCodigo());
            ParserUtils.instance.insertarCelda(fila, item.getCodTipLlamada());
            ParserUtils.instance.insertarCelda(fila, item.getCodTarifa());
            ParserUtils.instance.insertarCelda(fila, item.getCodFranjaAsociada());
            ParserUtils.instance.insertarCelda(fila, item.getNombreFranjaAsociada());
            ParserUtils.instance.insertarCelda(fila, item.getVigencia());
            // impFraccion, numPorcentVenta, codVigencia, CodTipImporte
            ParserUtils.instance.insertarCelda(fila, item.getImpFraccion());
            ParserUtils.instance.insertarCelda(fila, item.getPorcentVenta());
            ParserUtils.instance.insertarCelda(fila, item.getCodVigencia());
            ParserUtils.instance.insertarCelda(fila, item.getCodTipoImporte());

            hojaDatos.addFila(fila);
        }

        return hojaDatos;
    }

}
