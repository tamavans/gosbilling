package es.gossan.gosbilling.integration.pasarela.bancaria.bean;

import java.util.Date;

import javax.faces.context.FacesContext;
import javax.faces.event.ComponentSystemEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.security.core.context.SecurityContextHolder;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.SessionProfileEnum;
import es.gossan.core.utils.bean.ExternalContextBean;
import es.gossan.gosbilling.cobros.co.business.ICarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.business.ICollectionCOBusiness;
import es.gossan.gosbilling.cobros.co.business.IPayLogCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.CarteraCODTO;
import es.gossan.gosbilling.cobros.co.dto.CodigoProcesoPagoEnum;
import es.gossan.gosbilling.cobros.co.dto.CollectionsCODTO;
import es.gossan.gosbilling.cobros.co.dto.PayLogCODTO;

public class PasarelaBancariaBean extends ExternalContextBean {

    /**
     * 
     */
    private static final long serialVersionUID = -6945403126354772231L;

    private static final Logger logger = Logger.getLogger(PasarelaBancariaBean.class);
    private String response = "OK";

    @Override
    public void init() {

    }

    public void onload(ComponentSystemEvent event) {
        SessionProfileEnum session = null;
        Long id = null;

        String sid = JSFUtils.instance.getParameter("id");
        String perfil = JSFUtils.instance.getParameter("perfil");
        String descrip = JSFUtils.instance.getParameter("d");// descripción.

        try {
            String ip = getIP();
            logger.info("IP PP: " + ip);
            boolean acceso = !StringUtils.isBlank(ip) && (StringUtils.equalsIgnoreCase("localhost", ip)
                    || StringUtils.equalsIgnoreCase("127.0.0.1", ip) || StringUtils.equalsIgnoreCase("0:0:0:0:0:0:0:1", ip)
                    || StringUtils.endsWithIgnoreCase(java.net.InetAddress.getLocalHost().getHostAddress(), ip));
            if (acceso) {
                id = Long.parseLong(sid);
                session = SessionProfileEnum.inverse(StringUtils.trim(perfil));

                IPayLogCOBusiness payLogCOBusiness = (IPayLogCOBusiness) obtenerSpringObject("payLogCOBusiness", session);
                Long estadoPago = payLogCOBusiness.estado(new PayLogCODTO(id));
                payLogCOBusiness = null;
                if (estadoPago != null && estadoPago.intValue() > 0) {

                    ICarteraCOBusiness carteraCOBusiness = (ICarteraCOBusiness) obtenerSpringObject("carteraCOBusiness", session);
                    CarteraCODTO cartera = carteraCOBusiness.findById(new CarteraCODTO().setCodIntroCartera(id));
                    carteraCOBusiness = null;

                    if (cartera != null) {
                        ICollectionCOBusiness collectionCOBusiness = (ICollectionCOBusiness) obtenerSpringObject("collectionCOBusiness", session);

                        CollectionsCODTO pago = null;

                        cartera.setImpSaldo(Math.abs((cartera.getImpDebe() != null ? cartera.getImpDebe() : 0d)
                                - (cartera.getImpHaber() != null ? cartera.getImpHaber() : 0d)));

                        pago = new CollectionsCODTO();
                        if (cartera.getFactura() != null) {
                            pago.setNumfactinterno(cartera.getFactura().getId());
                            pago.setNumFact(cartera.getFactura().getNumFactura());
                        }
                        pago.setCodtipdocum(cartera.getTipDocum() != null ? cartera.getTipDocum().intValue() : null);
                        pago.setCodCentroEmisor(0);
                        pago.setCodCliente(cartera.getCodCliente());
                        pago.setImporte(cartera.getImpSaldo());
                        pago.setRealizaPago(2);
                        pago.setCodProceso(CodigoProcesoPagoEnum.PAGO_TARJETA.getId()); // 3
                        pago.setCodFormaPago(0l);
                        pago.setTxtFormaPago("");
                        pago.setFecIntro(new Date());
                        pago.setFecCargo(new Date());
                        pago.setTxtObservaciones("PASARELA_PAGO: [" + (!StringUtils.isBlank(descrip) ? descrip : "") + "]");
                        pago.setFecCargo(new Date());
                        pago.setCodCabeceraCaja(null);
                        pago.setCodIntroCartera(cartera.getId());

                        Integer i = collectionCOBusiness.vfnPagos(pago);
                        if (i == null || i.intValue() < 0) {
                            throw new Exception("[PASARELA DE PAGO]: Collection no devolvió nada");
                        }

                    } else {
                        throw new Exception("[PASARELA DE PAGO]: No se encontró el pago en cartera");
                    }
                } else {
                    throw new Exception("[PASARELA DE PAGO]: No se encontró el pago del banco");
                }
            } else {
                throw new Exception("[PASARELA DE PAGO]: SIN ACCESO");
            }
        } catch (Exception ex) {
            BusinessException be = new BusinessException(
                    "Error al realizar el pago [PASARELA DE PAGO]: Sesion: [" + String.valueOf(perfil) + "] ; Id: [" + String.valueOf(sid) + "]", ex);
            logger.error(be.getMessage(), be);
            response = "KO";
        }

        SecurityContextHolder.getContext().getAuthentication().setAuthenticated(false);
        SecurityContextHolder.getContext().setAuthentication(null);
        FacesContext.getCurrentInstance().getExternalContext().getSessionMap().clear();
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();

    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

}
