package es.gossan.temp;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;

public class GenerateStruct {

    private static String root = "c:\\temp\\";
    private static String pack = "es\\gossan\\gosbilling\\almacen\\cc\\";

    private static String packURL = "almacen.cc.";
    private static String[] entitiesName = { "IVCTOModeloCC", "IVCTOCC", "IVCTOTipoInstalacionCC" };
    private static String[] folder = new String[] { "bean", "business", "mapper", "dto" };

    public static void main(String[] args) {
        File ffolder = null;

        for (String dir : folder) {
            ffolder = new File(root + pack + dir);
            ffolder.mkdirs();
        }

        for (String fil : entitiesName) {
            createFile(root + pack + "business\\" + fil + "Business.java", business.replace("_CLASSNAME_", fil), packURL + "business;");
            createFile(root + pack + "business\\I" + fil + "Business.java", ibusiness.replace("_CLASSNAME_", fil), packURL + "business;");
            createFile(root + pack + "mapper\\" + fil + "Mapper.java", mapper.replace("_CLASSNAME_", fil), packURL + "mapper;");
            createFile(root + pack + "dto\\" + fil + "DTO.java", dto.replace("_CLASSNAME_", fil), packURL + "dto;");
        }

    }

    private static void createFile(String path, String txt, String packking) {
        File file = new File(path);
        BufferedWriter bw;
        try {
            bw = new BufferedWriter(new FileWriter(file));
            bw.write("package es.gossan.gosbilling." + packking);
            bw.write(txt);
            bw.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private static final String ibusiness = "/** * Definición de las operaciones de negocio específicas sobre el dominio CLASSNAME. *  * @author jmsanchezmartagon *  */public interface I_CLASSNAME_Business extends IBasicBusiness<_CLASSNAME_DTO, _CLASSNAME_Mapper> {}";
    private static final String business = "public class _CLASSNAME_Business extends AdapterBasicBusiness<_CLASSNAME_DTO, _CLASSNAME_Mapper> implements I_CLASSNAME_Business {    @Override    public void init() {    }}";
    private static final String dto = "public class _CLASSNAME_DTO extends BasicDTO {}";
    private static final String mapper = "/** * Contiene las operaciones básicas de la capa de persistencia para el dominio _CLASSNAME_. *  * @author jmsanchezmartagon *  */public interface _CLASSNAME_Mapper extends BaseMapperInterface<_CLASSNAME_DTO> {}";
}
