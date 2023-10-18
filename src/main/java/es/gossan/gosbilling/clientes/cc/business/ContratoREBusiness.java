package es.gossan.gosbilling.clientes.cc.business;

import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.imageio.ImageIO;

import org.apache.axis.encoding.Base64;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.entity.ContentType;
import org.apache.log4j.Logger;
import org.primefaces.model.file.UploadedFile;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowagie.text.BadElementException;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.AcroFields;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfSignatureAppearance;
import com.lowagie.text.pdf.PdfStamper;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PushbuttonField;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.dto.StreamDTO;
import es.gossan.core.utils.HTTPUtils;
import es.gossan.core.utils.HTTPUtils.METHOD;
import es.gossan.gosbilling.clientes.cc.bean.ContratoREDTO;
import es.gossan.gosbilling.clientes.cc.bean.SignatureDTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalMailDTO;
import es.gossan.gosbilling.integration.be.connector.GossanBEConnector;
import es.gossan.gosbilling.param.gs.business.IParamGSBusiness;
import es.gossan.gosbilling.param.gs.dto.FinalParamGSEnum;
import es.gossan.gosbilling.param.gs.dto.ParamGSDTO;

public class ContratoREBusiness implements IContratoREBusiness {

    /**
     * 
     */
    private static final long serialVersionUID = -5264711783972910740L;

    private static final Logger logger = Logger.getLogger(ContratoREBusiness.class);

    private IParamGSBusiness paramGSBusiness;

    private GossanBEConnector gossanBEConnector;

    private ObjectMapper mapper;

    public void init() {
        mapper = new ObjectMapper();
        mapper.setSerializationInclusion(Include.NON_NULL);
    }

    private Image base64DecodeToImage(String pBase64) throws IOException, BadElementException {
        BufferedImage vImage = null;
        byte[] vImageByte;
        ByteArrayInputStream vImputStream;

        vImageByte = Base64.decode(pBase64);

        vImputStream = new ByteArrayInputStream(vImageByte);

        vImage = ImageIO.read(vImputStream);

        vImputStream.close();

        return Image.getInstance(Toolkit.getDefaultToolkit().createImage(vImage.getSource()), null);
    }

    /**
     * Establece el icono de un botón
     * 
     * @param pForm
     * @param pField
     * @param pImage
     * @throws IOException
     * @throws DocumentException
     */
    private void setIcoButtom(AcroFields pForm, String pField, Image pImage) throws IOException, DocumentException {
        PushbuttonField ad;

        String vField = pField;
        Integer vIndex = 0;

        while ((ad = pForm.getNewPushbuttonFromField(vField)) != null) {
            ad.setLayout(PushbuttonField.LAYOUT_ICON_ONLY);
            ad.setProportionalIcon(true);
            ad.setImage(pImage);
            pForm.replacePushbuttonField(vField, ad.getField());

            vIndex++;
            vField = pField + vIndex.toString();
        }
    }

