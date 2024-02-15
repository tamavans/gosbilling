package es.gossan.gosbilling.process.bean;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ActionEvent;
import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.jsf.file.GosStreamedContent;
import es.gossan.core.utils.SortFileEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

public class MostrarFicherosContableBean extends BasicBean {

    /**
     * 
     */
    private static final long serialVersionUID = -2775435211859511253L;

    private Logger logger = Logger.getLogger(MostrarFicherosContableBean.class);

    private List<SelectItem> ficheros = null;
    private GosStreamedContent file = null;
    private boolean visible = false;

    @Override
    public void init() {
        visible = false;
    }

    public void abrir(String dir) {
        File[] files = null;
        visible = true;

        if (!StringUtils.isBlank(dir)) {
            File d = new File(dir);
            ficheros = new ArrayList<SelectItem>();
            files = d.listFiles();
            if (files != null && files.length > 0) {
                Arrays.sort(files, SortFileEnum.instance.ordernarModificacionDescendente);
                for (File f : files) {
                    if (f.isFile()) {
                        ficheros.add(new SelectItem(f, f.getName()));
                    }
                }
            }
        }
    }

    public void cerrar() {
        visible = false;
        ficheros = null;
    }

    public void descargar(ActionEvent evt) {
        SelectItem item = (SelectItem) evt.getComponent().getAttributes().get("ele");
        if (item != null) {
            try {
                File f = ((File) item.getValue());
                file = new GosStreamedContent(new FileInputStream(f), f.getName(), "text/plain");
            } catch (FileNotFoundException e) {
                logger.error(e.getMessage(), e);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                        UtilsMessagesEnum.instance.getError(BusinessErrorCode.ERROR_INTERNO.getCode())));
            }
        }
    }

    /**
     * @return the ficheros
     */
    public List<SelectItem> getFicheros() {
        return ficheros;
    }

    /**
     * @param ficheros
     *            the ficheros to set
     */
    public void setFicheros(List<SelectItem> ficheros) {
        this.ficheros = ficheros;
    }

    /**
     * @return the file
     */
    public GosStreamedContent getFile() {
        return file;
    }

    /**
     * @param file
     *            the file to set
     */
    public void setFile(GosStreamedContent file) {
        this.file = file;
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
     * @return the mostrar
     */
    public boolean isMostrar() {
        return visible;
    }

    /**
     * @param mostrar
     *            the mostrar to set
     */
    public void setMostrar(boolean mostrar) {
        this.visible = mostrar;
    }

}
