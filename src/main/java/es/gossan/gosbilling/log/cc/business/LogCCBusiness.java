package es.gossan.gosbilling.log.cc.business;

import java.util.Date;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.AdapterBasicBusiness;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.log.cc.mapper.LogCCMapper;

public class LogCCBusiness extends AdapterBasicBusiness<LogCCDTO, LogCCMapper> implements ILogCCBusiness {

    public enum OPERACION {
        CREAR,

        MODIFICAR,

        ELIMINAR,

        BUSCAR,

        BAJA_LOGICA,

        REHABILITAR,

        BAJA_ABONADO,

        ANULAR_BAJA_ABONADO,

        REHABILITAR_ABONADO,

        CAMBIAR_ABONADO_CLIENTE,

        ELIMINAR_CLIENTE_FELIX,

        ELIMINAR_PPG_FELIX,

        PAGO_SIN_ESPECIFICAR,

        PAGO_MANUAL,

        AJUSTE_INTERNO,

        PAGO_BANCARIO,

        PASO_COBRO,

        PASO_COBRO_CREAR_ABONO,

        PAGO_TARJETA,

        REFINANCIAR,

        CAMBIO_SISTEMA_PAGO_ELEMENTO,

        CAMBIO_SISTEMA_PAGO_GENERAL,

        DESAPLICAR,

        BLOQUEAR_CLIENTE,

        DESBLOQUEAR_CLIENTE,

        MODIFICAR_FACTURA,

        PREPAGO_TELEFONICO,

        PAGO_TRANSFERENCIA,

        PAGO_CHEQUE,

        CREAR_FACTURA,

        FACTURACION,

        FACTURACION_SIMULACION,

        CREAR_ABONO,

        EDITAR_PLAN_TARIFARIO,

        PROCESO_SISTEMA,

        ALTA_SUSPENSION,

        MODIFICAR_SUSPENSION,

        ELIMINAR_SUSPENSION,

        ELIMINAR_SERVICIO,

        INGRESO_A_CUENTA,

        AMORTIZAR,

        CREAR_FACTURA_BASE_PROFORMA,

        DESACTIVAR_CLIENTE_FELIX,

        ACTIVAR_CLIENTE_FELIX,

        DESINSTALAR,

        ACTIVAR_ONT_FELIX,

        DESACTIVAR_ONT_FELIX,

        BORRAR_DOCUMENTO,

        MODIFICAR_ESTADO_DOCUMENTO,

        ALTA_SAGE,

        DESCUENTO_DIRECTO_CREAR,

        DESCUENTO_DIRECTO_MODIFICAR,

        DESCUENTO_DIRECTO_ELIMINAR,

        EXPORTAR,

        ENVIO_SMS,

        ENVIO_EMAIL,

        ENVIO_FACTURA_B2BROUTER
    }

    public static final String TOKEN = " # ";
    private static final long serialVersionUID = -7549748687036051420L;

    @Override
    public void init() {
        // No hacemos nada
    }

    @Override
    protected void beforeCreate(LogCCDTO dto) throws RuleException, BusinessException {
        GosUserDTO user = JSFUtils.instance.getUser();
        dto.setFecOperacion(new Date());
        if (user != null) {
            dto.setTxtUsuario(user.getUsername());
        } else {
            if (StringUtils.isBlank(dto.getTxtUsuario()))
                dto.setTxtUsuario("SISTEMA");
            else
                dto.setTxtUsuario(dto.getTxtUsuario());

        }

        if (StringUtils.isBlank(dto.getTxtOperacion()) || dto.getClase() == null || StringUtils.isBlank(dto.getDescription())) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    "CC_LOG: Faltan datos los campos TxtOperacion, Class  y Description son datos obligatorios");
        }
        dto.setTxtOperacion(dto.getTxtOperacion() + TOKEN + "[ " + dto.getClase().getSimpleName() + " ]: " + TOKEN + dto.getDescription());
        dto.setTxtOperacion(StringUtils.substring(dto.getTxtOperacion(), 0, 1900));
        dto.setTxtDetalle(StringUtils.substring(dto.getTxtDetalle(), 0, 3000));
    }

    public static final LogCCDTO getClienteASLogCCBusiness(ClienteCCDTO dto) {
        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(null);
        log.setCodCliente(String.valueOf(dto.getId()));
        log.setDescription(String.format("Cliente [id: %d sec: %d] ", dto.getId(), dto.getCodSec()));
        return log;
    }

    /**
     * @param dto
     *            <ul>
     *            <li>id</li>
     *            <li>[cliente]</li>
     *            <li>[codSec]</li>
     *            </ul>
     * @return
     */
    public static final LogCCDTO getAbonadoASLogCCBusiness(AbonadosCCDTO dto) {
        LogCCDTO log = new LogCCDTO();
        log.setCodAbonado(String.valueOf(dto.getId()));

        if (dto.getCliente() != null) {
            log.setCodCliente(String.valueOf(dto.getCliente().getId()));
        } else {
            log.setCodCliente("null");
        }

        log.setDescription(String.format("Abonado [id: %d sec: %d] ", dto.getId(), dto.getCodSec()));
        return log;
    }

    public static final LogCCDTO getIncidenciasPasosASLogCCBusiness(IncidenciasPasosSPDTO incidenciasPasos) {
        LogCCDTO log = new LogCCDTO();

        if (incidenciasPasos.getIncidencia().getAbonado() != null //
                && incidenciasPasos.getIncidencia().getAbonado().getId() != null) {
            log.setCodAbonado(String.valueOf(incidenciasPasos.getIncidencia().getAbonado().getId()));
        }

        if (incidenciasPasos.getIncidencia() != null //
                && incidenciasPasos.getIncidencia().getCliente() != null//
                && incidenciasPasos.getIncidencia().getCliente().getId() != null) {
            log.setCodCliente(String.valueOf(incidenciasPasos.getIncidencia().getCliente().getId()));
        } else {
            log.setCodCliente("null");
        }

        log.setDescription(String.format("Incidencia [id: %d sec: %d] ", incidenciasPasos.getIncidencia().getId(), incidenciasPasos.getCodSeq()));
        log.setTxtDetalle(incidenciasPasos.toString());
        return log;
    }
}
