package es.gossan.gosbilling.almacen.cc.bean;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.StreamedContent;
import org.primefaces.model.file.UploadedFile;

import es.gossan.core.bean.BasicBean;
import es.gossan.core.business.exception.BusinessException;
import es.gossan.core.business.exception.RuleException;
import es.gossan.core.primefaces.util.GossanUploadedFile;
import es.gossan.core.utils.CSVLine;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOModeloCCBusiness;
import es.gossan.gosbilling.almacen.cc.business.IIVCTOTipoInstalacionCCBusiness;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOModeloCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.IVCTOTipoInstalacionCCDTO;
import es.gossan.gosbilling.almacen.cc.dto.ImportarCTODTO;
import es.gossan.gosbilling.direccion.cc.business.IDireccionCCBusiness;
import es.gossan.gosbilling.direccion.cc.business.ITipoCalleCCBusiness;
import es.gossan.gosbilling.direccion.cc.constantes.TipoDireccionEnum;
import es.gossan.gosbilling.direccion.cc.dto.DireccionCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoCalleCCDTO;
import es.gossan.gosbilling.direccion.cc.dto.TipoDireccionCCDTO;
import es.gossan.gosbilling.direccion.ge.business.ILocalidadGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IPaisGEBusiness;
import es.gossan.gosbilling.direccion.ge.business.IProvinciaGEBusiness;
import es.gossan.gosbilling.direccion.ge.dto.LocalidadGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.PaisGEDTO;
import es.gossan.gosbilling.direccion.ge.dto.ProvinciaGEDTO;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

public class ImportarCTOBean extends BasicBean {

    /**
     * serial uid
     */
    private static final long serialVersionUID = 647757001631967413L;
    private static final Logger logger = Logger.getLogger(ImportarCTOBean.class);
    private final char SEPARATOR = ';';

    private IIVCTOModeloCCBusiness ivCTOModeloCCBusiness;
    private IIVCTOTipoInstalacionCCBusiness ivCTOTipoInstalacionCCBusiness;
    private IIVCTOCCBusiness ivCTOCCBusiness;
    private IDireccionCCBusiness direccionCCBusiness;
    private IPaisGEBusiness paisGEBusiness;
    private IProvinciaGEBusiness provinciaGEBusiness;
    private ILocalidadGEBusiness localidadGEBusiness;
    private ITipoCalleCCBusiness tipoCalleCCBusiness;

    private List<ImportarCTODTO> list;

    private UploadedFile importFile;
    private StreamedContent file;

    @Override
    public void init() {
    }

    public void handleFileUpload(FileUploadEvent event) {
        try {
            if (importFile != null)
                importFile.delete();

            importFile = new GossanUploadedFile(event.getFile());
        } catch (Exception e) {
            setFacesMessageManagerException(e, logger);
        }
    }

