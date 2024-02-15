package es.gossan.core.user.bean;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.jsf.utils.AttributeEnum;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.jsf.utils.StaticRed;
import es.gossan.core.security.db.bean.GossanUserDetailsManager;
import es.gossan.gosbilling.comercial.mk.business.IPaqueteDominioMKBusiness;
import es.gossan.gosbilling.comercial.mk.business.IPaquetesMKBusiness;
import es.gossan.gosbilling.comercial.mk.dto.PaqueteDominioMKDTO;
import es.gossan.gosbilling.comercial.mk.dto.PaquetesMKDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;

public class ManagerPackageDomainBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -5546235710279038211L;

    private static final Logger logger = Logger.getLogger(ManagerPackageDomainBean.class);

    private GossanUserDetailsManager dao;
    private IPaqueteDominioMKBusiness paqueteDominioMKBusiness;
    private IPaquetesMKBusiness paquetesMKBusiness;

    private List<PaquetesMKDTO> assignedPackagesList;
    private List<PaquetesMKDTO> unassignedPackagesList;
    private Long[] selectedAssignedPackagesList;
    private Long[] selectedUnassignedPackagesList;
    private DomainDTO selectedDomain;

    @Override
    public void init() {
        List<DomainDTO> listDominio;
        PaqueteDominioMKDTO paqueteDominio;
        List<PaqueteDominioMKDTO> listPaqueteDominio;
        List<PaquetesMKDTO> listPaquetes;
        List<Long> listCodPaqueteDominio;

        try {
            this.assignedPackagesList = new ArrayList<PaquetesMKDTO>();
            this.unassignedPackagesList = new ArrayList<PaquetesMKDTO>();

            listDominio = dao.obtenerDominios();

            for (DomainDTO item : listDominio) {
                if (item.getId() == Long.parseLong(JSFUtils.instance.getParameter(AttributeEnum.COD_DOMINIO.name().toLowerCase()))) {
                    this.selectedDomain = item;
                    break;
                }
            }

            paqueteDominio = new PaqueteDominioMKDTO();
            paqueteDominio.setDominio(this.selectedDomain.getId());

            listPaqueteDominio = this.paqueteDominioMKBusiness.find(paqueteDominio);

            listCodPaqueteDominio = new ArrayList<Long>();

            for (PaqueteDominioMKDTO item : listPaqueteDominio) {
                listCodPaqueteDominio.add(item.getPaquete().getId());
            }

            listPaquetes = this.paquetesMKBusiness.findAll(null);

            for (PaquetesMKDTO item : listPaquetes) {
                if (listCodPaqueteDominio.indexOf(item.getId()) > -1) {
                    this.assignedPackagesList.add(item);
                } else {
                    this.unassignedPackagesList.add(item);
                }
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ex.getMessage()));
        }
    }

    public void addPackage(ActionEvent e) {
        PaquetesMKDTO packageToAdd = null;

        try {
            if (this.selectedUnassignedPackagesList != null && this.selectedUnassignedPackagesList.length > 0) {
                for (Long id : this.selectedUnassignedPackagesList) {
                    packageToAdd = null;

                    for (PaquetesMKDTO ele : this.unassignedPackagesList) {
                        if (ele.getId().equals(id)) {
                            packageToAdd = ele;
                            break;
                        }
                    }

                    this.assignedPackagesList.add(packageToAdd);
                    this.unassignedPackagesList.remove(packageToAdd);
                }

                this.selectedUnassignedPackagesList = null;
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ex.getMessage()));
        }
    }

    public void removePackage(ActionEvent e) {
        PaquetesMKDTO packageToRemove;

        try {
            if (this.selectedAssignedPackagesList != null && this.selectedAssignedPackagesList.length > 0) {
                for (Long id : this.selectedAssignedPackagesList) {
                    packageToRemove = null;

                    for (PaquetesMKDTO item : this.assignedPackagesList) {
                        if (item.getId().equals(id)) {
                            packageToRemove = item;
                            break;
                        }
                    }

                    this.assignedPackagesList.remove(packageToRemove);
                    this.unassignedPackagesList.add(packageToRemove);
                }

                this.selectedAssignedPackagesList = null;
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ex.getMessage()));
        }
    }

    public String save() {
        String outcome = null;
        PaqueteDominioMKDTO paqueteDominio;

        try {
            paqueteDominio = new PaqueteDominioMKDTO();
            paqueteDominio.setDominio(this.selectedDomain.getId());

            this.paqueteDominioMKBusiness.delete(paqueteDominio);

            for (PaquetesMKDTO item : this.assignedPackagesList) {
                paqueteDominio.setPaquete(item);
                this.paqueteDominioMKBusiness.create(paqueteDominio);
            }

            outcome = StaticRed.DOMINIOS + "?faces-redirect=true&amp;";
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, ex.getMessage()));
        }

        return outcome;
    }

    public GossanUserDetailsManager getDao() {
        return dao;
    }

    public void setDao(GossanUserDetailsManager dao) {
        this.dao = dao;
    }

    public IPaqueteDominioMKBusiness getPaqueteDominioMKBusiness() {
        return paqueteDominioMKBusiness;
    }

    public void setPaqueteDominioMKBusiness(IPaqueteDominioMKBusiness paqueteDominioMKBusiness) {
        this.paqueteDominioMKBusiness = paqueteDominioMKBusiness;
    }

    public List<PaquetesMKDTO> getAssignedPackagesList() {
        return assignedPackagesList;
    }

    public void setAssignedPackagesList(List<PaquetesMKDTO> assignedPackagesList) {
        this.assignedPackagesList = assignedPackagesList;
    }

    public List<PaquetesMKDTO> getUnassignedPackagesList() {
        return unassignedPackagesList;
    }

    public void setUnassignedPackagesList(List<PaquetesMKDTO> unassignedPackagesList) {
        this.unassignedPackagesList = unassignedPackagesList;
    }

    public Long[] getSelectedAssignedPackagesList() {
        return selectedAssignedPackagesList;
    }

    public void setSelectedAssignedPackagesList(Long[] selectedAssignedPackagesList) {
        this.selectedAssignedPackagesList = selectedAssignedPackagesList;
    }

    public Long[] getSelectedUnassignedPackagesList() {
        return selectedUnassignedPackagesList;
    }

    public void setSelectedUnassignedPackagesList(Long[] selectedUnassignedPackagesList) {
        this.selectedUnassignedPackagesList = selectedUnassignedPackagesList;
    }

    public DomainDTO getSelectedDomain() {
        return selectedDomain;
    }

    public void setSelectedDomain(DomainDTO selectedDomain) {
        this.selectedDomain = selectedDomain;
    }

    public IPaquetesMKBusiness getPaquetesMKBusiness() {
        return paquetesMKBusiness;
    }

    public void setPaquetesMKBusiness(IPaquetesMKBusiness paquetesMKBusiness) {
        this.paquetesMKBusiness = paquetesMKBusiness;
    }
}
