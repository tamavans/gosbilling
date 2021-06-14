package es.gossan.excel.parser;

public enum TipoParser {

    /**
     * consulta llamadas del cliente.
     */
    CONSULTA_LLAMADAS,

    /**
     * parser del buscador de clientes.
     */
    BUSCADOR_CLIENTES,

    /**
     * parser del buscador de abonados.
     */
    BUSCADOR_ABONADOS,

    /**
     * parser del buscador de incidencias.
     */
    BUSCADOR_INCIDENCIAS,

    /**
     * para mostrar informes a consultas
     */
    INFORMES_CONSULTAS,

    /**
     * Permite exportar un plan tarifario a excel.
     */
    EXPORTAR_PLAN_TARIFARIO;
}