    public void save() {
        list = new ArrayList<>();

        if (importFile != null) {
            String line = null;
            BufferedReader reader = null;
            ImportarCTODTO dto = null;
            try {
                reader = new BufferedReader(new InputStreamReader(importFile.getInputStream(), "UTF-8"));
                int pos = 1;
                while ((line = reader.readLine()) != null) {
                    try {
                        dto = readline(line);
                        if (dto != null) {
                            if (dto.getError() == 0) {
                                ivCTOCCBusiness.create(dto);
                            }
                            list.add(dto);
                            dto = null;
                        } else {
                            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, StringUtils.EMPTY,
                                    "La línea " + pos + " no cumple con el formato"));
                        }
                    } catch (BusinessException e) {
                        logger.error(e.getMessage(), e);
                        if (dto != null) {
                            list.add(dto);
                            dto.setError(1);
                            dto.setMsg("Error en el alta");
                        }
                    } catch (RuleException e) {
                        logger.debug(e.getMessage(), e);
                        if (dto != null) {
                            list.add(dto);
                            dto.setError(1);
                            dto.setMsg(e.getMessage());
                        }
                    }
                    pos++;
                }

                importFile.delete();
                importFile = null;
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            } finally {
                if (reader != null)
                    try {
                        reader.close();
                    } catch (IOException e) {
                        logger.error(e.getMessage(), e);
                    }
            }

        }

    }

    private ImportarCTODTO readline(String line) throws RuleException, BusinessException {
        ImportarCTODTO dto = null;
        if (!StringUtils.isBlank(line)) {
            // 0 PAIS: 1 PROVINCIA: 2 LOCALIDAD: 3 CODIGOPOSTAL: 4 TIPO_CALLE: 5 CALLE: 6 NUM: 7 LETRA: 8 MODELO: 9 REFERENCIA: 10 TIPO_INSTALACION:
            // 11 FIBRA: 12 OBSERVACiONES

            String[] valores = CSVLine.reader.match(line, SEPARATOR, 13); // StringUtils.split(line, ":");
            if (valores.length == 13) {
                dto = new ImportarCTODTO();

                DireccionCCDTO direccion = new DireccionCCDTO();
                dto.setDireccion(direccion);
                direccion.setLocalidad(new LocalidadGEDTO());
                direccion.getLocalidad().setPaisGEDTO(new PaisGEDTO());
                direccion.getLocalidad().getPaisGEDTO().setName(valores[0]);
                direccion.getLocalidad().setProvinciaGEDTO(new ProvinciaGEDTO());
                direccion.getLocalidad().getProvinciaGEDTO().setName(valores[1]);
                direccion.getLocalidad().setName(valores[2]);
                direccion.setCodPostal(valores[3]);
                direccion.setTipoCalle(new TipoCalleCCDTO());
                direccion.getTipoCalle().setName(valores[4]);
                direccion.setTxtCalle(valores[5]);
                direccion.setTxtNumero(valores[6]);
                direccion.setTxtLetra(valores[7]);
                direccion.setTipoDireccion(new TipoDireccionCCDTO(TipoDireccionEnum.PROVEEDOR.getValor(), null));
                dto.setTipoInstalacion(new IVCTOTipoInstalacionCCDTO().setNameObject(valores[10]));
                dto.setModelo(new IVCTOModeloCCDTO().setNameObject(valores[8]));
                dto.setTxtReferencia(valores[9]);
                dto.setTxtFibra(valores[11]);
                dto.setTxtObservaciones(valores[12]);

                // buscamos pais, provincia y localidad
                List<PaisGEDTO> plist = paisGEBusiness.find(direccion.getLocalidad().getPaisGEDTO());
                if (plist != null && plist.size() == 1) {
                    PaisGEDTO p = plist.get(0);
                    plist = null;
                    direccion.getLocalidad().setPaisGEDTO(p);
                    direccion.getLocalidad().getProvinciaGEDTO().setPaisGEDTO(p);
                    List<ProvinciaGEDTO> prlist = provinciaGEBusiness.find(direccion.getLocalidad().getProvinciaGEDTO());
                    if (prlist != null && prlist.size() == 1) {
                        ProvinciaGEDTO pr = prlist.get(0);
                        prlist = null;

                        List<LocalidadGEDTO> llist = localidadGEBusiness.find(direccion.getLocalidad());
                        if (llist != null && llist.size() == 1) {
                            direccion.setLocalidad(llist.get(0));
                            llist = null;
                            direccion.getLocalidad().setPaisGEDTO(p);
                            direccion.getLocalidad().setProvinciaGEDTO(pr);

                            List<TipoCalleCCDTO> tlist = tipoCalleCCBusiness.find(direccion.getTipoCalle());
                            if (tlist != null && tlist.size() == 1) {
                                direccion.setTipoCalle(tlist.get(0));
                                tlist = null;

                                dto.setDireccion(direccion);

                                List<IVCTOModeloCCDTO> lm = ivCTOModeloCCBusiness.find(dto.getModelo());
                                if (lm != null && lm.size() == 1) {
                                    dto.setModelo(lm.get(0));
                                    lm = null;
                                    List<IVCTOTipoInstalacionCCDTO> tilist = ivCTOTipoInstalacionCCBusiness.find(dto.getTipoInstalacion());
                                    if (tilist != null && tilist.size() == 1) {
                                        dto.setTipoInstalacion(tilist.get(0));
                                        tilist = null;

                                    }
                                } else {
                                    dto.setError(1);
                                    dto.setMsg("Falta modelo");
                                }
                            } else {
                                dto.setError(1);
                                dto.setMsg("Falta tipo de calle");
                            }
                        } else {
                            dto.setError(1);
                            dto.setMsg("Falta localidad");
                        }

                    } else {
                        dto.setError(1);
                        dto.setMsg("Falta provincia");
                    }
                } else {
                    dto.setError(1);
                    dto.setMsg("Falta pais");
                }
            }
        }
        return dto;
    }

    public IIVCTOModeloCCBusiness getIvCTOModeloCCBusiness() {
        return ivCTOModeloCCBusiness;
    }

    public void setIvCTOModeloCCBusiness(IIVCTOModeloCCBusiness ivCTOModeloCCBusiness) {
        this.ivCTOModeloCCBusiness = ivCTOModeloCCBusiness;
    }

    public IIVCTOTipoInstalacionCCBusiness getIvCTOTipoInstalacionCCBusiness() {
        return ivCTOTipoInstalacionCCBusiness;
    }

    public void setIvCTOTipoInstalacionCCBusiness(IIVCTOTipoInstalacionCCBusiness ivCTOTipoInstalacionCCBusiness) {
        this.ivCTOTipoInstalacionCCBusiness = ivCTOTipoInstalacionCCBusiness;
    }

    public IIVCTOCCBusiness getIvCTOCCBusiness() {
        return ivCTOCCBusiness;
    }

    public void setIvCTOCCBusiness(IIVCTOCCBusiness ivCTOCCBusiness) {
        this.ivCTOCCBusiness = ivCTOCCBusiness;
    }

    public IDireccionCCBusiness getDireccionCCBusiness() {
        return direccionCCBusiness;
    }

    public void setDireccionCCBusiness(IDireccionCCBusiness direccionCCBusiness) {
        this.direccionCCBusiness = direccionCCBusiness;
    }

    public IPaisGEBusiness getPaisGEBusiness() {
        return paisGEBusiness;
    }

    public void setPaisGEBusiness(IPaisGEBusiness paisGEBusiness) {
        this.paisGEBusiness = paisGEBusiness;
    }

    public IProvinciaGEBusiness getProvinciaGEBusiness() {
        return provinciaGEBusiness;
    }

    public void setProvinciaGEBusiness(IProvinciaGEBusiness provinciaGEBusiness) {
        this.provinciaGEBusiness = provinciaGEBusiness;
    }

    public ILocalidadGEBusiness getLocalidadGEBusiness() {
        return localidadGEBusiness;
    }

    public void setLocalidadGEBusiness(ILocalidadGEBusiness localidadGEBusiness) {
        this.localidadGEBusiness = localidadGEBusiness;
    }

    public ITipoCalleCCBusiness getTipoCalleCCBusiness() {
        return tipoCalleCCBusiness;
    }

    public void setTipoCalleCCBusiness(ITipoCalleCCBusiness tipoCalleCCBusiness) {
        this.tipoCalleCCBusiness = tipoCalleCCBusiness;
    }

    public List<ImportarCTODTO> getList() {
        return list;
    }

    public void setList(List<ImportarCTODTO> list) {
        this.list = list;
    }

    public UploadedFile getImportFile() {
        return importFile;
    }

    public StreamedContent getFile() {
        return file;
    }

    public void setFile(StreamedContent file) {
        this.file = file;
    }

}
