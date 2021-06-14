package es.gossan.gosbilling.param.re.dto;

import es.gossan.core.dto.BasicDTO;

public class InformesREDTO extends BasicDTO {

    /**
     * Serialuid
     */
    private static final long serialVersionUID = 7055241873026967762L;

    /**
     * identificador. Será el nombre del fichero
     */
    private String fichero;

    /**
     * Contiene el informe en formato type_data
     */
    private String informe;

    private Integer indDescatalogado;

    private TipoInformeREDTO tipo;

    private String txtPermiso;

    /**
     * Constructor xdefecto
     */
    public InformesREDTO() {
        setId(System.currentTimeMillis());
    }

    /**
     * Constructor mybatis informes
     */
    public InformesREDTO(String fich, String desc) {
        setId(System.currentTimeMillis());
        this.fichero = fich;
        super.setDescription(desc);
    }

    /**
     * Constructor mybatis informes
     */
    public InformesREDTO(String fich, String desc, String informe, Integer ind, Long tipo) {
        this(fich, desc, informe, ind, new TipoInformeREDTO(tipo, null));
    }

    /**
     * Constructor mybatis informes
     */
    public InformesREDTO(String fich, String desc, String informe, Integer ind, TipoInformeREDTO tipo) {
        this.fichero = fich;
        super.setDescription(desc);
        this.informe = informe;
        this.indDescatalogado = ind;
        this.tipo = tipo;
    }

    /**
     * @return the fichero
     */
    public String getFichero() {
        return fichero;
    }

    /**
     * @param fichero
     *            the fichero to set
     */
    public void setFichero(String fichero) {
        this.fichero = fichero;
    }

    /**
     * @return the informe
     */
    public String getInforme() {
        return informe;
    }

    /**
     * @param informe
     *            the informe to set
     */
    public void setInforme(String informe) {
        this.informe = informe;
    }

    /**
     * @return the indDescatalogado
     */
    public Integer getIndDescatalogado() {
        return indDescatalogado;
    }

    /**
     * @param indDescatalogado
     *            the indDescatalogado to set
     */
    public void setIndDescatalogado(Integer indDescatalogado) {
        this.indDescatalogado = indDescatalogado;
    }

    /**
     * @return the tipo
     */
    public TipoInformeREDTO getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(TipoInformeREDTO tipo) {
        this.tipo = tipo;
    }

    public Long getId() {
        if (this.fichero != null) {
            return new Long(Math.abs(this.fichero.hashCode()));
        } else {
            return null;
        }
    }

    /**
     * @return the boolDescatalogado
     */
    public boolean isBoolDescatalogado() {
        return this.indDescatalogado != null && this.indDescatalogado.intValue() == 1;
    }

    /**
     * @param boolDescatalogado
     *            the boolDescatalogado to set
     */
    public void setBoolDescatalogado(boolean boolDescatalogado) {
        this.indDescatalogado = (boolDescatalogado) ? 1 : 0;
    }

    /**
     * @return the txtPermiso
     */
    public String getTxtPermiso() {
        return txtPermiso;
    }

    /**
     * @param txtPermiso
     *            the txtPermiso to set
     */
    public void setTxtPermiso(String txtPermiso) {
        this.txtPermiso = txtPermiso;
    }

}
