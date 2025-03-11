package es.gossan.gosbilling.cobros.co.business;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.error.ClassIdEnum;
import es.gossan.core.business.error.GenericErrorEnum;
import es.gossan.core.business.error.IClassErrorEnum;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.core.utils.validate.ValidateCCCIBAN;
import es.gossan.gosbilling.cajas.co.business.ICabecerasCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.business.ICajasCOBusiness;
import es.gossan.gosbilling.cajas.co.business.IOperacionesCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CabecerasCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.ConceptosCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.IndOperacionCajaEnum;
import es.gossan.gosbilling.cajas.co.dto.OperacionesCajaCODTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.co.business.IFormaPagoCOBusiness;
import es.gossan.gosbilling.co.dto.FormaPagoCODTO;
import es.gossan.gosbilling.cobros.co.bean.ConceptoCobroEnum;
import es.gossan.gosbilling.cobros.co.bean.OperacionConceptosCajaEnum;
import es.gossan.gosbilling.cobros.co.dto.CanceladoCODTO;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoEnum;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoSubTipoEnum;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;
import es.gossan.gosbilling.comunicaciones.business.IComunicacionesBusiness;
import es.gossan.gosbilling.facturas.bi.bean.TipoDocumentoEnum;
import es.gossan.gosbilling.facturas.bi.dto.FacturaBIDTO;
import es.gossan.gosbilling.facturas.bi.dto.NumSerieBIDTO;
import es.gossan.gosbilling.incidencias.sp.business.IIncidenciasPasosSPBusiness;
import es.gossan.gosbilling.incidencias.sp.dto.IncidenciasPasosSPDTO;
import es.gossan.gosbilling.integracion.paymefy.business.IPaymefyBusiness;
import es.gossan.gosbilling.integration.mq.business.IMessageMQBusiness;
import es.gossan.gosbilling.integration.mq.dto.ConstantesMQ;
import es.gossan.gosbilling.integration.mq.dto.MessageMQDTO;
import es.gossan.gosbilling.integration.mq.dto.QueueMQDTO;
import es.gossan.gosbilling.integration.mq.dto.message.MessagePagoManualDTO;
import es.gossan.gosbilling.log.cc.business.ILogCCBusiness;
import es.gossan.gosbilling.log.cc.business.LogCCBusiness;
import es.gossan.gosbilling.log.cc.dto.LogCCDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import es.gossan.gosbilling.param.sp.bean.EstadosSPEnum;
import es.gossan.gosbilling.permisos.GosPermisosEnum;
import es.gossan.services.dto.paymefy.InvoiceUpdateRequestDTO;
import es.gossan.services.dto.paymefy.PaymefyConstantes;

public class CollectionCOBusiness implements ICollectionCOBusiness {

    private static final Logger logger = Logger.getLogger(CollectionCOBusiness.class);

    private IClienteCCBusiness clienteCCBusiness;
    private ICarteraCOBusiness carteraCOBusiness;
    private ICanceladoCOBusiness canceladoCOBusiness;
    private IIntroCarteraCOBusiness introCarteraCOBusiness;
    private IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private ILogCCBusiness logCCBusiness;
    private ICabecerasCajaCOBusiness cabecerasCajaCOBusiness;
    private IOperacionesCajaCOBusiness operacionesCajaCOBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IPaymefyBusiness paymefyBusiness;
    private IMessageMQBusiness messageMQBusiness;
    private IComunicacionesBusiness comunicacionesBusiness;
    private ICajasCOBusiness cajasCOBusiness;
    private IFormaPagoCOBusiness formaPagoCOBusiness;

    public void init() {
        // No hacemos nada
    }

    private static final String COD_CLIENTE = "codCliente";
    private static final String COD_FORMA_PAGO = "codFormaPago";
    private static final String COD_PROCESO = "codProceso";
    private static final String IMPORTE = "importe";

    public enum ClassErrorEnum implements IClassErrorEnum {
        /**
         * Description: Forma de pago no válida
         */
        ERROR_1001("1001", "Forma de pago no válida"), //

        ;

        private final String code;
        private final String description;

        private ClassErrorEnum(String code, String description) {
            this.code = code;
            this.description = description;
        }

        @Override
        public String getDescription() {
            return description;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return code + ": " + description;
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public void desaplicarFactura(CollectionsCODTO dto) throws BusinessException, RuleException {

        if (dto != null && dto.getNumfactinterno() != null) {
            IntroCarteraCODTO filtro = new IntroCarteraCODTO(dto.getNumfactinterno());
            filtro.setTipDocum(TipoDocumentoEnum.ABONO.getId());
            List<IntroCarteraCODTO> list = introCarteraCOBusiness.find(filtro);
            if (list != null && list.size() == 1) {
                CollectionsCODTO desaplicadto = new CollectionsCODTO();
                desaplicadto.setCodIntroCartera(list.get(0).getId());
                desaplicadto.setCheckBloqueaoCliente(dto.getCheckBloqueaoCliente());
                desaplicarPago(desaplicadto);
            } else {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_DESAPLICAR_ABONO_NO_COBROS));
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, "Faltan parametros");
        }
    }

