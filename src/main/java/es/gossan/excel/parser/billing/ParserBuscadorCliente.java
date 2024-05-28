package es.gossan.excel.parser.billing;

import java.text.SimpleDateFormat;
import java.util.Arrays;

import org.apache.commons.lang3.StringUtils;

import es.gossan.core.business.error.BusinessErrorCode;
import es.gossan.core.utils.Constantes;
import es.gossan.core.utils.FinalKeyPropertiesEnum;
import es.gossan.core.utils.GosSystemEnum;
import es.gossan.core.utils.UtilsMessagesEnum;
import es.gossan.excel.RequestExcel;
import es.gossan.excel.billing.request.RequestBuscadorCliente;
import es.gossan.excel.dto.CeldaExcelDTO;
import es.gossan.excel.dto.FilaExcelDTO;
import es.gossan.excel.dto.HojaExcelDTO;
import es.gossan.excel.dto.LibroExcelDTO;
import es.gossan.excel.dto.TipoHojaEnum;
import es.gossan.excel.estilos.TipoEstilo;
import es.gossan.excel.exception.ParserExcelException;
import es.gossan.excel.parser.IParser;
import es.gossan.excel.parser.ParserUtils;
import es.gossan.gosbilling.abonado.cc.dto.AbonadosCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteAtributoCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.ClienteCCDTO;
import es.gossan.gosbilling.clientes.cc.dto.DireccionClienteCCDTO;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.converter.DireccionCCConverter;

/**
 * 
 * @author jmsanchezmartagon
 * 
 */
public class ParserBuscadorCliente implements IParser {

    private RequestBuscadorCliente request = null;

    private enum CLIENTE_FIELD {
        id, name, primerApellido, segundoApellido, direccion, codigopostal, localidad, provincia, fecAlta, fecBaja, facturable, tipoImpresion, diasVencimiento, formaPago, ccc, dni, catCliente, telefono1, telefono2, grupo, fax, mail, observaciones, obsFactura, usuario, passwd;
    }

    @Override
    public void init(RequestExcel request) throws ParserExcelException {
        if (request instanceof RequestBuscadorCliente) {
            this.request = (RequestBuscadorCliente) request;
        } else {
            throw new ParserExcelException(BusinessErrorCode.ILLEGAL_ARGUMENT.getCode());
        }
    }

    @Override
    public LibroExcelDTO parse() throws ParserExcelException {
        LibroExcelDTO libro = new LibroExcelDTO();
        HojaExcelDTO hojaDatos = new HojaExcelDTO();

        if (request.getList() != null && !request.getList().isEmpty()) {
            hojaDatos = volcarDatos();
        }

        libro.setTemplate(false);
        libro.setUrl(StringUtils.EMPTY);
        libro.setListaHojas(Arrays.asList(hojaDatos));
        return libro;
    }

    private void crearCabecera(HojaExcelDTO hojaDatos) {
        FilaExcelDTO fila = new FilaExcelDTO();

        for (CLIENTE_FIELD item : CLIENTE_FIELD.values()) {
            if (item.equals(CLIENTE_FIELD.diasVencimiento)) { // num_dias_venc para cada cliente se puede establecer un label distinto
                fila.addCelda(new CeldaExcelDTO(
                        UtilsMessagesEnum.instance.getMessage(GosSystemEnum.instance.value(GosSystemEnum.FIELD_CUSTOMER_NUM_DIAS_VENC)),
                        TipoEstilo.CABECERA));
            } else if (item.equals(CLIENTE_FIELD.grupo)) { // grp_impresion para cada cliente se puede establecer un label distinto
                fila.addCelda(new CeldaExcelDTO(
                        UtilsMessagesEnum.instance.getMessage(GosSystemEnum.instance.value(GosSystemEnum.FIELD_CUSTOMER_GRP_IMPRESION)),
                        TipoEstilo.CABECERA));
            } else {
                fila.addCelda(new CeldaExcelDTO(
                        UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + item.name()),
                        TipoEstilo.CABECERA));
            }
        }

