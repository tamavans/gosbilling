package es.gossan.gosbilling.param.cc.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.faces.model.SelectItem;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.dto.BasicDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;

public class AtributosDTO extends BasicDTO {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 6065500292514883793L;

    /**
     * indicador de historico. valores posibles 0: no, 1: si
     */
    private Integer historico;

    /**
     * descripción de historico.
     */
    private String sHistorico;

    /**
     * tipo. puede ser null
     * 
     * valores posibles 0: todos, 1: Abonados, 2: Clientes;
     */
    private Integer tipo;

    /**
     * Descripción del tipo.
     */
    private String sTipo;

    private List<Long> excluir;

    // 0 : texto ; 1 : combo ; 2 : fecha
    private Integer indTipoCampo;

    // para el tipo combo
    private List<SelectItem> valores = null;

    private Integer indVisible;
    private Integer indObligatorio;
    private Integer indLectura;
    private Integer indZona;
    private String defecto;
    private Long tecnologia;
    private String txtValores;

    /**
     * xdefecto
     */
    public AtributosDTO() {
    }

    /**
     * xdefecto
     */
    public AtributosDTO(Long id, String name) {
        setId(id);
        setName(name);
    }

    public AtributosDTO(Long id) {
        setId(id);
    }

    /**
     * x mapeo mybatis.
     * 
     * @param cod
     * @param name
     * @param historico
     * @param tipo
     */
    public AtributosDTO(Long cod, String name, Integer historico, Integer tipo) {
        setId(cod);
        setName(name);
        this.historico = historico;
        this.tipo = tipo;

        matchSHistorico(historico);
        matchSTipo(tipo);
    }

    public AtributosDTO setTecnologiaObject(Long codTecnologia) {
        this.tecnologia = codTecnologia;
        return this;
    }

    /**
     * @param tipo
     */
    private void matchSTipo(Integer tipo) {
        if (tipo != null && UtilsMessagesEnum.instance.containsKeyMessage(FinalKeyPropertiesEnum.COMBOS_TIPOS_ATRIBUTOS + String.valueOf(tipo))) {
            this.sTipo = UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_TIPOS_ATRIBUTOS + String.valueOf(tipo));
        }
    }

    /**
     * @param historico
     */
    private void matchSHistorico(Integer historico) {
        if (historico != null) {
            sHistorico = (historico.intValue() == 1) ? UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_SI)
                    : UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.COMBOS_NO);
        }
    }

    /**
     * @return the valores
     */
    public final List<SelectItem> getValores() {
        if (valores == null && !StringUtils.isBlank(txtValores)) {
            if (indTipoCampo != null && indTipoCampo.intValue() == TipoCampoAtributoEnum.COMBO.getValor()) {
                valores = new ArrayList<>();
                for (String ele : StringUtils.split(txtValores, ":")) {
                    String[] valueLabel = StringUtils.split(ele, "|");

                    if (valueLabel.length > 1) {
                        valores.add(new SelectItem(valueLabel[1], valueLabel[0]));
                    } else {
                        valores.add(new SelectItem(ele, ele));
                    }
                }
            }
        }
        return valores;
    }

    public AtributosDTO setIndVisibleObject(Integer visible) {
        this.indVisible = visible;
        return this;
    }

    public AtributosDTO setTipoObject(Integer tipo) {
        this.tipo = tipo;
        return this;
    }

    /**
     * @param valores
     *            the valores to set
     */
    public final void setValores(List<SelectItem> valores) {
        this.valores = valores;
    }

    /**
     * @return the historico
     */
    public Integer getHistorico() {
        return historico;
    }

    /**
     * @param historico
     *            the historico to set
     */
    public void setHistorico(Integer historico) {
        matchSHistorico(historico);
        this.historico = historico;
    }

    /**
     * @return the tipo
     */
    public Integer getTipo() {
        return tipo;
    }

    /**
     * @param tipo
     *            the tipo to set
     */
    public void setTipo(Integer tipo) {
        matchSTipo(tipo);
        this.tipo = tipo;
    }

    /**
     * @return the sHistorico
     */
    public String getsHistorico() {
        return sHistorico;
    }

    /**
     * @return the sTipo
     */
    public String getsTipo() {
        return sTipo;
    }

    /**
     * @return the excluir
     */
    public List<Long> getExcluir() {
        return excluir;
    }

    /**
     * @param excluir
     *            the excluir to set
     */
    public void setExcluir(List<Long> excluir) {
        this.excluir = excluir;
    }

    /**
     * @return the indTipoCampo
     */
    public final Integer getIndTipoCampo() {
        return indTipoCampo;
    }

    /**
     * @param indTipoCampo
     *            the indTipoCampo to set
     */
    public final void setIndTipoCampo(Integer indTipoCampo) {
        this.indTipoCampo = indTipoCampo;
    }

    public Integer getIndVisible() {
        return indVisible;
    }

    public void setIndVisible(Integer indVisible) {
        this.indVisible = indVisible;
    }

    public Integer getIndObligatorio() {
        return indObligatorio;
    }

    public void setIndObligatorio(Integer indObligatorio) {
        this.indObligatorio = indObligatorio;
    }

    public boolean isBindVisible() {
        return indVisible != null && indVisible == 1;
    }

    public void setBindVisible(boolean bindVisible) {
        this.indVisible = bindVisible ? 1 : 0;
    }

    public boolean isBindObligatorio() {
        return indObligatorio != null && indObligatorio == 1;
    }

    public void setBindObligatorio(boolean bindObligatorio) {
        this.indObligatorio = bindObligatorio ? 1 : 0;
    }

    public Integer getIndLectura() {
        return indLectura;
    }

    public void setIndLectura(Integer indLectura) {
        this.indLectura = indLectura;
    }

    public Boolean getBindLectura() {
        return indLectura != null && indLectura == 1;
    }

    public void setBindLectura(Boolean bindLectura) {
        this.indLectura = Boolean.TRUE.equals(bindLectura) ? 1 : 0;
    }

    public final String getDefecto() {
        return defecto;
    }

    public final void setDefecto(String defecto) {
        this.defecto = defecto;
    }

    public Long getTecnologia() {
        return tecnologia;
    }

    public void setTecnologia(Long tecnologia) {
        this.tecnologia = tecnologia;
    }

    public Integer getIndZona() {
        return indZona;
    }

    public void setIndZona(Integer indZona) {
        this.indZona = indZona;
    }

    public String getTxtValores() {
        return txtValores;
    }

    public void setTxtValores(String txtValores) {
        this.txtValores = txtValores;
    }
}
