package es.gossan.excel.parser.billing;

import java.text.SimpleDateFormat;
import java.util.ArrayList;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.jsf.converter.ConcatHorasMinutosSegundosConverter;
import es.gossan.core.jsf.converter.DecimalNumberConverter;
import es.gossan.core.jsf.converter.FineDecimalConverter;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.excel.RequestExcel;
import es.gossan.excel.billing.request.RequestConsultaLlamadas;
import es.gossan.excel.dto.CeldaExcelDTO;
import es.gossan.excel.dto.FilaExcelDTO;
import es.gossan.excel.dto.HojaExcelDTO;
import es.gossan.excel.dto.LibroExcelDTO;
import es.gossan.excel.dto.TipoHojaEnum;
import es.gossan.excel.estilos.TipoEstilo;
import es.gossan.excel.exception.ParserExcelException;
import es.gossan.excel.parser.IParser;
import es.gossan.excel.parser.ParserUtils;
import es.gossan.gosbilling.llamadas.ra.dto.AcumuladoRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.BolsasMinutosRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.LlamadaRADTO;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class ParserConsultaLlamadas implements IParser {

    private RequestConsultaLlamadas request = null;

    private String FORMATO_FECHA_HHMMSS = Constantes.DateFormat.SHORT_PLUS_TIME;

    private static enum CABECERA_RESUMEN {
        tipo_llamada, franja_horaria, numero, duracion, importe;
    }

    private static enum CABECERA_DETALLE {
        telefono, destino, inicio_llamada, duracion, coste, venta, importe;
    }

    private static enum CABECERA_BOLSA {
        total, actual, compartida
    }

    @Override
    public void init(RequestExcel request) throws ParserExcelException {
        if (request != null && request instanceof RequestConsultaLlamadas) {
            this.request = (RequestConsultaLlamadas) request;
        } else {
            throw new ParserExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }
    }

    @Override
    public LibroExcelDTO parse() throws ParserExcelException {
        LibroExcelDTO libro = new LibroExcelDTO();
        libro.setListaHojas(new ArrayList<>());

        if (request.getAcumulados() != null && !request.getAcumulados().isEmpty()) {
            libro.getListaHojas().add(volcarDatosResumen());
        }

        if (request.getLlamadas() != null && !request.getLlamadas().isEmpty()) {
            libro.getListaHojas().add(volcarDatosDetalle());
        }

        if (request.getBolsas() != null && !request.getBolsas().isEmpty()) {
            libro.getListaHojas().add(volcarDatosBolsa());
        }

        libro.setTemplate(false);
        libro.setUrl(StringUtils.EMPTY);

        return libro;
    }

    private void crearCabeceraResumen(HojaExcelDTO hojaDatos) {
        FilaExcelDTO fila = new FilaExcelDTO();

        for (CABECERA_RESUMEN item : CABECERA_RESUMEN.values()) {
            fila.addCelda(
                    new CeldaExcelDTO(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONSULTA_LLAMADAS_EXCEL + item.name()),
                            TipoEstilo.CABECERA));
        }

        hojaDatos.addFila(fila);
    }

    private void crearCabeceraDetalle(HojaExcelDTO hojaDatos) {
        FilaExcelDTO fila = new FilaExcelDTO();

        for (CABECERA_DETALLE item : CABECERA_DETALLE.values()) {
            fila.addCelda(
                    new CeldaExcelDTO(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONSULTA_LLAMADAS_EXCEL + item.name()),
                            TipoEstilo.CABECERA));
        }

        hojaDatos.addFila(fila);
    }

    private void crearCabeceraBolsa(HojaExcelDTO hojaDatos) {
        FilaExcelDTO fila = new FilaExcelDTO();

        for (CABECERA_BOLSA item : CABECERA_BOLSA.values()) {
            fila.addCelda(
                    new CeldaExcelDTO(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CONSULTA_LLAMADAS_EXCEL + item.name()),
                            TipoEstilo.CABECERA));
        }

        hojaDatos.addFila(fila);
    }

    private HojaExcelDTO volcarDatosResumen() {
        HojaExcelDTO hojaDatos = new HojaExcelDTO();
        FilaExcelDTO fila = null;

        DecimalNumberConverter dnc = new DecimalNumberConverter();
        hojaDatos.setNombre("Resumen");
        hojaDatos.setTipo(TipoHojaEnum.DECORADOR_RESULTADOS);
        crearCabeceraResumen(hojaDatos);

        // hojaDatos.setNombre(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_DATOS));

        for (AcumuladoRADTO item : request.getAcumulados()) {
            fila = new FilaExcelDTO();

            if (item.getTipoLlamada() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getTipoLlamada().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, StringUtils.EMPTY);
            }

            if (item.getFrajaHoraria() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getFrajaHoraria().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, StringUtils.EMPTY);
            }

            if ((item.getTipoLlamada().getId().longValue() == 13 && item.getNumConexiones() != null)
                    || (item.getTipoLlamada().getId().longValue() == 11 && item.getNumConexiones() != null)
                    || (item.getTipoLlamada().getId().longValue() == 10 && item.getNumConexiones() != null)) {
                ParserUtils.instance.insertarCelda(fila, item.getNumConexiones());
            } else {
                ParserUtils.instance.insertarCelda(fila, item.getNumLlamadas());
            }

            if (item.getTipoLlamada().getId().longValue() == 8 || item.getTipoLlamada().getId().longValue() == 7
                    || ((item.getTipoLlamada().getId().longValue() == 13 && item.getNumConexiones() != null)
                            || (item.getTipoLlamada().getId().longValue() == 11 && item.getNumConexiones() != null)
                            || (item.getTipoLlamada().getId().longValue() == 10 && item.getNumConexiones() != null))) {
                ParserUtils.instance.insertarCelda(fila, item.getDurLlamadas2());
            } else {
                ParserUtils.instance.insertarCelda(fila, item.getNumSegundos());
            }

            if (item.getImpLlamada() != null) {
                ParserUtils.instance.insertarCelda(fila, dnc.getAsString(null, null, item.getImpLlamada()));
            }

            hojaDatos.addFila(fila);
        }

        return hojaDatos;
    }

    private HojaExcelDTO volcarDatosDetalle() {
        HojaExcelDTO hojaDatos = new HojaExcelDTO();
        FilaExcelDTO fila = null;

        hojaDatos.setNombre("Detalle");
        hojaDatos.setTipo(TipoHojaEnum.DECORADOR_RESULTADOS);
        crearCabeceraDetalle(hojaDatos);
        // hojaDatos.setNombre(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_DATOS));

        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA_HHMMSS);
        ConcatHorasMinutosSegundosConverter chm = new ConcatHorasMinutosSegundosConverter();
        FineDecimalConverter fdc = new FineDecimalConverter();
        for (LlamadaRADTO item : request.getLlamadas()) {
            fila = new FilaExcelDTO();

            ParserUtils.instance.insertarCelda(fila, item.getNumLlamado());

            ParserUtils.instance.insertarCelda(fila, item.getDesDestino());

            ParserUtils.instance.insertarCelda(fila, sdf.format(item.getFecInillamada()));

            if (item.getTipoLlamada().getId() != 8 && item.getTipoLlamada().getId() != 7
                    && !(item.getTipoLlamada().getId() == 10 && StringUtils.equalsIgnoreCase(item.getDesDestino(), "Datos"))
                    && !(item.getTipoLlamada().getId() == 11 && StringUtils.equalsIgnoreCase(item.getDesDestino(), "Datos"))
                    && !(item.getTipoLlamada().getId() == 13 && (StringUtils.equalsIgnoreCase(item.getDesDestino(), "DATOS NACIONAL")
                            || StringUtils.equalsIgnoreCase(item.getDesDestino(), "DATOS GRATIS")))) {
                ParserUtils.instance.insertarCelda(fila, chm.getAsString(null, null, item.getDurLlamada()));
            } else {
                ParserUtils.instance.insertarCelda(fila, item.getDurLlamada2());
            }

            ParserUtils.instance.insertarCelda(fila, fdc.getAsString(null, null, item.getImpCoste()));
            ParserUtils.instance.insertarCelda(fila, fdc.getAsString(null, null, item.getImpVenta()));
            ParserUtils.instance.insertarCelda(fila, fdc.getAsString(null, null, item.getImpNeto()));

            hojaDatos.addFila(fila);
        }

        return hojaDatos;
    }

    private HojaExcelDTO volcarDatosBolsa() {
        HojaExcelDTO hojaDatos = new HojaExcelDTO();
        FilaExcelDTO fila = null;

        hojaDatos.setNombre("Bolsa");
        hojaDatos.setTipo(TipoHojaEnum.DECORADOR_RESULTADOS);
        crearCabeceraBolsa(hojaDatos);
        // hojaDatos.setNombre(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_DATOS));

        DecimalNumberConverter dnc = new DecimalNumberConverter();

        for (BolsasMinutosRADTO item : request.getBolsas()) {
            fila = new FilaExcelDTO();

            ParserUtils.instance.insertarCelda(fila, item.getNumMinutoslibresInicial());

            if (item.getNumMinutoslibersActual() != null && item.getNumMinutoslibersActual().longValue() > 0) {
                ParserUtils.instance.insertarCelda(fila, dnc.getAsString(null, null, item.getNumMinutoslibersActual() / 60));
            } else {
                ParserUtils.instance.insertarCelda(fila, "0");
            }

            if (item.getCodAbonado() == null || item.getCodAbonado() < 0) {
                ParserUtils.instance.insertarCelda(fila, "S");
            } else {
                ParserUtils.instance.insertarCelda(fila, "N");
            }

            hojaDatos.addFila(fila);
        }

        return hojaDatos;
    }

}