        if (this.request.isImprimirAtributos()) {
            fila.addCelda(
                    new CeldaExcelDTO(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + "atributos"),
                            TipoEstilo.CABECERA));
        }

        if (this.request.isImprimePaquete()) {
            fila.addCelda(
                    new CeldaExcelDTO(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.MESSAGE_CLIENTE_SEARCH_LIST_FIELD + "paquete"),
                            TipoEstilo.CABECERA));
        }

        hojaDatos.addFila(fila);
    }

    private HojaExcelDTO volcarDatos() {
        HojaExcelDTO hojaDatos = new HojaExcelDTO();
        FilaExcelDTO fila = null;
        SimpleDateFormat sdf = new SimpleDateFormat(Constantes.DateFormat.SHORT);

        hojaDatos.setTipo(TipoHojaEnum.DECORADOR_RESULTADOS);
        crearCabecera(hojaDatos);
        hojaDatos.setNombre(UtilsMessagesEnum.instance.getMessage(FinalKeyPropertiesEnum.EXCEL_DATOS));

        boolean dirEncontrada = false;
        for (ClienteCCDTO item : request.getList()) {
            fila = new FilaExcelDTO();
            dirEncontrada = false;
            ParserUtils.instance.insertarCelda(fila, item.getId());

            ParserUtils.instance.insertarCelda(fila, item.getTxtNombre());
            ParserUtils.instance.insertarCelda(fila, item.getTxtApellido());
            ParserUtils.instance.insertarCelda(fila, item.getTxtLastApellido());

            if (item.getDirecciones() != null && !item.getDirecciones().isEmpty()) {
                for (DireccionClienteCCDTO dir : item.getDirecciones()) {
                    if (dir.getDireccion() != null
                            && (dir.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.INSTALACION.getValor()
                                    || dir.getDireccion().getTipoDireccion().getId().longValue() == TipoDireccionEnum.FACTURACION.getValor())) {

                        // direccion, codigopostal, localidad, provincia,
                        ParserUtils.instance.insertarCelda(fila, DireccionCCConverter.generarCalle(dir.getDireccion()));
                        ParserUtils.instance.insertarCelda(fila, dir.getDireccion().getCodPostal());
                        ParserUtils.instance.insertarCelda(fila, dir.getDireccion().getLocalidad().getName());
                        ParserUtils.instance.insertarCelda(fila, dir.getDireccion().getLocalidad().getProvinciaGEDTO().getName());
                        dirEncontrada = true;
                        break;
                    }
                }
            }
            if (!dirEncontrada) {
                ParserUtils.instance.insertarCelda(fila, null);
                ParserUtils.instance.insertarCelda(fila, null);
                ParserUtils.instance.insertarCelda(fila, null);
                ParserUtils.instance.insertarCelda(fila, null);
            }

            if (item.getFecAlta() != null) {
                ParserUtils.instance.insertarCelda(fila, sdf.format(item.getFecAlta()));
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            if (item.getFecBaja() != null) {
                ParserUtils.instance.insertarCelda(fila, sdf.format(item.getFecBaja()));
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            ParserUtils.instance.insertarCelda(fila, item.getIndFacturable());

            if (item.getTipoImpresion() != null && !StringUtils.isBlank(item.getTipoImpresion().getName())) {
                ParserUtils.instance.insertarCelda(fila, item.getTipoImpresion().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            ParserUtils.instance.insertarCelda(fila, item.getNumDiasvenc());

            if (item.getFormapago() != null && !StringUtils.isBlank(item.getFormapago().getName())) {
                ParserUtils.instance.insertarCelda(fila, item.getFormapago().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            if (!StringUtils.isBlank(item.getTxtNumformatopago())) {
                ParserUtils.instance.insertarCelda(fila, item.getTxtNumformatopago(), TipoEstilo.DATOS);
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            ParserUtils.instance.insertarCelda(fila, item.getTxtIndfiscal());

            if (item.getCatCliente() != null && !StringUtils.isBlank(item.getCatCliente().getName())) {
                ParserUtils.instance.insertarCelda(fila, item.getCatCliente().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            ParserUtils.instance.insertarCelda(fila, item.getTxtNumtelf1());
            ParserUtils.instance.insertarCelda(fila, item.getTxtNumtelf2());

            if (item.getGrpImpresion() != null && !StringUtils.isBlank(item.getGrpImpresion().getName())) {
                ParserUtils.instance.insertarCelda(fila, item.getGrpImpresion().getName());
            } else {
                ParserUtils.instance.insertarCelda(fila, null);
            }

            ParserUtils.instance.insertarCelda(fila, item.getTxtNumfax());
            ParserUtils.instance.insertarCelda(fila, item.getTxtEmail());
            ParserUtils.instance.insertarCelda(fila, item.getTxtObservaciones());
            ParserUtils.instance.insertarCelda(fila, item.getTxtObsFactura());
            ParserUtils.instance.insertarCelda(fila, item.getTxtUsuarioWeb());
            ParserUtils.instance.insertarCelda(fila, item.getTxtPasswordWeb());

            if (this.request.isImprimirAtributos()) {
                if (item.getAtributos() != null && !item.getAtributos().isEmpty()) {
                    StringBuilder sbuild = new StringBuilder();
                    for (ClienteAtributoCCDTO ele : item.getAtributos()) {
                        sbuild.append(ele.getAtributo().getName()).append(": ").append(ele.getValue()).append(", ");
                    }
                    ParserUtils.instance.insertarCelda(fila, StringUtils.removeEnd(sbuild.toString(), ", "));
                } else {
                    ParserUtils.instance.insertarCelda(fila, null);
                }
            }

            if (this.request.isImprimePaquete()) {
                StringBuilder sbuild = new StringBuilder();
                for (AbonadosCCDTO ab : item.getAbonados()) {
                    sbuild.append(ab.getPaquete().getName()).append(", ");
                }
                ParserUtils.instance.insertarCelda(fila, StringUtils.removeEnd(sbuild.toString(), ", "));
            }

            hojaDatos.addFila(fila);
        }

        return hojaDatos;
    }

}
