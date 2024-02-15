package es.gossan.gosbilling.tarificacion.ra.bean;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.FinalResponseParamEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.llamadas.ra.business.IDesFranHorAsocRABusiness;
import es.gossan.gosbilling.llamadas.ra.business.ITipLlamadaRABusiness;
import es.gossan.gosbilling.llamadas.ra.dto.DesFranHorAsocRADTO;
import es.gossan.gosbilling.llamadas.ra.dto.TipLlamadaRADTO;
import es.gossan.gosbilling.tarificacion.ra.business.IBolsasMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.IDescuLlamadaMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.IPatDescuLlamMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.business.ITipValorMKRABusiness;
import es.gossan.gosbilling.tarificacion.ra.dto.BolsasMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.DescuLlamadaMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.PatDescuLlamMKRADTO;
import es.gossan.gosbilling.tarificacion.ra.dto.TipValorMKRADTO;
import es.gossan.gosbilling.wizard.GrafosEstadosMKEnum;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * Proceso crear descuentos tarifariso
 * 
 * @author jmsanchezmartagon
 * 
 *         TipValor
 * 
 *         0 --> Porcentaje,
 * 
 *         caso especial 0 y tip_llamada -1 --> aplica la bolsa consumo mínimo
 * 
 *         1 --> Importe
 * 
 *         2 --> Bolsa (Aplica la bolsa)
 * 
 *         3 --> Aplica a todos los abonados del clientes
 * 
 *         4 --> Sólo sábados y domingos
 * 
 *         5 --> Sólo sábados y domingos a todos los abonados del clientes
 * 
 *         6 --> laborables aplica la bolsa los días laborables
 * 
 *         7 --> Importe más establecimiento Plan tarifario
 * 
 *         8 --> Importe más establecimiento de pantalla
 * 
 *         9 --> Bolsa + importe con establecimiento en pantlla (Se aplica cuando la bolsa se acaba)
 * 
 *         10 --> Integrados Extra: bolsa específica, 10 minutos diarios y 120 los fines de semana
 */
public class CrearDescuentoLlamadasBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -6728629988852424616L;

    private static final Logger logger = Logger.getLogger(CrearDescuentoLlamadasBean.class);

    private IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness;
    private IDescuLlamadaMKRABusiness descuLlamadaMKRABusiness;
    private IBolsasMKRABusiness bolsasMKRABusiness;
    private IDesFranHorAsocRABusiness desFranHorAsocRABusiness;
    private ITipLlamadaRABusiness tipLlamadaRABusiness;
    private ITipValorMKRABusiness tipValorMKRABusiness;

    private TarificacionWorkFlow tarificacionWorkFlow;

    private PatDescuLlamMKRADTO dto;
    private DescuLlamadaMKRADTO elemento; // elemento que estamos dando de alta
    private DescuLlamadaMKRADTO selected; // elemento seleccionado
    private BolsasMKRADTO bolsaNueva; // bolsa que damos de alta.
    private boolean mostrarPopup; // indicador para mostrar el popup de bolsa.

    private List<BolsasMKRADTO> bolsas = null; // listado de bolsas disponibles.
    private BolsasMKRADTO bolsaSelect = null; // elemento seleccionado.
    private List<SelectItem> desFranHorAsoc = null;
    private List<SelectItem> tiposLlamada = null;
    private List<SelectItem> tipoValor = null;
    private List<TipValorMKRADTO> listValor = null;
    private boolean mostrarBolsa = false;
    private boolean mostrarConsumoMinimo = false;

    private List<String> prefijos;

    private boolean eventInit;

    public CrearDescuentoLlamadasBean() {
        eventInit = false;
    }

    @Override
    public void init() {

        tarificacionWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_TARIFARIO));
        tarificacionWorkFlow.addPaginaActual(StaticRed.CREAR_DESCUENTO_LLAMADA);

        tarificacionWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return CrearDescuentoLlamadasBean.this.accionSiguiente();
            }
        });

        try {
            bolsas = bolsasMKRABusiness.findAll(null);
            desFranHorAsoc = UtilsEnum.instance.parser2SelectItem(desFranHorAsocRABusiness.findAll(null));
            tiposLlamada = UtilsEnum.instance.parser2SelectItem(tipLlamadaRABusiness.findAll(null));
            listValor = tipValorMKRABusiness.findAll(null);
            tipoValor = UtilsEnum.instance.parser2SelectItem(listValor);
            prefijos = descuLlamadaMKRABusiness.obtenerPrefijos();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }

    }

    public void onload(ComponentSystemEvent event) {
        if (!eventInit) {
            eventInit = true;
            dto = tarificacionWorkFlow.getPatDescuento();
            elemento = new DescuLlamadaMKRADTO();
            if (listValor != null && !listValor.isEmpty()) {
                elemento.setTipValor(UtilsEnum.instance.clone(listValor.get(0)));
            } else {
                elemento.setTipValor(new TipValorMKRADTO());
            }
            elemento.setBolsa(new BolsasMKRADTO());
            elemento.setFranjaHoraria(new DesFranHorAsocRADTO());
            elemento.setPatronDescuento(dto);
            elemento.setTipoLlamada(new TipLlamadaRADTO());
            elemento.setFecDesde(new Date());
            mostrarPopup = false;
            mostrarBolsa = mostrarConsumoMinimo = false;
        }
    }

    private int accionSiguiente() {
        int outcome = -1;
        // validar
        if (dto.getDescuentos() == null || dto.getDescuentos().isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_DESCUENTO_VACIO)));
            // Para crear el descuento tarifario almenos debe crear un descuento en llamadas.
        } else {
            if (validarBolsasDescuento()) {
                try {
                    if (tarificacionWorkFlow.getOperacion().getValue() == GrafosEstadosMKEnum.MODIFICAR_DESCUENTO_TARIFARIO.getValue()) {
                        patDescuLlamMKRABusiness.modify(dto);
                        outcome = 0;
                    } else {
                        patDescuLlamMKRABusiness.create(dto);
                        outcome = 0;
                    }
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException e) {
                    logger.debug(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
                }
            }
        }
        return outcome;
    }

    public void eliminarRegistro(ActionEvent evt) {
        if (selected != null) {
            dto.getDescuentos().remove(selected);
        }
    }

    public void anadirRegistro(ActionEvent evt) {
        if (validarDescuLlamada(elemento)) {
            if (dto.getDescuentos() == null) {
                dto.setDescuentos(new ArrayList<DescuLlamadaMKRADTO>());
            }
            boolean existe = false;
            int pos = 0;
            DescuLlamadaMKRADTO ele = null;
            if (!dto.getDescuentos().isEmpty()) {
                for (DescuLlamadaMKRADTO item : dto.getDescuentos()) {
                    if (item.getDtoID().longValue() == elemento.getDtoID().longValue()) {
                        existe = true;
                        ele = item;
                        break;
                    }
                    pos++;
                }

            }
            if (!existe) {
                dto.getDescuentos().add(elemento);
            } else {
                dto.getDescuentos().remove(ele);
                elemento.setModificado(true);
                dto.getDescuentos().add(pos, elemento);
                ele = null;
            }
            Long id = null;
            for (SelectItem item : this.desFranHorAsoc) {
                id = (Long) item.getValue();
                if (id != null && elemento.getFranjaHoraria().getId().longValue() == id.longValue()) {
                    elemento.getFranjaHoraria().setName(item.getLabel());
                    break;
                }
            }
            for (SelectItem item : this.tiposLlamada) {
                id = (Long) item.getValue();
                if (id != null && elemento.getTipoLlamada().getId().longValue() == id.longValue()) {
                    elemento.getTipoLlamada().setName(item.getLabel());
                    break;
                }
            }
            id = null;

            elemento = new DescuLlamadaMKRADTO();
            elemento.setFecDesde(new Date());
            if (listValor != null && !listValor.isEmpty()) {
                elemento.setTipValor(new TipValorMKRADTO());
                elemento.getTipValor().setId((Long) tipoValor.get(0).getValue());
            } else {
                elemento.setTipValor(new TipValorMKRADTO());
            }
            elemento.setBolsa(new BolsasMKRADTO());
            elemento.setFranjaHoraria(new DesFranHorAsocRADTO());
            elemento.setPatronDescuento(dto);
            elemento.setTipoLlamada(new TipLlamadaRADTO());
            mostrarBolsa = mostrarConsumoMinimo = false;

        } else {
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.ERROR_VALIDACION, true);
        }
    }

    /**
     * 
     */
    private boolean validarDescuLlamada(DescuLlamadaMKRADTO ele) {
        boolean valido = false;
        if (ele == null || ele.getFranjaHoraria() == null || ele.getFranjaHoraria().getId() == null) {
            // El campo franja Horaria es obligatorio
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_FR_HORARIA_OBL)));

        } else {
            if (ele.getTipoLlamada() == null || ele.getTipoLlamada().getId() == null) {
                // El campo tipo de llamada es obligatorio.
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_TIPO_LLAMADA_OBL)));
            } else {
                if (StringUtils.isBlank(ele.getName())) {
                    // El campo nombre del descuento no puede estar vacío.
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_NOMBRE)));
                } else {
                    if (StringUtils.isBlank(ele.getNumPrefijo())) {
                        // El campo num prejio es obligatorio
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_PREFIJO_OBL)));
                    } else {
                        if (ele.getFecDesde() == null) {
                            // El campo Fecha Desde es obligatorio
                            FacesContext.getCurrentInstance().addMessage(
                                    null,
                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_FEC_DESDE_OBL)));
                        } else {
                            if (ele.getFecHasta() != null && ele.getFecHasta().before(ele.getFecDesde())) {
                                // El campo Fecha hasta debe ser superior a la fecha desde (ele.getFecDesde())
                                FacesContext.getCurrentInstance().addMessage(
                                        null,
                                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                                FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_FEC_DESDE, (new SimpleDateFormat(
                                                        "dd/MM/yyyy")).format(ele.getFecDesde()))));
                            } else {
                                if (elemento.getTipValor() == null || elemento.getTipValor().getId() == null) {
                                    // El campo tipo de valor es obligatorio.
                                    FacesContext.getCurrentInstance().addMessage(
                                            null,
                                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_TIPO_VALOR_OBL)));
                                } else {
                                    if (ele.getTipValor() != null && ele.getTipValor().getIndBolsa() != null
                                            && ele.getTipValor().getIndBolsa().intValue() != 1
                                            && (ele.getImpDescuento() == null || ele.getImpDescuento() <= 0)) {
                                        // El campo Importe es obligatorio y debe ser mayor que 0
                                        FacesContext.getCurrentInstance().addMessage(
                                                null,
                                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_IMPORTE_OBL)));
                                    } else {
                                        if (ele.getImpEstablecimiento() != null && ele.getImpEstablecimiento().doubleValue() < 0) {
                                            // importe del establecimiento no puede ser un número negativo
                                            FacesContext.getCurrentInstance().addMessage(
                                                    null,
                                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_ESTABLECIMIENTO)));
                                        } else {
                                            valido = true;
                                            if (dto.getDescuentos() != null && !dto.getDescuentos().isEmpty()) {
                                                for (DescuLlamadaMKRADTO item : dto.getDescuentos()) {
                                                    if (item.getFranjaHoraria().getId().equals(ele.getFranjaHoraria().getId())
                                                            && item.getTipoLlamada().getId().equals(ele.getTipoLlamada().getId())
                                                            && UtilsEnum.instance.limpiarFecha(item.getFecDesde()).equals(
                                                                    UtilsEnum.instance.limpiarFecha(ele.getFecDesde()))
                                                            && StringUtils.equalsIgnoreCase(item.getNumPrefijo(), ele.getNumPrefijo())
                                                            && item.getDtoID().longValue() != ele.getDtoID().longValue()) {
                                                        valido = false;
                                                        break;
                                                    }
                                                }
                                                if (!valido) {
                                                    // Ya existe un descuento en llamada con las mismas caracteristicas.
                                                    FacesContext
                                                            .getCurrentInstance()
                                                            .addMessage(
                                                                    null,
                                                                    new FacesMessage(
                                                                            FacesMessage.SEVERITY_WARN,
                                                                            StringUtils.EMPTY,
                                                                            UtilsMessagesEnum.instance
                                                                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_TIPO_VALOR_UNICO)));

                                                }
                                            }
                                        }

                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return valido;
    }

    private boolean validarBolsasDescuento() {
        boolean valido = true;
        List<DescuLlamadaMKRADTO> list = dto.getDescuentos();

        if (list != null && !list.isEmpty()) {
            for (DescuLlamadaMKRADTO item : list) {
                for (DescuLlamadaMKRADTO ele : list) {
                    if (item != ele) { // no queremos comparar el mismo objeto.
                        if (UtilsEnum.instance.equalsObject(item.getFranjaHoraria().getId(), ele.getFranjaHoraria().getId())
                                && UtilsEnum.instance.equalsObject(item.getTipoLlamada().getId(), ele.getTipoLlamada().getId())
                                && UtilsEnum.instance.equalsObject(item.getFecDesde(), ele.getFecDesde())
                                && StringUtils.equalsIgnoreCase(item.getNumPrefijo(), ele.getNumPrefijo())) {
                            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

                            FacesContext.getCurrentInstance().addMessage(
                                    null,
                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                            FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_VALIDACION_BOLSAS, ele.getFranjaHoraria().getName(), ele
                                                    .getTipoLlamada().getName(), sdf.format(ele.getFecDesde()), ele.getNumPrefijo())));
                            valido = false;
                            break;
                        }
                    }
                }
                if (!valido) {
                    break;
                }
            }
        }

        return valido;
    }

    // Gestión de popup bolsa
    // Abre el popup
    public void abrirPopupBolsa(ActionEvent evt) {
        mostrarPopup = true;
        bolsaSelect = null;
        bolsaNueva = new BolsasMKRADTO();
    }

    // Cerrar el popup de seleccion de bolsas
    public void cerrarPopupBolsa(ActionEvent evt) {
        mostrarPopup = false;
    }

    // cerar el popup creando una nueva bolsa
    public void crearBolsa(ActionEvent evt) {
        if (bolsaNueva.getImpConsumoMinimo() == null && bolsaNueva.getNumMinutos() == null) {
            // Es obligatorio informar num
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_CONSUMO_MINUTOS)));
        } else {
            if (bolsaNueva.getNumMinutos() != null && bolsaNueva.getNumMinutos().longValue() <= 0) {
                // debe informar un numero de minutos superior a 0
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_BOLSA_MINUTOS)));
            } else {
                if (bolsaNueva.getImpConsumoMinimo() != null && bolsaNueva.getImpConsumoMinimo().doubleValue() <= 0) {
                    // de informar un consumo minimo mayor que 0
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_CONSUMO_MINIMO)));
                } else {
                    mostrarPopup = false;
                    elemento.setBolsa(bolsaNueva);
                    bolsas.add(bolsaNueva);
                    this.elemento.setBolsa(bolsaNueva);
                    JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
                }
            }
        }
    }

    // cierra el popup seleccionando una bolsa.
    public void seleccionarBolsa(ActionEvent evt) {
        if (bolsaSelect != null) {
            mostrarPopup = false;
            elemento.setBolsa(bolsaSelect);
            bolsaSelect = null;
            JSFUtils.instance.addResponseParam(FinalResponseParamEnum.SUCCESS, true);
        } else {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_CREAR_DESCUENTO_LLAMADA_V_SELECCION_BOLSA)));
        }
    }

    public void prepareUpdate(ActionEvent evt) {
        if (selected != null) {
            elemento = UtilsEnum.instance.clone(selected);
            mostrarBolsa = elemento.getTipValor() != null && elemento.getTipValor().getIndBolsa() != null
                    && elemento.getTipValor().getIndBolsa().intValue() == 1;
            if (elemento.getTipValor() != null
                    && elemento.getTipValor().getId() != null
                    && elemento.getTipValor().getId().longValue() == 0
                    && (elemento.getTipoLlamada() != null && elemento.getTipoLlamada().getId() != null && elemento.getTipoLlamada().getId()
                            .longValue() == -1)) {
                mostrarBolsa = true;
                mostrarConsumoMinimo = true;
            }
        }
    }

    public void handleTipoValor() {
        // mostrarBolsa = elemento.getTi
        mostrarBolsa = false;
        mostrarConsumoMinimo = false;
        if (listValor != null && !listValor.isEmpty()) {
            for (TipValorMKRADTO item : listValor) {
                if (item.getId().longValue() == elemento.getTipValor().getId().longValue()) {
                    elemento.setTipValor(UtilsEnum.instance.clone(item));

                    if (elemento.getTipValor().getId().longValue() == 0) { // tipo 0 Porcentaje
                        if ((elemento.getTipoLlamada() != null && elemento.getTipoLlamada().getId() != null && elemento.getTipoLlamada().getId()
                                .longValue() == -1)) {
                            mostrarBolsa = mostrarConsumoMinimo = true;
                        } else {
                            mostrarBolsa = elemento.getTipValor().getIndBolsa() != null && elemento.getTipValor().getIndBolsa().intValue() == 1;
                        }
                    } else {
                        mostrarBolsa = elemento.getTipValor().getIndBolsa() != null && elemento.getTipValor().getIndBolsa().intValue() == 1;
                    }
                    break;
                }
            }
        }
    }

    public void handleTipLlamada() {
        if (elemento.getTipValor() != null && elemento.getTipValor().getId() != null && elemento.getTipValor().getId().longValue() == 0) {
            mostrarBolsa = mostrarConsumoMinimo = (elemento.getTipoLlamada() != null && elemento.getTipoLlamada().getId() != null && elemento
                    .getTipoLlamada().getId().longValue() == -1);
        }
    }

    public void limpiar(ActionEvent evt) {
        elemento = new DescuLlamadaMKRADTO();
        elemento.setFecDesde(new Date());
        elemento.setBolsa(new BolsasMKRADTO());
        if (listValor != null && !listValor.isEmpty()) {
            elemento.setTipValor(new TipValorMKRADTO());
            elemento.getTipValor().setId((Long) tipoValor.get(0).getValue());
        } else {
            elemento.setTipValor(new TipValorMKRADTO());
        }
        elemento.setFranjaHoraria(new DesFranHorAsocRADTO());
        elemento.setPatronDescuento(dto);
        elemento.setTipoLlamada(new TipLlamadaRADTO());
        mostrarBolsa = mostrarConsumoMinimo = false;
    }

    /**
     * @return the patDescuLlamMKRABusiness
     */
    public IPatDescuLlamMKRABusiness getPatDescuLlamMKRABusiness() {
        return patDescuLlamMKRABusiness;
    }

    /**
     * @param patDescuLlamMKRABusiness
     *            the patDescuLlamMKRABusiness to set
     */
    public void setPatDescuLlamMKRABusiness(IPatDescuLlamMKRABusiness patDescuLlamMKRABusiness) {
        this.patDescuLlamMKRABusiness = patDescuLlamMKRABusiness;
    }

    /**
     * @return the bolsasMKRABusiness
     */
    public IBolsasMKRABusiness getBolsasMKRABusiness() {
        return bolsasMKRABusiness;
    }

    /**
     * @param bolsasMKRABusiness
     *            the bolsasMKRABusiness to set
     */
    public void setBolsasMKRABusiness(IBolsasMKRABusiness bolsasMKRABusiness) {
        this.bolsasMKRABusiness = bolsasMKRABusiness;
    }

    /**
     * @return the desFranHorAsocRABusiness
     */
    public IDesFranHorAsocRABusiness getDesFranHorAsocRABusiness() {
        return desFranHorAsocRABusiness;
    }

    /**
     * @param desFranHorAsocRABusiness
     *            the desFranHorAsocRABusiness to set
     */
    public void setDesFranHorAsocRABusiness(IDesFranHorAsocRABusiness desFranHorAsocRABusiness) {
        this.desFranHorAsocRABusiness = desFranHorAsocRABusiness;
    }

    /**
     * @return the tipLlamadaRABusiness
     */
    public ITipLlamadaRABusiness getTipLlamadaRABusiness() {
        return tipLlamadaRABusiness;
    }

    /**
     * @param tipLlamadaRABusiness
     *            the tipLlamadaRABusiness to set
     */
    public void setTipLlamadaRABusiness(ITipLlamadaRABusiness tipLlamadaRABusiness) {
        this.tipLlamadaRABusiness = tipLlamadaRABusiness;
    }

    /**
     * @return the tarificacionWorkFlow
     */
    public TarificacionWorkFlow getTarificacionWorkFlow() {
        return tarificacionWorkFlow;
    }

    /**
     * @param tarificacionWorkFlow
     *            the tarificacionWorkFlow to set
     */
    public void setTarificacionWorkFlow(TarificacionWorkFlow tarificacionWorkFlow) {
        this.tarificacionWorkFlow = tarificacionWorkFlow;
    }

    /**
     * @return the dto
     */
    public PatDescuLlamMKRADTO getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(PatDescuLlamMKRADTO dto) {
        this.dto = dto;
    }

    /**
     * @return the elemento
     */
    public DescuLlamadaMKRADTO getElemento() {
        return elemento;
    }

    /**
     * @param elemento
     *            the elemento to set
     */
    public void setElemento(DescuLlamadaMKRADTO elemento) {
        this.elemento = elemento;
    }

    /**
     * @return the bolsaNueva
     */
    public BolsasMKRADTO getBolsaNueva() {
        return bolsaNueva;
    }

    /**
     * @param bolsaNueva
     *            the bolsaNueva to set
     */
    public void setBolsaNueva(BolsasMKRADTO bolsaNueva) {
        this.bolsaNueva = bolsaNueva;
    }

    /**
     * @return the mostrarPopup
     */
    public boolean isMostrarPopup() {
        return mostrarPopup;
    }

    /**
     * @param mostrarPopup
     *            the mostrarPopup to set
     */
    public void setMostrarPopup(boolean mostrarPopup) {
        this.mostrarPopup = mostrarPopup;
    }

    /**
     * @return the bolsas
     */
    public List<BolsasMKRADTO> getBolsas() {
        return bolsas;
    }

    /**
     * @param bolsas
     *            the bolsas to set
     */
    public void setBolsas(List<BolsasMKRADTO> bolsas) {
        this.bolsas = bolsas;
    }

    /**
     * @return the bolsaSelect
     */
    public BolsasMKRADTO getBolsaSelect() {
        return bolsaSelect;
    }

    /**
     * @param bolsaSelect
     *            the bolsaSelect to set
     */
    public void setBolsaSelect(BolsasMKRADTO bolsaSelect) {
        this.bolsaSelect = bolsaSelect;
    }

    /**
     * @return the desFranHorAsoc
     */
    public List<SelectItem> getDesFranHorAsoc() {
        return desFranHorAsoc;
    }

    /**
     * @param desFranHorAsoc
     *            the desFranHorAsoc to set
     */
    public void setDesFranHorAsoc(List<SelectItem> desFranHorAsoc) {
        this.desFranHorAsoc = desFranHorAsoc;
    }

    /**
     * @return the tiposLlamada
     */
    public List<SelectItem> getTiposLlamada() {
        return tiposLlamada;
    }

    /**
     * @param tiposLlamada
     *            the tiposLlamada to set
     */
    public void setTiposLlamada(List<SelectItem> tiposLlamada) {
        this.tiposLlamada = tiposLlamada;
    }

    /**
     * @return the selected
     */
    public DescuLlamadaMKRADTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(DescuLlamadaMKRADTO selected) {
        this.selected = selected;
    }

    /**
     * @return the tipValorMKRABusiness
     */
    public ITipValorMKRABusiness getTipValorMKRABusiness() {
        return tipValorMKRABusiness;
    }

    /**
     * @param tipValorMKRABusiness
     *            the tipValorMKRABusiness to set
     */
    public void setTipValorMKRABusiness(ITipValorMKRABusiness tipValorMKRABusiness) {
        this.tipValorMKRABusiness = tipValorMKRABusiness;
    }

    /**
     * @return the tipoValor
     */
    public List<SelectItem> getTipoValor() {
        return tipoValor;
    }

    /**
     * @param tipoValor
     *            the tipoValor to set
     */
    public void setTipoValor(List<SelectItem> tipoValor) {
        this.tipoValor = tipoValor;
    }

    /**
     * @return the listValor
     */
    public List<TipValorMKRADTO> getListValor() {
        return listValor;
    }

    /**
     * @param listValor
     *            the listValor to set
     */
    public void setListValor(List<TipValorMKRADTO> listValor) {
        this.listValor = listValor;
    }

    /**
     * @return the mostrarBolsa
     */
    public boolean isMostrarBolsa() {
        return mostrarBolsa;
    }

    /**
     * @param mostrarBolsa
     *            the mostrarBolsa to set
     */
    public void setMostrarBolsa(boolean mostrarBolsa) {
        this.mostrarBolsa = mostrarBolsa;
    }

    /**
     * @return the mostrarConsumoMinimo
     */
    public boolean isMostrarConsumoMinimo() {
        return mostrarConsumoMinimo;
    }

    /**
     * @param mostrarConsumoMinimo
     *            the mostrarConsumoMinimo to set
     */
    public void setMostrarConsumoMinimo(boolean mostrarConsumoMinimo) {
        this.mostrarConsumoMinimo = mostrarConsumoMinimo;
    }

    /**
     * @return the descuLlamadaMKRABusiness
     */
    public IDescuLlamadaMKRABusiness getDescuLlamadaMKRABusiness() {
        return descuLlamadaMKRABusiness;
    }

    /**
     * @param descuLlamadaMKRABusiness
     *            the descuLlamadaMKRABusiness to set
     */
    public void setDescuLlamadaMKRABusiness(IDescuLlamadaMKRABusiness descuLlamadaMKRABusiness) {
        this.descuLlamadaMKRABusiness = descuLlamadaMKRABusiness;
    }

    /**
     * @return the prefijos
     */
    public List<String> getPrefijos() {
        return prefijos;
    }

    /**
     * @param prefijos
     *            the prefijos to set
     */
    public void setPrefijos(List<String> prefijos) {
        this.prefijos = prefijos;
    }

}
