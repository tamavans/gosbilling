package es.gossan.gosbilling.sepa.adapters;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

import jakarta.xml.bind.annotation.adapters.XmlAdapter;

import es.gossan.core.exception.NotYetImplemented;

public class DoubleSEPAAdapter extends XmlAdapter<String, Double> {

    private static final String FORMATTER = "#0.00";

    private DecimalFormat df = null;

    public DoubleSEPAAdapter() {
        DecimalFormatSymbols dfs = new DecimalFormatSymbols();
        dfs.setDecimalSeparator('.');
        dfs.setGroupingSeparator('\0');
        df = new DecimalFormat(FORMATTER, dfs);
    }

    @Override
    public Double unmarshal(String v) throws Exception {
        throw new NotYetImplemented("No se implementa de momento.");
    }

    @Override
    public String marshal(Double v) throws Exception {
        if (v == null)
            return "";
        return df.format(v);
    }

}
