package es.gossan.core.bean;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;

import org.apache.commons.lang3.StringUtils;
import org.primefaces.model.UploadedFile;

import es.gossan.core.business.IBasicBusiness;
import es.gossan.core.dto.BasicDTO;
import es.gossan.core.mapper.BaseMapperInterface;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

/**
 * 
 * @author jmsanchezmartagon
 * 
 * @param <E>
 * @param <BUSINESS>
 */
public abstract class CRUDBeanFile<E extends BasicDTO, BUSINESS extends IBasicBusiness<E, ? extends BaseMapperInterface<E>>> extends
        CRUDBean<E, BUSINESS> {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 9177930750317057139L;

    /**
     * archivo subido
     */
    private UploadedFile file;

    private String fileName;

    public UploadedFile getFile() {
        return file;
    }

    public void setFile(UploadedFile file) {
        this.file = file;
    }

    /**
     * guarda o actualiza archivo una entidad de dominio
     */
    public void saveOrUpdate() {
        if (file != null) {
            fileName = file.getFileName();
            doBeforeSaveOrUpdate();
            super.saveOrUpdate();
        } else {
            FacesContext.getCurrentInstance().addMessage(
                    null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, StringUtils.EMPTY, UtilsMessagesEnum.instance
                            .getMessage(FinalKeyPropertiesEnum.MESSAGE_GENERIC_FILE_VAL)));
        }
    }

    public abstract void doBeforeSaveOrUpdate();

    /**
     * nombre del fichero.
     * 
     * @return
     */
    public String getFileName() {
        return fileName;
    }

}
