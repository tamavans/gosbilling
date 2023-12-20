package es.gossan.core.primefaces.util;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import org.primefaces.util.SerializableSupplier;

public class InputStreamSerializableSupplier implements SerializableSupplier<InputStream> {

    private static final long serialVersionUID = -2604134194087931737L;

    private transient InputStream stream;

    public InputStreamSerializableSupplier(InputStream stream) {
        this.stream = stream;
    }

    public InputStreamSerializableSupplier(byte[] stream) {
        this.stream = new ByteArrayInputStream(stream);
    }

    @Override
    public InputStream get() {
        return stream;
    }

}
