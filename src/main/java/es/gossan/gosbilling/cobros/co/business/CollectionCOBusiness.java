package es.gossan.gosbilling.cobros.co.business;

import java.util.ArrayList;
import java.util.Arrays;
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
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.BusinessInternalException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.ErrorDTO;
import es.gossan.core.dto.GosUser;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cajas.co.business.ICabecerasCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.business.IOperacionesCajaCOBusiness;
import es.gossan.gosbilling.cajas.co.dto.CabecerasCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.ConceptosCajaCODTO;
import es.gossan.gosbilling.cajas.co.dto.IndOperacionCajaEnum;
import es.gossan.gosbilling.cajas.co.dto.OperacionesCajaCODTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.business.IClienteCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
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
import es.gossan.gosbilling.param.cc.business.Constantes;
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

    public void init() {
    }

    /**
     * return 1 en caso de exito y 0 en otro caso.
     */
    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Integer bfnDesAplicarPago(CollectionsCODTO dto) throws BusinessException, RuleException {
        Long res = bfnDesAplicarPago(dto, true);
        return res > 0l ? 1 : res.intValue();
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long desaplicarPago(CollectionsCODTO dto, boolean validarBloqueoCliente) throws BusinessException, RuleException {
        return bfnDesAplicarPago(dto, validarBloqueoCliente);
    }

    @Override
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Integer bfnDesAplicarFactura(CollectionsCODTO dto) throws BusinessException, RuleException {

        if (dto != null && dto.getNumfactinterno() != null) {
            IntroCarteraCODTO filtro = new IntroCarteraCODTO(dto.getNumfactinterno());
            filtro.setTipDocum(TipoDocumentoEnum.ABONO.getId());
            List<IntroCarteraCODTO> list = introCarteraCOBusiness.find(filtro);
            if (list != null && list.size() == 1) {
                CollectionsCODTO desaplicadto = new CollectionsCODTO();
                desaplicadto.setCodIntroCartera(list.get(0).getId());
                Long res = bfnDesAplicarPago(desaplicadto, true);
                return res > 0l ? 1 : res.intValue();
            } else {
                throw new RuleException(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.BUSINESS_COLLECTIONS_DESAPLICAR_ABONO_NO_COBROS));
            }
        } else {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), "Faltan parametros");
        }

    }

    /**
     * Si la caja ya se cerró el pago hay que mantenerlo, pero si la caja está abierta hay que eliminarlo
     * 
     * @param dto
     * @param intro
     * @throws BusinessException
     * @throws RuleException
     */
    private void bfnDesAplicarPagoActualizarCaja(CollectionsCODTO dto, IntroCarteraCODTO intro) throws BusinessException, RuleException {
        if (intro.getCodCabeceraCaja() != null && dto.getCodCabeceraCaja() != null) {
            if (cabecerasCajaCOBusiness.estaCabCajaCerrada(new CabecerasCajaCODTO(intro.getCodCabeceraCaja()))) {

                OperacionesCajaCODTO operacion = new OperacionesCajaCODTO();
                operacion.setImpOperacion(intro.getImpHaber() != null ? intro.getImpHaber() : intro.getImpDebe());
                operacion.setCabecera(cabecerasCajaCOBusiness.findById(new CabecerasCajaCODTO(dto.getCodCabeceraCaja())));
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
                introCarteraCOBusiness.actualizarCaja(introCarteraUpdate);
            }
        }
    }

    private void bfnDesAplicarPagoIntroCartera(CollectionsCODTO dto) throws BusinessException {
        IntroCarteraCODTO intro = new IntroCarteraCODTO();
        intro.setCodIntroCartera(dto.getCodIntroCartera());
        intro.setIndDesaplicado(dto.getIndDesaplicacion() != null ? dto.getIndDesaplicacion().longValue() : 1l);
        intro.setFecDesaplicacion(dto.getFecDesaplicacion() != null ? dto.getFecDesaplicacion() : new Date());
        intro.setTxtObsDesaplicado(StringUtils.trim(dto.getTxtObservaciones()));
        introCarteraCOBusiness.updateIntroCarteraDesplicar(intro);
    }

    /**
     * 
     * @param dto
     * @param miraBloqueo
     * @return
     * @throws BusinessException
     * @throws RuleException
     */
    private Long bfnDesAplicarPago(CollectionsCODTO dto, boolean miraBloqueo) throws BusinessException, RuleException {

        List<CanceladoCODTO> list = null;
        ClienteCCDTO cliente = null;
        CarteraCODTO cartera = null;
        CanceladoCODTO deudaCancelada = null;

        Long resultado = 0l;

        if (!GosPermisosEnum.tienePermiso(GosPermisosEnum.DESAPLICAR_FACTURA)) {
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.FALTAN_PERMISOS));
        }

        synchronized (this.getClass()) {
            // de los dos movimienntos que hay en co_cancelado, lo que ha seleccionado el cliente es pago (lo selec de co_intro_cartera pero se
            // corresponde con el pago).
            if (dto != null && dto.getCodIntroCartera() != null) {

                IntroCarteraCODTO intro = new IntroCarteraCODTO();
                intro.setCodIntroCartera(dto.getCodIntroCartera());
                intro = introCarteraCOBusiness.findById(intro);

                // obtenemos los datos del cliente y validamos que tenga permisos
                cliente = new ClienteCCDTO(intro.getCodCliente());
                cliente = clienteCCBusiness.findById(cliente);

                if (miraBloqueo && clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(intro.getCodCliente())) > 0) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_CLIENTE_BLOQUEADO,
                            String.valueOf((intro.getFactura() == null ? null : intro.getFactura().getId())), String.valueOf(intro.getCodCliente())));
                }

                if (intro.getCodOrigenIntroSubtipo() != null
                        && intro.getCodOrigenIntroSubtipo() == CodigoProcesoPagoSubTipoEnum.IMPORTE_COBRO_ADICIONAL.getId()) {

                    bfnDesAplicarPagoActualizarCaja(dto, intro);

                    bfnDesAplicarPagoIntroCartera(dto);
                } else {
                    list = canceladoCOBusiness.obtenerDeudaCancelada(new CanceladoCODTO(dto.getCodIntroCartera()));

                    if (list != null && list.size() > 2) {
                        resultado = -10l;
                    }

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
                            if (deudaCancelada.getTipDocum() != null && deudaCancelada.getTipDocum().longValue() == TipoDocumentoEnum.ABONO.getId()) {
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

                            String titular = "";
                            if (cliente != null) {
                                if (!StringUtils.isBlank(cliente.getTxtNombre())) {
                                    titular = cliente.getTxtNombre();
                                }
                                if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                                    titular = titular + " " + cliente.getTxtApellido();
                                }
                                if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                                    titular = titular + " " + cliente.getTxtLastApellido();
                                }
                            }
                            if (movPago != null && !StringUtils.isBlank(movPago.getTxtNumformatopago())) {
                                cartera.setTxtTitular(StringUtils.isBlank(movPago.getTxtTitular()) ? titular : movPago.getTxtTitular());
                                cartera.setTxtNumformatopago(movPago.getTxtNumformatopago());
                                cartera.setIndFormapago(movPago.getIndFormapago());
                            } else {
                                if (cliente != null) {
                                    cartera.setTxtTitular("");
                                    if (!StringUtils.isBlank(cliente.getTxtNombre())) {
                                        cartera.setTxtTitular(cliente.getTxtNombre());
                                    }
                                    if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                                        cartera.setTxtTitular(cartera.getTxtTitular() + " " + cliente.getTxtApellido());
                                    }
                                    if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                                        cartera.setTxtTitular(cartera.getTxtTitular() + " " + cliente.getTxtLastApellido());
                                    }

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
                                || intro.getCodOrigenIntro().intValue() == CodigoProcesoPagoEnum.ABONO.getId()) && list != null && list.size() == 2) {
                            CanceladoCODTO abonoCancelado = list.get(0);
                            if (abonoCancelado.getCodConcepto() == null
                                    || abonoCancelado.getCodConcepto().longValue() != ConceptoCobroEnum.ABONO.getValue()) {
                                abonoCancelado = list.get(1);
                            }
                            cartera = null;
                            // buscamos el abono en cartera.

                            cartera = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(abonoCancelado.getCodIntroCartera()));
                            if (cartera == null) {
                                if (intro.getCodRefCartera() != null) {
                                    cartera = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(intro.getCodRefCartera()));
                                }
                                if (cartera == null) {
                                    if (abonoCancelado.getNumFacInterno() != null && abonoCancelado.getNumFacInterno() != 0) {
                                        List<CarteraCODTO> tmpList = carteraCOBusiness.find(new CarteraCODTO(abonoCancelado.getNumFacInterno()));
                                        if (tmpList != null && !tmpList.isEmpty()) {
                                            cartera = tmpList.get(0);
                                        }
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

                                // GregorianCalendar gc = new GregorianCalendar();
                                // gc.add(GregorianCalendar.DAY_OF_YEAR, -1);
                                cartera.setFecGeneracion(null);

                                if (intro != null && !StringUtils.isBlank(intro.getTxtNumformatopago())) {
                                    cartera.setTxtTitular(intro.getTxtTitular());
                                    cartera.setTxtNumformatopago(intro.getTxtNumformatopago());
                                    cartera.setIndFormapago(intro.getIndFormapago());
                                } else {
                                    if (cliente != null) {
                                        cartera.setTxtTitular("");
                                        if (!StringUtils.isBlank(cliente.getTxtNombre())) {
                                            cartera.setTxtTitular(cliente.getTxtNombre());
                                        }
                                        if (!StringUtils.isBlank(cliente.getTxtApellido())) {
                                            cartera.setTxtTitular(cartera.getTxtTitular() + " " + cliente.getTxtApellido());
                                        }
                                        if (!StringUtils.isBlank(cliente.getTxtLastApellido())) {
                                            cartera.setTxtTitular(cartera.getTxtTitular() + " " + cliente.getTxtLastApellido());
                                        }

                                        cartera.setIndFormapago(cliente.getFormapago().getId());
                                        cartera.setTxtNumformatopago(cliente.getTxtNumformatopago());
                                    }
                                }
                                carteraCOBusiness.create(cartera);

                            }
                        }
                        // fin caso amortización

                        // gestion de cajas...
                        bfnDesAplicarPagoActualizarCaja(dto, intro);

                        bfnDesAplicarPagoIntroCartera(dto);

                        resultado = cartera.getId();
                    }
                }

                LogCCDTO log = new LogCCDTO();
                log.setClase(CollectionCOBusiness.class);
                if (cartera != null && cartera.getCodCliente() != null) {
                    log.setCodCliente(String.valueOf(cartera.getCodCliente()));
                } else {
                    log.setCodCliente(String.valueOf(dto.getCodCliente()));
                }
                log.setTxtOperacion(LogCCBusiness.OPERACION.DESAPLICAR.name());
                log.setDescription("[c intro cartera: " + String.valueOf(dto.getCodIntroCartera()) + "] RESULTADO:  " + String.valueOf(resultado));
                logCCBusiness.create(log);
                // return dao.bfnDesAplicarPago(dto);
            }
        }

        return resultado;
    }

    @Transactional(rollbackFor = BusinessInternalException.class)
    public Long ingresoACuenta(CollectionsCODTO dtoCO) throws BusinessException {
        Long codIntroCartera = null;
        if (dtoCO != null && dtoCO.getImporte() != null) {

            // finalmente preparamos la nueva deuda.
            IntroCarteraCODTO intro = new IntroCarteraCODTO();
            intro.setCodAbonado(null);
            intro.setCodCabeceraCaja(null);
            intro.setCodCliente(dtoCO.getCodCliente());
            intro.setCodIncidencia(null);
            intro.setCodOrigenIntro((long) CodigoProcesoPagoEnum.INGRESO_A_CUENTA.getId());

            if (dtoCO.getCodProcesoSubtipo() == null) {
                if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAGO_MANUAL.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_EFECTIVO.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAGO_TARJETA.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_TARJETA.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAGO_TRANSFERENCIA.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_TRANSFERENCIA.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAGO_CHEQUE.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAGO_CHEQUE.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.STRIPE.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.STRIPE.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAYPAL.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAYPAL.getId());
                } else if (dtoCO.getCodProceso() == CodigoProcesoPagoEnum.PAYME.getId()) {
                    intro.setCodOrigenIntroSubtipo((long) CodigoProcesoPagoSubTipoEnum.PAYME.getId());
                }
            } else {
                intro.setCodOrigenIntroSubtipo((long) dtoCO.getCodProcesoSubtipo());
            }

            intro.setCodRemesa(null);
            intro.setFactura(new FacturaBIDTO());
            intro.getFactura().setId(-9999999999l);
            intro.setFecDesaplicacion(null);
            intro.setFecIntro(new Date());
            intro.setTipDocum(TipoDocumentoEnum.ABONO.getId());
            intro.setImpDebe(0d);
            intro.setImpHaber(Math.abs(dtoCO.getImporte()));
            intro.setImpImporte(intro.getImpHaber());

            intro.setIndContable(null);
            intro.setIndDesaplicado(0l);
            intro.setIndFormapago(dtoCO.getCodFormaPago());
            intro.setTxtNumformatopago(dtoCO.getTxtFormaPago());
            intro.setIndRefinanciacion(0l);
            intro.setTxtFicheroConta(null);
            intro.setTxtObservaciones(dtoCO.getTxtObservaciones());

            CarteraCODTO cartera = new CarteraCODTO();

            cartera.setCodCliente(dtoCO.getCodCliente());
            cartera.setCodAbonado(null);
            // compartimos la referencia con intro_cartera
            cartera.setFactura(intro.getFactura());

            cartera.setTipDocum(intro.getTipDocum());
            cartera.setCodCentremi(null);
            cartera.setCodConcepto(ConceptoCobroEnum.CARGO.getValue());
            cartera.setImpDebe(0d);
            cartera.setImpHaber(intro.getImpHaber());
            cartera.setImpSaldo(intro.getImpHaber());

            cartera.setFecAntiguedad(new Date());
            cartera.setFecGeneracion(new Date());

            cartera.setTxtTitular(dtoCO.getTitular());

            cartera.setIndFormapago(dtoCO.getCodFormaPago());
            cartera.setTxtNumformatopago(dtoCO.getTxtFormaPago());

            intro.setFecIntro(new Date());
            cartera.setFecEfectividad(intro.getFecIntro());
            cartera.setFecGeneracion(intro.getFecIntro());
            cartera.setFecVencimiento(intro.getFecIntro());

            try {
                intro.getFactura().setNumFactura("");
                intro.getFactura().setId(0l);

                if (dtoCO.getCodCabeceraCaja() != null) {
                    intro.setCodCabeceraCaja(dtoCO.getCodCabeceraCaja());
                }

                introCarteraCOBusiness.create(intro);
                cartera.setId(intro.getCodIntroCartera());
                cartera.getFactura()
                        .setNumFactura(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_GESTION_COBROS_ERROR_AMORTIZAR_OP));
                carteraCOBusiness.create(cartera);
                codIntroCartera = cartera.getId();
            } catch (RuleException re) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), re);
            }

            LogCCDTO log = new LogCCDTO();
            log.setClase(CollectionCOBusiness.class);
            log.setCodCliente(String.valueOf(dtoCO.getCodCliente()));
            log.setTxtOperacion(LogCCBusiness.OPERACION.INGRESO_A_CUENTA.name());
            log.setDescription("Ingreso a Cuenta [ codIntro: " + String.valueOf(cartera.getId()) + "] ");
            try {
                logCCBusiness.create(log);
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
            }
        }
        return codIntroCartera;
    }

    /**
     * Cuando el usuario decide amortizar una deuda el sistema intentan buscar el abono de esa deuda, si existe y se ajusta a la cantidad se realiza
     * se paga y se mete en cartera, si no se hace un pago de esa parte y se busca en el resto de abonos pendietes para ir pagando, cada abono produce
     * un pago de la deuda.
     * 
     * Las amortizaciones no van a caja.
     * 
     * @param dtoCO
     *            {codIntroCartera, codCliente, ?numfactinterno, ?numFact, ?soloAbonoFactura, ?tipDocum, ?txtObservaciones)
     * @return Double Devuelve el importe amortizado
     * @throws BusinessException
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double amortizar(CollectionsCODTO dtoCO) throws BusinessException {
        IntroCarteraCODTO intro = null;
        StringBuilder sbuild = new StringBuilder();
        Double impDeuda = null;
        CarteraCODTO deuda = null;
        CarteraCODTO deudaOriginal = null;
        Double impDeudaInicial = null;

        try {
            if (dtoCO != null && dtoCO.getCodIntroCartera() != null) {
                synchronized (this.getClass()) {

                    dtoCO.setCodProceso(CodigoProcesoPagoEnum.AMORTIZACION.getId());

                    try {
                        deuda = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(dtoCO.getCodIntroCartera()));
                    } catch (RuleException re) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), re);
                    }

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
                            intro = genIntroCarteraAmortizar(dtoCO, abonoDeuda);
                            introCarteraCOBusiness.create(intro);
                            carteraCOBusiness.deleteByIntroCartera(abonoDeuda);
                            carteraCOBusiness.deleteByIntroCartera(deuda);
                            Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                            canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                            canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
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
                                intro = genIntroCarteraAmortizar(dtoCO, abonoDeuda);
                                introCarteraCOBusiness.create(intro);

                                // preparamos para cancelado
                                Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                            } else {
                                // no existe el abono o la deuda es mayor, se buscará en otros abonos para completar la operación

                                if (abonoDeuda != null) {
                                    // da igual de lo que sea de la deuda es superior y se paga lo q tiene el abono, el resto está en impDeuda
                                    carteraCOBusiness.deleteByIntroCartera(abonoDeuda);
                                    // carteraCOBusiness.delete(deuda); --> no se borrará de cartera hasta que impDeuda sea 0<=
                                    listAbonos.remove(abonoDeuda);

                                    intro = genIntroCarteraAmortizar(dtoCO, abonoDeuda);
                                    introCarteraCOBusiness.create(intro);

                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                    deuda.setImpDebe(abonoDeuda.getImpHaber());
                                    deuda.setImpSaldo(abonoDeuda.getImpHaber());
                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                }

                                if (!Boolean.TRUE.equals(dtoCO.getSoloAbonoFactura())) {
                                    List<CarteraCODTO> abonos = new ArrayList<CarteraCODTO>();

                                    if (dtoCO.getTipDocum() != null
                                            && TipoDocumentoEnum.OTRA_LINEA_FACTURACION.getId() == dtoCO.getTipDocum().longValue()) {
                                        abonos = carteraCOBusiness
                                                .obtenerDarkSideCarteraPorCliente(new CarteraCODTO().setCodClienteObject(dtoCO.getCodCliente()));
                                    } else {
                                        abonos = carteraCOBusiness
                                                .obtenerAbonoCarteraPorCliente(new CarteraCODTO().setCodClienteObject(dtoCO.getCodCliente()));
                                    }

                                    if (listAbonos != null && !listAbonos.isEmpty())
                                        abonos.addAll(0, listAbonos);

                                    if (abonos != null && !abonos.isEmpty()) {
                                        double cantidadPendiente = 0d;
                                        for (CarteraCODTO item : abonos) {
                                            cantidadPendiente = impDeuda - item.getImpHaber();
                                            if (cantidadPendiente == 0) {
                                                // paga la deuda justo
                                                carteraCOBusiness.deleteByIntroCartera(item);

                                                intro = genIntroCarteraAmortizar(dtoCO, item);
                                                introCarteraCOBusiness.create(intro);

                                                Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                deuda.setImpDebe(impDeuda);
                                                deuda.setImpSaldo(0d);
                                                canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                impDeuda = 0d;
                                                break;
                                            } else {
                                                if (cantidadPendiente > 0) {
                                                    // falta mas importe por abonar
                                                    carteraCOBusiness.deleteByIntroCartera(item);

                                                    intro = genIntroCarteraAmortizar(dtoCO, item);
                                                    introCarteraCOBusiness.create(intro);

                                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                    deuda.setImpDebe(item.getImpHaber());
                                                    deuda.setImpSaldo(item.getImpHaber());
                                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                    impDeuda = cantidadPendiente;
                                                } else {
                                                    // sobra importe

                                                    item.setImpDebe(0d);
                                                    item.setImpHaber(item.getImpHaber() - impDeuda);
                                                    item.setImpSaldo(item.getImpHaber());
                                                    carteraCOBusiness.updateImporte(item);

                                                    // preparamos para introcartera
                                                    item.setImpHaber(impDeuda);
                                                    item.setImpDebe(0d);
                                                    intro = genIntroCarteraAmortizar(dtoCO, item);
                                                    introCarteraCOBusiness.create(intro);

                                                    Long nejecucion = canceladoCOBusiness.obtenerNumEjecucion();
                                                    canceladoCOBusiness.create(genIntroCanceladoAmortizar(intro, nejecucion));
                                                    deuda.setImpDebe(impDeuda);
                                                    deuda.setImpHaber(0d);
                                                    deuda.setImpSaldo(impDeuda);
                                                    canceladoCOBusiness.create(genCanceladoAmortizar(deuda, nejecucion));
                                                    impDeuda = 0d;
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
                        log.setCodCliente(String.valueOf(dtoCO.getCodCliente()));
                        log.setTxtOperacion(LogCCBusiness.OPERACION.AMORTIZAR.name());
                        log.setDescription("[ cliente: " + String.valueOf(dtoCO.getCodCliente()) + "; cic:"
                                + String.valueOf(dtoCO.getCodIntroCartera()) + "; nf:" + String.valueOf(dtoCO.getNumfactinterno()) + "] ");
                        try {
                            logCCBusiness.create(log);
                        } catch (Exception e) {
                            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                        }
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
                dtoCO.setImporte(impAmortizado);
                createMessagePago(dtoCO, deudaOriginal);
            }

            return impAmortizado;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }

    }

    /**
     * @param dtoCO
     * @param cartera
     * @return
     */
    private IntroCarteraCODTO genIntroCarteraAmortizar(CollectionsCODTO dtoCO, CarteraCODTO cartera) {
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

        intro.setTxtObservaciones(dtoCO.getTxtObservaciones());
        intro.setNumFacturaAbonada(!StringUtils.isBlank(dtoCO.getNumFact()) ? dtoCO.getNumFact() : "");

        GosUser user = JSFUtils.instance.getUser();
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

    @Transactional(rollbackFor = BusinessInternalException.class)
    public Double refinanciarDeuda(CollectionsCODTO dto) throws BusinessException, RuleException {
        Double resultado = null;
        try {
            if (dto != null && dto.getDeuda() != null && !dto.getDeuda().isEmpty() && dto.getNumMeses() != null) {
                synchronized (this.getClass()) {
                    Double total = 0.0;
                    StringBuilder sbuild = new StringBuilder();

                    // SELECT CO_SEQ_REFINANCIACION.NEXTVAL INTO co_seq FROM dual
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
                    // compartimos la referencia con intro_cartera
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
                        // factura id <= SELECT bi_seq_num_factinterno.NEXTVAL INTO v_factinterno FROM dual;

                        if (i == dto.getNumMeses() - 1) {
                            intro.setImpDebe((double) Math.round((total - (intro.getImpDebe() * (dto.getNumMeses() - 1))) * 100) / 100);
                            intro.setImpImporte(intro.getImpDebe());
                            cartera.setImpDebe(intro.getImpDebe());
                            cartera.setImpSaldo(intro.getImpDebe());
                        }

                        if (i > 0) {
                            gc.add(GregorianCalendar.MONTH, +1);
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
                    intro = null;
                    cartera = null;
                    gc = null;

                    LogCCDTO log = new LogCCDTO();
                    log.setClase(CollectionCOBusiness.class);
                    log.setCodCliente(String.valueOf(dto.getCodCliente()));
                    log.setTxtOperacion(LogCCBusiness.OPERACION.REFINANCIAR.name());
                    log.setDescription("Refinanciar [ nf: " + sbuild.toString() + "; fpago:"
                            + (dto.getCodFormaPago() != null ? String.valueOf(dto.getCodFormaPago()) : "null") + "; ccc:"
                            + (StringUtils.isBlank(dto.getTxtFormaPago()) ? dto.getTxtFormaPago() : "null") + "] ");
                    try {
                        logCCBusiness.create(log);
                    } catch (Exception e) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                    }
                }
            }
        } catch (RuleException e) {
            throw e;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                    new Exception(dto != null ? UtilsEnum.instance.toStringObject(dto) : " dto <- null", e));
        }

        return resultado;
    }

    /**
     * 1- PAso Cobros 2 - Ajustes Interno 3 - Pagos manuales 4 - pago bancario 5 - pago por tarjeta
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Integer vfnPagos(CollectionsCODTO dto) throws BusinessException, RuleException {
        return this.vfnPagos(dto, true);
    }

    private void paymefy(CollectionsCODTO dto, CarteraCODTO cartera) throws JsonProcessingException, Exception {
        InvoiceUpdateRequestDTO invoiceUpdateRequest;
        ErrorDTO err;
        ParamGSDTO param;
        String urlServicio = null;
        String apiToken = null;
        Double deuda;
        Long customerId;

        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PAYMEFY_GOSBILLING);
        if (param == null || StringUtils.isBlank(param.getValor())) {
            return;
        }

        if (dto.getCodProceso() == CodigoProcesoPagoEnum.PAGO_BANCARIO.getId() || dto.getCodProceso() == CodigoProcesoPagoEnum.PAYME.getId()) {
            return;
        }

        if (GosPermisosEnum.tienePermiso(GosPermisosEnum.PAGO_MANUAL_NOTIFICAR_PAYMEFY)) {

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

                if (err.getError()) {
                    // En Parlmen inicialmente se notificafa el numFactInterno y después se cambió al codIntroCartera
                    // Si se produce un error a la hora de notificar el cod intro cartera intentamos enviar el numFactInterno
                    if (dto.getNumfactinterno() != null) {
                        param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.PARLEM_NUM_FACTINTERNO_NOTIFICACION_PAYMEFY);
                        if (param != null && !StringUtils.isBlank(param.getValor()) && dto.getNumfactinterno() > Long.parseLong(param.getValor())) {

                            invoiceUpdateRequest.setInvoiceId(dto.getNumfactinterno());

                            err = paymefyBusiness.invoiceUpdate(invoiceUpdateRequest);

                            if (err.getError()) {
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
    }

    /**
     * 1- PAso Cobros 2 - Ajustes Interno 3 - Pagos manuales 4 - pago bancario 5 - pago por tarjeta
     */
    @Transactional(rollbackFor = BusinessInternalException.class)
    public Integer vfnPagos(CollectionsCODTO dto, boolean checkBloqueo) throws BusinessException, RuleException {

        IntroCarteraCODTO intro = null;

        boolean pagoRealizado = false;
        CarteraCODTO cartera = null;

        synchronized (this.getClass()) {
            try {

                logger.info("Inicio PAGO ##################################################################################### ");
                if (dto != null && dto.getCodIntroCartera() != null && dto.getImporte() != null) {
                    logger.info("COD PAGO [" + String.valueOf(dto.getCodIntroCartera()) + "]");
                    logger.info("### validaciones....");

                    if (checkBloqueo) {
                        if (dto.getCodCliente() != null) {
                            if (clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(dto.getCodCliente())) > 0) {
                                throw new RuleException(
                                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CODIGO_BARRAS_CLIENTE_BLOQUEADO,
                                                dto.getNumfactinterno() != null ? String.valueOf(dto.getNumfactinterno()) : "null",
                                                String.valueOf(dto.getCodCliente())));
                            }
                        } else {
                            logger.warn("No se puede validar el bloqueo cliente, codigo de cliente a null......... NUM FACT INTERNO: "
                                    + dto.getNumfactinterno() != null ? String.valueOf(dto.getNumfactinterno()) : "null");
                        }
                    }

                    if (dto.getRealizaPago() != null && dto.getRealizaPago().intValue() == 3) {// realizar pago
                        if (dto.getCodtipdocum() != null && TipoDocumentoEnum.ABONO.getId() == dto.getCodtipdocum().longValue()) {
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
                    logger.info("### Buscando deuda...");

                    cartera = carteraCOBusiness.findById(new CarteraCODTO().setIdObject(dto.getCodIntroCartera()));
                    if (cartera != null) {

                        this.paymefy(dto, cartera);

                        this.createMessagePago(dto, cartera);

                        double sobrante = 0;

                        // 1 Actualizamos Cartera...

                        dto.setImporte((double) Math.round(Math.abs(dto.getImporte()) * Constantes.Redondeo.DOS_DECIMALES)
                                / Constantes.Redondeo.DOS_DECIMALES);
                        cartera.setImpSaldo(
                                (double) Math
                                        .round(Math
                                                .abs((cartera.getImpDebe() != null ? cartera.getImpDebe() : 0d)
                                                        - (cartera.getImpHaber() != null ? cartera.getImpHaber() : 0d))
                                                * Constantes.Redondeo.DOS_DECIMALES)
                                        / Constantes.Redondeo.DOS_DECIMALES);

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
                        intro = vfnPagosCreateIntroCartera(cartera, dto, false);
                        vfnPagosCreateIntroCartera(cartera, dto, true);

                        // 3 Insertamos en co_cancelado
                        CanceladoCODTO cancelado = new CanceladoCODTO(intro.getCodIntroCartera());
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
                            // si sobra hacemos un ingreso a cuenta.
                            dto.setImporte(sobrante);
                            ingresoACuenta(dto);
                        }
                        pagoRealizado = true;

                    }

                    logger.info("Pago realizado.");

                }
                logger.info(">>> FIN PAGO ##################################################################################### ");
            } catch (BusinessException be) {
                throw be;
            } catch (Exception e) {
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(),
                        new Exception(dto != null ? UtilsEnum.instance.toStringObject(dto) : " dto <- null", e));
            }
        }

        if (pagoRealizado) {
            avanzarIncidencia(cartera);

            if (dto.getCodProceso() != null //
                    && dto.getCodProceso().intValue() != CodigoProcesoPagoEnum.PASO_COBROS.getId()//
                    && dto.getCodProceso().intValue() != CodigoProcesoPagoEnum.PAGO_BANCARIO.getId()//
                    && dto.getCodProceso().intValue() != CodigoProcesoPagoEnum.NO_ESPECIFICADO.getId()) {

                comunicacionesBusiness.notificarPago(cartera);
            }
        }

        LogCCDTO log = new LogCCDTO();
        log.setClase(CollectionCOBusiness.class);
        log.setCodCliente(String.valueOf(dto.getCodCliente()));
        // 1- PAso Cobros 2 - Ajustes Interno 3 - Pagos manuales 4 - pago bancario 5 - pago por tarjeta
        if (dto.getCodProceso() != null) {

            switch (CodigoProcesoPagoEnum.inverser(dto.getCodProceso().intValue())) {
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
        log.setDescription("[nf: " + dto.getNumfactinterno() != null ? String.valueOf(dto.getNumfactinterno())
                : "null" + "; importe: " + String.valueOf(dto.getImporte()) + "] ");
        logCCBusiness.create(log);

        return intro != null && intro.getCodIntroCartera() != null ? intro.getCodIntroCartera().intValue() : null;
    }

    /**
     * 
     * @param cartera
     * @param dto
     * @param paraImporteAdicional
     *            - Si es valor el true genera la entrada en cartera tomando la información del importe adicioanl
     * @throws BusinessException
     * @throws RuleException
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

        GosUser user = JSFUtils.instance.getUser();
        if (user != null) {
            intro.setUsuario(user.getUsername());
        }

        if (dto.getFecCargo() != null && UtilsEnum.instance.compararFechas(dto.getFecCargo(), new Date()) != 0) {
            intro.setFecIntro(dto.getFecCargo());
        } else {
            intro.setFecIntro(new Date());
        }

        if (dto.getCodProceso() != null && dto.getCodProceso().intValue() == CodigoProcesoPagoEnum.PAGO_MANUAL.getId()
                && dto.getCodCabeceraCaja() != null) {
            intro.setCodCabeceraCaja(dto.getCodCabeceraCaja());
        } else {
            intro.setCodCabeceraCaja(null);
            dto.setCodCabeceraCaja(null);
        }

        intro.setCodCtaCaja(dto.getCodCtaPago());
        intro.setTxtNumformatopago(cartera.getTxtNumformatopago());
        intro.setIndFormapago(cartera.getIndFormapago());
        intro.setTxtTitular(cartera.getTxtTitular());
        intro.setCodRemesa(dto.getCodRemesa());
        intro.setUsuario(dto.getUser());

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

                    if (codigoTrabajosIncidenciaCerrar != null) {
                        if (incidenciasPasos.getEstado().getId() == EstadosSPEnum.FINAL.getValue()//
                                || !Arrays.asList(UtilsEnum.instance.tokenizer(codigoTrabajosIncidenciaCerrar))
                                        .contains(incidenciasPasos.getTrabajo().getId().toString())) {
                            break;
                        }
                    }

                    incidenciasPasosSPBusiness.avanzarIncidencia(incidenciasPasos);
                }
            }
        }
    }

    private void createMessagePago(CollectionsCODTO collections, CarteraCODTO cartera) throws BusinessException, RuleException {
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
                create = collections.getCodProceso() != null && collections.getCodProceso().intValue() != CodigoProcesoPagoEnum.PAGO_BANCARIO.getId();
            }

            if (create) {
                ObjectMapper mapper = new ObjectMapper();
                mapper.setSerializationInclusion(Include.NON_NULL);

                MessagePagoManualDTO messagePagoManual = new MessagePagoManualDTO();
                messagePagoManual.setCodEjecucion(0);
                messagePagoManual.setCartera(cartera);
                messagePagoManual.setCollections(collections);

                messageMQBusiness.create(new MessageMQDTO(mapper.writeValueAsString(messagePagoManual), new QueueMQDTO(ConstantesMQ.Queues.PAGO)));

                if (GosPermisosEnum.tienePermiso(GosPermisosEnum.PAGO_MANUAL_NOTIFICAR_PAYMEFY)) {
                    messagePagoManual = new MessagePagoManualDTO();
                    messagePagoManual.setCodEjecucion(0);
                    messagePagoManual.setCartera(cartera);
                    messagePagoManual.setCollections(collections);

                    messageMQBusiness.create(
                            new MessageMQDTO(mapper.writeValueAsString(messagePagoManual), new QueueMQDTO(ConstantesMQ.Queues.PAGO_MANUAL_PAYMEFY)));
                }
            }
        } catch (JsonProcessingException ex) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), ex);
        }
    }

    /**
     * @return the introCarteraCOBusiness
     */
    public IIntroCarteraCOBusiness getIntroCarteraCOBusiness() {
        return introCarteraCOBusiness;
    }

    /**
     * @param introCarteraCOBusiness
     *            the introCarteraCOBusiness to set
     */
    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    /**
     * @return the incidenciasPasosSPBusiness
     */
    public IIncidenciasPasosSPBusiness getIncidenciasPasosSPBusiness() {
        return incidenciasPasosSPBusiness;
    }

    /**
     * @param incidenciasPasosSPBusiness
     *            the incidenciasPasosSPBusiness to set
     */
    public void setIncidenciasPasosSPBusiness(IIncidenciasPasosSPBusiness incidenciasPasosSPBusiness) {
        this.incidenciasPasosSPBusiness = incidenciasPasosSPBusiness;
    }

    /**
     * @return the clienteCCBusiness
     */
    public IClienteCCBusiness getClienteCCBusiness() {
        return clienteCCBusiness;
    }

    /**
     * @param clienteCCBusiness
     *            the clienteCCBusiness to set
     */
    public void setClienteCCBusiness(IClienteCCBusiness clienteCCBusiness) {
        this.clienteCCBusiness = clienteCCBusiness;
    }

    /**
     * @return the carteraCOBusiness
     */
    public ICarteraCOBusiness getCarteraCOBusiness() {
        return carteraCOBusiness;
    }

    /**
     * @param carteraCOBusiness
     *            the carteraCOBusiness to set
     */
    public void setCarteraCOBusiness(ICarteraCOBusiness carteraCOBusiness) {
        this.carteraCOBusiness = carteraCOBusiness;
    }

    /**
     * @return the canceladoCOBusiness
     */
    public ICanceladoCOBusiness getCanceladoCOBusiness() {
        return canceladoCOBusiness;
    }

    /**
     * @param canceladoCOBusiness
     *            the canceladoCOBusiness to set
     */
    public void setCanceladoCOBusiness(ICanceladoCOBusiness canceladoCOBusiness) {
        this.canceladoCOBusiness = canceladoCOBusiness;
    }

    /**
     * @return the clienteBloqueoCCBusiness
     */
    public IClienteBloqueoCCBusiness getClienteBloqueoCCBusiness() {
        return clienteBloqueoCCBusiness;
    }

    /**
     * @param clienteBloqueoCCBusiness
     *            the clienteBloqueoCCBusiness to set
     */
    public void setClienteBloqueoCCBusiness(IClienteBloqueoCCBusiness clienteBloqueoCCBusiness) {
        this.clienteBloqueoCCBusiness = clienteBloqueoCCBusiness;
    }

    /**
     * @return the logCCBusiness
     */
    public ILogCCBusiness getLogCCBusiness() {
        return logCCBusiness;
    }

    /**
     * @param logCCBusiness
     *            the logCCBusiness to set
     */
    public void setLogCCBusiness(ILogCCBusiness logCCBusiness) {
        this.logCCBusiness = logCCBusiness;
    }

    /**
     * @return the cabecerasCajaCOBusiness
     */
    public ICabecerasCajaCOBusiness getCabecerasCajaCOBusiness() {
        return cabecerasCajaCOBusiness;
    }

    /**
     * @param cabecerasCajaCOBusiness
     *            the cabecerasCajaCOBusiness to set
     */
    public void setCabecerasCajaCOBusiness(ICabecerasCajaCOBusiness cabecerasCajaCOBusiness) {
        this.cabecerasCajaCOBusiness = cabecerasCajaCOBusiness;
    }

    /**
     * @return the operacionesCajaCOBusiness
     */
    public IOperacionesCajaCOBusiness getOperacionesCajaCOBusiness() {
        return operacionesCajaCOBusiness;
    }

    /**
     * @param operacionesCajaCOBusiness
     *            the operacionesCajaCOBusiness to set
     */
    public void setOperacionesCajaCOBusiness(IOperacionesCajaCOBusiness operacionesCajaCOBusiness) {
        this.operacionesCajaCOBusiness = operacionesCajaCOBusiness;
    }

    public final IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public final void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public IPaymefyBusiness getPaymefyBusiness() {
        return paymefyBusiness;
    }

    public void setPaymefyBusiness(IPaymefyBusiness paymefyBusiness) {
        this.paymefyBusiness = paymefyBusiness;
    }

    public IMessageMQBusiness getMessageMQBusiness() {
        return messageMQBusiness;
    }

    public void setMessageMQBusiness(IMessageMQBusiness messageMQBusiness) {
        this.messageMQBusiness = messageMQBusiness;
    }

    public IComunicacionesBusiness getComunicacionesBusiness() {
        return comunicacionesBusiness;
    }

    public void setComunicacionesBusiness(IComunicacionesBusiness comunicacionesBusiness) {
        this.comunicacionesBusiness = comunicacionesBusiness;
    }

}