package es.gossan.gosbilling.lucene.bean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.event.ComponentSystemEvent;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.GosUserDTO;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.user.bean.DomainDTO;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.lucene.business.IGosLuceneBusiness;
import es.gossan.gosbilling.lucene.dto.GosLuceneDataDTO;
import es.gossan.gosbilling.lucene.dto.GosLuceneQueryDTO;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class GosSearchBean extends BasicBean {

    /**
     * serial uid.
     */
    private static final long serialVersionUID = -919018125727791176L;

    private static final Logger logger = Logger.getLogger(GosSearchBean.class);

    public IGosLuceneBusiness gosLuceneBusiness;
    public IParamGSBusiness paramGSBusiness;

    private String query;
    private String outcome;
    private List<GosLuceneDataDTO> list;
    private boolean searched = false;

    private boolean showMini = true;
    private boolean init = false;

    @Override
    public void init() {
        searched = false;
        showMini = true;
        init = false;

        query = JSFUtils.instance.getParameter(AttributeEnum.QUERY.name().toLowerCase());
        if (StringUtils.isBlank(query)) {
            showMini = StringUtils.isBlank(JSFUtils.instance.getParameter(AttributeEnum.EMPTY.name().toLowerCase()));
        }
    }

    public void initSearch(ComponentSystemEvent event) {
        if (!init) {
            init = true;
            if (!StringUtils.isBlank(query)) {
                search(null);
            }
        }
    }

    public void search(ActionEvent evt) {
        logger.debug("Lanzando busqueda .... ");
        try {
            showMini = false;
            searched = true;

            GosLuceneQueryDTO filter = new GosLuceneQueryDTO(query);

            ParamGSDTO param = paramGSBusiness.obtenerParametro(FinalParamGSEnum.GOSSEARCH_LIMITE_RESULTADOS);

            if (param != null) {
                filter.setQueryLimit(Integer.parseInt(param.getValor()));
            }

            list = gosLuceneBusiness.search(filter);
            GosUserDTO user = JSFUtils.instance.getUser();
            Map<Long, DomainDTO> dommap = user.getDominiosMap();
            if (list != null) {
                if (list.size() == 1) {
                    ClienteCCDTO cliente = list.get(0).getCliente();
                    if (dommap != null && !dommap.isEmpty()) {
                        if (cliente.getDomain() == null) {
                            list = new ArrayList<GosLuceneDataDTO>();
                            cliente = null;
                        } else {
                            if (!dommap.containsKey(cliente.getDomain())) {
                                list = new ArrayList<GosLuceneDataDTO>();
                                cliente = null;
                            }
                        }
                    }
                    if (cliente != null && cliente.getId() != null) {
                        String salida = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase()
                                + "=" + String.valueOf(cliente.getId().longValue());
                        FacesContext.getCurrentInstance().getApplication().getNavigationHandler().handleNavigation(FacesContext.getCurrentInstance(),
                                "", salida);
                    }
                } else {
                    Long codCliente = null;
                    try {
                        codCliente = Long.parseLong(StringUtils.trim(query));
                    } catch (Exception ex) {
                        codCliente = null;
                    }
                    if (dommap != null && !dommap.isEmpty()) {
                        List<GosLuceneDataDTO> aux = new ArrayList<GosLuceneDataDTO>();

                        for (GosLuceneDataDTO item : list) {
                            if (item.getCliente().getDomain() != null && dommap.containsKey(item.getCliente().getDomain())) {
                                if (codCliente != null && item.getCliente().getCodCliente() != null && item.getCliente().getId().equals(codCliente)) {
                                    String salida = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT
                                            + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                                            + String.valueOf(item.getCliente().getId().longValue());
                                    FacesContext.getCurrentInstance().getApplication().getNavigationHandler()
                                            .handleNavigation(FacesContext.getCurrentInstance(), "", salida);
                                    break;
                                }
                                aux.add(item);
                            }
                        }

                        list = aux;
                    } else {
                        if (codCliente != null) {
                            for (GosLuceneDataDTO item : list) {
                                if (item.getCliente().getCodCliente() != null && item.getCliente().getId().equals(codCliente)) {
                                    String salida = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT
                                            + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                                            + String.valueOf(item.getCliente().getId().longValue());
                                    FacesContext.getCurrentInstance().getApplication().getNavigationHandler()
                                            .handleNavigation(FacesContext.getCurrentInstance(), "", salida);
                                    break;
                                }
                            }
                        }
                    }

                }
            }
            user = null;
            logger.debug("Busqueda completa!");
        } catch (BusinessException e) {
            logger.error(e.getMessage(), e);
            list = null;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
        } catch (RuleException e) {
            list = null;
            logger.debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, e.getMessage()));
        }
    }

    public void preparaNavegacion(ActionEvent evt) {
        GosLuceneDataDTO data = (GosLuceneDataDTO) evt.getComponent().getAttributes().get("ele");

        if (data.getCliente() != null && data.getCliente().getCodCliente() != null) {
            outcome = StaticRed.SERVICIOS_CLIENTE + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.COD_CLIENTE.name().toLowerCase() + "="
                    + String.valueOf(data.getCliente().getCodCliente().longValue());
        } else {
            outcome = null;
        }
    }

    public String redireccionar() {
        return outcome;
    }

    public void redireccionarBusqueda(ActionEvent evt) {
        if (!StringUtils.isBlank(query)) {
            outcome = StaticRed.GOSS_SEARCH + StaticRed.JSF_STATIC_REDIRECT + AttributeEnum.QUERY.name().toLowerCase() + "=" + query;
        } else {
            outcome = null;
        }
    }

    /**
     * @return the gosLuceneBusiness
     */
    public IGosLuceneBusiness getGosLuceneBusiness() {
        return gosLuceneBusiness;
    }

    /**
     * @param gosLuceneBusiness
     *            the gosLuceneBusiness to set
     */
    public void setGosLuceneBusiness(IGosLuceneBusiness gosLuceneBusiness) {
        this.gosLuceneBusiness = gosLuceneBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    /**
     * @return the query
     */
    public String getQuery() {
        return query;
    }

    /**
     * @param query
     *            the query to set
     */
    public void setQuery(String query) {
        this.query = query;
    }

    /**
     * @return the list
     */
    public List<GosLuceneDataDTO> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<GosLuceneDataDTO> list) {
        this.list = list;
    }

    /**
     * @return the searched
     */
    public boolean isSearched() {
        return searched;
    }

    /**
     * @param searched
     *            the searched to set
     */
    public void setSearched(boolean searched) {
        this.searched = searched;
    }

    /**
     * @return the showMini
     */
    public boolean isShowMini() {
        return showMini;
    }

    /**
     * @param showMini
     *            the showMini to set
     */
    public void setShowMini(boolean showMini) {
        this.showMini = showMini;
    }

}
