package es.gossan.gosbilling.almacen.cc.bean;

import java.util.List;

public class EquipoStock {

    private long codSeq;
    private String nombreAbonado;
    private Long codAbonado;
    private String txtTerminal;
    private List<AtributoStock> atributo;

    /**
     * @return the codSeq
     */
    public long getCodSeq() {
        return codSeq;
    }

    /**
     * @param codSeq
     *            the codSeq to set
     */
    public void setCodSeq(long codSeq) {
        this.codSeq = codSeq;
    }

    /**
     * @return the nombreAbonado
     */
    public String getNombreAbonado() {
        return nombreAbonado;
    }

    /**
     * @param nombreAbonado
     *            the nombreAbonado to set
     */
    public void setNombreAbonado(String nombreAbonado) {
        this.nombreAbonado = nombreAbonado;
    }

    /**
     * @return the codAbonado
     */
    public Long getCodAbonado() {
        return codAbonado;
    }

    /**
     * @param codAbonado
     *            the codAbonado to set
     */
    public void setCodAbonado(Long codAbonado) {
        this.codAbonado = codAbonado;
    }

    /**
     * @return the atributo
     */
    public List<AtributoStock> getAtributo() {
        return atributo;
    }

    /**
     * @param atributo
     *            the atributo to set
     */
    public void setAtributo(List<AtributoStock> atributo) {
        this.atributo = atributo;
    }

    /**
     * @return the txtTerminal
     */
    public String getTxtTerminal() {
        return txtTerminal;
    }

    /**
     * @param txtTerminal
     *            the txtTerminal to set
     */
    public void setTxtTerminal(String txtTerminal) {
        this.txtTerminal = txtTerminal;
    }

}
