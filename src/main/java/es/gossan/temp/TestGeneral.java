package es.gossan.temp;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Map.Entry;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.io.FileUtils;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import es.gossan.core.business.exception.BusinessException;
import es.gossan.gosbilling.clientes.cc.business.GDGDrive;
import es.gossan.gosbilling.clientes.cc.dto.GestionDocumentalCCDTO;
import me.legrange.mikrotik.ApiConnection;
import me.legrange.mikrotik.MikrotikApiException;
import me.legrange.mikrotik.ResultListener;

public class TestGeneral {

    public static void mainooo(String[] args) {
        try {
            GDGDrive drive = new GDGDrive("C:/resources/google-api/oauth.json", "19amAX70FKPFpFpUtNORTSGoAoik34Fb1");
            // System.out.println(drive.createDirectory("DEFAULT"));
            GestionDocumentalCCDTO doc = new GestionDocumentalCCDTO();
            doc.setId(531l);
            doc.setName("miFichero.txt");
            doc.setBinFichero(FileUtils.readFileToByteArray(new File("C:/resources/db/usuarios.properties")));
            drive.persistFile(doc);
        } catch (BusinessException | IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    public static void mainSSSS(String[] args) {
        System.out.println(DateTimeFormatter.ofPattern("dd/MM/uuuu").format(LocalDate.now().minusDays(5)));

        Document doc = null;
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        try {
            doc = dbf.newDocumentBuilder().parse(new FileInputStream(
                    new File("C:/Users/jmsanchez/AppData/Roaming/Skype/My Skype Received Files/8917040_C192_SEPA_DEV_0001061949.xml")));
        } catch (ParserConfigurationException ex) {
            System.err.println("Error al parsear el documento");
            ex.printStackTrace();
            System.exit(-1);
        } catch (SAXException ex) {
            System.err.println("Error al parsear el documento");
            ex.printStackTrace();
            System.exit(-1);
        } catch (IOException ex) {
            System.err.println("Error al parsear el documento");
            ex.printStackTrace();
            System.exit(-1);
        } catch (IllegalArgumentException ex) {
            System.err.println("Error al parsear el documento");
            ex.printStackTrace();
            System.exit(-1);
        }
    }

    public static void mainPPP(String[] args) {
        String user = "LAB-5004azzz";
        try {
            ApiConnection con = ApiConnection.connect("localhost");
            con.login("gossan", "G0ss_2017*4n");
            con.execute("/ppp/active/remove where numbers=[find where name=\"" + user + "\"] ");
            con.execute("/ppp/active/find where name=\"" + user + "\" ");
            con.execute("/ppp/active/find where name=\"" + user + "\" ", new ResultListener() {

                @Override
                public void receive(Map<String, String> result) {
                    if (result != null) {
                        for (Entry<String, String> e : result.entrySet())
                            System.out.println(e.getKey() + ": " + e.getValue());
                    }

                }

                @Override
                public void error(MikrotikApiException ex) {
                    // TODO Auto-generated method stub

                }

                @Override
                public void completed() {
                    // TODO Auto-generated method stub

                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void mainbian(String[] args) {
        System.out.println(calcularIdentificador("B93734101", "000"));
    }

    private static String calcularIdentificador(String idFiscal, String sufijo) {
        DecimalFormat formatoCodigoVerificacionIDSEPA = new DecimalFormat("00");
        String code = idFiscal.toUpperCase() + "ES00";
        String sid = "";
        for (int i = 0, max = code.length(); i < max; i++) {
            sid += Character.getNumericValue(code.charAt(i));
        }
        return "ES" + formatoCodigoVerificacionIDSEPA.format(98 - (Long.parseLong(sid) % 97)) + sufijo + idFiscal;
    }

}
