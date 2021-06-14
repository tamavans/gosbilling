package es.gossan.gosbilling.process.bean;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.NodeList;

import es.gossan.gosbilling.param.re.reporting.dto.FieldItemDTO;
import es.gossan.gosbilling.param.re.reporting.parser.FieldTypeParser;
import es.gossan.gosbilling.process.dto.PIConfigDTO;

public enum ProcesoImpresionConfig {
    parser;

    public static final String TOKEN_JAVA_MAIL_PROPERTIES = "mail_properties_";

    public synchronized PIConfigDTO obtenerDatos(InputStream is) throws Exception {
        return parserData(is);
    }

    public synchronized PIConfigDTO obtenerDatos(String urlFile) throws Exception {
        return parserData(new FileInputStream(new File(urlFile)));
    }

    private synchronized PIConfigDTO parserData(InputStream istream) throws Exception {

        PIConfigDTO dto = new PIConfigDTO();
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = null;
        Document doc = null;

        if (istream != null) {
            db = dbf.newDocumentBuilder();
            if (istream.markSupported()) {
                istream.reset();
            }
            doc = db.parse(istream);

            NodeList nLista = doc.getDocumentElement().getElementsByTagName("query");

            for (int i = 0; i < nLista.getLength(); i++) {
                dto.setQuery(nLista.item(i).getTextContent());
            }
            nLista = null;

            dto.setControl(parserParametros("control", doc));
            dto.setParams(parserParametros("parameters", doc));
        }
        return dto;
    }

    /**
     * @param nodeParam
     * @param type
     * @param doc
     * @return
     */
    private List<FieldItemDTO> parserParametros(String nodeParam, Document doc) {

        String type = "";
        String defecto = "";

        NamedNodeMap valRetorno = null;
        NodeList nListaDetail = null;
        NodeList nodeDef = null;
        NodeList nodeDefData = null;
        FieldItemDTO item = null;
        List<FieldItemDTO> datos = null;

        NodeList nLista = doc.getDocumentElement().getElementsByTagName(nodeParam);

        datos = new ArrayList<FieldItemDTO>();

        // listado de parameters
        for (int i = 0; i < nLista.getLength(); i++) {

            nListaDetail = nLista.item(i).getChildNodes();

            // listado de parameter
            for (int j = 0; j < nListaDetail.getLength(); j++) {

                if (nListaDetail.item(j).hasAttributes()) {

                    item = new FieldItemDTO();

                    defecto = null; // Valor por defecto.
                    nodeDef = nListaDetail.item(j).getChildNodes();
                    for (int k = 0; k < nodeDef.getLength(); k++) {
                        if (StringUtils.equalsIgnoreCase(nodeDef.item(k).getNodeName(), "default")) {
                            nodeDefData = nodeDef.item(k).getChildNodes();
                            for (int jk1 = 0; jk1 < nodeDefData.getLength(); jk1++) {
                                defecto = nodeDefData.item(jk1).getNodeValue();
                            }
                        }
                    }
                    item.setValue(defecto);

                    // Atributos
                    valRetorno = nListaDetail.item(j).getAttributes();

                    for (int z = 0; z < valRetorno.getLength(); z++) {
                        if (StringUtils.equalsIgnoreCase(valRetorno.item(z).getNodeName(), "id")) {
                            item.setId(valRetorno.item(z).getNodeValue());
                        }
                        if (StringUtils.equalsIgnoreCase(valRetorno.item(z).getNodeName(), "type")) {
                            type = valRetorno.item(z).getNodeValue();
                        }
                        if (StringUtils.equalsIgnoreCase(valRetorno.item(z).getNodeName(), "name")) {
                            item.setName(valRetorno.item(z).getNodeValue());
                        }
                        if (StringUtils.equalsIgnoreCase(valRetorno.item(z).getNodeName(), "question")) {
                            item.setLabel(valRetorno.item(z).getNodeValue());
                        }
                        // miramos si tiene dafault
                        // por ahora no se implementarlo,
                    }

                    if (!StringUtils.isBlank(type)) {
                        if (StringUtils.equalsIgnoreCase(type, "string") || StringUtils.equalsIgnoreCase(type, "text")) {
                            // 0= texto, 1 = Entero, 2= Decimal, 3 = Fecha, 4 = bool 5 = combo
                            item.setMode(FieldTypeParser.TEXTO.ordinal());
                        } else {
                            if (StringUtils.equalsIgnoreCase(type, "numeric")) {
                                item.setMode(FieldTypeParser.DECIMAL.ordinal());
                            } else {
                                if (StringUtils.equalsIgnoreCase(type, "boolean")) {
                                    item.setMode(FieldTypeParser.BOOL.ordinal());
                                } else {
                                    if (StringUtils.equalsIgnoreCase(type, "date")) {
                                        item.setMode(FieldTypeParser.FECHA.ordinal());
                                    }
                                }
                            }
                        }
                    }

                    if (StringUtils.equalsIgnoreCase("CODPERIODO", item.getName()) || StringUtils.equalsIgnoreCase("COD_PERIODO", item.getName())) {
                        item.setMode(FieldTypeParser.COMBO.ordinal());
                    }
                    // fin de si atributos

                    datos.add(item);
                }
            }
        }
        return datos;
    }

}
