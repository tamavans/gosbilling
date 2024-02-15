/**
 * 
 */
package es.gossan.core.bean;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.BasicDTO;
import es.gossan.core.jsf.utils.JSFUtils;
import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

/**
 * 
 * @author jmsanchezmartagon
 * 
 * @param <E>
 *            Dto con el que vamos a trabajar.
 * @param <BUSINESS>
 *            interfaz de negocio y acceso a bbdd
 */
public abstract class CRUDBean<E extends BasicDTO, BUSINESS extends IBasicBusiness<E, ? extends BaseMapperInterface<E>>> extends BasicBean {

    /**
     * Serial uid
     */
    private static final long serialVersionUID = 123051903046005653L;

    public enum OPERATIONS {
        SAVE, UPDATE, FIND, DELETE
    };

    public enum MODE_FIND {
        SEARCH, ALL
    };

    /**
     * listado de elementos.
     */
    private List<E> list = null;
    /**
     * elemento de alta o modificación.
     */
    private E dto = null;
    /**
     * elemento seleccionado.
     */
    private E selected = null;

    /**
     * elemento de filtrado sobre el listado de elementos.
     */
    private E criteria = null;

    /**
     * en caso de realizar una accion con redirección será necesario informar este atributo. Hay dos metodos por defecto para sobrescribir en caso de
     * redirección al guardar o eliminar.
     */
    private String outcome;

    /**
     * Contiene la operaciones de negocio básicas para insertar, modificar, eliminar y buscar.
     */
    private BUSINESS business;

    protected MODE_FIND typeSearch = MODE_FIND.SEARCH;

    /**
     * guarda o actualiza una entidad de dominio
     */
    public void saveOrUpdate() {
        OPERATIONS op = null;
        outcome = null;
        try {
            if (dto.getId() != null && dto.getId().intValue() > 0) {
                // update
                op = OPERATIONS.UPDATE;
                dto = business.modify(dto);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_UPDATE)));

            } else {
                // Save
                op = OPERATIONS.SAVE;
                dto = business.create(dto);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_CREATE)));

            }
            success(op);
        } catch (BusinessException e) {
            // Error de sistema
            getLogger().error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            onCreateResetID(op);
            fail(op);
        } catch (RuleException e) {
            // Error de sistema
            getLogger().debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            onCreateResetID(op);
            fail(op);
        }
    }

    /**
     * @param op
     */
    private void onCreateResetID(OPERATIONS op) {
        if (OPERATIONS.SAVE.name().equalsIgnoreCase(op.name())) {
            dto.setId(null);
        }
    }

    /**
     * Busca entidades de dominio
     */
    public void find() {
        outcome = null;
        try {
            switch (typeSearch) {
                case ALL:
                    list = business.findAll(criteria);
                    break;
                case SEARCH:
                default:
                    if (criteria != null) {
                        list = business.find(criteria);
                    }
                    break;
            }
            success(OPERATIONS.FIND);

        } catch (BusinessException e) {
            // Error de sistema
            getLogger().error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            fail(OPERATIONS.FIND);
        } catch (RuleException e) {
            // Error de sistema
            getLogger().debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            fail(OPERATIONS.FIND);
        }
    }

    /**
     * elimina una entidad.
     */
    public void delete() {
        outcome = null;
        try {
            if (selected != null) {
                business.delete(selected);
                success(OPERATIONS.DELETE);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_SUCCESS_DELETE)));
            }
        } catch (BusinessException e) {
            // Error de sistema
            getLogger().error(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY, UtilsMessagesEnum.instance.getError(e.getMessage())));
            fail(OPERATIONS.DELETE);
        } catch (RuleException e) {
            // Error de sistema
            getLogger().debug(e.getMessage(), e);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, e.getMessage()));
            fail(OPERATIONS.DELETE);
        }
    }

    public void prepareModify() {
        if (selected != null) {
            dto = UtilsEnum.instance.clone(selected);
            selected = null;
        }
    }

    /**
     * indica al faces config la clave para realizar la redirección.
     * 
     * @return clave.
     */
    public String navigateTo() {
        return outcome;
    }

    /**
     * Establece el outcome en caso de exito.
     * 
     * @param ope
     */
    public abstract void success(OPERATIONS ope);

    /**
     * Establece el outcome en caso de fallo.
     * 
     * @param ope
     */
    public abstract void fail(OPERATIONS ope);

    /**
     * devuelve el log de bean.
     * 
     * @return log4j
     */
    public abstract Logger getLogger();

    /**
     * @return the list
     */
    public List<E> getList() {
        return list;
    }

    /**
     * @param list
     *            the list to set
     */
    public void setList(List<E> list) {
        this.list = list;
    }

    /**
     * @return the dto
     */
    public E getDto() {
        return dto;
    }

    /**
     * @param dto
     *            the dto to set
     */
    public void setDto(E dto) {
        this.dto = dto;
    }

    /**
     * @return the business
     */
    public BUSINESS getBusiness() {
        return business;
    }

    /**
     * @param business
     *            the business to set
     */
    public void setBusiness(BUSINESS business) {
        this.business = business;
    }

    /**
     * @return the criteria
     */
    public E getCriteria() {
        return criteria;
    }

    /**
     * @param criteria
     *            the criteria to set
     */
    public void setCriteria(E criteria) {
        this.criteria = criteria;
    }

    /**
     * @return the outcome
     */
    protected String getOutcome() {
        return outcome;
    }

    /**
     * @param outcome
     *            the outcome to set
     */
    protected void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    /**
     * @return the selected
     */
    public E getSelected() {
        return selected;
    }

    /**
     * @param selected
     *            the selected to set
     */
    public void setSelected(E selected) {
        this.selected = selected;
    }

    /**
     * true si estamos en modo alta, false en modo modificacion.
     * 
     * @return the mode
     */
    public boolean isMode() {
        // si hemos actualizado el modo es alta, si nos llega informado el parametro userid o el dto tiene id >0 el modo es actualización.
        return !((!StringUtils.isBlank(JSFUtils.instance.getParameter("formCU:userid"))
                && !"0".equals(JSFUtils.instance.getParameter("formCU:userid")))
                || (dto != null && dto.getId() != null && dto.getId().intValue() > 0));
    }
}
