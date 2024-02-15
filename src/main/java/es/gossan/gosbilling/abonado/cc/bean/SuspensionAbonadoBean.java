package es.gossan.gosbilling.abonado.cc.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.ComparatorSelectItems;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.abonado.cc.business.IAbonadoServicioCCBusiness;
import es.gossan.gosbilling.abonado.cc.business.IAbonadosCCBusiness;
import es.gossan.gosbilling.abonado.cc.dto.AbonadoServicioCCDTO;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.business.IClienteBloqueoCCBusiness;
import es.gossan.gosbilling.clientes.cc.dto.ClienteBloqueoCCDTO;
import es.gossan.gosbilling.ge.business.IMotivosOperGEBusiness;
import es.gossan.gosbilling.ge.dto.MotivosOperEnum;
import es.gossan.gosbilling.ge.dto.MotivosOperGEDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

public class SuspensionAbonadoBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -1900574810825259772L;
    public static final Logger logger = Logger.getLogger(SuspensionAbonadoBean.class);

    private IAbonadoServicioCCBusiness abonadoServicioCCBusiness;
    private List<AbonadoServicioCCDTO> list;
    private AbonadoServicioCCDTO selected;
    private AbonadoServicioCCDTO suspension;
    private IClienteBloqueoCCBusiness clienteBloqueoCCBusiness;
    private IParamGSBusiness paramGSBusiness;
    private IAbonadosCCBusiness abonadosCCBusiness;
    private IMotivosOperGEBusiness motivosOperGEBusiness;

    private boolean altaMes;
    private boolean visible;
    private boolean editar;
    private boolean bloqueado = false;
    private String idProvision = null;

    // atributos para la gestión del popup
    private boolean visibleGenPorPeriodos = false;
    private Integer mesInicio = null;
    private Integer mesFin = null;
    private Integer anyoInicio = null;
    private Integer anyoFin = null;
    private Long motivoOperId = null;
    private String obsMotivoOper = null;
    private List<SelectItem> meses = null;
    private List<SelectItem> mesesFin = null;
    private List<SelectItem> anyos = null;
    private List<SelectItem> anyosMasOriginal = null;
    private List<SelectItem> anyosMasFinal = null;
    private AbonadosCCDTO abonado = null;
    private List<SelectItem> motivosOper;
    private List<MotivosOperGEDTO> listMotivosOperDTO;

    @Override
    public void init() {
        try {
            visible = false;
            editar = false;
            bloqueado = true;

            processRequest();

            if (abonado != null && abonado.getId() != null) {

                abonado = abonadosCCBusiness.getMinimalById(abonado);

                if (abonado != null) {

                    inicializarCombos();

                    list = abonadoServicioCCBusiness.buscarSuspension(new AbonadoServicioCCDTO(abonado));

                    bloqueado = clienteBloqueoCCBusiness.bloqueado(new ClienteBloqueoCCDTO(abonado.getCliente().getId())) >= 1;

                    ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.SUSPENSIONES_POR_MESES);
                    altaMes = param != null && !StringUtils.isBlank(param.getValor());
                }

                inicializarDTOSuspension();
            }
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        }
    }

    private void inicializarCombos() {
        meses = new ArrayList<SelectItem>(12);
        meses.add(new SelectItem(new Integer(GregorianCalendar.JANUARY), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "0")));
        meses.add(
                new SelectItem(new Integer(GregorianCalendar.FEBRUARY), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "1")));
        meses.add(new SelectItem(new Integer(GregorianCalendar.MARCH), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "2")));
        meses.add(new SelectItem(new Integer(GregorianCalendar.APRIL), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "3")));
        meses.add(new SelectItem(new Integer(GregorianCalendar.MAY), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "4")));
        meses.add(new SelectItem(new Integer(GregorianCalendar.JUNE), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "5")));
        meses.add(new SelectItem(new Integer(GregorianCalendar.JULY), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "6")));
        meses.add(new SelectItem(new Integer(GregorianCalendar.AUGUST), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "7")));
        meses.add(
                new SelectItem(new Integer(GregorianCalendar.SEPTEMBER), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "8")));
        meses.add(new SelectItem(new Integer(GregorianCalendar.OCTOBER), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "9")));
        meses.add(
                new SelectItem(new Integer(GregorianCalendar.NOVEMBER), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "10")));
        meses.add(
                new SelectItem(new Integer(GregorianCalendar.DECEMBER), UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MONTH_ + "11")));

        mesesFin = new ArrayList<>(12);
        for (int i = 1; i < 12; i++) {
            mesesFin.add(meses.get(i));
        }
        mesesFin.add(meses.get(0));

        GregorianCalendar gc = new GregorianCalendar();
        int abase = gc.get(GregorianCalendar.YEAR);
        gc = null;
        anyos = new ArrayList<SelectItem>();
        for (int i = 0; i <= 10; i++, abase++) {
            anyos.add(new SelectItem(abase, String.valueOf(abase)));
        }
    }

    private void cargarComboMotivosOper(MotivosOperGEDTO motivoOperado) throws BusinessException, RuleException {
        if (listMotivosOperDTO == null) {
            MotivosOperGEDTO filtro = new MotivosOperGEDTO();
            filtro.setOperacion(MotivosOperEnum.ALTA_SUSPENSION);
            listMotivosOperDTO = motivosOperGEBusiness.find(filtro);
        }

        motivosOper = new ArrayList<>();
        if (listMotivosOperDTO != null && !listMotivosOperDTO.isEmpty()) {
            for (MotivosOperGEDTO motivoOperacionLoop : listMotivosOperDTO) {
                if (motivoOperacionLoop.getVisible().equals(Boolean.TRUE)
                        || (motivoOperado != null && motivoOperacionLoop.getId().equals(motivoOperado.getId()))) {
                    motivosOper.add(new SelectItem(motivoOperacionLoop.getId(), motivoOperacionLoop.getName()));
                }
            }
        }
    }

    private void processRequest() {

        String sid = JSFUtils.instance.getParameter(AttributeEnum.COD_ABONADO.name().toLowerCase());

        if (!StringUtils.isBlank(sid)) {
            try {
                abonado = new AbonadosCCDTO(Long.parseLong(sid));
                idProvision = StringUtils.trim(JSFUtils.instance.getParameter(AttributeEnum.COD_PROVISION.name().toLowerCase()));
            } catch (Exception ex) {
                abonado = null;
            }
        }
    }

    public void alta(ActionEvent evt) {

        try {
            if (altaMes) {
                if (mesInicio == null) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_VAL_MES_INICIAL));
                }
                if (anyoInicio == null) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_VAL_ANYO_INICIAL));
                }

                GregorianCalendar gc = new GregorianCalendar();
                gc.set(GregorianCalendar.MONTH, mesInicio);
                gc.set(GregorianCalendar.YEAR, anyoInicio);
                gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
                suspension.setFecDesde(gc.getTime());
                if (mesFin != null && anyoFin != null) {

                    gc.set(GregorianCalendar.MONTH, mesFin);
                    gc.set(GregorianCalendar.YEAR, anyoFin);
                    gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
                    suspension.setFecHasta(gc.getTime());
                } else {
                    suspension.setFecHasta(null);
                }
            }

            if (list == null || list.isEmpty()) {
                suspension.setId(1l);
            } else {
                long max = 0;
                // obtenemos el id máximo asignado
                for (AbonadoServicioCCDTO item : list) {
                    if (item.getId() != null && max < item.getId().longValue()) {
                        max = item.getId().longValue();
                    }
                }
                suspension.setId(max + 1l);
            }
            if (!StringUtils.isBlank(idProvision)) {
                suspension.setIdProvision(idProvision);
            }
            suspension.setAbonado(abonado);
            abonadoServicioCCBusiness.altaSuspension(suspension);
            list = abonadoServicioCCBusiness.buscarSuspension(new AbonadoServicioCCDTO(suspension.getAbonado()));
            inicializarDTOSuspension();
            visible = false;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void modificar(ActionEvent evt) {

        try {
            if (altaMes) {
                if (mesInicio == null) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_VAL_MES_INICIAL));
                }
                if (anyoInicio == null) {
                    throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_VAL_ANYO_INICIAL));
                }

                GregorianCalendar gc = new GregorianCalendar();
                gc.set(GregorianCalendar.MONTH, mesInicio);
                gc.set(GregorianCalendar.YEAR, anyoInicio);
                gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
                suspension.setFecDesde(gc.getTime());
                if (mesFin != null && anyoFin != null) {
                    gc.set(GregorianCalendar.MONTH, mesFin);
                    gc.set(GregorianCalendar.YEAR, anyoFin);
                    gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
                    suspension.setFecHasta(gc.getTime());
                } else {
                    suspension.setFecHasta(null);
                }

            }

            if (!StringUtils.isBlank(idProvision)) {
                suspension.setIdProvision(idProvision);
            }
            suspension.setAbonado(abonado);
            abonadoServicioCCBusiness.actualizarSuspension(suspension);
            list = abonadoServicioCCBusiness.buscarSuspension(new AbonadoServicioCCDTO(suspension.getAbonado()));
            inicializarDTOSuspension();
            visible = false;
            editar = false;
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void eliminar(ActionEvent evt) {
        try {

            if (!StringUtils.isBlank(idProvision)) {
                selected.setIdProvision(idProvision);
            }
            selected.setAbonado(abonado);
            abonadoServicioCCBusiness.eliminarSuspension(selected);
            list = abonadoServicioCCBusiness.buscarSuspension(new AbonadoServicioCCDTO(abonado));
            inicializarDTOSuspension();
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public String volver() {
        return StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                + abonado.getCliente().getId().longValue();
    }

    public void verPopupAlta(ActionEvent evt) {
        try {
            visible = true;
            editar = false;

            inicializarDTOSuspension();

            if (altaMes) {
                GregorianCalendar gc = new GregorianCalendar();
                mesInicio = gc.get(GregorianCalendar.MONTH);
                anyoInicio = gc.get(GregorianCalendar.YEAR);
                gc.add(GregorianCalendar.MONTH, 1);
                mesFin = gc.get(GregorianCalendar.MONTH);
                anyoFin = gc.get(GregorianCalendar.YEAR);
                anyosMasOriginal = anyos;
                anyosMasFinal = anyos;

            }

            cargarComboMotivosOper(null);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    private void inicializarDTOSuspension() {
        suspension = new AbonadoServicioCCDTO();
        suspension.setAbonado(abonado);
        suspension.setMotivoOper(new MotivosOperGEDTO());
    }

    public void verPopupEdicion(ActionEvent evt) {
        try {
            visible = true;
            editar = true;
            suspension = UtilsEnum.instance.clone(selected);

            if (suspension.getMotivoOper() == null) {
                suspension.setMotivoOper(new MotivosOperGEDTO());
            }

            if (altaMes) {
                anyosMasOriginal = new ArrayList<>(anyos);
                anyosMasFinal = new ArrayList<>(anyos);

                GregorianCalendar gc = new GregorianCalendar();
                gc.setTime(suspension.getFecDesde());
                mesInicio = gc.get(GregorianCalendar.MONTH);
                anyoInicio = gc.get(GregorianCalendar.YEAR);

                boolean existe = false;
                String sAnyo = String.valueOf(anyoInicio);
                for (SelectItem si : anyos) {
                    if (sAnyo.equals(si.getLabel())) {
                        existe = true;
                        break;
                    }
                }
                if (!existe) {
                    anyosMasOriginal.add(new SelectItem(anyoInicio, sAnyo));
                    Collections.sort(anyosMasOriginal, ComparatorSelectItems.instance);
                }

                if (suspension.getFecHasta() != null) {
                    gc.setTime(suspension.getFecHasta());
                    mesFin = gc.get(GregorianCalendar.MONTH);
                    anyoFin = gc.get(GregorianCalendar.YEAR);

                    existe = false;
                    sAnyo = String.valueOf(anyoFin);
                    for (SelectItem si : anyos) {
                        if (sAnyo.equals(si.getLabel())) {
                            existe = true;
                            break;
                        }
                    }
                    if (!existe) {
                        anyosMasFinal.add(new SelectItem(anyoInicio, sAnyo));
                        Collections.sort(anyosMasFinal, ComparatorSelectItems.instance);
                    }

                } else {
                    mesFin = null;
                    anyoFin = null;
                }
            }

            cargarComboMotivosOper(suspension.getMotivoOper());

        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void abrirPopupGenerarPorPeriodos(ActionEvent evt) {
        try {
            visibleGenPorPeriodos = true;

            if (altaMes) {
                GregorianCalendar gc = new GregorianCalendar();
                mesInicio = gc.get(GregorianCalendar.MONTH);
                anyoInicio = gc.get(GregorianCalendar.YEAR);
                gc.add(GregorianCalendar.MONTH, 1);
                mesFin = gc.get(GregorianCalendar.MONTH);
                anyoFin = gc.get(GregorianCalendar.YEAR);
            }

            inicializarDTOSuspension();

            cargarComboMotivosOper(null);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void cerrarPopupGenerarPorPeriodos(ActionEvent evt) {
        visibleGenPorPeriodos = false;
    }

    public void generarPeriodos(ActionEvent evt) {
        boolean valido = true;

        if (mesInicio == null) {
            valido = false;
            // El mes de inicio es obligatorio
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_VAL_MES_INICIAL)));
        }

        if (mesFin == null) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_VAL_MES_FINAL)));
        }

        if (anyoInicio == null) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_VAL_ANYO_INICIAL)));
        }

        if (anyoFin == null) {
            valido = false;
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                    UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_VAL_ANYO_FINAL)));
        }

        if (valido) {
            if (mesInicio > mesFin && mesFin != GregorianCalendar.JANUARY) {
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_VAL_MES_INIFIN)));
            }

            if (anyoInicio > anyoFin) {
                valido = false;
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUSPESION_VAL_ANYO_INIFIN)));
            }
            if (valido) {
                GregorianCalendar gc = new GregorianCalendar();

                long max = 0;
                if (list != null && !list.isEmpty()) {
                    // obtenemos el id máximo asignado
                    for (AbonadoServicioCCDTO item : list) {
                        if (item.getId() != null && max < item.getId().longValue()) {
                            max = item.getId().longValue();
                        }
                    }
                }

                List<AbonadoServicioCCDTO> toPersist = new ArrayList<AbonadoServicioCCDTO>();
                for (int year = anyoInicio; year <= anyoFin; year++) {
                    gc.set(GregorianCalendar.MONTH, mesInicio);
                    gc.set(GregorianCalendar.YEAR, year);
                    gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
                    AbonadoServicioCCDTO item = new AbonadoServicioCCDTO(suspension.getAbonado());
                    item.setFecDesde(UtilsEnum.instance.limpiarFecha(gc.getTime()));

                    gc.set(GregorianCalendar.MONTH, mesFin);
                    if (mesFin == GregorianCalendar.JANUARY) {
                        gc.set(GregorianCalendar.YEAR, year + 1);
                    }
                    // gc.getActualMaximum(GregorianCalendar.DAY_OF_MONTH)
                    gc.set(GregorianCalendar.DAY_OF_MONTH, 1);
                    item.setFecHasta(UtilsEnum.instance.limpiarFecha(gc.getTime()));

                    item.setId(++max);

                    if (!StringUtils.isBlank(idProvision)) {
                        item.setIdProvision(idProvision);
                    }
                    item.setAbonado(abonado);

                    if (motivoOperId != null) {
                        item.setMotivoOper(new MotivosOperGEDTO(motivoOperId));
                        item.setObsMotivoOper(obsMotivoOper);
                    }

                    toPersist.add(item);
                }
                try {
                    if (!toPersist.isEmpty()) {
                        abonadoServicioCCBusiness.altaSuspension(toPersist);
                        list = abonadoServicioCCBusiness.buscarSuspension(new AbonadoServicioCCDTO(suspension.getAbonado()));
                        visibleGenPorPeriodos = false;
                    }
                } catch (BusinessException e) {
                    logger.error(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
                } catch (RuleException e) {
                    logger.debug(e.getMessage(), e);
                    FacesContext.getCurrentInstance().addMessage(null,
                            new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
                }
            }
        }

    }

    /**
     * @return the abonadoServicioCCBusiness
     */
    public IAbonadoServicioCCBusiness getAbonadoServicioCCBusiness() {
        return abonadoServicioCCBusiness;
    }

    /**
     * @param abonadoServicioCCBusiness
     *            the abonadoServicioCCBusiness to set
     */
    public void setAbonadoServicioCCBusiness(IAbonadoServicioCCBusiness abonadoServicioCCBusiness) {
        this.abonadoServicioCCBusiness = abonadoServicioCCBusiness;
    }

    /**
     * @return the list
     */
    public List<AbonadoServicioCCDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<AbonadoServicioCCDTO> list) {
        this.list = list;
    }

    /**
     * @return the suspension
     */
    public AbonadoServicioCCDTO getSuspension() {
        return suspension;
    }

    /**
     * @param suspension
     *            the suspension to set
     */
    public void setSuspension(AbonadoServicioCCDTO suspension) {
        this.suspension = suspension;
    }

    /**
     * @return the visible
     */
    public boolean isVisible() {
        return visible;
    }

    /**
     * @param visible
     *            the visible to set
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * @return the editar
     */
    public boolean isEditar() {
        return editar;
    }

    /**
     * @param editar
     *            the editar to set
     */
    public void setEditar(boolean editar) {
        this.editar = editar;
    }

    /**
     * @return the selected
     */
    public AbonadoServicioCCDTO getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(AbonadoServicioCCDTO selected) {
        this.selected = selected;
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
     * @return the bloqueado
     */
    public boolean isBloqueado() {
        return bloqueado;
    }

    /**
     * @param bloqueado
     *            the bloqueado to set
     */
    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
    }

    /**
     * @return the visibleGenPorPeriodos
     */
    public boolean isVisibleGenPorPeriodos() {
        return visibleGenPorPeriodos;
    }

    /**
     * @param visibleGenPorPeriodos
     *            the visibleGenPorPeriodos to set
     */
    public void setVisibleGenPorPeriodos(boolean visibleGenPorPeriodos) {
        this.visibleGenPorPeriodos = visibleGenPorPeriodos;
    }

    /**
     * @return the mesInicio
     */
    public Integer getMesInicio() {
        return mesInicio;
    }

    /**
     * @param mesInicio
     *            the mesInicio to set
     */
    public void setMesInicio(Integer mesInicio) {
        this.mesInicio = mesInicio;
    }

    /**
     * @return the mesFin
     */
    public Integer getMesFin() {
        return mesFin;
    }

    /**
     * @param mesFin
     *            the mesFin to set
     */
    public void setMesFin(Integer mesFin) {
        this.mesFin = mesFin;
    }

    /**
     * @return the anyoInicio
     */
    public Integer getAnyoInicio() {
        return anyoInicio;
    }

    /**
     * @param anyoInicio
     *            the anyoInicio to set
     */
    public void setAnyoInicio(Integer anyoInicio) {
        this.anyoInicio = anyoInicio;
    }

    /**
     * @return the anyoFin
     */
    public Integer getAnyoFin() {
        return anyoFin;
    }

    /**
     * @param anyoFin
     *            the anyoFin to set
     */
    public void setAnyoFin(Integer anyoFin) {
        this.anyoFin = anyoFin;
    }

    /**
     * @return the meses
     */
    public List<SelectItem> getMeses() {
        return meses;
    }

    /**
     * @param meses
     *            the meses to set
     */
    public void setMeses(List<SelectItem> meses) {
        this.meses = meses;
    }

    /**
     * @return the anyos
     */
    public List<SelectItem> getAnyos() {
        return anyos;
    }

    /**
     * @param anyos
     *            the anyos to set
     */
    public void setAnyos(List<SelectItem> anyos) {
        this.anyos = anyos;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public boolean isAltaMes() {
        return altaMes;
    }

    public void setAltaMes(boolean altaMes) {
        this.altaMes = altaMes;
    }

    public IAbonadosCCBusiness getAbonadosCCBusiness() {
        return abonadosCCBusiness;
    }

    public AbonadosCCDTO getAbonado() {
        return abonado;
    }

    public void setAbonado(AbonadosCCDTO abonado) {
        this.abonado = abonado;
    }

    public void setAbonadosCCBusiness(IAbonadosCCBusiness abonadosCCBusiness) {
        this.abonadosCCBusiness = abonadosCCBusiness;
    }

    public List<SelectItem> getMesesFin() {
        return mesesFin;
    }

    public void setMesesFin(List<SelectItem> mesesFin) {
        this.mesesFin = mesesFin;
    }

    public List<SelectItem> getAnyosMasOriginal() {
        return anyosMasOriginal;
    }

    public void setAnyosMasOriginal(List<SelectItem> anyosMasOriginal) {
        this.anyosMasOriginal = anyosMasOriginal;
    }

    public List<SelectItem> getAnyosMasFinal() {
        return anyosMasFinal;
    }

    public void setAnyosMasFinal(List<SelectItem> anyosMasFinal) {
        this.anyosMasFinal = anyosMasFinal;
    }

    public IMotivosOperGEBusiness getMotivosOperGEBusiness() {
        return motivosOperGEBusiness;
    }

    public void setMotivosOperGEBusiness(IMotivosOperGEBusiness motivosOperGEBusiness) {
        this.motivosOperGEBusiness = motivosOperGEBusiness;
    }

    public List<SelectItem> getMotivosOper() {
        return motivosOper;
    }

    public void setMotivosOper(List<SelectItem> motivosOper) {
        this.motivosOper = motivosOper;
    }

    public Long getMotivoOperId() {
        return motivoOperId;
    }

    public void setMotivoOperId(Long motivoOperId) {
        this.motivoOperId = motivoOperId;
    }

    public String getObsMotivoOper() {
        return obsMotivoOper;
    }

    public void setObsMotivoOper(String obsMotivoOper) {
        this.obsMotivoOper = obsMotivoOper;
    }

}
