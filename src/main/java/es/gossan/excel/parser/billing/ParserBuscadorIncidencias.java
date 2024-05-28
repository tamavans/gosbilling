package es.gossan.excel.parser.billing;

import java.text.SimpleDateFormat;
import java.util.Arrays;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.excel.RequestExcel;
import es.gossan.excel.billing.request.RequestBuscadorIncidencia;
import es.gossan.excel.dto.CeldaExcelDTO;
import es.gossan.excel.dto.FilaExcelDTO;
import es.gossan.excel.dto.HojaExcelDTO;
import es.gossan.excel.dto.LibroExcelDTO;
import es.gossan.excel.dto.TipoHojaEnum;
import es.gossan.excel.estilos.TipoEstilo;
import es.gossan.excel.exception.ParserExcelException;
import es.gossan.excel.parser.IParser;
import es.gossan.excel.parser.ParserUtils;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class ParserBuscadorIncidencias implements IParser {

    private static final String SEPARADOR = ", ";
    private RequestBuscadorIncidencia request = null;

    private String FORMATO_FECHA_HHMMSS = Constantes.DateFormat.SHORT_PLUS_TIME;
    private String FORMATO_FECHA = Constantes.DateFormat.SHORT;

    private static enum CABECERA {
        incidencia, abonado, cliente, nombre, calle, localidad, codigopostal, tipo, descripcion, accion_correctiva, estado, asignado, trabajo, prioridad, feccreacion, usucreacion, fecultima, usuultima, feccita, horacita, duracioncita, inireparacion, finreparacion, transcurrido;
    }

    @Override
    public void init(RequestExcel request) throws ParserExcelException {
        if (request != null && request instanceof RequestBuscadorIncidencia) {
            this.request = (RequestBuscadorIncidencia) request;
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

        for (CABECERA item : CABECERA.values()) {
            fila.addCelda(
                    new CeldaExcelDTO(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_INCIDENCIAS_EXCEL_BUSCADOR + item.name()),
                            TipoEstilo.CABECERA));
        }

        hojaDatos.addFila(fila);
    }

    private HojaExcelDTO volcarDatos() {
        HojaExcelDTO hojaDatos = new HojaExcelDTO();
        FilaExcelDTO fila = null;

        SimpleDateFormat sdfhh = new SimpleDateFormat(FORMATO_FECHA_HHMMSS);
        SimpleDateFormat sdf = new SimpleDateFormat(FORMATO_FECHA);

        hojaDatos.setTipo(TipoHojaEnum.DECORADOR_RESULTADOS);
        crearCabecera(hojaDatos);
        hojaDatos.setNombre(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_DATOS));

        for (IncidenciasPasosSPDTO item : request.getList()) {
            fila = new FilaExcelDTO();

            ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getId());
            if (item.getIncidencia().getAbonado() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getAbonado().getTxtTerminal());
            } else {
                ParserUtils.instance.insertarCelda(fila, StringUtils.EMPTY);
            }
            ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getCliente().getId());
            ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getCliente().getName());
            // ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getCliente().getTxtApellido());
            // ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getCliente().getTxtLastApellido());

            // La dirección depende del abonado
            if (item.getIncidencia().getAbonado() != null && item.getIncidencia().getAbonado().getId() != null
                    && item.getIncidencia().getAbonado().getDireccion() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getAbonado().getDireccion().getTxtFormatoCalle());
                ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getAbonado().getDireccion().getLocalidad().getName());
                ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getAbonado().getDireccion().getCodPostal());
            } else {
                ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getCliente().getDireccion().getTxtFormatoCalle());
                ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getCliente().getDireccion().getLocalidad().getName());
                ParserUtils.instance.insertarCelda(fila, item.getIncidencia().getCliente().getDireccion().getCodPostal());
            }

            if (item.getTipo() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getTipo().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, StringUtils.EMPTY);
            }

            ParserUtils.instance.insertarCelda(fila, item.getTxtDescripcion(), TipoEstilo.DATOS_IZQ);
            ParserUtils.instance.insertarCelda(fila, item.getTxtAccion(), TipoEstilo.DATOS_IZQ);

            if (item.getEstado() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getEstado().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, StringUtils.EMPTY);
            }

            if (!StringUtils.isBlank(item.getTxtAsignaciones())) {
                ParserUtils.instance.insertarCelda(fila, item.getTxtAsignaciones());
            } else {
                if (item.getAsignaciones() != null && !item.getAsignaciones().isEmpty()) {
                    StringBuilder sbuild = new StringBuilder();
                    for (int i = 0, max = item.getAsignaciones().size(); i < max; i++) {
                        sbuild.append(item.getAsignaciones().get(i).getName());
                        sbuild.append(SEPARADOR);
                    }
                    ParserUtils.instance.insertarCelda(fila, sbuild.substring(0, sbuild.length() - SEPARADOR.length())); // <-- revisar será un
                                                                                                                         // listado.
                } else {
                    ParserUtils.instance.insertarCelda(fila, "");
                }
            }

            if (item.getTrabajo() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getTrabajo().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, "");
            }

            if (item.getPrioridad() != null) {
                ParserUtils.instance.insertarCelda(fila, item.getPrioridad().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, "");
            }

            ParserUtils.instance.insertarCelda(fila, item.getFecCreacion() != null ? sdfhh.format(item.getFecCreacion()) : "");
            ParserUtils.instance.insertarCelda(fila, item.getUsuCreacion());
            ParserUtils.instance.insertarCelda(fila, item.getFecIntroduccion() != null ? sdfhh.format(item.getFecIntroduccion()) : "");
            ParserUtils.instance.insertarCelda(fila, item.getUsuario());
            ParserUtils.instance.insertarCelda(fila, item.getFecCita() != null ? sdf.format(item.getFecCita()) : "");
            if (!StringUtils.isBlank(item.getHoraCita()) && item.getHoraCita().trim().length() > 4) {
                String horacita = "";
                horacita = item.getHoraCita().trim();
                horacita = horacita.substring(0, 2) + ":" + horacita.substring(2, 4) + ":" + horacita.substring(4);
                ParserUtils.instance.insertarCelda(fila, horacita);
            } else {
                ParserUtils.instance.insertarCelda(fila, item.getHoraCita());
            }
            ParserUtils.instance.insertarCelda(fila, item.getTxtDurcita());
            ParserUtils.instance.insertarCelda(fila, item.getTxtInicioCita());
            ParserUtils.instance.insertarCelda(fila, item.getTxtFinCita());

            if (item.getFecCita() != null && item.getFecCreacion() != null) {
                ParserUtils.instance.insertarCelda(fila, UtilsEnum.instance.restarFechas(item.getFecCita(), item.getFecCreacion()));
            } else {
                ParserUtils.instance.insertarCelda(fila, "");
            }

            hojaDatos.addFila(fila);
        }

        return hojaDatos;
    }

}
