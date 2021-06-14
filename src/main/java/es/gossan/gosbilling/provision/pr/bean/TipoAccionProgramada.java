package es.gossan.gosbilling.provision.pr.bean;

public enum TipoAccionProgramada {
    ALTA(1), ACTIVAR(2), DESACTIVAR(3), CAMBIO_DE_SERVICIO(4), POST_ALTA(5),

    EMAGINA_PLANTILLA_CONTRATADA(100), EMAGINA_PLANTILLA_REDUCIDA(101);

    private int id;

    private TipoAccionProgramada(int valor) {
        id = valor;
    }

    public int getId() {
        return id;
    }
}