    /**
     * Si la caja ya se cerró el pago hay que mantenerlo, pero si la caja está abierta hay que eliminarlo
     */
    private void desaplicarPagoActualizarCaja(IntroCarteraCODTO intro) throws BusinessException, RuleException {
        CabecerasCajaCODTO cabeceraCaja = findCabeceraCajaYControlBloqueo();
        if (intro.getCodCabeceraCaja() != null && cabeceraCaja != null) {
            if (cabecerasCajaCOBusiness.estaCabCajaCerrada(new CabecerasCajaCODTO(intro.getCodCabeceraCaja()))) {

                OperacionesCajaCODTO operacion = new OperacionesCajaCODTO();
                operacion.setImpOperacion(intro.getImpHaber() != null ? intro.getImpHaber() : intro.getImpDebe());
                operacion.setCabecera(cabecerasCajaCOBusiness.findById(cabeceraCaja));
                operacion.setConcepto(new ConceptosCajaCODTO(OperacionConceptosCajaEnum.ABONO.getValor()));
                operacion.setIndOperacion(IndOperacionCajaEnum.SALIDA.getValor());
                if (!StringUtils.isBlank(intro.getFactura().getNumFactura())) {
                    operacion.setDescription(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_FACTURA_DESAPLICADA)
                            + intro.getFactura().getNumFactura());
                    operacion.setNumFactura(intro.getFactura().getNumFactura());
                } else {
                    operacion.setDescription(
                            UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_FACTURA_DESAPLICADA) + "-");
                }
                operacionesCajaCOBusiness.create(operacion);
            } else {
                IntroCarteraCODTO introCarteraUpdate = new IntroCarteraCODTO();
                introCarteraUpdate.setCodIntroCartera(intro.getCodIntroCartera());
                introCarteraUpdate.setCodCabeceraCaja(null);
                introCarteraUpdate.setCodCtaPago(null);
                introCarteraCOBusiness.actualizarCaja(introCarteraUpdate);
            }
        }
    }

    private void desaplicarPagoIntroCartera(CollectionsCODTO dto) throws BusinessException {
        IntroCarteraCODTO intro = new IntroCarteraCODTO();
        intro.setCodIntroCartera(dto.getCodIntroCartera());
        intro.setIndDesaplicado(dto.getIndDesaplicacion() != null ? dto.getIndDesaplicacion().longValue() : 1l);
        intro.setFecDesaplicacion(dto.getFecDesaplicacion() != null ? dto.getFecDesaplicacion() : new Date());
        intro.setTxtObsDesaplicado(StringUtils.trim(dto.getTxtObservaciones()));
        intro.setCodCtaDesaplicado(dto.getCodCtaDesaplicado());
        introCarteraCOBusiness.updateIntroCarteraDesplicar(intro);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public long desaplicarPago(CollectionsCODTO dto) throws BusinessException, RuleException {

        Long resultadoReturn = 0l;

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.DESAPLICAR_FACTURA)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (dto != null && dto.getCodIntroCartera() != null) {

            if (dto.getCheckBloqueaoCliente() == null) {
                dto.setCheckBloqueaoCliente(Boolean.TRUE);
            }

            synchronized (CollectionCOBusiness.class) {

                IntroCarteraCODTO intro = new IntroCarteraCODTO();
                intro.setCodIntroCartera(dto.getCodIntroCartera());
                intro = introCarteraCOBusiness.findById(intro);

                // Recuperamos el cliente
                ClienteCCDTO cliente = new ClienteCCDTO(intro.getCodCliente());
                cliente = clienteCCBusiness.findById(cliente);

                // check: obtenemos los datos del cliente y validamos que tenga permisos
                if (Boolean.TRUE.equals(dto.getCheckBloqueaoCliente())
                        && clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(intro.getCodCliente())) > 0) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_CLIENTE_BLOQUEADO,
                            String.valueOf((intro.getFactura() == null ? null : intro.getFactura().getId())), String.valueOf(intro.getCodCliente())));
                }

                Long resultado = 0l;

                if (intro.getCodOrigenIntroSubtipo() != null
                        && intro.getCodOrigenIntroSubtipo() == CodigoProcesoPagoSubTipoEnum.IMPORTE_COBRO_ADICIONAL.getId()) {

                    desaplicarPagoActualizarCaja(intro);

                    desaplicarPagoIntroCartera(dto);

                    resultadoReturn = resultado; // Simulo el return de be-gossan
                } else {
                    // check: esta en deuda
                    Long indDesaplicado = introCarteraCOBusiness
                            .obtenerIndDesaplicado(new IntroCarteraCODTO().setCodIntroCarteraObject(dto.getCodIntroCartera()));

                    if (indDesaplicado != null && indDesaplicado.longValue() == 0) {

                        List<CanceladoCODTO> list = null;
                        CarteraCODTO cartera = null;
                        CanceladoCODTO deudaCancelada = null;

                        list = canceladoCOBusiness.obtenerDeudaCancelada(new CanceladoCODTO(dto.getCodIntroCartera()));

                        // check: existen los dos movimientos de pago
                        if (list != null && list.size() == 2) {
                            deudaCancelada = list.get(0);

                            if (deudaCancelada.getCodConcepto() == null
                                    || deudaCancelada.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue()) {
                                deudaCancelada = list.get(1);
                            }

                            // 1 comprobar que exista
                            cartera = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(deudaCancelada.getCodIntroCartera()));

                            if (cartera != null && cartera.getId() != null) {
                                // caso existe: hacemos un update de la suma

                                if (cartera.getCodConcepto() != null && cartera.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue()) {
                                    // caso es un abono o una factura normal pero con codigo concepto abono..
                                    // ha dejado cantidad de deuda
                                    // el importe a desaplicar es introcartera.impDeuda
                                    if (cartera.getImpDebe() != null && cartera.getImpDebe() > 0) {
                                        // comparamos con la cantidad a desaplicar
                                        if (cartera.getImpDebe() > deudaCancelada.getImpDebe()) {
                                            cartera.setImpDebe(cartera.getImpDebe() - deudaCancelada.getImpDebe());
                                            cartera.setImpHaber(0d);
                                        } else {
                                            cartera.setImpHaber(deudaCancelada.getImpDebe() - cartera.getImpDebe());
                                            cartera.setImpDebe(0d);
                                        }
                                    } else {
                                        // hay cantidad a cuenta del cliente
                                        cartera.setImpDebe(0d);
                                        cartera.setImpHaber(cartera.getImpHaber() + deudaCancelada.getImpDebe());
                                    }
                                } else {
                                    // es cargo, el importe a desaplicar es introcartera.impHaber
                                    if (cartera.getImpHaber() != null && cartera.getImpHaber() > 0) {
                                        if (cartera.getImpHaber() > deudaCancelada.getImpHaber()) {
                                            cartera.setImpHaber(cartera.getImpHaber() - deudaCancelada.getImpDebe());
                                            cartera.setImpDebe(0d);
                                        } else {
                                            cartera.setImpHaber(0d);
                                            cartera.setImpDebe(deudaCancelada.getImpDebe() - cartera.getImpHaber());
                                        }
                                    } else {
                                        cartera.setImpHaber(0d);
                                        cartera.setImpDebe(cartera.getImpDebe() + deudaCancelada.getImpHaber());
                                    }
                                }

                                cartera.setImpSaldo(Math.abs((cartera.getImpDebe() != null ? cartera.getImpDebe() : 0d)
                                        - (cartera.getImpHaber() != null ? cartera.getImpHaber() : 0d)));
                                carteraCOBusiness.updateImporte(cartera);
                            } else {
                                // caso no existe se crea
                                cartera = new CarteraCODTO();
                                cartera.setId(deudaCancelada.getCodIntroCartera());
                                cartera.setCodCliente(deudaCancelada.getCodCliente());
                                cartera.setCodAbonado(deudaCancelada.getCodAbonado());
                                cartera.setFactura(new FacturaBIDTO());
                                cartera.getFactura().setId(deudaCancelada.getNumFacInterno());
                                cartera.getFactura().setNumFactura(deudaCancelada.getNumFactura());
                                cartera.setTipDocum(deudaCancelada.getTipDocum());
                                cartera.setCodCentremi(deudaCancelada.getCodCentremi());
                                cartera.setCodConcepto(deudaCancelada.getCodConcepto());

                                if (deudaCancelada.getTipDocum() != null
                                        && deudaCancelada.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
                                    cartera.setImpDebe(0d);
                                    cartera.setImpHaber(deudaCancelada.getImpDebe());
                                    cartera.setImpSaldo(deudaCancelada.getImpDebe());
                                } else {
                                    cartera.setImpDebe(deudaCancelada.getImpDebe());
                                    cartera.setImpHaber(0d);
                                    cartera.setImpSaldo(deudaCancelada.getImpDebe());
                                }

                                cartera.setFecEfectividad(deudaCancelada.getFecEfectividad());
                                cartera.setFecAntiguedad(dto.getFecDesaplicacion() != null ? dto.getFecDesaplicacion() : new Date());
                                cartera.setFecVencimiento(deudaCancelada.getFecVencimiento());
                                cartera.setFecGeneracion(null);
                                cartera.setIndRefinanciacion(deudaCancelada.getIndRefinanciacion());

                                IntroCarteraCODTO movPago = new IntroCarteraCODTO();
                                movPago.setCodIntroCartera(dto.getCodIntroCartera());
                                movPago = introCarteraCOBusiness.findById(movPago);

                                String titular = titular(cliente);

                                if (movPago != null && !StringUtils.isBlank(movPago.getTxtNumformatopago())) {
                                    cartera.setTxtTitular(StringUtils.isBlank(movPago.getTxtTitular()) ? titular : movPago.getTxtTitular());
                                    cartera.setTxtNumformatopago(movPago.getTxtNumformatopago());
                                    cartera.setIndFormapago(movPago.getIndFormapago());
                                } else {
                                    if (cliente != null) {
                                        cartera.setTxtTitular(titular);
                                        cartera.setIndFormapago(cliente.getFormapago().getId());
                                        cartera.setTxtNumformatopago(cliente.getTxtNumformatopago());
                                    }
                                }

                                carteraCOBusiness.create(cartera);
                            }

                            // borramos cancelado
                            canceladoCOBusiness.delete(new CanceladoCODTO().setIdObject(deudaCancelada.getId()));

                            // caso que sea una amorización o abono
                            if ((intro.getCodOrigenIntro().intValue() == CodigoProcesoPagoEnum.AMORTIZACION.getId()
                                    || intro.getCodOrigenIntro().intValue() == CodigoProcesoPagoEnum.ABONO.getId()) && list != null
                                    && list.size() == 2) {
                                CanceladoCODTO abonoCancelado = list.get(0);
                                if (abonoCancelado.getCodConcepto() == null
                                        || abonoCancelado.getCodConcepto().longValue() != ConceptoCobroEnum.ABONO.getValue()) {
                                    abonoCancelado = list.get(1);
                                }

                                // buscamos el abono en cartera.
                                cartera = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(abonoCancelado.getCodIntroCartera()));
                                if (cartera == null) {
                                    if (intro.getCodRefCartera() != null) {
                                        cartera = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(intro.getCodRefCartera()));
                                    }
                                    if (cartera == null && abonoCancelado.getNumFacInterno() != null && abonoCancelado.getNumFacInterno() != 0) {
                                        List<CarteraCODTO> tmpList = carteraCOBusiness.find(new CarteraCODTO(abonoCancelado.getNumFacInterno()));
                                        if (tmpList != null && !tmpList.isEmpty()) {
                                            cartera = tmpList.get(0);
                                        }
                                    }
                                }

                                if (cartera != null) {
                                    cartera.setImpDebe(0d);
                                    cartera.setImpHaber(cartera.getImpHaber() + abonoCancelado.getImpHaber());
                                    cartera.setImpSaldo(cartera.getImpHaber());
                                    carteraCOBusiness.updateImporte(cartera);
                                } else {

                                    // caso no existe se crea
                                    cartera = new CarteraCODTO();
                                    if (intro.getCodOrigenIntro().intValue() == CodigoProcesoPagoEnum.AMORTIZACION.getId()
                                            && intro.getCodRefCartera() != null) {
                                        cartera.setId(intro.getCodRefCartera());
                                    } else {
                                        cartera.setId(abonoCancelado.getCodIntroCartera());
                                    }
                                    cartera.setCodCliente(abonoCancelado.getCodCliente());
                                    cartera.setCodAbonado(abonoCancelado.getCodAbonado());
                                    cartera.setFactura(new FacturaBIDTO());
                                    cartera.getFactura().setId(abonoCancelado.getNumFacInterno());
                                    cartera.getFactura().setNumFactura(abonoCancelado.getNumFactura());
                                    cartera.setCodCentremi(abonoCancelado.getCodCentremi());
                                    cartera.setCodConcepto(abonoCancelado.getCodConcepto());
                                    cartera.setTipDocum(abonoCancelado.getTipDocum());
                                    cartera.setImpDebe(0d);
                                    cartera.setImpHaber(abonoCancelado.getImpDebe());
                                    cartera.setImpSaldo(abonoCancelado.getImpDebe());
                                    cartera.setFecEfectividad(abonoCancelado.getFecEfectividad());
                                    cartera.setFecAntiguedad(abonoCancelado.getFecAntiguedad());
                                    cartera.setFecVencimiento(abonoCancelado.getFecVencimiento());
                                    cartera.setFecGeneracion(null);

                                    if (intro != null && !StringUtils.isBlank(intro.getTxtNumformatopago())) {
                                        cartera.setTxtTitular(intro.getTxtTitular());
                                        cartera.setTxtNumformatopago(intro.getTxtNumformatopago());
                                        cartera.setIndFormapago(intro.getIndFormapago());
                                    } else {
                                        if (cliente != null) {
                                            cartera.setTxtTitular(titular(cliente));
                                            cartera.setIndFormapago(cliente.getFormapago().getId());
                                            cartera.setTxtNumformatopago(cliente.getTxtNumformatopago());
                                        }
                                    }

                                    carteraCOBusiness.create(cartera);
                                }
                            }
                            // fin caso amortización

                            // gestion de cajas
                            desaplicarPagoActualizarCaja(intro);

                            desaplicarPagoIntroCartera(dto);

                            resultado = cartera.getId();
                        } else {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, String.format(
                                    "Error al obtener la deuda en coCandelado para codIntroCartera %s. Las causas del error pueden ser que, no se han encontrado datos o, no se han encontrados los dos registos generados en el pago con el mismo numEjecucion.",
                                    dto.getCodIntroCartera()));
                        }

                        LogCCDTO log = new LogCCDTO();

                        log.setClase(CollectionCOBusiness.class);

                        if (cartera != null && cartera.getCodCliente() != null) {
                            log.setCodCliente(String.valueOf(cartera.getCodCliente()));
                        } else {
                            log.setCodCliente(String.valueOf(dto.getCodCliente()));
                        }

                        log.setTxtOperacion(LogCCBusiness.OPERACION.DESAPLICAR.name());
                        log.setDescription("[c intro cartera: " + dto.getCodIntroCartera() + "] RESULTADO:  " + resultado);

                        logCCBusiness.create(log);
                    }

                    resultadoReturn = resultado; // Simulo el return de be-gossan
                }
            }
        }

        return resultadoReturn;
    }

    private String titular(ClienteCCDTO cliente) {
        StringBuilder titular = new StringBuilder();
        if (cliente != null) {
            if (!StringUtils.isBlank(cliente.getTxtNombre())) {
                titular.append(cliente.getTxtNombre());
            }
            if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                titular.append(" ").append(cliente.getTxtApellido());
            }
            if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                titular.append(" ").append(cliente.getTxtLastApellido());
            }
        }
        return titular.toString();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long ingresoACuenta(CollectionsCODTO dto) throws BusinessException, RuleException {
        Long codCartera = null;
        if (dto != null) {

            if (dto.getCodCliente() == null)
                throw new BusinessException(ClassIdEnum.CLASS_0012, GenericErrorEnum.ERROR_0002, COD_CLIENTE);

            if (dto.getCodFormaPago() == null)
                throw new BusinessException(ClassIdEnum.CLASS_0012, GenericErrorEnum.ERROR_0002, COD_FORMA_PAGO);

            if (dto.getCodProceso() == null)
                throw new BusinessException(ClassIdEnum.CLASS_0012, GenericErrorEnum.ERROR_0002, COD_PROCESO);

            if (dto.getImporte() == null)
                throw new BusinessException(ClassIdEnum.CLASS_0012, GenericErrorEnum.ERROR_0002, IMPORTE);

            IntroCarteraCODTO intro = new IntroCarteraCODTO();

            intro.setCodAbonado(null);
            intro.setCodCliente(dto.getCodCliente());
            intro.setCodIncidencia(null);
            intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.INGRESO_A_CUENTA.getId());

            if (dto.getCodProcesoSubtipo() == null) {
                if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_MANUAL.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_EFECTIVO.getId());
                } else if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_TARJETA.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_TARJETA.getId());
                } else if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_TRANSFERENCIA.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_TRANSFERENCIA.getId());
                } else if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_CHEQUE.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_CHEQUE.getId());
                } else if (dto.getCodProceso() == CodigoProcesoPagoEnum.STRIPE.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.STRIPE.getId());
                } else if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAYPAL.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAYPAL.getId());
                } else if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAYME.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAYME.getId());
                } else {
                    throw new BusinessException(ClassIdEnum.CLASS_0012, ClassErrorEnum.ERROR_1001);
                }
            } else {
                intro.setCodOrigenIntroSubtipo((long) dto.getCodProcesoSubtipo());
            }

            intro.setCodRemesa(null);
            intro.setFactura(new FacturaBIDTO(0l));
            intro.getFactura().setNumFactura(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_ERROR_AMORTIZAR_OP));
            intro.setFecDesaplicacion(null);
            intro.setFecIntro(new Date());
            intro.setTipDocum(TipoDocumentoEnum.ABONO.getId());
            intro.setImpDebe(0d);
            intro.setImpHaber(Math.abs(dto.getImporte()));
            intro.setImpImporte(intro.getImpHaber());
            intro.setIndContable(null);
            intro.setIndDesaplicado(0l);
            intro.setIndFormapago(dto.getCodFormaPago());
            intro.setTxtNumformatopago(dto.getTxtFormaPago());
            intro.setIndRefinanciacion(0l);
            intro.setTxtFicheroConta(null);
            intro.setTxtObservaciones(dto.getTxtObservaciones());
            intro.setTxtTitular(dto.getTitular());

            if (intro.getCodOrigenIntroSubtipo().intValue() == CodigoProcesoPagoSubTipoEnum.PAGO_EFECTIVO.getId()) {
                CabecerasCajaCODTO cabeceraCaja = findCabeceraCajaYControlBloqueo();

                if (cabeceraCaja != null) {
                    intro.setCodCabeceraCaja(cabeceraCaja.getId());
                    intro.setCodCtaPago(cajasCOBusiness.findById(cabeceraCaja.getCaja()).getCodCtaContable());
                }
            } else {
                intro.setCodCabeceraCaja(null);
                intro.setCodCtaPago(null);
            }

            CarteraCODTO cartera = new CarteraCODTO();

            cartera.setCodCliente(dto.getCodCliente());
            cartera.setCodAbonado(null);
            cartera.setFactura(intro.getFactura());
            cartera.setTipDocum(intro.getTipDocum());
            cartera.setCodCentremi(null);
            cartera.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
            cartera.setImpDebe(0d);
            cartera.setImpHaber(intro.getImpHaber());
            cartera.setImpSaldo(intro.getImpHaber());
            cartera.setFecAntiguedad(new Date());
            cartera.setTxtTitular(dto.getTitular());
            cartera.setIndFormapago(dto.getCodFormaPago());
            cartera.setTxtNumformatopago(dto.getTxtFormaPago());
            cartera.setFecEfectividad(intro.getFecIntro());
            cartera.setFecVencimiento(intro.getFecIntro());

            try {
                introCarteraCOBusiness.create(intro);
                cartera.setId(intro.getCodIntroCartera());
                carteraCOBusiness.create(cartera);
                codCartera = cartera.getId();
            } catch (RuleException re) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, re);
            }

            LogCCDTO log = new LogCCDTO();

            log.setClase(CollectionCOBusiness.class);
            log.setCodCliente(String.valueOf(dto.getCodCliente()));
            log.setTxtOperacion(LogCCBusiness.OPERACION.INGRESO_A_CUENTA.name());
            log.setDescription("Ingreso a Cuenta [ codIntro: " + cartera.getId() + "] ");

            logCCBusiness.create(log);
        }

        return codCartera;
    }

    /**
     * Cuando el usuario decide amortizar una deuda el sistema intentan buscar el abono de esa deuda, si existe y se ajusta a la cantidad se realiza
     * se paga y se mete en cartera, si no se hace un pago de esa parte y se busca en el resto de abonos pendietes para ir pagando, cada abono produce
     * un pago de la deuda.
     * 
     * Las amortizaciones no van a caja.
     * 
     * @param dto
     *            {codIntroCartera, codCliente, ?numfactinterno, ?numFact, ?soloAbonoFactura, ?tipDocum, ?txtObservaciones)
     * @return Double Devuelve el importe amortizado
     * @throws BusinessException
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double amortizar(CollectionsCODTO dto) throws BusinessException {
        IntroCarteraCODTO intro = null;
        StringBuilder sbuild = new StringBuilder();
        Double impDeuda = null;
        CarteraCODTO deuda = null;
        CarteraCODTO deudaOriginal = null;
        Double impDeudaInicial = null;

        try {
            if (dto != null && dto.getCodIntroCartera() != null) {
                synchronized (CollectionCOBusiness.class) {

                    dto.setCodProceso(CodigoProcesoPagoEnum.AMORTIZACION.getId());

                    deuda = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(dto.getCodIntroCartera()));

                    // comprobar que es un deuda en cartera
                    if (deuda != null && deuda.getImpDebe() != null && deuda.getImpDebe() > 0) {
                        deudaOriginal = UtilsEnum.instance.clone(deuda);
                        // buscar en cartera abonos pendientes (obtener listado ordenado por fecha) (Primero intentar anular con la factura)
                        // carteraCOBusiness.
                        impDeudaInicial = deuda.getImpDebe();
                        impDeuda = deuda.getImpDebe();
                        CarteraCODTO abonoDeuda = null;

                        List<CarteraCODTO> listAbonos = null;
                        if (deuda.getFactura() != null && deuda.getFactura().getId() != null) {
                            listAbonos = carteraCOBusiness.obtenerAbonoCarteraPorIDFactura(deuda);
                            if (listAbonos != null && !listAbonos.isEmpty())
                                abonoDeuda = listAbonos.get(0);

                            if (abonoDeuda != null && abonoDeuda.getImpHaber() != null && abonoDeuda.getImpHaber() > 0) {
                                impDeuda = impDeuda - abonoDeuda.getImpHaber();
                                sbuild.append(abonoDeuda.getFactura() != null && !StringUtils.isBlank(abonoDeuda.getFactura().getNumFactura())
                                        ? abonoDeuda.getFactura().getNumFactura()
                                        : "");
                            }
                        }

                        // importe abono es sufuciente
                        if (impDeuda == 0) {
                            // 2 Insertamos en co_intro
                            intro = genIntroCarteraAmortizar(dto, abonoDeuda);
                            IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);
                            carteraCOBusiness.deleteByIntroCartera(abonoDeuda);
                            carteraCOBusiness.deleteByIntroCartera(deuda);
                            Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                            canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                            canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));

                            // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                            createMessagePago(deudaOriginal, introCarteraCreada);
                        } else {
                            if (impDeuda < 0) { // sobra importe del abono de la factura

                                carteraCOBusiness.deleteByIntroCartera(deuda);
                                abonoDeuda.setImpDebe(0d);
                                abonoDeuda.setImpHaber(abonoDeuda.getImpHaber() - deuda.getImpDebe());
                                abonoDeuda.setImpSaldo(abonoDeuda.getImpHaber());
                                carteraCOBusiness.updateImporte(abonoDeuda);

                                abonoDeuda.setImpDebe(0d);
                                abonoDeuda.setImpHaber(deuda.getImpDebe());
                                abonoDeuda.setImpSaldo(deuda.getImpDebe());
                                intro = genIntroCarteraAmortizar(dto, abonoDeuda);
                                IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);

                                // preparamos para cancelado
                                Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));

                                // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                                createMessagePago(deudaOriginal, introCarteraCreada);
                            } else {
                                // no existe el abono o la deuda es mayor, se buscará en otros abonos para completar la operación

                                if (abonoDeuda != null) {
                                    // da igual de lo que sea de la deuda es superior y se paga lo q tiene el abono, el resto está en impDeuda
                                    carteraCOBusiness.deleteByIntroCartera(abonoDeuda);
                                    // carteraCOBusiness.delete(deuda); --> no se borrará de cartera hasta que impDeuda sea 0<=
                                    listAbonos.remove(abonoDeuda);

                                    intro = genIntroCarteraAmortizar(dto, abonoDeuda);
                                    IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);

                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                    deuda.setImpDebe(abonoDeuda.getImpHaber());
                                    deuda.setImpSaldo(abonoDeuda.getImpHaber());
                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));

                                    // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                                    createMessagePago(deudaOriginal, introCarteraCreada);
                                }

                                if (!Boolean.TRUE.equals(dto.getSoloAbonoFactura())) {
                                    List<CarteraCODTO> abonos;

                                    if (dto.getTipDocum() != null
                                            && TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId() == dto.getTipDocum().longValue()) {
                                        abonos = carteraCOBusiness
                                                .obtenerDarkSideCarteraPorCliente(new CarteraCODTO().setCodClienteObject(dto.getCodCliente()));
                                    } else {
                                        abonos = carteraCOBusiness
                                                .obtenerAbonoCarteraPorCliente(new CarteraCODTO().setCodClienteObject(dto.getCodCliente()));
                                    }

                                    if (listAbonos != null && !listAbonos.isEmpty())
                                        abonos.addAll(0, listAbonos);

                                    if (abonos != null && !abonos.isEmpty()) {
                                        double cantidadPendiente;
                                        for (CarteraCODTO item : abonos) {
                                            cantidadPendiente = impDeuda - item.getImpHaber();
                                            if (cantidadPendiente == 0) {
                                                // paga la deuda justo
                                                carteraCOBusiness.deleteByIntroCartera(item);

                                                intro = genIntroCarteraAmortizar(dto, item);
                                                IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);

                                                Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                deuda.setImpDebe(impDeuda);
                                                deuda.setImpSaldo(0d);
                                                canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                impDeuda = 0d;

                                                // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                                                createMessagePago(deudaOriginal, introCarteraCreada);
                                                break;
                                            } else {
                                                if (cantidadPendiente > 0) {
                                                    // falta mas importe por abonar
                                                    carteraCOBusiness.deleteByIntroCartera(item);

                                                    intro = genIntroCarteraAmortizar(dto, item);
                                                    IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);

                                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                    deuda.setImpDebe(item.getImpHaber());
                                                    deuda.setImpSaldo(item.getImpHaber());
                                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                    impDeuda = cantidadPendiente;

                                                    // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                                                    createMessagePago(deudaOriginal, introCarteraCreada);
                                                } else {
                                                    // sobra importe

                                                    item.setImpDebe(0d);
                                                    item.setImpHaber(item.getImpHaber() - impDeuda);
                                                    item.setImpSaldo(item.getImpHaber());
                                                    carteraCOBusiness.updateImporte(item);

                                                    // preparamos para introcartera
                                                    item.setImpHaber(impDeuda);
                                                    item.setImpDebe(0d);
                                                    intro = genIntroCarteraAmortizar(dto, item);
                                                    IntroCarteraCODTO introCarteraCreada = introCarteraCOBusiness.create(intro);

                                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                    deuda.setImpDebe(impDeuda);
                                                    deuda.setImpHaber(0d);
                                                    deuda.setImpSaldo(impDeuda);
                                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                    impDeuda = 0d;

                                                    // Establezco en los datos de pago el importe amortizado y creo el mensaje de pago.
                                                    createMessagePago(deudaOriginal, introCarteraCreada);
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                }
                                if (impDeuda <= 0) {
                                    carteraCOBusiness.deleteByIntroCartera(deuda);
                                } else {
                                    deuda.setImpDebe(impDeuda);
                                    deuda.setImpSaldo(impDeuda);
                                    carteraCOBusiness.updateImporte(deuda);
                                }
                            }
                        }

                        LogCCDTO log = new LogCCDTO();

                        log.setClase(CollectionCOBusiness.class);
                        log.setCodCliente(String.valueOf(dto.getCodCliente()));
                        log.setTxtOperacion(LogCCBusiness.OPERACION.AMORTIZAR.name());
                        log.setDescription(
                                "[ cliente: " + dto.getCodCliente() + "; cic:" + dto.getCodIntroCartera() + "; nf:" + dto.getNumfactinterno() + "] ");

                        logCCBusiness.create(log);
                    }
                }
            }

            double impAmortizado;

            if (impDeuda == null) {
                impAmortizado = 0d;
            } else if (impDeuda <= 0) {
                impAmortizado = impDeudaInicial;
            } else {
                impAmortizado = impDeudaInicial - impDeuda;
            }

            if (impAmortizado > 0) {
                dto.setImporte(impAmortizado);
            }

            return impAmortizado;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    /**
     * @param dto
     * @param cartera
     * @return
     */
    private IntroCarteraCODTO genIntroCarteraAmortizar(CollectionsCODTO dto, CarteraCODTO cartera) {
        IntroCarteraCODTO intro = new IntroCarteraCODTO();

        intro.setCodCliente(cartera.getCodCliente() != null ? cartera.getCodCliente() : 0l);
        intro.setCodAbonado(cartera.getCodAbonado() != null ? cartera.getCodAbonado() : 0l);
        if (cartera.getFactura() != null) {
            intro.setFactura(cartera.getFactura());
        } else {
            intro.setFactura(new FacturaBIDTO());
            intro.getFactura().setId(null);
            intro.getFactura().setNumFactura(null);
        }

        intro.setCodRefCartera(cartera.getId());
        intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.AMORTIZACION.getId());
        intro.setTipDocum(cartera.getTipDocum());
        intro.setImpDebe(0d);
        // uno de los dos siempre será 0
        intro.setImpHaber(Math.abs(cartera.getImpDebe() - cartera.getImpHaber()));
        intro.setImpImporte(cartera.getImpHaber());
        intro.setIndFormapago(cartera.getIndFormapago());
        intro.setIndDesaplicado(0l);
        intro.setIndRefinanciacion(0l);

        intro.setTxtObservaciones(dto.getTxtObservaciones());
        intro.setNumFacturaAbonada(!StringUtils.isBlank(dto.getNumFact()) ? dto.getNumFact() : "");

        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null) {
            intro.setUsuario(user.getUsername());
        }

        intro.setFecIntro(new Date());
        intro.setCodCabeceraCaja(null);
        return intro;
    }

    private CanceladoCODTO genCanceladoAmortizar(CarteraCODTO deuda, Long numEjecucion) {
        CanceladoCODTO cancelado = new CanceladoCODTO(deuda.getId());
        cancelado.setId(numEjecucion);
        cancelado.setCodCliente(deuda.getCodCliente());
        cancelado.setCodAbonado(deuda.getCodAbonado());
        if (deuda.getFactura() != null) {
            cancelado.setNumFacInterno(deuda.getFactura().getId());
            cancelado.setNumFactura(deuda.getFactura().getNumFactura());
        } else {
            cancelado.setNumFacInterno(null);
            cancelado.setNumFactura(null);
        }
        cancelado.setTipDocum(deuda.getTipDocum());
        cancelado.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
        cancelado.setIndRefinanciacion(deuda.getIndRefinanciacion());
        cancelado.setImpDebe(deuda.getImpDebe());
        cancelado.setImpHaber(deuda.getImpDebe());
        cancelado.setImpSaldo(0d);
        cancelado.setFecEfectividad(new Date());
        cancelado.setFecAntiguedad(new Date());
        cancelado.setFecVencimiento(new Date());
        cancelado.setFecPago(new Date());
        return cancelado;
    }

    private CanceladoCODTO genIntroCanceladoAmortizar(IntroCarteraCODTO deuda, Long numEjecucion) {
        CanceladoCODTO cancelado = new CanceladoCODTO(deuda.getCodIntroCartera());
        cancelado.setId(numEjecucion);
        cancelado.setCodCliente(deuda.getCodCliente());
        cancelado.setCodAbonado(deuda.getCodAbonado());
        if (deuda.getFactura() != null) {
            cancelado.setNumFacInterno(deuda.getFactura().getId());
            cancelado.setNumFactura(deuda.getFactura().getNumFactura());
        } else {
            cancelado.setNumFacInterno(null);
            cancelado.setNumFactura(null);
        }
        cancelado.setTipDocum(deuda.getTipDocum());
        cancelado.setCodConcepto(ConceptoCobroEnum.ABONO.getValue());
        cancelado.setImpDebe(deuda.getImpHaber());
        cancelado.setImpHaber(deuda.getImpHaber());
        cancelado.setImpSaldo(0d);
        cancelado.setFecEfectividad(new Date());
        cancelado.setFecAntiguedad(new Date());
        cancelado.setFecVencimiento(new Date());
        cancelado.setFecPago(new Date());
        return cancelado;
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double refinanciarDeuda(CollectionsCODTO dto) throws BusinessException, RuleException {
        Double resultado = null;
        try {
            if (dto != null && dto.getDeuda() != null && !dto.getDeuda().isEmpty() && dto.getNumMeses() != null) {

                synchronized (CollectionCOBusiness.class) {

                    FormaPagoCODTO formapago = formaPagoCOBusiness.findById(new FormaPagoCODTO(dto.getCodFormaPago()));
                    if (formapago == null) {
                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO,
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_BUSINESS_CARTERA_FIELD_FORMA_PAGO)));
                    }

                    if (formapago.getCodBancoN19() != null && formapago.getCodN19().intValue() > 0
                            && (StringUtils.isBlank(dto.getTxtFormaPago()) || !ValidateCCCIBAN.instance.validarIBAN(dto.getTxtFormaPago()))) {
                        throw new RuleException(
                                UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_VALID_OBLIGATORIO, "NCC"));
                    }

                    Double total = 0.0;
                    StringBuilder sbuild = new StringBuilder();

                    Long codigoRefinanciacion = carteraCOBusiness.obtenerIdentificadorRefinanciacion();

                    for (CarteraCODTO c : dto.getDeuda()) {
                        c = carteraCOBusiness.findById(c);
                        if (c == null)
                            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FAIL));

                        total += c.getImpDebe();
                        sbuild.append(String.valueOf(c.getId())).append(", ");
                        introCarteraCOBusiness.updateRefinanciacion(
                                new IntroCarteraCODTO().setCodIntroCarteraObject(c.getId()).setIndRefinanciacionObject(codigoRefinanciacion));
                        carteraCOBusiness.deleteByIntroCartera(c);

                        avanzarIncidencia(c);
                    }

                    // finalmente preparamos la nueva deuda.
                    IntroCarteraCODTO intro = new IntroCarteraCODTO();

                    intro.setCodAbonado(null);
                    intro.setCodCabeceraCaja(null);
                    intro.setCodCliente(dto.getCodCliente());
                    intro.setCodIncidencia(null);
                    intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.REFINANCIACION.getId());
                    intro.setCodRemesa(null);
                    intro.setFactura(new FacturaBIDTO());
                    intro.setFecDesaplicacion(null);
                    intro.setFecIntro(new Date());
                    intro.setTipDocum(TipoDocumentoEnum.NO_FACTURABLE.getId());
                    intro.setImpDebe((double) Math.round((total / dto.getNumMeses()) * 100) / 100);
                    intro.setImpHaber(0d);
                    intro.setImpImporte(intro.getImpDebe());
                    intro.setIndContable(null);
                    intro.setIndDesaplicado(0l);
                    intro.setIndFormapago(dto.getCodFormaPago());
                    intro.setTxtNumformatopago(dto.getTxtFormaPago());
                    intro.setIndRefinanciacion(0l);
                    intro.setTxtFicheroConta(null);
                    intro.setTxtObservaciones(null);

                    CarteraCODTO cartera = new CarteraCODTO();

                    cartera.setCodCliente(dto.getCodCliente());
                    cartera.setCodAbonado(null);
                    cartera.setFactura(intro.getFactura());
                    cartera.setTipDocum(intro.getTipDocum());
                    cartera.setCodCentremi(null);
                    cartera.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
                    cartera.setImpDebe(intro.getImpDebe());
                    cartera.setImpHaber(0d);
                    cartera.setImpSaldo(cartera.getImpDebe());
                    cartera.setFecAntiguedad(new Date());
                    cartera.setFecGeneracion(new Date());
                    cartera.setTxtTitular(dto.getTitular());
                    cartera.setIndFormapago(dto.getCodFormaPago());
                    cartera.setTxtNumformatopago(dto.getTxtFormaPago());
                    cartera.setIndRefinanciacion(codigoRefinanciacion);

                    GregorianCalendar gc = new GregorianCalendar();
                    gc.setTime(dto.getFecIni());
                    for (int i = 0; i < dto.getNumMeses(); i++) {

                        if (i == dto.getNumMeses() - 1) {
                            intro.setImpDebe((double) Math.round((total - (intro.getImpDebe() * (dto.getNumMeses() - 1))) * 100) / 100);
                            intro.setImpImporte(intro.getImpDebe());
                            cartera.setImpDebe(intro.getImpDebe());
                            cartera.setImpSaldo(intro.getImpDebe());
                        }

                        if (i > 0) {
                            gc.add(Calendar.MONTH, +1);
                        }
                        intro.setFecIntro(UtilsEnum.instance.limpiarFecha(gc.getTime()));
                        cartera.setFecEfectividad(intro.getFecIntro());
                        cartera.setFecGeneracion(intro.getFecIntro());
                        cartera.setFecVencimiento(intro.getFecIntro());

                        intro.getFactura()
                                .setNumFactura(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_TEXTO_REFINANCIACION,
                                        String.valueOf(codigoRefinanciacion), String.valueOf(i + 1), String.valueOf(dto.getNumMeses())));

                        introCarteraCOBusiness.create(intro);
                        cartera.setId(intro.getCodIntroCartera());
                        carteraCOBusiness.create(cartera);
                    }

                    LogCCDTO log = new LogCCDTO();

                    log.setClase(CollectionCOBusiness.class);
                    log.setCodCliente(String.valueOf(dto.getCodCliente()));
                    log.setTxtOperacion(LogCCBusiness.OPERACION.REFINANCIAR.name());
                    log.setDescription("Refinanciar [ nf: " + sbuild.toString() + "; fpago:"
                            + (dto.getCodFormaPago() != null ? String.valueOf(dto.getCodFormaPago()) : "null") + "; ccc:"
                            + (StringUtils.isBlank(dto.getTxtFormaPago()) ? dto.getTxtFormaPago() : "null") + "] ");

                    logCCBusiness.create(log);
                }
            }
        } catch (RuleException | BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO,
                    new Exception(dto != null ? UtilsEnum.instance.toStringObject(dto) : " dto <- null", e));
        }

        return resultado;
    }

    /**
     * @throws BusinessException
     * @throws RuleException
     * @deprecated Cuando Parlem deje de usar la versión legacy de Paymefy se puede eliminar
     */
    @Deprecated
    private void paymefy(CollectionsCODTO dto, CarteraCODTO cartera) throws BusinessException, RuleException {
        InvoiceUpdateRequestDTO invoiceUpdateRequest;
        ErrorDTO err;
        ParamGSDTO param;
        String urlServicio = null;
        String apiToken = null;
        Double deuda;
        Long customerId;

        // Si existe la URL de la V1 del API de Paymefy, quiere decir que la versión legacy no se está usando, en ese caso los pagos manuales se están
        // gestionando procesando en MQ
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAYMEFY_V1_URL);
        if (param != null && StringUtils.isNotBlank(param.getValor())) {
            return;
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAYMEFY_GOSBILLING);
        if (param == null || StringUtils.isBlank(param.getValor())) {
            return;
        }

        if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_BANCARIO.getId() || dto.getCodProceso() == CodigoProcesoPagoEnum.PAYME.getId()) {
            return;
        }

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.PAGO_MANUAL_NOTIFICAR_PAYMEFY)) {
            return;
        }

        // Verificamos si la serie de facturación está en la lista negra, si es así finalizamos el proceso
        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAGO_MANUAL_NOTIFICAR_PAYMEFY_SERIES_FACTURACION_LISTA_NEGRA);
        if (param != null) {
            String[] valorMultiple = param.getValorMultiple();

            if (valorMultiple != null) {
                List<Long> seriesFacturacionListaNegra = new ArrayList<>();

                for (String valor : valorMultiple) {
                    seriesFacturacionListaNegra.add(Long.parseLong(valor.trim()));
                }

                if (cartera.getId() != null) {
                    NumSerieBIDTO serie = null;

                    // Si la factura está informada obtenemos la serie de esta, en otro caso la obtenemos del cliente
                    if (cartera.getFactura() != null && cartera.getFactura().getNumSerieBIDTO() != null) {
                        serie = cartera.getFactura().getNumSerieBIDTO();
                    } else {
                        ClienteCCDTO cliente = clienteCCBusiness.findById(new ClienteCCDTO(cartera.getCodCliente()));
                        serie = cliente.getNumSerie();
                    }

                    if (!seriesFacturacionListaNegra.isEmpty() && serie != null && seriesFacturacionListaNegra.contains(serie.getId())) {
                        return;
                    }
                }
            }
        }

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAYMEFY);
        if (param != null && !StringUtils.isBlank(param.getValor())) {

            customerId = Long.parseLong(param.getValor());

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_API);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                urlServicio = param.getValor();
            }

            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSERVICES_TOKEN);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                apiToken = param.getValor();
            }

            if (apiToken == null || urlServicio == null) {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FALTAN_PARAMETROS) + " >> Gosservice");
            }

            invoiceUpdateRequest = new InvoiceUpdateRequestDTO();
            invoiceUpdateRequest.setCustomerId(customerId);
            invoiceUpdateRequest.setInvoiceId(cartera.getId());

            deuda = (double) Math.round((cartera.getImpSaldo() - dto.getImporte()) * Constantes.Redondeo.DOS_DECIMALES)
                    / Constantes.Redondeo.DOS_DECIMALES;

            if (deuda > 0) { // Actualizo la deuda
                invoiceUpdateRequest.setAmount(deuda);
            } else { // Doy la duda por pagada

                if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_MANUAL.getId()) {
                    invoiceUpdateRequest.setStatus(PaymefyConstantes.InvoiceStatus.STOP_CLAIM.name());
                } else if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_TARJETA.getId()) {
                    invoiceUpdateRequest.setStatus(PaymefyConstantes.InvoiceStatus.PAID.name());
                    invoiceUpdateRequest.setPaymentMethod(PaymefyConstantes.InvoicePaymentMethod.CREDIT_CARD.name());
                } else if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_TRANSFERENCIA.getId()) {
                    invoiceUpdateRequest.setStatus(PaymefyConstantes.InvoiceStatus.PAID.name());
                    invoiceUpdateRequest.setPaymentMethod(PaymefyConstantes.InvoicePaymentMethod.BANK_TRANSFER.name());
                } else {
                    invoiceUpdateRequest.setStatus(PaymefyConstantes.InvoiceStatus.PAID.name());
                    invoiceUpdateRequest.setPaymentMethod(PaymefyConstantes.InvoicePaymentMethod.OTHER.name());
                }

                invoiceUpdateRequest.setComments(dto.getTxtObservaciones());
            }

            err = paymefyBusiness.invoiceUpdate(invoiceUpdateRequest);

            if (err.getError().booleanValue()) {
                // En Parlmen inicialmente se notificafa el numFactInterno y después se cambió al codIntroCartera
                // Si se produce un error a la hora de notificar el cod intro cartera intentamos enviar el numFactInterno
                if (cartera.getFactura() != null && cartera.getFactura().getId() != null) {
                    param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PARLEM_NUM_FACTINTERNO_NOTIFICACION_PAYMEFY);
                    if (param != null && !StringUtils.isBlank(param.getValor()) && cartera.getFactura().getId() > Long.parseLong(param.getValor())) {

                        invoiceUpdateRequest.setInvoiceId(cartera.getFactura().getId());

                        err = paymefyBusiness.invoiceUpdate(invoiceUpdateRequest);

                        if (err.getError().booleanValue()) {
                            throw new RuleException(err.sumary());
                        }
                    } else {
                        throw new RuleException(err.sumary());
                    }
                } else {
                    throw new RuleException(err.sumary());
                }
            }
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long vfnPagos(CollectionsCODTO dto) throws BusinessException, RuleException {

        validateFecCargo(dto.getFecCargo(), CodigoProcesoPagoEnum.inverser(dto.getCodProceso()));

        IntroCarteraCODTO introCarteraReturn = null;

        logger.info("Inicio PAGO ##################################################################################### ");

        if (dto.getCodIntroCartera() != null && dto.getImporte() != null) {

            if (dto.getCheckBloqueaoCliente() == null) {
                dto.setCheckBloqueaoCliente(Boolean.TRUE);
            }

            logger.info("COD PAGO [" + dto.getCodIntroCartera() + "]");

            synchronized (CollectionCOBusiness.class) {

                IntroCarteraCODTO introCartera = null;

                logger.info("### Buscando deuda...");
                CarteraCODTO cartera = carteraCOBusiness.findById(new CarteraCODTO().setIdObject(dto.getCodIntroCartera()));

                if (cartera != null) {

                    logger.info("### validaciones....");

                    if (Boolean.TRUE.equals(dto.getCheckBloqueaoCliente()) //
                            && cartera.getCodCliente() != null //
                            && clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(cartera.getCodCliente())) > 0) {

                        throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_CLIENTE_BLOQUEADO,
                                (cartera.getFactura() != null && cartera.getFactura().getId() != null) ? String.valueOf(cartera.getFactura().getId())
                                        : "null",
                                String.valueOf(cartera.getCodCliente())));
                    }

                    if (dto.getRealizaPago() == null || dto.getRealizaPago().intValue() == 3) {
                        if (cartera.getTipDocum() != null && TipoDocumentoEnum.ABONO.getId() == cartera.getTipDocum().longValue()) {
                            if (dto.getImporte() == null || dto.getImporte().doubleValue() > 0) {
                                throw new RuleException(
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_IMPORTE_NEGATIVO));
                            }
                        } else {
                            if (dto.getImporte() == null || dto.getImporte().doubleValue() <= 0) {
                                throw new RuleException(
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_IMPORTE_POSTIVO));
                            }
                        }
                    }

                    logger.info("Validaciones [OK]");

                    this.paymefy(dto, cartera);

                    CarteraCODTO carteraOriginal = UtilsEnum.instance.clone(cartera);

                    double sobrante = 0;

                    // 1 Actualizamos Cartera
                    dto.setImporte(
                            (double) Math.round(Math.abs(dto.getImporte()) * Constantes.Redondeo.DOS_DECIMALES) / Constantes.Redondeo.DOS_DECIMALES);
                    cartera.setImpSaldo((double) Math.round(Math.abs(
                            (cartera.getImpDebe() != null ? cartera.getImpDebe() : 0d) - (cartera.getImpHaber() != null ? cartera.getImpHaber() : 0d))
                            * Constantes.Redondeo.DOS_DECIMALES) / Constantes.Redondeo.DOS_DECIMALES);

                    if (dto.getImporte() > cartera.getImpSaldo()) {
                        sobrante = (double) Math.round((dto.getImporte() - cartera.getImpSaldo()) * Constantes.Redondeo.DOS_DECIMALES)
                                / Constantes.Redondeo.DOS_DECIMALES;
                        dto.setImporte(cartera.getImpSaldo());
                    }

                    if (cartera.getTipDocum() != null && cartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()
                            || (cartera.getCodConcepto() != null && cartera.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue())) {
                        if (cartera.getImpSaldo() > dto.getImporte()) {
                            cartera.setImpHaber(cartera.getImpSaldo() - dto.getImporte());
                            cartera.setImpDebe(0d);
                            cartera.setImpSaldo(cartera.getImpHaber());
                            carteraCOBusiness.updateImporte(cartera);
                        } else {
                            carteraCOBusiness.deleteByIntroCartera(cartera);
                        }
                    } else {
                        if (cartera.getImpSaldo() > dto.getImporte()) {
                            cartera.setImpDebe(cartera.getImpSaldo() - dto.getImporte());
                            cartera.setImpHaber(0d);
                            cartera.setImpSaldo(cartera.getImpDebe());
                            carteraCOBusiness.updateImporte(cartera);
                        } else {
                            carteraCOBusiness.deleteByIntroCartera(cartera);
                        }
                    }

                    // 2 Insertamos en co_intro
                    introCartera = vfnPagosCreateIntroCartera(cartera, dto, false);

                    // 2.1 Insertamos en co_intro el importe adicional
                    vfnPagosCreateIntroCartera(cartera, dto, true);

                    // 3 Insertamos en co_cancelado
                    CanceladoCODTO cancelado = new CanceladoCODTO(introCartera.getCodIntroCartera());
                    cancelado.setId(canceladoCOBusiness.obtenerNumEjecucion());
                    cancelado.setCodCliente(cartera.getCodCliente());
                    cancelado.setCodAbonado(cartera.getCodAbonado());

                    if (cartera.getFactura() != null) {
                        cancelado.setNumFacInterno(cartera.getFactura().getId());
                        cancelado.setNumFactura(cartera.getFactura().getNumFactura());
                    } else {
                        cancelado.setNumFacInterno(null);
                        cancelado.setNumFactura(null);
                    }

                    cancelado.setTipDocum(cartera.getTipDocum());
                    cancelado.setCodConcepto(ConceptoCobroEnum.ABONO.getValue());
                    cancelado.setImpDebe(dto.getImporte());
                    cancelado.setImpHaber(dto.getImporte());
                    cancelado.setImpSaldo(0d);
                    cancelado.setFecEfectividad(new Date());
                    cancelado.setFecAntiguedad(new Date());
                    cancelado.setFecVencimiento(new Date());
                    cancelado.setFecPago(new Date());
                    canceladoCOBusiness.create(cancelado);

                    cancelado.setCodIntroCartera(dto.getCodIntroCartera());
                    cancelado.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
                    cancelado.setIndRefinanciacion(cartera.getIndRefinanciacion());
                    canceladoCOBusiness.create(cancelado);

                    if (sobrante > 0) {
                        CollectionsCODTO collectionIngresoACuenta = new CollectionsCODTO();

                        collectionIngresoACuenta.setCodCliente(cartera.getCodCliente());
                        collectionIngresoACuenta.setCodFormaPago(cartera.getIndFormapago());
                        collectionIngresoACuenta.setCodProceso(dto.getCodProceso());
                        collectionIngresoACuenta.setImporte(sobrante);
                        collectionIngresoACuenta.setTitular(cartera.getTxtTitular());
                        collectionIngresoACuenta.setTxtFormaPago(cartera.getTxtNumformatopago());
                        collectionIngresoACuenta.setTxtObservaciones(dto.getTxtObservaciones());

                        ingresoACuenta(collectionIngresoACuenta);
                    }

                    logger.info("Pago realizado.");

                    // 4 avanzar incidencias
                    avanzarIncidencia(cartera);

                    if (dto.getCodProceso() != null //
                            && dto.getCodProceso().intValue() != CodigoProcesoPagoEnum.PASO_COBROS.getId()//
                            && dto.getCodProceso().intValue() != CodigoProcesoPagoEnum.PAGO_BANCARIO.getId()//
                            && dto.getCodProceso().intValue() != CodigoProcesoPagoEnum.NO_ESPECIFICADO.getId()) {

                        comunicacionesBusiness.notificarPago(cartera);
                    }

                    this.createMessagePago(carteraOriginal, introCartera);

                    LogCCDTO log = new LogCCDTO();
                    log.setClase(CollectionCOBusiness.class);
                    log.setCodCliente(String.valueOf(cartera.getCodCliente()));

                    if (dto.getCodProceso() != null) {

                        switch (CodigoProcesoPagoEnum.inverser(dto.getCodProceso())) {
                            case PASO_COBROS:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PASO_COBRO.name());
                                break;
                            case AJUSTE_INTERNO:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.AJUSTE_INTERNO.name());
                                break;
                            case PAGO_MANUAL:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_MANUAL.name());
                                break;
                            case PAGO_BANCARIO:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_BANCARIO.name());
                                break;
                            case PAGO_TARJETA:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_TARJETA.name());
                                break;
                            case REFINANCIACION:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.REFINANCIAR.name());
                                break;
                            case PREPAGO_TELEFONICO:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PREPAGO_TELEFONICO.name());
                                break;
                            case PAGO_TRANSFERENCIA:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_TRANSFERENCIA.name());
                                break;
                            case PAGO_CHEQUE:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_CHEQUE.name());
                                break;
                            default:
                                log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_SIN_ESPECIFICAR.name());
                                break;
                        }
                    } else {
                        log.setTxtOperacion(LogCCBusiness.OPERACION.PAGO_SIN_ESPECIFICAR.name());
                    }

                    log.setDescription("[nf: "
                            + ((cartera.getFactura() != null && cartera.getFactura().getId() != null) ? String.valueOf(dto.getNumfactinterno())
                                    : "null")
                            + "; importe: " + dto.getImporte() + "] ");

                    logCCBusiness.create(log);
                }

                introCarteraReturn = introCartera; // Simulo el return que se hace en be-gossan
            }
        }

        logger.info(">>> FIN PAGO ##################################################################################### ");

        return introCarteraReturn != null && introCarteraReturn.getCodIntroCartera() != null ? introCarteraReturn.getCodIntroCartera() : null;
    }

    private void validateFecCargo(Date fecCargo, CodigoProcesoPagoEnum codigoProcesoPago) throws RuleException {
        Date fechaUtil = fecCargo;
        Instant instant = fechaUtil.toInstant();
        LocalDate fechaLocalDate = instant.atZone(ZoneId.systemDefault()).toLocalDate();

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.EDITAR_FECHA_CARGO_PAGO_MANUAL) && !fechaLocalDate.isEqual(LocalDate.now())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        if (!codigoProcesoPago.equals(CodigoProcesoPagoEnum.PAGO_BANCARIO) && fechaLocalDate.isAfter(LocalDate.now())) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_FECHA_CARGO));
        }
    }

    /**
     * @param cartera
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>[codAbonado]</li>
     *            <li>[codCliente]</li>
     *            <li>[codConcepto] --> ConceptoCobroEnum</li>
     *            <li>[factura]</li>
     *            <li>indFormapago</li>
     *            <li>tipDocum --> TipoDocumentoEnum</li>
     *            <li>txtTitular</li>
     *            <li>txtNumformatopago</li>
     *            </ul>
     * @param dto
     *            Propiedades utilizadas:
     *            <ul>
     *            <li>[codCtaPago]</li>
     *            <li>codProceso --> CodigoProcesoPagoEnum</li>
     *            <li>[codRemesa]</li>
     *            <li>fecCargo</li>
     *            <li>[importe] - Opcional si paraImporteAdicional = true</li>
     *            <li>[importeAdicional] - Opcional si paraImporteAdicional = true</li>
     *            <li>[txtObservaciones] - Opcional si paraImporteAdicional = false</li>
     *            <li>[txtObservacionesImporteAdicional] - Opcional si paraImporteAdicional = false</li>
     *            </ul>
     * @param paraImporteAdicional
     *            Si el valor es true genera la entrada en cartera tomando la información del importe adicional
     * @return IntroCartera generado
     */
    private IntroCarteraCODTO vfnPagosCreateIntroCartera(CarteraCODTO cartera, CollectionsCODTO dto, boolean paraImporteAdicional)
            throws BusinessException, RuleException {

        if (paraImporteAdicional && (dto.getImporteAdicional() == null || dto.getImporteAdicional() <= 0))
            return null;

        IntroCarteraCODTO intro = new IntroCarteraCODTO();

        intro.setCodCliente(cartera.getCodCliente() != null ? cartera.getCodCliente() : 0l);
        intro.setCodAbonado(cartera.getCodAbonado() != null ? cartera.getCodAbonado() : 0l);
        if (cartera.getFactura() != null) {
            intro.setFactura(cartera.getFactura());
        } else {
            intro.setFactura(new FacturaBIDTO());
            intro.getFactura().setId(null);
            intro.getFactura().setNumFactura(null);
        }

        intro.setCodOrigenIntro(dto.getCodProceso().longValue());
        intro.setTipDocum(cartera.getTipDocum());
        if (cartera.getTipDocum() != null && cartera.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()
                || (cartera.getCodConcepto() != null && cartera.getCodConcepto().longValue() == ConceptoCobroEnum.ABONO.getValue())) {
            intro.setImpDebe(paraImporteAdicional ? dto.getImporteAdicional() : dto.getImporte());
            intro.setImpHaber(0d);
        } else {
            intro.setImpDebe(0d);
            intro.setImpHaber(paraImporteAdicional ? dto.getImporteAdicional() : dto.getImporte());
        }
        intro.setImpImporte(paraImporteAdicional ? dto.getImporteAdicional() : dto.getImporte());
        intro.setIndDesaplicado(0l);
        intro.setIndRefinanciacion(0l);

        intro.setTxtObservaciones(paraImporteAdicional ? dto.getTxtObservacionesImporteAdicional() : dto.getTxtObservaciones());

        GosUserDTO user = JSFUtils.instance.getUser();
        if (user != null) {
            intro.setUsuario(user.getUsername());
        }

        if (dto.getFecCargo() != null && UtilsEnum.instance.compararFechas(dto.getFecCargo(), new Date()) != 0) {
            intro.setFecIntro(dto.getFecCargo());
        } else {
            intro.setFecIntro(new Date());
        }

        intro.setCodCtaPago(dto.getCodCtaPago());

        if (dto.getCodProceso() != null && dto.getCodProceso().intValue() == CodigoProcesoPagoEnum.PAGO_MANUAL.getId()) {
            CabecerasCajaCODTO cabeceraCaja = findCabeceraCajaYControlBloqueo();

            if (cabeceraCaja != null) {
                intro.setCodCabeceraCaja(cabeceraCaja.getId());

                // Si no se ha establecido una cuenta de pago explícitamente, establecemos la cuenta asociada a la caja
                if (intro.getCodCtaPago() == null) {
                    intro.setCodCtaPago(cajasCOBusiness.findById(cabeceraCaja.getCaja()).getCodCtaContable());
                }
            }
        } else {
            intro.setCodCabeceraCaja(null);
        }

        intro.setTxtNumformatopago(cartera.getTxtNumformatopago());
        intro.setIndFormapago(cartera.getIndFormapago());
        intro.setTxtTitular(cartera.getTxtTitular());
        intro.setCodRemesa(dto.getCodRemesa());

        if (paraImporteAdicional)
            intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.IMPORTE_COBRO_ADICIONAL.getId());

        introCarteraCOBusiness.create(intro);

        return intro;
    }

    private void avanzarIncidencia(CarteraCODTO cartera) throws BusinessException, RuleException {
        if (cartera.getFactura() != null && cartera.getFactura().getId() != null) {
            String codigoTrabajosIncidenciaCerrar = null;
            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAGO_DEUDA_CERRAR_INCIDENCIA_EN_COD_TRABAJOS);

            if (param != null && !StringUtils.isEmpty(param.getValor())) {
                codigoTrabajosIncidenciaCerrar = param.getValor();
            }

            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setFactura(cartera.getFactura());
            List<IntroCarteraCODTO> list = introCarteraCOBusiness.obtenerCodIncidencias(intro);
            if (list != null && !list.isEmpty()) {
                for (IntroCarteraCODTO item : list) {

                    IncidenciasPasosSPDTO incidenciasPasos = incidenciasPasosSPBusiness.findById(new IncidenciasPasosSPDTO(item.getCodIncidencia()));

                    if (codigoTrabajosIncidenciaCerrar != null && //
                            (incidenciasPasos.getEstado().getId() == EstadosSPEnum.FINAL.getValue() //
                                    || !Arrays.asList(UtilsEnum.instance.tokenizer(codigoTrabajosIncidenciaCerrar))
                                            .contains(incidenciasPasos.getTrabajo().getId().toString()))) {
                        break;
                    }

                    incidenciasPasosSPBusiness.avanzarIncidencia(incidenciasPasos);
                }
            }
        }
    }

    private CabecerasCajaCODTO findCabeceraCajaYControlBloqueo() throws BusinessException, RuleException {
        CabecerasCajaCODTO cabeceraCaja = cabecerasCajaCOBusiness.findCabeceraActiva();

        if (cabeceraCaja != null) {
            if (cajasCOBusiness.estaBloqueada(cabeceraCaja.getCaja().getId())) {
                throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_OPERACIONES_CAJA_AVISO_BLOQUEO));
            }
            return cabeceraCaja;
        } else {
            return null;
        }
    }

    /**
     * @param carteraOriginal
     *            Cartera original sobre la que se va a realizar el pago.
     * @param introCarteraCreado
     *            Nuevo registro creado en introCartera durante el pago.
     */
    private void createMessagePago(CarteraCODTO carteraOriginal, IntroCarteraCODTO introCarteraCreado) throws BusinessException, RuleException {
        try {
            boolean create;
            ParamGSDTO param;

            /*
             * Ahora que los mensajes de MQ se crean directamente en BD, damos la opción de que se creen todos los mensajes de pago
             */
            param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.CREATE_MESSAGE_PAGO_ALL_CODIGO_PROCESO_PAGO);
            if (param != null && !StringUtils.isBlank(param.getValor())) {
                create = true;
            } else {
                create = introCarteraCreado.getCodOrigenIntro() != null
                        && introCarteraCreado.getCodOrigenIntro().intValue() != CodigoProcesoPagoEnum.PAGO_BANCARIO.getId();
            }

            if (create) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.setSerializationInclusion(Include.NON_NULL);

                MessagePagoManualDTO messagePagoManual = new MessagePagoManualDTO();
                messagePagoManual.setCodEjecucion(0);
                messagePagoManual.setCartera(carteraOriginal);
                messagePagoManual.setIntroCarteraCreado(introCarteraCreado);

                messageMQBusiness.create(new MessageMQDTO(mapper.writeValueAsString(messagePagoManual), new QueueMQDTO(ConstantesMQ.Queues.PAGO)));

                // Si existe la URL de la V1 del API de Paymefy, quiere decir que la versión legacy no se está usando, en ese caso no es necesario un
                // mensaje específico para los pagos de Paymefy
                param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAYMEFY_V1_URL);
                if (param != null && StringUtils.isNotBlank(param.getValor())) {
                    return;
                }

                if (GosPermisosEnum.tienePermiso(GosPermisosEnum.PAGO_MANUAL_NOTIFICAR_PAYMEFY)) {
                    messagePagoManual = new MessagePagoManualDTO();
                    messagePagoManual.setCodEjecucion(0);
                    messagePagoManual.setCartera(carteraOriginal);
                    messagePagoManual.setIntroCarteraCreado(introCarteraCreado);

                    messageMQBusiness.create(
                            new MessageMQDTO(mapper.writeValueAsString(messagePagoManual), new QueueMQDTO(ConstantesMQ.Queues.PAGO_MANUAL_PAYMEFY)));
                }
            }
        } catch (JsonProcessingException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO, ex);
        }
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    public void setCanceladoCOBusiness(ICanceladoCOBusiness canceladoCOBusiness) {
        this.canceladoCOBusiness = canceladoCOBusiness;
    }

    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    public void setCabecerasCajaCOBusiness(ICabecerasCajaCOBusiness cabecerasCajaCOBusiness) {
        this.cabecerasCajaCOBusiness = cabecerasCajaCOBusiness;
    }

    public void setOperacionesCajaCOBusiness(IOperacionesCajaCOBusiness operacionesCajaCOBusiness) {
        this.operacionesCajaCOBusiness = operacionesCajaCOBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public void setPaymefyBusiness(IPaymefyBusiness paymefyBusiness) {
        this.paymefyBusiness = paymefyBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }

    public void setComunicacionesBusiness(IComunicacionesBusiness comunicacionesBusiness) {
        this.comunicacionesBusiness = comunicacionesBusiness;
    }

    public void setCajasCOBusiness(ICajasCOBusiness cajasCOBusiness) {
        this.cajasCOBusiness = cajasCOBusiness;
    }

    public void setFormaPagoCOBusiness(IFormaPagoCOBusiness formaPagoCOBusiness) {
        this.formaPagoCOBusiness = formaPagoCOBusiness;
    }
}