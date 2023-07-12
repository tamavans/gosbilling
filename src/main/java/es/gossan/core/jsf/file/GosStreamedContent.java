package es.gossan.core.jsf.file;

import java.io.InputStream;

import org.apache.log4j.Logger;
import org.primefaces.model.StreamedContent;

public class GosStreamedContent implements StreamedContent {

    private InputStream istream;
    private String name;
    private String contentType;
    private String encoding;

    /**
     * 
     * @param is
     *            fichero de descarga
     * @param name
     *            nombre
     * @param ctype
     *            content type
     */
    public GosStreamedContent(InputStream is, String name, String ctype) {
        this.istream = is;
        this.name = name;
        this.contentType = ctype;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public InputStream getStream() {
        if (istream != null && istream.markSupported()) {
            try {
                istream.reset();
            } catch (Exception e) {
                Logger.getLogger(GosStreamedContent.class).error(e.getMessage(), e);
            }
        }
        return istream;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public String getContentEncoding() {
        return encoding;
    }

    @Override
    public Integer getContentLength() {
        return null;
    }

}
