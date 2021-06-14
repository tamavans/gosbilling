package es.gossan.gosbilling.param.re.reporting.dto;

import java.io.InputStream;
import java.io.Serializable;
import java.util.List;

import es.gossan.gosbilling.param.re.reporting.parser.TipoReportingEnum;

public class ReportingDTO implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 5129733870781359595L;

    private List<FieldItemDTO> fieldItem;
    private String name;
    private String urlFile;
    private InputStream istream;
    private TipoReportingEnum tipo;

    public ReportingDTO() {
    }

    /**
     * @return the fieldItem
     */
    public List<FieldItemDTO> getFieldItem() {
        return fieldItem;
    }

    /**
     * @param fieldItem
     *            the fieldItem to set
     */
    public void setFieldItem(List<FieldItemDTO> fieldItem) {
        this.fieldItem = fieldItem;
    }

    /**
     * @return the urlFile
     */
    public String getUrlFile() {
        return urlFile;
    }

    /**
     * @param urlFile
     *            the urlFile to set
     */
    public void setUrlFile(String urlFile) {
        this.urlFile = urlFile;
    }

    /**
     * @return the istream
     */
    public InputStream getIstream() {
        return istream;
    }

    /**
     * @param istream
     *            the istream to set
     */
    public void setIstream(InputStream istream) {
        this.istream = istream;
    }

    /**
     * @return the tipo
     */
    public TipoReportingEnum getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(TipoReportingEnum tipo) {
        this.tipo = tipo;
    }

    /**
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * @param name
     *            the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

}
