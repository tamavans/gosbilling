package es.gossan.gosbilling.lucene.bean;

public enum IncidenciaFieldsLuceneDocument {
    ID, //
    DATE_CREATE, // almecenar como número para filtrar > o menor que tal número. format epoch
    DATE_UPDATE, //
    DESCRIPTION, //

    APPOINTMENT_DATE, //
    APPOINTMENT_TIME, //
    APPOINTMENT_BEGIN, //
    APPOINTMENT_END, //
    APPOINTMENT_DURATION, //

    STATUS_ID, //
    STATUS_NAME, //

    TYPE_ID, //
    TYPE_NAME, //

    JOB_ID, //
    JOB_NAME, //

    PRIORITY_ID, //
    PRIORITY_NAME, //

    RESULT_ID, //
    RESULT_NAME, //

    ACTION, //

    CUSTOMER_ID, //
    CUSTOMER_NAME, //
    CUSTOMER_DOMAIN, //

    ADDRESS, // CLIENT INSTAL O SUBSCRIBER
    LOCATION, //
    CP, //
    PROVINCE,

    SUBSCRIBER_ID, //
    SUBSCRIBER_NAME, //

    USER_CREATE, //
    USER_UPDATE, //

    ASSIGNMENT_ID, //
    ASSIGNMENT_LIST_NAME, //

    INVOICE_ID, //
    INVOICE_NUMBER, //

    ATTR//
    ;

    public static String[] valuesAsString() {
        IncidenciaFieldsLuceneDocument[] values = IncidenciaFieldsLuceneDocument.values();
        String[] labels = new String[values.length];
        for (int i = 0; i < labels.length; i++)
            labels[i] = values[i].name();
        return labels;
    }

}
