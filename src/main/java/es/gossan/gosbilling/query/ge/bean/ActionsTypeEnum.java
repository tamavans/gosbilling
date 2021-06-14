package es.gossan.gosbilling.query.ge.bean;

public enum ActionsTypeEnum {

    GOSS_SERVICE(1), BE_GOSSAN(2), GOSRESORUCE(3), MQ_GOSSAN(4);

    private int tipo;

    private ActionsTypeEnum(int tipo) {
        this.tipo = tipo;
    }

    public static ActionsTypeEnum of(Integer vtipo) {
        if (vtipo != null) {
            for (ActionsTypeEnum action : ActionsTypeEnum.values()) {
                if (action.tipo == vtipo.intValue()) {
                    return action;
                }
            }
        }
        return null;
    }
}
