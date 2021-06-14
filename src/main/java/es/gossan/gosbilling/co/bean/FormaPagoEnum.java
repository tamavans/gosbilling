package es.gossan.gosbilling.co.bean;

public enum FormaPagoEnum {

    DEFECTO(0), DOMICILIACION(1), TRANSFERENCIA(2), EFECTIVO(3), OTRAS(4), TARJETA(5);

    private int id;

    private FormaPagoEnum(int id) {
        this.id = id;
    }

    public static FormaPagoEnum of(Integer id) {
        if (id != null) {
            for (FormaPagoEnum action : FormaPagoEnum.values()) {
                if (action.id == id.intValue()) {
                    return action;
                }
            }
        }
        return null;
    }

    public int getId() {
        return id;
    }
}
