package es.gossan.gosbilling.comercial.mk.bean;

import java.util.ArrayList;
import java.util.Arrays;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;
import javax.faces.event.ComponentSystemEvent;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesDescuentosMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.AgrupacionesMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.CuadrantesDescuentoMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.RegCuadranteDescuentoMKDTO;
import es.gossan.gosbilling.wizard.IAccionBotonMK;

/**
 * View que ayuda al usuario a configurar una oferta a partir de los servicios del paquete.
 * 
 * @author jmsanchezmartagon
 * 
 */
public class CrearDescuentoBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -9011078074933652533L;

    private OfertaComercialWorkFlow ofertaComercialWorkFlow;
    private AgrupacionesMKDTO oferta;

    @Override
    public void init() {

        ofertaComercialWorkFlow.setTitulo(UtilsMessagesEnum.instance
                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_OFERTA_P01_TITLE));
        ofertaComercialWorkFlow.setPaso(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_DESC_TITLE));

        ofertaComercialWorkFlow.addPaginaActual(StaticRed.CREAR_CUADRANTE);

        ofertaComercialWorkFlow.setVisibleSiguiente(true);
        ofertaComercialWorkFlow.setVisibleFinalizar(false);

        ofertaComercialWorkFlow.setBotonSiguiente(new IAccionBotonMK() {
            @Override
            public int action() {
                return CrearDescuentoBean.this.accionSiguiente();
            }
        });

        oferta = ofertaComercialWorkFlow.getOferta();
    }

    public void onload(ComponentSystemEvent event) {
    }

    public int accionSiguiente() {
        int outcome = -1; // -1 no navega por error.

        if (oferta.getDescuentos() != null && !oferta.getDescuentos().isEmpty()) {
            boolean valido = true;
            for (AgrupacionesDescuentosMKDTO item : oferta.getDescuentos()) {
                if (StringUtils.isBlank(item.getCuadrante().getName())) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                    FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_DESCUENTO_NOMBRE, item.getCuadrante().getServicio()
                                            .getName())));
                }

                if (item.getCuadrante().getImporte() == null || item.getCuadrante().getImporte().doubleValue() <= 0) {
                    valido = false;
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance.getMessage(
                                    FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CREAR_DESCUENTO_IMPORTE, item.getCuadrante().getServicio()
                                            .getName())));
                }
            }

            if (valido) {
                RegCuadranteDescuentoMKDTO rejilla = null;
                for (AgrupacionesDescuentosMKDTO item : oferta.getDescuentos()) {
                    if (!Boolean.TRUE.equals(item.getCuadrante().getModoDescuento())) { // Deberá ser falso siempre al estar deshabilitado.
                        rejilla = new RegCuadranteDescuentoMKDTO();
                        rejilla.setCodLinea(1l);
                        rejilla.setCuadrante(item.getCuadrante());
                        rejilla.setImpDescuento(item.getCuadrante().getImporte());
                        rejilla.setIndTipoDescuento(item.getCuadrante().getTipo());

                        item.getCuadrante().setRegCuadrantes(Arrays.asList(rejilla));
                    }
                }

                outcome = 0;
            }
        }

        return outcome;
    }

    public void eliminarRejilla(ActionEvent evt) {
        CuadrantesDescuentoMKDTO cuad = (CuadrantesDescuentoMKDTO) evt.getComponent().getAttributes().get("item");
        RegCuadranteDescuentoMKDTO rejilla = (RegCuadranteDescuentoMKDTO) evt.getComponent().getAttributes().get("regcuad");
        if (cuad != null && rejilla != null && cuad.getRegCuadrantes() != null) {
            cuad.getRegCuadrantes().remove(rejilla);
        }
    }

    public void anadirRejilla(ActionEvent evt) {
        CuadrantesDescuentoMKDTO cuad = (CuadrantesDescuentoMKDTO) evt.getComponent().getAttributes().get("item");
        // Validaciones ect..
        if (cuad != null) {
            RegCuadranteDescuentoMKDTO ele = new RegCuadranteDescuentoMKDTO();
            ele.setCuadrante(cuad);
            ele.setImpDescuento(cuad.getImporte());
            ele.setNumDesde(cuad.getDesde());
            ele.setNumHasta(cuad.getHasta());
            ele.setIndTipoDescuento(cuad.getTipo());

            if (ele.getImpDescuento() == null || ele.getImpDescuento().doubleValue() <= 0) {
                // El importe es obligatorio y debe ser mayor que 0
                FacesContext.getCurrentInstance().addMessage(
                        null,
                        new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CUAD_VAL_IMP)));
            } else {
                if (ele.getNumDesde() == null || ele.getNumDesde().doubleValue() <= 0) {
                    // El rango no es válido, el campo desde es obligatorio y debe ser mayor que 0
                    FacesContext.getCurrentInstance().addMessage(
                            null,
                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CUAD_VAL_DESDE)));
                } else {
                    if (ele.getNumHasta() != null && ele.getNumHasta().doubleValue() <= 0) {
                        // El rango no es válido, el campo hasta es obligatorio y debe ser mayor que 0
                        FacesContext.getCurrentInstance().addMessage(
                                null,
                                new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                        .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CUAD_VAL_HASTA)));
                    } else {
                        if (ele.getNumHasta() != null && ele.getNumDesde().doubleValue() >= ele.getNumHasta().doubleValue()) {
                            // El rango no es válido, el campo hasta es obligatorio y debe ser mayor que el campo desde
                            FacesContext.getCurrentInstance().addMessage(
                                    null,
                                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CUAD_VAL_DESDEHASTA)));
                        } else {
                            Long codLinea = 1l;
                            if (cuad.getRegCuadrantes() != null && !cuad.getRegCuadrantes().isEmpty()) {
                                RegCuadranteDescuentoMKDTO ultimo = cuad.getRegCuadrantes().get(cuad.getSize() - 1);
                                ele.setCodLinea(ultimo.getCodLinea() + 1);

                                if (ultimo.getNumHasta() == null || ultimo.getNumHasta().doubleValue() >= ele.getNumDesde().doubleValue()) {
                                    // solapamiento
                                    // EL rango no es valido la cota de inicio debe ser superior a la fin del tramo enterior.
                                    FacesContext.getCurrentInstance().addMessage(
                                            null,
                                            new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                                                    .getMessage(FinalKeyPropertiesEnum.MESSAGE_OFERTA_COMERCIAL_CUAD_VAL_SOL)));
                                } else {
                                    cuad.getRegCuadrantes().add(ele);
                                    if (ele.getNumHasta() != null) {
                                        cuad.setDesde(ele.getNumHasta().doubleValue() + 1);
                                    } else {
                                        cuad.setDesde(null);
                                    }
                                    cuad.setHasta(null);
                                    cuad.setImporte(0d);
                                }

                            } else {
                                if (cuad.getRegCuadrantes() == null) {
                                    cuad.setRegCuadrantes(new ArrayList<RegCuadranteDescuentoMKDTO>());
                                }
                                ele.setCodLinea(codLinea);
                                cuad.getRegCuadrantes().add(ele);
                            }
                        }
                    }
                }
            }
            // solapar tramos de descuento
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
     * @return the oferta
     */
    public AgrupacionesMKDTO getOferta() {
        return oferta;
    }

    /**
     * @param oferta
     *            the oferta to set
     */
    public void setOferta(AgrupacionesMKDTO oferta) {
        this.oferta = oferta;
    }

}
