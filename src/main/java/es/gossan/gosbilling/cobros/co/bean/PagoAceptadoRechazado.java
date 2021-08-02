package es.gossan.gosbilling.cobros.co.bean;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.gosbilling.cobros.co.business.IIntroCarteraCOBusiness;
import es.gossan.gosbilling.cobros.co.dto.IntroCarteraCODTO;

public class PagoAceptadoRechazado extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -7865631578906585074L;

    private IIntroCarteraCOBusiness introCarteraCOBusiness;

    private String url;
    private String urlRecibo;
    private IntroCarteraCODTO introCartera;

    public PagoAceptadoRechazado() {
    }

    @Override
    public void init() {
        String scod = JSFUtils.instance.getParameter(AttributeEnum.COD_CLIENTE.name().toLowerCase());
        try {
            Long.parseLong(scod);
        } catch (Exception ex) {
            scod = null;
        }

        String scodIntroCartera = JSFUtils.instance.getParameter(AttributeEnum.COD_INTROCARTERA.name().toLowerCase());

        try {
            Long.parseLong(scodIntroCartera);
        } catch (Exception ex) {
            scodIntroCartera = null;
        }

        if (!StringUtils.isBlank(scodIntroCartera)) {
            introCartera = new IntroCarteraCODTO();
            introCartera.setCodIntroCartera(Long.parseLong(scodIntroCartera));
            try {
                introCartera = introCarteraCOBusiness.findById(introCartera);
            } catch (BusinessException | RuleException e) {
                introCartera = null;
                e.printStackTrace();
            }
        }

        if (StringUtils.isBlank(scod)) {
            // index...
            url = StaticRed.HOME + StaticRed.HTTP_STATIC_REDIRECT;
        } else {
            url = StaticRed.GESTION_COBROS + StaticRed.HTTP_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "=" + scod;
        }

        if (introCartera != null)
            generarUrlDescargaRecibo(introCartera.getFactura().getId(), introCartera.getFactura().getNumFactura());
    }

    private void generarUrlDescargaRecibo(Long numFactInterno, String numFactura) {
        StringBuilder sbuild = new StringBuilder();
        sbuild.append(StaticRed.DESCARGA_RECIBO).append(StaticRed.HTTP_STATIC_REDIRECT);
        sbuild.append(AttributeEnum.NUM_FACTINTERNO.name().toLowerCase()).append("=").append(String.valueOf(numFactInterno));
        sbuild.append("&").append(AttributeEnum.NUM_FACT.name().toLowerCase()).append("=").append(String.valueOf(numFactura));
        urlRecibo = sbuild.toString();
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setIntroCarteraCOBusiness(IIntroCarteraCOBusiness introCarteraCOBusiness) {
        this.introCarteraCOBusiness = introCarteraCOBusiness;
    }

    public IntroCarteraCODTO getIntroCartera() {
        return introCartera;
    }

    public void setIntroCartera(IntroCarteraCODTO introCartera) {
        this.introCartera = introCartera;
    }

    public String getUrlRecibo() {
        return urlRecibo;
    }

    public void setUrlRecibo(String urlRecibo) {
        this.urlRecibo = urlRecibo;
    }

}
