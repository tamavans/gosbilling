package es.gossan.gosbilling.sepa.adapters;

import java.text.SimpleDateFormat;
import java.util.Date;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;

import es.gossan.core.exception.NotYetImplemented;

public class DateHourSEPAAdapter extends XmlAdapter<String, Date> {

    private static final String FORMATTER = "yyyy-MM-dd'T'HH:mm:ss";

    private SimpleDateFormat df = null;

    public DateHourSEPAAdapter() {
        df = new SimpleDateFormat(FORMATTER);
    }

    @Override
    public Date unmarshal(String v) throws Exception {
        throw new NotYetImplemented("No se implementa de momento.");
    }

    @Override
    public String marshal(Date v) throws Exception {
        if (v == null)
            return "";
        return df.format(v);
    }

}