    public StreamDTO imprimeContrato(ContratoREDTO contrato) throws BusinessException, RuleException {
        HttpResponse response = null;

        try {
            StringBuilder urlServicice = new StringBuilder(gossanBEConnector.urlService()).append("/app/re/contratos/");

            response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), urlServicice.toString(),
                    mapper.writeValueAsString(contrato), ContentType.APPLICATION_JSON);
        } catch (Exception e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }

        return HTTPUtils.client.readJsonResponse(response, mapper, new TypeReference<StreamDTO>() {
        });
    }

    public StreamDTO firmarContratoDisco(UploadedFile fileUpload, ContratoREDTO contrato) throws BusinessException, RuleException {
        try {
            HttpResponse response = null;
            GestionDocumentalCCDTO gestionDocumentalCCDTO = new GestionDocumentalCCDTO();
            GestionDocumentalMailDTO gestionDocumentalMailDTO = new GestionDocumentalMailDTO();
            String[] splitName;
            StringBuilder builder = new StringBuilder();

            // Firmo el PDF
            StreamDTO stream = firmarPDF(new StreamDTO(fileUpload.getContent(), fileUpload.getContentType(), fileUpload.getFileName()),
                    contrato.getSignature());

            // fileDownload = new DefaultStreamedContent(new ByteArrayInputStream(stream.getStream()), stream.getContentType(), stream.getName());

            // frameSrc = "data:" + stream.getContentType() + ";base64," + Base64.encode(stream.getStream());

            // Subo el PDF a la gestión documental
            if (contrato.getAlmacenar()) {
                gestionDocumentalCCDTO.setBinFichero(stream.getStream());
                gestionDocumentalCCDTO.setCodCliente(contrato.getCodCliente());
                gestionDocumentalCCDTO.setCodAbonado(contrato.getCodAbonado());
                gestionDocumentalCCDTO.setFecFichero(new Date());

                splitName = stream.getName().split("\\.");

                builder.append(splitName[0]);
                builder.append("_");
                builder.append(new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS").format(new Date()));
                builder.append(".");
                builder.append(splitName[1]);

                gestionDocumentalCCDTO.setName(builder.toString());

                if (paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_ALMACENAR_TIPO_DOCUMENTO) != null) {
                    gestionDocumentalCCDTO
                            .setTipo(paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_ALMACENAR_TIPO_DOCUMENTO).getValor());
                }

                try {
                    StringBuilder urlServicice = new StringBuilder(gossanBEConnector.urlService()).append("/app/cc/gestion-documental/");

                    response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), urlServicice.toString(),
                            mapper.writeValueAsString(gestionDocumentalCCDTO), ContentType.APPLICATION_JSON);
                } catch (Exception e) {
                    throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                }

                gestionDocumentalCCDTO = HTTPUtils.client.readJsonResponse(response, mapper, new TypeReference<GestionDocumentalCCDTO>() {
                });

                // Envío por mail el PDF
                if (contrato.getEmail() != null) {

                    gestionDocumentalMailDTO.setMail(contrato.getEmail());
                    gestionDocumentalMailDTO.setSubject(paramGSBusiness.obtenerParametro(FinalParamGSEnum.NOMBRE_EMPRESA).getValor());
                    gestionDocumentalMailDTO.setBody(stream.getName());
                    gestionDocumentalMailDTO.setDoc(gestionDocumentalCCDTO);

                    try {
                        StringBuilder urlServicice = new StringBuilder(gossanBEConnector.urlService()).append("/app/cc/gestion-documental/sendfile");

                        response = HTTPUtils.client.send(METHOD.POST, gossanBEConnector.headerWithToken(), urlServicice.toString(),
                                mapper.writeValueAsString(gestionDocumentalMailDTO), ContentType.APPLICATION_JSON);
                    } catch (Exception e) {
                        throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
                    }

                    HTTPUtils.client.readResponseEmpty(response);
                }
            }

            return stream;
        } catch (IOException | DocumentException | UnrecoverableKeyException | KeyStoreException | NoSuchAlgorithmException
                | CertificateException e) {
            throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.getCode(), e);
        }
    }

    private StreamDTO firmarPDF(StreamDTO pdf, SignatureDTO signature) throws IOException, DocumentException, UnrecoverableKeyException,
            BusinessException, KeyStoreException, NoSuchAlgorithmException, CertificateException {
        PdfReader pdfReader;
        PdfStamper pdfStamper;
        ByteArrayOutputStream buffer;
        AcroFields form;

        buffer = new ByteArrayOutputStream();

        pdfReader = new PdfReader(pdf.getStream());

        pdfStamper = pdfStamperForBloqueo(pdfReader, buffer);

        form = pdfStamper.getAcroFields();

        setIcoButtom(form, "FIRMA_IMG", base64DecodeToImage(signature.getBase64()));

        form.setField("FIRMA_TXT", signature.getText());

        pdfStamper.close();

        pdf.setStream(buffer.toByteArray());

        return pdf;
    }

    private PdfStamper pdfStamperForBloqueo(PdfReader pdfReader, ByteArrayOutputStream buffer) throws BusinessException, DocumentException,
            IOException, UnrecoverableKeyException, KeyStoreException, NoSuchAlgorithmException, CertificateException {
        PdfStamper pdfStamper = null;

        ParamGSDTO certificadoPath = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_CERTIFICADO_PATH);

        if (certificadoPath != null && StringUtils.isNotBlank(certificadoPath.getValor())) {

            ParamGSDTO certificadoPass = paramGSBusiness.obtenerParametro(FinalParamGSEnum.FIRMAR_CONTRATO_CERTIFICADO_PASS);

            if (certificadoPass == null || StringUtils.isBlank(certificadoPass.getValor()))
                throw new BusinessException(BusinessErrorCode.ERROR_INTERNO.name(),
                        "Falta parámetro " + FinalParamGSEnum.FIRMAR_CONTRATO_CERTIFICADO_PASS.name());

            pdfStamper = PdfStamper.createSignature(pdfReader, buffer, '?');
            firmarConCertificadoPFX(pdfStamper, certificadoPath.getValor(), certificadoPass.getValor());
        }

        if (pdfStamper == null)
            pdfStamper = new PdfStamper(pdfReader, buffer);

        pdfStamper.setEncryption(null, null, PdfWriter.ALLOW_SCREENREADERS | PdfWriter.ALLOW_PRINTING | PdfWriter.ALLOW_COPY,
                PdfWriter.ENCRYPTION_AES_128);

        pdfStamper.setFormFlattening(true);

        return pdfStamper;
    }

    private void firmarConCertificadoPFX(PdfStamper pStamper, String pPathCertificado, String pClavePrivada)
            throws KeyStoreException, UnrecoverableKeyException, NoSuchAlgorithmException, CertificateException, IOException {
        KeyStore vKeyStore;
        String vAlias;
        PrivateKey vPrivateKey;
        Certificate[] vCertificateChain;
        PdfSignatureAppearance vSignatureAppearence;

        vKeyStore = KeyStore.getInstance("pkcs12");
        vKeyStore.load(new FileInputStream(pPathCertificado), pClavePrivada.toCharArray());
        vAlias = vKeyStore.aliases().nextElement();
        vPrivateKey = (PrivateKey) vKeyStore.getKey(vAlias, pClavePrivada.toCharArray());
        vCertificateChain = vKeyStore.getCertificateChain(vAlias);

        vSignatureAppearence = pStamper.getSignatureAppearance();
        vSignatureAppearence.setCrypto(vPrivateKey, vCertificateChain, null, PdfSignatureAppearance.WINCER_SIGNED);
        vSignatureAppearence.setReason("Firma PKCS12");
        vSignatureAppearence.setLocation("Imaginanet");

        // Añade la firma visible. Podemos comentarla para que no sea visible.
        // vSignatureAppearence.setVisibleSignature(new Rectangle(0, 0, 500, 50), 1, null);
    }

    public static Logger getLogger() {
        return logger;
    }

    public IParamGSBusiness getParamGSBusiness() {
        return paramGSBusiness;
    }

    public void setParamGSBusiness(IParamGSBusiness paramGSBusiness) {
        this.paramGSBusiness = paramGSBusiness;
    }

    public GossanBEConnector getGossanBEConnector() {
        return gossanBEConnector;
    }

    public void setGossanBEConnector(GossanBEConnector gossanBEConnector) {
        this.gossanBEConnector = gossanBEConnector;
    }
}