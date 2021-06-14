package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.ComponentSystemEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.business.ICuadrantesDescuentoMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesDescuentosMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.CuadrantesDescuentoMKDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * 
 * Buscador de cuadrantes para el wizard de ofertas/ descuentos comerciales.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class BuscadorCuadrantesBean extends BasicBean {

    private static final String TOKEN = ", ";

    /**
     * serial uid
     */
    private static final long serialVersionUID = 571887744189410409L;

    private static Logger logger = Logger.getLogger(BuscadorCuadrantesBean.class);

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness;

    private List<CuadrantesDescuentoMKDTO> list = null;
    private CuadrantesDescuentoMKDTO[] selected = null;
    private CuadrantesDescuentoMKDTO filtro = null;
    private CuadrantesDescuentoMKDTO descuento = null;
    private boolean visibleVer = false;
    private String message = null; // muestra un aviso si el usuario no ha seleccionado un descuento para cada servicio seleccionado.

    private boolean init = false;

    @Override
    public void init() {
        if (ofertaComercialWorkFlow.getOperacion() != null) {

            init = false;
            filtro = new CuadrantesDescuentoMKDTO();

            message = null;
            // Setear el titulo
            ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_P01_TITLE));
            ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance
                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_PASO_BUCAR_CUAD));
            ofertaComercialWorkFlow.addPaginaActual(StaticRed.BUSCAR_CUADRANTE);

            ofertaComercialWorkFlow.setVisibleFinalizar(false);
            ofertaComercialWorkFlow.setVisibleSiguiente(true);

            ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
                @Override
                public int action() {
                    return BuscadorCuadrantesBean.this.accionSiguiente();
                }
            });

            // añadir despues de pagina actual por que en pagina actual lo borra
            ofertaComercialWorkFlow.setUpdate(":confirmarAviso");

            if (ofertaComercialWorkFlow.getDescuentos() == null || ofertaComercialWorkFlow.getDescuentos().isEmpty()) {
                ofertaComercialWorkFlow.setDescuentos(ofertaComercialWorkFlow.getOferta().getDescuentos());
            } else {
                ofertaComercialWorkFlow.getOferta().setDescuentos(ofertaComercialWorkFlow.getDescuentos());
            }

        }

    }

    public void onload(ComponentSystemEvent event) {
        if (!init) {
            init = true;
            try {
                AgrupacionesMKDTO oferta = ofertaComercialWorkFlow.getOferta();

                if (oferta != null && oferta.getDescuentos() != null && !oferta.getDescuentos().isEmpty()) {
                    filtro.setFiltroServicios(new ArrayList<Long>());
                    for (AgrupacionesDescuentosMKDTO item : oferta.getDescuentos()) {
                        filtro.getFiltroServicios().add(item.getCuadrante().getServicio().getId());
                        filtro.setFecVigencia(item.getFecDesde()); // Da igual por q en este punto todas son iguales
                    }
                    if (filtro.getFecVigencia() == null) {
                        filtro.setFecVigencia(new Date());
                    }
                    list = cuadrantesDescuentoMKBusiness.find(filtro);
                }
            } catch (BusinessException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            } catch (RuleException e) {
                logger.debug(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            }
        }
    }

    private int accionSiguiente() {
        int outcome = -1;

        if (selected == null || selected.length < 1) {
            // es obligatorio seleccionar al menos un servicio
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_SELECCIONAR_ELEMENTO)));
        } else {

            // Comprobamos: si...
            // no ha elegido descuentos para cada uno de los servicios que seleccionó ¿Esta seguro que desea continuar?
            boolean encontrado = false;
            AgrupacionesMKDTO oferta = ofertaComercialWorkFlow.getOferta();

            // si el message ya ha sido mostrado (not empty) continuamos con la operación.
            if (oferta.getDescuentos() != null && !oferta.getDescuentos().isEmpty() && StringUtils.isBlank(message)) {
                StringBuilder sbuild = new StringBuilder();

                for (AgrupacionesDescuentosMKDTO item : oferta.getDescuentos()) {
                    encontrado = false;
                    for (CuadrantesDescuentoMKDTO ele : selected) {
                        if (ele.getServicio() != null && ele.getServicio().getId() != null
                                && ele.getServicio().getId().longValue() == item.getCuadrante().getServicio().getId().longValue()) {
                            encontrado = true;
                            break;
                        }
                    }
                    if (!encontrado) {
                        sbuild.append(item.getCuadrante().getServicio().getName()).append(TOKEN);
                    }
                }
                if (sbuild.length() > TOKEN.length()) {
                    message = sbuild.substring(0, sbuild.length() - TOKEN.length());
                }

            } else {
                message = null;
            }

            if (!StringUtils.isBlank(message)) {
                message = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_VAL_SERV_DES_SELECT,
                        message);
            } else {
                List<AgrupacionesDescuentosMKDTO> listaDescuentos = new ArrayList<AgrupacionesDescuentosMKDTO>();
                for (CuadrantesDescuentoMKDTO ele : selected) {
                    for (AgrupacionesDescuentosMKDTO item : oferta.getDescuentos()) {
                        if (ele.getServicio() != null && ele.getServicio().getId() != null
                                && ele.getServicio().getId().longValue() == item.getCuadrante().getServicio().getId().longValue()) {
                            item.setCuadrante(ele);
                            listaDescuentos.add(item);
                            break;
                        }
                    }
                }
                oferta.setDescuentos(listaDescuentos);
                ofertaComercialWorkFlow.setUpdate("");
                outcome = 0;
            }

        }
        return outcome;
    }

    public void seleccionar(ActionEvent evt) {
        descuento = (CuadrantesDescuentoMKDTO) evt.getComponent().getAttributes().get("item");
        if (descuento != null) {
            visibleVer = true;
        }
    }

    public void cancelarAvance(ActionEvent evt) {
        message = null; // nos sirve como indicador para saber cuando mostrar el mensaje y si avanazar o no.
        // Casos:
        // message null -> se comprueba y si siguie null se avanza, si no sigue null se muestra el mensaje.
        // message != null -> no se realiza la comprobación se da al usuario por informado y continuamos.
    }

    public void buscar(ActionEvent evt) {
        try {
            if (StringUtils.isBlank(filtro.getName())) {
                filtro.setName(null);
            } else {
                filtro.setName("%" + filtro.getName() + "%");
            }
            list = cuadrantesDescuentoMKBusiness.find(filtro);
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
        }
    }

    /**
     * @return the ofertaComercialWorkFlow
     */
    public OfertaComercialWorkFlow getOfertaComercialWorkFlow() {
        return ofertaComercialWorkFlow;
    }

    /**
     * @param ofertaComercialWorkFlow
     *            the ofertaComercialWorkFlow to set
     */
    public void setOfertaComercialWorkFlow(OfertaComercialWorkFlow ofertaComercialWorkFlow) {
        this.ofertaComercialWorkFlow = ofertaComercialWorkFlow;
    }

    /**
     * @return the cuadrantesDescuentoMKBusiness
     */
    public ICuadrantesDescuentoMKBusiness getCuadrantesDescuentoMKBusiness() {
        return cuadrantesDescuentoMKBusiness;
    }

    /**
     * @param cuadrantesDescuentoMKBusiness
     *            the cuadrantesDescuentoMKBusiness to set
     */
    public void setCuadrantesDescuentoMKBusiness(ICuadrantesDescuentoMKBusiness cuadrantesDescuentoMKBusiness) {
        this.cuadrantesDescuentoMKBusiness = cuadrantesDescuentoMKBusiness;
    }

    /**
     * @return the list
     */
    public List<CuadrantesDescuentoMKDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<CuadrantesDescuentoMKDTO> list) {
        this.list = list;
    }

    /**
     * @return the selected
     */
    public CuadrantesDescuentoMKDTO[] getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(CuadrantesDescuentoMKDTO[] selected) {
        this.selected = selected;
    }

    /**
     * @return the filtro
     */
    public CuadrantesDescuentoMKDTO getFiltro() {
        return filtro;
    }

    /**
     * @param filtro
     *            the filtro to set
     */
    public void setFiltro(CuadrantesDescuentoMKDTO filtro) {
        this.filtro = filtro;
    }

    /**
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * @param message
     *            the message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * @return the descuento
     */
    public CuadrantesDescuentoMKDTO getDescuento() {
        return descuento;
    }

    /**
     * @param descuento
     *            the descuento to set
     */
    public void setDescuento(CuadrantesDescuentoMKDTO descuento) {
        this.descuento = descuento;
    }

    /**
     * @return the visibleVer
     */
    public boolean isVisibleVer() {
        return visibleVer;
    }

    /**
     * @param visibleVer
     *            the visibleVer to set
     */
    public void setVisibleVer(boolean visibleVer) {
        this.visibleVer = visibleVer;
    }

}
