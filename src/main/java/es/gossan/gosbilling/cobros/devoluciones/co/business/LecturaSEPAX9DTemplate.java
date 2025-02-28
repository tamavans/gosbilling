package es.gossan.gosbilling.cobros.devoluciones.co.business;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.log4j.Logger;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.jsf.utils.WrapperDTO;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.gosbilling.cobros.devoluciones.co.business.LectorSEPAXML.LectorSEPAXMLBuilder;
import es.gossan.gosbilling.cobros.devoluciones.co.dto.DevolucionDTO;
import es.gossan.gosbilling.facturas.bi.dto.GenCSBSEPADTO;

public class LecturaSEPAX9DTemplate implements ILecturaDevolucionesTemplate {

    private static final Logger logger = Logger.getLogger(LecturaSEPAX9DTemplate.class);

    private static final byte[] token = "<?xml".getBytes();

    private List<WrapperDTO<String, String>> tokensNFactura = null;
    private final byte[] lastBytes = new byte[token.length];

    public LecturaSEPAX9DTemplate(List<WrapperDTO<String, String>> tokensNFactura) {
        this.tokensNFactura = tokensNFactura;
    }

    @Override
    public List<DevolucionDTO> leerDevoluciones(GenCSBSEPADTO dto) throws BusinessException, RuleException {
        List<DevolucionDTO> devoluciones = new ArrayList<>();
        List<InputStream> xmlStreams = new ArrayList<>();

        try {
            ByteArrayOutputStream baos = null;
            int read = 0;
            while ((read = dto.getIs().read()) != -1) {
                addLastBytes((byte) read);
                if (isLastByteEqualToken()) {
                    if (baos != null) {
                        xmlStreams.add(getStreamForBAOS(baos, token.length - 1));
                    }
                    baos = new ByteArrayOutputStream();
                    baos.write(token);
                } else {
                    if (baos != null)
                        baos.write(read);
                }
            }

            if (baos != null) {
                xmlStreams.add(getStreamForBAOS(baos, 0));
            }

            if (xmlStreams != null && !xmlStreams.isEmpty()) {
                for (InputStream xmlFile : xmlStreams)
                    devoluciones.addAll(new LectorSEPAXMLBuilder()

                            .fechaDevolucion(dto.getFechaDevolucion())

                            .fileName(dto.getFileName())

                            .xmlStream(xmlFile)

                            .tokensNFactura(tokensNFactura)

                            .validateCodRemesa(Boolean.TRUE.equals(dto.getValidarCodigoRemesa()))

                            .validateRefereciaSEPA(Boolean.TRUE.equals(dto.getValidarReferenciaSEPA()))

                            .cuentaContable(dto.getCuentaContable())

                            .build()

                            .leerDevoluciones());
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
            throw new RuleException(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CSB_ERROR_LECTURA));
        }
        return devoluciones;
    }

    private void addLastBytes(byte b) {
        for (int i = 0, max = lastBytes.length - 1; i < max; i++) {
            lastBytes[i] = lastBytes[i + 1];
        }
        lastBytes[lastBytes.length - 1] = b;
    }

    private boolean isLastByteEqualToken() {
        return Arrays.equals(token, lastBytes);
    }

    private InputStream getStreamForBAOS(ByteArrayOutputStream baos, int overflow) {
        byte[] xmlByte = baos.toByteArray();
        return new ByteArrayInputStream(xmlByte, 0, xmlByte.length - overflow);
    }
}
