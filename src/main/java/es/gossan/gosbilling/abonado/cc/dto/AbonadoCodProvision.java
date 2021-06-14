package es.gossan.gosbilling.abonado.cc.dto;

@Deprecated
public enum AbonadoCodProvision {

    NO_PROVISION(0),

    FELIX(1),

    CALIX(2),

    AIRENETWORK(3),

    MASMOVIL(4),

    KRILL(5),

    SAGE(6),

    TVUP(7),

    ATENEA(8);

    private int id;

    private AbonadoCodProvision(int value) {
        this.id = value;
    }

    public int value() {
        return id;
    }

    public static AbonadoCodProvision of(Integer value) {
        if (value != null)
            for (AbonadoCodProvision item : AbonadoCodProvision.values())
                if (item.id == value.intValue())
                    return item;
        return NO_PROVISION;
    }

}
