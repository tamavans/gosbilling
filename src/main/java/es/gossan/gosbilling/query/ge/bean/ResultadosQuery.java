package es.gossan.gosbilling.query.ge.bean;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import es.gossan.core.jsf.table.ColumnModel;

public class ResultadosQuery implements Serializable {

    /**
     * serial uid
     */
    private static final long serialVersionUID = -3515254289293156566L;

    private List<Map<String, Object>> value;
    private List<ColumnModel> column;
    private String titulo;
    private String texto;
    private String description;

    public ResultadosQuery() {
    }

    /**
     * @return the column
     */
    public List<ColumnModel> getColumn() {
        return column;
    }

    /**
     * @param column
     *            the column to set
     */
    public void setColumn(List<ColumnModel> column) {
        this.column = column;
    }

    /**
     * @return the titulo
     */
    public String getTitulo() {
        return titulo;
    }

    /**
     * @param titulo
     *            the titulo to set
     */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    /**
     * @return the texto
     */
    public String getTexto() {
        return texto;
    }

    /**
     * @param texto
     *            the texto to set
     */
    public void setTexto(String texto) {
        this.texto = texto;
    }

    /**
     * @return the value
     */
    public List<Map<String, Object>> getValue() {
        return value;
    }

    /**
     * @param value
     *            the value to set
     */
    public void setValue(List<Map<String, Object>> value) {
        this.value = value;
    }

    /**
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * @param description
     *            the description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

}
