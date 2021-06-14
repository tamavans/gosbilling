--------------------------------------------------------
-- Archivo creado  - miércoles-marzo-19-2014   
--------------------------------------------------------
--------------------------------------------------------
--  DDL for Table GE_PROVINCIA
--------------------------------------------------------

  CREATE TABLE "GE_PROVINCIA" 
   (    "COD_PAIS" NUMERIC (10,0) DEFAULT NULL, 
    "COD_PROVINCIA" NUMERIC (10,0), 
    "TXT_PROVINCIA" VARCHAR(100 ), 
    "IND_DEFECTO" NUMERIC (2,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_TIPPLANTARIF
--------------------------------------------------------

  CREATE TABLE "RA_TIPPLANTARIF" 
   (    "TIP_PLANTARIF" VARCHAR(10 ), 
    "DES_TIPPLANTAR" VARCHAR(35 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table RA_PREPAGO_HISTORICO
--------------------------------------------------------

  CREATE TABLE "RA_PREPAGO_HISTORICO" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "FEC_APUNTE" DATE, 
    "IMP_SALDO" NUMERIC (15,5), 
    "COD_PERIODO" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_ACUMULADO_ENTRANTE
--------------------------------------------------------

  CREATE TABLE "RA_ACUMULADO_ENTRANTE" 
   (    "FEC_ACUMULADO" DATE, 
    "TXT_CARRIER" VARCHAR(100 ), 
    "NUM_SEGUNDOS" NUMERIC (10,0), 
    "NUM_LLAMADAS" NUMERIC (10,0), 
    "COD_TIPLLAMADA" NUMERIC (2,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_NUMNACIONAL
--------------------------------------------------------

  CREATE TABLE "RA_NUMNACIONAL" 
   (    "COD_OPERADOR" NUMERIC (10,0), 
    "COD_PROVINCIA" NUMERIC (10,0), 
    "COD_DISTRITO" NUMERIC (10,0), 
    "IND_ORDEN" NUMERIC (5,0), 
    "NUM_DESDE" VARCHAR(9 ), 
    "NUM_HASTA" VARCHAR(9 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_PAIS" NUMERIC (10,0) DEFAULT 340
   ) ;

   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_REFRESCO
--------------------------------------------------------

  CREATE TABLE "RA_REFRESCO" 
   (    "IND_REFRESCO" NUMERIC (1,0) DEFAULT 0
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table REL_COLORFACHADA
--------------------------------------------------------

  CREATE TABLE "REL_COLORFACHADA" 
   (    "ID_COLORFACHADA" NUMERIC (10,0), 
    "DES_COLORFACHADA" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table CO_CAJAS_USUARIOS
--------------------------------------------------------

  CREATE TABLE "CO_CAJAS_USUARIOS" 
   (    "COD_CAJA" NUMERIC (10,0), 
    "TXT_USUARIO" VARCHAR(50 )
   ) ;

   

--------------------------------------------------------
--  DDL for Table CC_ABONADO_ARTICULO
--------------------------------------------------------

  CREATE TABLE "CC_ABONADO_ARTICULO" 
   (    "COD_SEC" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "COD_ARTICULO" NUMERIC (10,0), 
    "REF_ARTICULO" VARCHAR(100 ), 
    "NUM_SERIE" VARCHAR(100 ), 
    "FEC_INST" DATE, 
    "FEC_DESINST" DATE, 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_SNMP_CICLICO" NUMERIC (1,0) DEFAULT 0, 
    "NUM_SEGUNDOS_CICLO" NUMERIC (10,0) DEFAULT 0, 
    "FEC_ULTIMA_EJECUCION" DATE, 
    "BOOL_PERMITE_TIME_OUT" NUMERIC (1,0), 
    "TXT_ALIAS" VARCHAR(200 ), 
    "TXT_AGRUPACION_UMBRALES" VARCHAR(250 ), 
    "NUM_REINTENTOS_SNMP" NUMERIC (10,0) DEFAULT 0, 
    "COD_ULTIMA_ALARMA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_TIPO_CALLE
--------------------------------------------------------

  CREATE TABLE "CC_TIPO_CALLE" 
   (    "COD_TIPO_CALLE" NUMERIC (10,0), 
    "TXT_TIPO_CALLE" VARCHAR(10 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_DEFECTO" NUMERIC (2,0)
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table CC_DIRECCION_CLIENTE
--------------------------------------------------------

  CREATE TABLE "CC_DIRECCION_CLIENTE" 
   (    "COD_DIRECCION" NUMERIC (10,0), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_CHEMA" VARCHAR(1 )
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table RA_DESCRIPCION_ANOMALIAS
--------------------------------------------------------

  CREATE TABLE "RA_DESCRIPCION_ANOMALIAS" 
   (    "COD_ANOMALIA" NUMERIC (10,0), 
    "TXT_ANOMALIA" VARCHAR(400 )
   ) ;

--------------------------------------------------------
--  DDL for Table RA_FESTPROV
--------------------------------------------------------

  CREATE TABLE "RA_FESTPROV" 
   (    "COD_PROVINCIA" NUMERIC (10,0), 
    "COD_PAIS" NUMERIC (10,0), 
    "FEC_DIAFEST" DATE, 
    "DES_FESTIVO" VARCHAR(30 ), 
    "TIP_DIAFEST" VARCHAR(2 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table BI_ANOMPROCESO
--------------------------------------------------------

  CREATE TABLE "BI_ANOMPROCESO" 
   (    "NUM_ORDEN" NUMERIC (10,0), 
    "COD_ANOMALIA" NUMERIC (10,0), 
    "TXT_ANOMALIA" VARCHAR(255 ), 
    "TIP_PROCESO" NUMERIC (2,0), 
    "COD_CLIENTE" NUMERIC (8,0), 
    "COD_ABONADO" NUMERIC (8,0), 
    "COD_CICLFACT" NUMERIC (6,0), 
    "NUM_EJECUCION" NUMERIC (10,0), 
    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "NUM_PRESUPUESTO" NUMERIC (10,0), 
    "FEC_PROCESO" DATE DEFAULT sysdate, 
    "DES_ERROR" VARCHAR(50 ), 
    "COD_OFICINA" VARCHAR(3 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table PR_ALEA
--------------------------------------------------------

  CREATE TABLE "PR_ALEA" 
   (    "COD_CLIENTE" VARCHAR(10 ), 
    "COD_ALEA" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_FRACSEGUNDO
--------------------------------------------------------

  CREATE TABLE "RA_FRACSEGUNDO" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_SEGUNDO" NUMERIC (3,0), 
    "DES_FRACCION" VARCHAR(35 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   

--------------------------------------------------------
--  DDL for Table RA_VIGENCIA
--------------------------------------------------------

  CREATE TABLE "RA_VIGENCIA" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_VIGENCIA" NUMERIC (2,0), 
    "COD_CARRIER" NUMERIC (3,0), 
    "COD_TABLA" NUMERIC (2,0), 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "FEC_VIGENCIA" DATE, 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_NUM_ESPECIALES
--------------------------------------------------------

  CREATE TABLE "RA_NUM_ESPECIALES" 
   (    "COD_NUMERACION" VARCHAR(50 ), 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "TXT_NUM_ESPECIAL" VARCHAR(255 ), 
    "NUM_FRANQUICIA" NUMERIC (10,0), 
    "COD_TARIFA" VARCHAR(100 ), 
    "COD_TIPLLAMADA_NOFRANQUICIA" NUMERIC (2,0), 
    "COD_TARIFA_NOFRANQUICIA" VARCHAR(100 ), 
    "COD_OPERADOR" NUMERIC (10,0), 
    "NUM_DIGITOS_COMP" NUMERIC (3,0)
   ) ;

--------------------------------------------------------
--  DDL for Table BI_IMPUESTO
--------------------------------------------------------

  CREATE TABLE "BI_IMPUESTO" 
   (    "COD_IMPUESTO" NUMERIC (10,0), 
    "TXT_IMPUESTO" VARCHAR(100 ), 
    "COD_ZONAIMPOSITIVA" NUMERIC (10,0), 
    "COD_GRPSERVICIO" NUMERIC (10,0), 
    "COD_CATIMPOSITIVA" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "COD_TIPIMPUESTO" NUMERIC (10,0), 
    "COD_CONCEPTO" NUMERIC (10,0), 
    "NUM_PRCIMPUESTO" NUMERIC (14,4), 
    "NUM_UMBRAL_MIN" NUMERIC (10,0), 
    "NUM_UMBRAL_MAX" NUMERIC (10,0), 
    "COD_EMPESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table REL_NUMEROS
--------------------------------------------------------

  CREATE TABLE "REL_NUMEROS" 
   (    "NUMERO" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table BI_FACTURA_SIMULACION_CONCEPTO
--------------------------------------------------------

  CREATE TABLE "BI_FACTURA_SIMULACION_CONCEPTO" 
   (    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "IND_ORDEN" NUMERIC (6,0), 
    "COD_CONCEPTO" NUMERIC (4,0), 
    "COD_TIPLLAMADA" NUMERIC (2,0) DEFAULT 0, 
    "TIP_CONCEPTO" NUMERIC (2,0), 
    "DES_CONCEPTO" VARCHAR(200 ), 
    "COD_PRODUCTO" NUMERIC (1,0), 
    "COD_ABONADO" NUMERIC (8,0), 
    "NUM_UNIDADES" NUMERIC (4,0), 
    "IND_FACTURABLE" NUMERIC (1,0), 
    "FEC_VALOR" DATE, 
    "FEC_EFECTIVIDAD" DATE, 
    "IMP_CONCEPTO" NUMERIC (15,5), 
    "IMP_FACTURABLE" NUMERIC (15,5), 
    "COD_PROVINCIA" NUMERIC (10,0), 
    "COD_ZONAIMPOSITIVA" NUMERIC (10,0), 
    "COD_GRPSERVICIO" NUMERIC (10,0), 
    "FLAG_DTO" NUMERIC (1,0), 
    "VAL_DTO" NUMERIC (15,5), 
    "TIP_DTO" NUMERIC (1,0), 
    "FLAG_IMPTO" NUMERIC (1,0), 
    "TIP_IMPUESTO" NUMERIC (2,0), 
    "PRC_IMPUESTO" NUMERIC (5,2), 
    "IND_ORDENREL" NUMERIC (6,0), 
    "IND_FACTURA" NUMERIC (1,0), 
    "IND_COBROS" NUMERIC (1,0), 
    "IND_CONTABLE" NUMERIC (1,0), 
    "COD_CONCEPTOREL" NUMERIC (4,0), 
    "OPT_CARGOS" NUMERIC (1,0), 
    "OPT_SERVICIOS" NUMERIC (1,0), 
    "OPT_ABONOS" NUMERIC (1,0), 
    "OPT_TRAFICO" NUMERIC (1,0), 
    "IND_DEBE" NUMERIC (1,0), 
    "TXT_RELACION" VARCHAR(4000 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "COD_CONCEPTO2" NUMERIC (10,0), 
    "TXT_RELACION_2" VARCHAR(4000 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table REL_DETALLESPLANTAS
--------------------------------------------------------

  CREATE TABLE "REL_DETALLESPLANTAS" 
   (    "UNIDADID" NUMERIC (10,0), 
    "PLANTA" NUMERIC (10,0), 
    "UNIDADES" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_DIASFEST
--------------------------------------------------------

  CREATE TABLE "RA_DIASFEST" 
   (    "FEC_DIAFEST" DATE, 
    "DES_DIAFEST" VARCHAR(30 ), 
    "TIP_DIAFEST" VARCHAR(2 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table SP_INCIDENCIAS_ATRIBUTOS_MAST
--------------------------------------------------------

  CREATE TABLE "SP_INCIDENCIAS_ATRIBUTOS_MAST" 
   (    "COD_ATRIBUTO_INCIDENCIA" VARCHAR(10 ), 
    "TXT_DESCRIPCION" VARCHAR(50 ), 
    "IND_TIPO" VARCHAR(1 ), 
    "COD_ITEXT_ACROFORMS" VARCHAR(50 ), 
    "COD_TIPO_INCIDENCIA" NUMERIC (10,0) DEFAULT 0
   ) ;

--------------------------------------------------------
--  DDL for Table RA_REDONDEO
--------------------------------------------------------

  CREATE TABLE "RA_REDONDEO" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_PLANTARIF" VARCHAR(3 ), 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "COD_VIGENCIA" NUMERIC (2,0), 
    "COD_TIPREDONDEO" VARCHAR(5 ), 
    "IMP_ESTABLECIMIENTO" NUMERIC (15,5) DEFAULT 0, 
    "COD_SEGUNDO" NUMERIC (3,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_TIP_IMPORTE" NUMERIC (10,0), 
    "COD_TARIFA" VARCHAR(100 ), 
    "COD_NRN" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table BI_FACTURA
--------------------------------------------------------

  CREATE TABLE "BI_FACTURA" 
   (    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "NUM_FACTURA" VARCHAR(200 ), 
    "TIP_DOCUM" NUMERIC (2,0), 
    "TIP_PROCESO" NUMERIC (1,0), 
    "COD_CENTRO_EMISOR" NUMERIC (10,0), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "FEC_EMISION" DATE, 
    "FEC_VENCIMIENTO" DATE, 
    "COD_PERIODO" NUMERIC (10,0), 
    "FEC_INIDATCOBROS" DATE, 
    "TOT_FACTURA" NUMERIC (15,5), 
    "TOT_NETO" NUMERIC (15,5), 
    "TOT_PAGAR" NUMERIC (15,5), 
    "ACUM_DESCUENTO" NUMERIC (15,5), 
    "ACUM_IVA" NUMERIC (15,5), 
    "NUM_FACTREF" NUMERIC (10,0), 
    "NOM_USUARORA" VARCHAR(30 ), 
    "IND_PACOBROS" NUMERIC (1,0) DEFAULT 0, 
    "IND_PACONTABLE" NUMERIC (1,0) DEFAULT 0, 
    "IND_IMPRESION" NUMERIC (1,0) DEFAULT 0, 
    "FEC_DESDEF" DATE, 
    "FEC_HASTAF" DATE, 
    "TXT_INDFISCAL" VARCHAR(100 ), 
    "TXT_NOMBRE" VARCHAR(100 ), 
    "TXT_APELLIDO" VARCHAR(100 ), 
    "TXT_LAST_APELLIDO" VARCHAR(100 ), 
    "TXT_CALLE" VARCHAR(200 ), 
    "COD_LOCALIDAD" NUMERIC (10,0), 
    "TXT_LOCALIDAD" VARCHAR(100 ), 
    "COD_PROVINCIA" NUMERIC (10,0), 
    "TXT_PROVINCIA" VARCHAR(100 ), 
    "COD_PAIS" NUMERIC (10,0), 
    "TXT_PAIS" VARCHAR(100 ), 
    "COD_POSTAL" VARCHAR(100 ), 
    "IND_FORMAPAGO" NUMERIC (2,0), 
    "TXT_NUMFORMATOPAGO" VARCHAR(400 ), 
    "TXT_OBS_FACTURA" VARCHAR(255 ), 
    "COD_GRPIMPRESION" NUMERIC (10,0), 
    "COD_CDESCUENTO" NUMERIC (10,0), 
    "COD_CATIMPOSITIVA" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_TITULAR_PAGO" NUMERIC (2,0), 
    "TXT_FICHERO_CONTA" VARCHAR(300 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_LOG
--------------------------------------------------------

  CREATE TABLE "CC_LOG" 
   (    "FEC_OPERACION" DATE, 
    "TXT_USUARIO" VARCHAR(50 ), 
    "TXT_OPERACION" VARCHAR(2000 ), 
    "COD_CLIENTE" VARCHAR(10 ), 
    "COD_ABONADO" VARCHAR(10 ), 
    "TXT_DETALLE" VARCHAR(4000 )
   ) ;

--------------------------------------------------------
--  DDL for Table BI_CLIENTES
--------------------------------------------------------

  CREATE TABLE "BI_CLIENTES" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_CLIENTE_P" NUMERIC (10,0), 
    "COD_PERIODO" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "IND_ALTA" NUMERIC (2,0), 
    "IND_ACTUACION" NUMERIC (2,0), 
    "IND_IMPRESION" NUMERIC (2,0), 
    "IND_FACTURABLE" NUMERIC (2,0), 
    "COD_CATIMPOSITIVA" NUMERIC (10,0), 
    "COD_CDESCUENTO" NUMERIC (10,0), 
    "NUM_DIASVENC" NUMERIC (10,0), 
    "TXT_NOMBRE" VARCHAR(100 ), 
    "TXT_APELLIDO" VARCHAR(100 ), 
    "TXT_LAST_APELLIDO" VARCHAR(100 ), 
    "TXT_CALLE" VARCHAR(200 ), 
    "COD_LOCALIDAD" NUMERIC (10,0), 
    "COD_PROVINCIA" NUMERIC (10,0), 
    "COD_PAIS" NUMERIC (10,0), 
    "IND_FORMAPAGO" NUMERIC (2,0), 
    "TXT_NUMFORMATOPAGO" VARCHAR(400 ), 
    "TXT_INDFISCAL" VARCHAR(100 ), 
    "COD_CATCLIENTE" NUMERIC (10,0), 
    "COD_GRPIMPRESION" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_CICLO" NUMERIC (10,0), 
    "COD_POSTAL" VARCHAR(100 ), 
    "COD_TIPCLIENTE" NUMERIC (10,0) DEFAULT 0, 
    "IND_FACTURADO" NUMERIC (10,0) DEFAULT 0, 
    "NUM_CICLOS_APLICAR_SERVICIO" NUMERIC (10,0), 
    "NUM_CONTADOR_ORIG" NUMERIC (10,0) DEFAULT 1, 
    "NUM_CONTADOR_DESC" NUMERIC (10,0) DEFAULT 1, 
    "IND_ORDEN_FACT" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CO_MOTIVOS_DEV
--------------------------------------------------------

  CREATE TABLE "CO_MOTIVOS_DEV" 
   (    "COD_MOTIVO_DEV" NUMERIC (10,0), 
    "COD_SEPA" VARCHAR(20 ), 
    "TXT_DESCRIPCION" VARCHAR(500 )
   ) ;

--------------------------------------------------------
--  DDL for Table REL_ZONAS
--------------------------------------------------------

  CREATE TABLE "REL_ZONAS" 
   (    "ZONAID" NUMERIC (10,0), 
    "ID_LOCALIDAD" NUMERIC (10,0), 
    "ID_ORIENTACION" NUMERIC (10,0), 
    "ID_DIVISION" NUMERIC (10,0), 
    "CODIGO_ZONA" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table CC_ABONADOS_DESC_TARIF
--------------------------------------------------------

  CREATE TABLE "CC_ABONADOS_DESC_TARIF" 
   (    "COD_ABONADO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "COD_DESCULLAM" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table CO_TIPOS_MOROSIDAD
--------------------------------------------------------

  CREATE TABLE "CO_TIPOS_MOROSIDAD" 
   (    "COD_TIPO" NUMERIC (10,0), 
    "TXT_NOMBRE" VARCHAR(100 ), 
    "LIM_DESDE" NUMERIC (10,0), 
    "LIM_HASTA" NUMERIC (10,0), 
    "IND_FECHA" NUMERIC (2,0), 
    "NUM_PRIORIDAD" NUMERIC (10,0), 
    "TXT_ACCIONES" VARCHAR(200 ), 
    "TXT_INFORME" VARCHAR(100 )
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_CARRIER
--------------------------------------------------------

  CREATE TABLE "RA_CARRIER" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_CARRIER" NUMERIC (3,0), 
    "DES_CARRIER" VARCHAR(80 ), 
    "DIR_EMAIL" VARCHAR(100 ), 
    "TIP_TARIFICACION" VARCHAR(1 ), 
    "IND_GIBRALTAR" NUMERIC (1,0) DEFAULT 0, 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table QE_OPERACIONES
--------------------------------------------------------

  CREATE TABLE "QE_OPERACIONES" 
   (    "COD_CODIGO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "COD_SECUNDARIO" NUMERIC (10,0) DEFAULT -1, 
    "COD_TABLA" NUMERIC (10,0), 
    "FEC_OPERACION" DATE DEFAULT SYSDATE, 
    "TXT_MENSAJE" VARCHAR(255 ), 
    "COD_OPERACION" NUMERIC (10,0) DEFAULT NULL, 
    "COD_PROVISION" NUMERIC (10,0) DEFAULT 0
   ) ;

   

--------------------------------------------------------
--  DDL for Table RA_TIPLLAMADA
--------------------------------------------------------

  CREATE TABLE "RA_TIPLLAMADA" 
   (    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "DES_TIPLLAMADA" VARCHAR(35 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table SP_ASIGNACIONES_COSTES
--------------------------------------------------------

  CREATE TABLE "SP_ASIGNACIONES_COSTES" 
   (    "COD_ASIGNACION" NUMERIC (10,0), 
    "FEC_COSTE" DATE DEFAULT SYSDATE, 
    "COD_TIPOCOSTE" NUMERIC (10,0), 
    "TXT_COSTE" VARCHAR(255 )
   ) ;

--------------------------------------------------------
--  DDL for Table MK_PAQUETES
--------------------------------------------------------

  CREATE TABLE "MK_PAQUETES" 
   (    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "COD_PAQUETE" NUMERIC (10,0), 
    "TXT_PAQUETE" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_PRODUCTO" NUMERIC (10,0), 
    "IND_MOSTRAR" NUMERIC (2,0) DEFAULT 1
   ) ;

   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_ABONADO_CONSUMO_MINIMO
--------------------------------------------------------

  CREATE TABLE "CC_ABONADO_CONSUMO_MINIMO" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "IMP_MINIMO" NUMERIC (14,4)
   ) ;

   

--------------------------------------------------------
--  DDL for Table CO_BANCOENV
--------------------------------------------------------

  CREATE TABLE "CO_BANCOENV" 
   (    "COD_BANCOENV" NUMERIC (4,0), 
    "COD_SUCURSENV" NUMERIC (4,0), 
    "COD_BANCO" NUMERIC (4,0), 
    "COD_SUCURSAL" NUMERIC (4,0), 
    "NUM_DIG_CONTROL" NUMERIC (2,0), 
    "NUM_CTACORR" VARCHAR(10 ), 
    "IND_FISCAL_ORDENANTE" VARCHAR(10 ), 
    "IND_SUFIJO_ENVIO" VARCHAR(3 ), 
    "TXT_PRESENTADOR" VARCHAR(40 ), 
    "TXT_MENSAJE_DEFECTO" VARCHAR(40 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table REL_LETRAS
--------------------------------------------------------

  CREATE TABLE "REL_LETRAS" 
   (    "LETRA" VARCHAR(10 )
   ) ;

--------------------------------------------------------
--  DDL for Table RA_FRANCONSUMO
--------------------------------------------------------

  CREATE TABLE "RA_FRANCONSUMO" 
   (    "COD_PLANTARIF" VARCHAR(3 ), 
    "COD_FRANCONS" VARCHAR(3 ), 
    "DES_FRANCONS" VARCHAR(35 ), 
    "MIN_DESDE" NUMERIC (6,0), 
    "MIN_HASTA" NUMERIC (6,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_TARIFA" VARCHAR(100 ) DEFAULT '-1'
   ) ;

   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table BI_ABONADOS
--------------------------------------------------------

  CREATE TABLE "BI_ABONADOS" 
   (    "COD_ABONADO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "TXT_TERMINAL" VARCHAR(100 ), 
    "COD_PATRONTASABLE" VARCHAR(10 ), 
    "COD_PAQUETESERVICIO" NUMERIC (10,0), 
    "COD_AGRUPACIONDESCUENTOS" NUMERIC (10,0), 
    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_ACTUACION" NUMERIC (2,0), 
    "COD_PATRONTASABLE_DESCUENTO" NUMERIC (10,0), 
    "COD_CICLO" NUMERIC (10,0) DEFAULT NULL, 
    "COD_PERIODO_FACTURADO" NUMERIC (10,0), 
    "COD_PREPAGO" NUMERIC (1,0) DEFAULT 0, 
    "NUM_MINUTOSLIBRES" NUMERIC (10,0) DEFAULT NULL, 
    "COD_CTAFACTURABLE" NUMERIC (10,0) DEFAULT 1
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_NUMTEST
--------------------------------------------------------

  CREATE TABLE "RA_NUMTEST" 
   (    "NUM_TEST" VARCHAR(18 ), 
    "DES_NUMTEST" VARCHAR(35 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table GE_TECNOLOGIA
--------------------------------------------------------

  CREATE TABLE "GE_TECNOLOGIA" 
   (    "COD_TECNOLOGIA" NUMERIC (10,0), 
    "DES_TECNOLOGIA" VARCHAR(200 )
   ) ;

--------------------------------------------------------
--  DDL for Table SP_PDA
--------------------------------------------------------

  CREATE TABLE "SP_PDA" 
   (    "COD_MATERIAL" NUMERIC (10,0), 
    "TXT_DESCRIPCION" VARCHAR(255 ), 
    "IMP_PRECIO" NUMERIC (15,5) DEFAULT 0, 
    "COD_PDA" NUMERIC (1,0) DEFAULT 1
   ) ;

--------------------------------------------------------
--  DDL for Table RA_CLASTARIOPER
--------------------------------------------------------

  CREATE TABLE "RA_CLASTARIOPER" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_TARIFA" VARCHAR(100 ), 
    "DES_TARIFA" VARCHAR(100 ), 
    "TIP_TARIFA" NUMERIC (1,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table BI_PERIODOS
--------------------------------------------------------

  CREATE TABLE "BI_PERIODOS" 
   (    "COD_PERIODO" NUMERIC (10,0), 
    "COD_CICLO" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "IND_FACTURADO" NUMERIC (2,0), 
    "FEC_GENERACION" DATE, 
    "COD_EMPRESA" NUMERIC (10,0), 
    "FEC_VENCIMIENTO" DATE, 
    "IND_MOSTRAR" NUMERIC (2,0) DEFAULT 0, 
    "FEC_DESDE_FACT" DATE, 
    "FEC_HASTA_FACT" DATE, 
    "FEC_DESDE_MOVIL" DATE, 
    "FEC_HASTA_MOVIL" DATE
   ) ;

   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_ABONADO_OBS
--------------------------------------------------------

  CREATE TABLE "CC_ABONADO_OBS" 
   (    "COD_ABONADO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "TXT_OPERACION" VARCHAR(100 ), 
    "COD_MOTIVO" NUMERIC (10,0), 
    "TXT_OBSERVACION" VARCHAR(500 ), 
    "FEC_OPERACION" DATE
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_CLIENTES_OLD
--------------------------------------------------------

  CREATE TABLE "CC_CLIENTES_OLD" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "COD_CLIENTE_P" NUMERIC (10,0), 
    "FEC_ALTA" DATE, 
    "FEC_BAJA" DATE, 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "IND_ALTA" NUMERIC (2,0), 
    "IND_ACTUACION" NUMERIC (2,0), 
    "IND_IMPRESION" NUMERIC (2,0) DEFAULT 0, 
    "IND_FACTURABLE" NUMERIC (2,0) DEFAULT 1, 
    "COD_CATIMPOSITIVA" NUMERIC (10,0), 
    "COD_CDESCUENTO" NUMERIC (10,0), 
    "NUM_DIASVENC" NUMERIC (10,0), 
    "TXT_NOMBRE" VARCHAR(100 ), 
    "TXT_APELLIDO" VARCHAR(100 ), 
    "TXT_LAST_APELLIDO" VARCHAR(100 ), 
    "IND_FORMAPAGO" NUMERIC (2,0), 
    "TXT_NUMFORMATOPAGO" VARCHAR(400 ), 
    "COD_TIPINDFISCAL" NUMERIC (3,0), 
    "TXT_INDFISCAL" VARCHAR(100 ), 
    "COD_CATCLIENTE" NUMERIC (10,0), 
    "COD_GRPIMPRESION" NUMERIC (10,0), 
    "COD_CICLO" NUMERIC (10,0), 
    "COD_TIPCLIENTE" NUMERIC (10,0) DEFAULT 0, 
    "TXT_NUMTELF1" VARCHAR(30 ), 
    "TXT_NUMTELF2" VARCHAR(30 ), 
    "TXT_NUMFAX" VARCHAR(30 ), 
    "TXT_EMAIL" VARCHAR(100 ), 
    "TXT_OBSERVACIONES" VARCHAR(200 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "TXT_TITULAR" VARCHAR(40 ), 
    "TXT_OBS_FACTURA" VARCHAR(200 ), 
    "TXT_USUARIO_WEB" VARCHAR(100 ), 
    "TXT_PASSWORD_WEB" VARCHAR(100 ), 
    "COD_CICLO2" NUMERIC (10,0), 
    "COD_CICLO3" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table MK_REG_CUADRANTE_DESCUENTO
--------------------------------------------------------

  CREATE TABLE "MK_REG_CUADRANTE_DESCUENTO" 
   (    "COD_CUADRANTE" NUMERIC (10,0), 
    "COD_LINEA" NUMERIC (10,0), 
    "IND_TIPO_DESCUENTO" VARCHAR(1 ) DEFAULT 'M', 
    "NUM_DESDE" NUMERIC (14,4), 
    "NUM_HASTA" NUMERIC (14,4), 
    "IMP_DESCUENTO" NUMERIC (14,4), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_ANOMALIA
--------------------------------------------------------

  CREATE TABLE "RA_ANOMALIA" 
   (    "COD_CARRIER" NUMERIC (3,0), 
    "NUM_BLOQUE" VARCHAR(9 ), 
    "FEC_INITASA" DATE, 
    "COD_ANOMALIA" NUMERIC (3,0), 
    "NUM_INTENTOSTAR" NUMERIC (2,0), 
    "IND_MODOANOMALIA" NUMERIC (1,0), 
    "HOR_INICIO" VARCHAR(6 ), 
    "TIE_DURACION" VARCHAR(6 ) DEFAULT 000000, 
    "IND_NUMEROS" NUMERIC (1,0), 
    "NUM_MOVIL1" VARCHAR(18 ), 
    "NUM_MOVIL2" VARCHAR(18 ), 
    "NUM_CALLTYPE" NUMERIC (2,0) DEFAULT 0, 
    "TXT_NRN" VARCHAR(3 ), 
    "COD_TARIFA" VARCHAR(100 ), 
    "TXT_ORIGEN" VARCHAR(100 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table SP_ASIGNACIONES_USUARIOS
--------------------------------------------------------

  CREATE TABLE "SP_ASIGNACIONES_USUARIOS" 
   (    "COD_ASIGNACION" NUMERIC (10,0), 
    "USUARIO" VARCHAR(255 )
   ) ;

--------------------------------------------------------
--  DDL for Table BI_ZONAIMPOSITIVA
--------------------------------------------------------

  CREATE TABLE "BI_ZONAIMPOSITIVA" 
   (    "COD_ZONAIMPOSITIVA" NUMERIC (10,0), 
    "TXT_ZONAIMPOSITIVA" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table REL_NODOS
--------------------------------------------------------

  CREATE TABLE "REL_NODOS" 
   (    "ID_NODO" NUMERIC (10,0), 
    "FECHA_ACTIVACION" DATE, 
    "ID_LOCALIDAD" NUMERIC (10,0), 
    "FASE" VARCHAR(10 ), 
    "NODO" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table BI_ABONADOSERVICIO
--------------------------------------------------------

  CREATE TABLE "BI_ABONADOSERVICIO" 
   (    "COD_ABONADO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "COD_SERVICIO" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "NUM_CONTADOR_DESC" NUMERIC (10,0), 
    "NUM_CONTADOR_ORIG" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IMP_SERVICIO" NUMERIC (14,4), 
    "NUM_CICLOS_APLICAR_SERVICIO" NUMERIC (10,0), 
    "IND_PRORRATEO" NUMERIC (1,0) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table PR_PROVISION
--------------------------------------------------------

  CREATE TABLE "PR_PROVISION" 
   (    "COD_PROVISION" NUMERIC (10,0), 
    "BOOL_PROVISION" NUMERIC (1,0) DEFAULT 0, 
    "IND_ACCION" NUMERIC (2,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "FEC_PROVISION" DATE DEFAULT SYSDATE, 
    "TXT_ESTADO_PROVISION" VARCHAR(500 ), 
    "COD_SERVICIO" NUMERIC (10,0) DEFAULT -1, 
    "TXT_PARAMETROS" VARCHAR(100 )
   ) ;

--------------------------------------------------------
--  DDL for Table CC_IV_ARTICULOS
--------------------------------------------------------

  CREATE TABLE "CC_IV_ARTICULOS" 
   (    "COD_ARTICULO" NUMERIC (10,0), 
    "TXT_ARTICULO" VARCHAR(255 ), 
    "COD_GRUPO" NUMERIC (10,0), 
    "FEC_ACTUALIZACION" DATE DEFAULT SYSDATE, 
    "IMP_LISTA" NUMERIC (15,5) DEFAULT 0, 
    "IMP_VENTA" NUMERIC (15,5) DEFAULT 0, 
    "IMP_COSTE" NUMERIC (15,5) DEFAULT 0, 
    "NUM_MARGEN" NUMERIC (15,5), 
    "TXT_MARCA" VARCHAR(255 ), 
    "TXT_MODELO" VARCHAR(255 ), 
    "NUM_UMBRAL_MIN" NUMERIC (10,0) DEFAULT 0, 
    "NUM_UMBRAL_MAX" NUMERIC (10,0) DEFAULT 0, 
    "NUM_ATRIBUTOS" NUMERIC (10,0) DEFAULT 0, 
    "COD_CONCEPTO" NUMERIC (10,0) DEFAULT 0, 
    "NUM_UNIDADES" NUMERIC (10,0), 
    "COD_ALMACEN" NUMERIC (10,0), 
    "COD_PROVEEDOR" NUMERIC (10,0), 
    "TXT_VERSION_SNMP" NUMERIC (2,0), 
    "IND_SNMP" NUMERIC (1,0) DEFAULT 0, 
    "TXT_COMUNIDAD" VARCHAR(100 ), 
    "TXT_JS_VALIDA" VARCHAR(100 )
   ) ;

--------------------------------------------------------
--  DDL for Table SP_ESTADOS
--------------------------------------------------------

  CREATE TABLE "SP_ESTADOS" 
   (    "COD_ESTADO" NUMERIC (10,0), 
    "TXT_DESCRIPCION" VARCHAR(255 ), 
    "IND_DEFECTO" NUMERIC (2,0)
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_TIPO_IDENTIFICADOR
--------------------------------------------------------

  CREATE TABLE "CC_TIPO_IDENTIFICADOR" 
   (    "COD_TIPO_IDENT" NUMERIC (10,0), 
    "TXT_TIPO_IDENT" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table CO_OPERACIONES_CAJA
--------------------------------------------------------

  CREATE TABLE "CO_OPERACIONES_CAJA" 
   (    "COD_OPERACION_CAJA" NUMERIC (15,0), 
    "COD_CABECERA_CAJA" NUMERIC (15,0), 
    "COD_CONCEPTO" NUMERIC (10,0), 
    "TXT_USUARIO" VARCHAR(50 ), 
    "IND_OPERACION" NUMERIC (1,0), 
    "TXT_DESCRIPCION" VARCHAR(500 ), 
    "FEC_OPERACION" DATE, 
    "IMP_OPERACION" NUMERIC (15,5), 
    "COD_INTRO_CARTERA" NUMERIC (15,0)
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_CTLTARIF
--------------------------------------------------------

  CREATE TABLE "RA_CTLTARIF" 
   (    "NUM_BLOQUE" VARCHAR(9 ), 
    "NUM_TICKETS" NUMERIC (9,0) DEFAULT 0, 
    "NUM_LLAMSAL" NUMERIC (9,0) DEFAULT 0, 
    "NUM_DURNULA" NUMERIC (9,0) DEFAULT 0, 
    "NUM_ANOMALIAS" NUMERIC (9,0) DEFAULT 0, 
    "NUM_CONGELADAS" NUMERIC (9,0) DEFAULT 0, 
    "NUM_INTERNACIONALES" NUMERIC (9,0) DEFAULT 0, 
    "NUM_TEST" NUMERIC (9,0) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CO_FORMAPAGO
--------------------------------------------------------

  CREATE TABLE "CO_FORMAPAGO" 
   (    "COD_FORMAPAGO" NUMERIC (10,0), 
    "TXT_FORMAPAGO" VARCHAR(255 ), 
    "COD_N19" NUMERIC (1,0), 
    "COD_CCC_COBRO" VARCHAR(40 ), 
    "IND_FISCAL" VARCHAR(20 ), 
    "IND_SUFIJO_ENVIO" VARCHAR(3 ), 
    "TXT_PRESENTADOR" VARCHAR(40 ), 
    "TXT_DESCRIPCION_DEFECTO" VARCHAR(40 ), 
    "COD_OFICINA_N19" NUMERIC (4,0) DEFAULT 0, 
    "COD_BANCO_N19" NUMERIC (4,0) DEFAULT 0, 
    "IND_PAGO_COBRADO" NUMERIC (1,0) DEFAULT 1
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CO_CANCELADO
--------------------------------------------------------

  CREATE TABLE "CO_CANCELADO" 
   (    "COD_INTRO_CARTERA" NUMERIC (15,0), 
    "NUM_EJECUCION" NUMERIC (15,0), 
    "COD_CLIENTE" NUMERIC (8,0), 
    "COD_ABONADO" NUMERIC (8,0), 
    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "TIP_DOCUM" NUMERIC (2,0), 
    "COD_CENTREMI" NUMERIC (4,0), 
    "COD_CONCEPTO" NUMERIC (4,0), 
    "IMP_DEBE" NUMERIC (14,4), 
    "IMP_HABER" NUMERIC (14,4), 
    "IMP_SALDO" NUMERIC (14,4), 
    "FEC_EFECTIVIDAD" DATE, 
    "FEC_ANTIGUEDAD" DATE, 
    "FEC_VENCIMIENTO" DATE, 
    "NUM_FACTURA" VARCHAR(200 ), 
    "FEC_PAGO" DATE, 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_DIASEMANA
--------------------------------------------------------

  CREATE TABLE "RA_DIASEMANA" 
   (    "COD_TIPDIA" VARCHAR(2 ), 
    "DES_DIASEMANA" VARCHAR(10 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table CC_ABONADO_SERVICIO
--------------------------------------------------------

  CREATE TABLE "CC_ABONADO_SERVICIO" 
   (    "COD_SEC" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "COD_SERVICIO" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "IMP_PRECIO" NUMERIC (14,4), 
    "NUM_CICLOS_FACT" NUMERIC (10,0) DEFAULT 1, 
    "NUM_CICLOS_APLICAR" NUMERIC (10,0), 
    "IND_FACTURABLE" NUMERIC (1,0) DEFAULT 1, 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_PRORRATEO" NUMERIC (1,0) DEFAULT 0, 
    "COD_ARTICULOS" VARCHAR(500 ), 
    "TXT_CONCEPTO" VARCHAR(100 ), 
    "NUM_CONTADOR_DESC" NUMERIC (10,0), 
    "NUM_CONTADOR_ORIG" NUMERIC (10,0), 
    "NUM_CICLOS_APLICAR_SERVICIO" NUMERIC (10,0), 
    "FEC_BAJA" DATE
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table REL_URBANIZACIONES
--------------------------------------------------------

  CREATE TABLE "REL_URBANIZACIONES" 
   (    "URBANIZACIONID" NUMERIC (10,0), 
    "LETRA" VARCHAR(10 ), 
    "NUMERO" NUMERIC (10,0), 
    "NOMBREURBANIZACION" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table BI_FACTURA_ABONADOS
--------------------------------------------------------

  CREATE TABLE "BI_FACTURA_ABONADOS" 
   (    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "TXT_TERMINAL" VARCHAR(100 ), 
    "COD_PATRONTASABLE" NUMERIC (10,0), 
    "COD_PAQUETESERVICIO" NUMERIC (10,0), 
    "COD_AGRUPACIONDESCUENTOS" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_ARTICULOS_UNIDADES
--------------------------------------------------------

  CREATE TABLE "CC_ARTICULOS_UNIDADES" 
   (    "COD_ARTICULO" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "TXT_MAC" VARCHAR(100 ), 
    "TXT_SERIAL" VARCHAR(100 )
   ) ;

--------------------------------------------------------
--  DDL for Table CO_MONEDAS
--------------------------------------------------------

  CREATE TABLE "CO_MONEDAS" 
   (    "COD_MONEDA" NUMERIC (10,0), 
    "TXT_DESCRIPCION" VARCHAR(50 ), 
    "IMP_MONEDA" NUMERIC (15,5)
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table MK_PAQUETE_SERVICIO
--------------------------------------------------------

  CREATE TABLE "MK_PAQUETE_SERVICIO" 
   (    "IMP_PRECIO" NUMERIC (14,4), 
    "IND_OPCIONAL" NUMERIC (1,0) DEFAULT 0, 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "COD_SERVICIO" NUMERIC (10,0), 
    "COD_PAQUETE" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "NUM_CICLOS_FACT" NUMERIC (10,0) DEFAULT 1, 
    "NUM_CICLOS_APLICAR" NUMERIC (10,0), 
    "IND_FACTURABLE" NUMERIC (1,0) DEFAULT 1
   ) ;

   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_PREPAGO
--------------------------------------------------------

  CREATE TABLE "RA_PREPAGO" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "IMP_BOLSA" NUMERIC (15,5)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table BI_FACTURA_SIMULACION_ABONADO
--------------------------------------------------------

  CREATE TABLE "BI_FACTURA_SIMULACION_ABONADO" 
   (    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "TXT_TERMINAL" VARCHAR(100 ), 
    "COD_PATRONTASABLE" NUMERIC (10,0), 
    "COD_PAQUETESERVICIO" NUMERIC (10,0), 
    "COD_AGRUPACIONDESCUENTOS" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_IV_ORDEN_LISTA
--------------------------------------------------------

  CREATE TABLE "CC_IV_ORDEN_LISTA" 
   (    "COD_ORDEN" NUMERIC (10,0), 
    "COD_SEQ" NUMERIC (10,0), 
    "COD_ARTICULO" NUMERIC (10,0), 
    "NUM_UNIDADES" NUMERIC (10,0), 
    "IND_ESTADO" NUMERIC (10,0), 
    "FEC_FIN" DATE, 
    "IND_FACTURADO" NUMERIC (1,0) DEFAULT 0
   ) ;

--------------------------------------------------------
--  DDL for Table GE_EMPRESAS
--------------------------------------------------------

  CREATE TABLE "GE_EMPRESAS" 
   (    "TXT_EMRESA" VARCHAR(100 ), 
    "TXT_USUARIO" VARCHAR(100 )
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table MK_AGRUPACIONES
--------------------------------------------------------

  CREATE TABLE "MK_AGRUPACIONES" 
   (    "COD_AGRUPACION" NUMERIC (10,0), 
    "TXT_AGRUPACION" VARCHAR(100 ), 
    "IND_TIPO_REF" VARCHAR(1 ) DEFAULT 'S', 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table RA_ESTADISTICA
--------------------------------------------------------

  CREATE TABLE "RA_ESTADISTICA" 
   (    "FEC_LLAMADAS" DATE, 
    "NUM_TICKETS" NUMERIC (9,0), 
    "NUM_LLAMSAL" NUMERIC (9,0) DEFAULT 0, 
    "NUM_ANOMALIAS" NUMERIC (9,0) DEFAULT 0, 
    "NUM_CONGELADAS" NUMERIC (9,0) DEFAULT 0, 
    "NUM_INTERNACIONALES" NUMERIC (9,0) DEFAULT 0, 
    "NUM_NOTASABLES" NUMERIC (9,0) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table BI_ABONOS
--------------------------------------------------------

  CREATE TABLE "BI_ABONOS" 
   (    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "NUM_FACTINTERNO_REL" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "IMP_ABONO" NUMERIC (15,5), 
    "COD_PERIODO" NUMERIC (10,0) DEFAULT NULL, 
    "COD_CLIENTE" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table GE_TIPO_IMPRESION
--------------------------------------------------------

  CREATE TABLE "GE_TIPO_IMPRESION" 
   (    "COD_TIPO_IMPRESION" NUMERIC (10,0), 
    "DES_TIPO_IMPRESION" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_ENTREGA" NUMERIC (2,0), 
    "TXT_FICHERO" VARCHAR(255 )
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table SP_PDA_RETORNO
--------------------------------------------------------

  CREATE TABLE "SP_PDA_RETORNO" 
   (    "COD_TECNICO" NUMERIC (10,0), 
    "COD_INCIDENCIA" NUMERIC (10,0), 
    "TXT_DESCRIPCION" VARCHAR(255 ), 
    "NUM_UNIDADES" NUMERIC (10,0), 
    "IMP_PRECIO" NUMERIC (15,5), 
    "FECHA" DATE, 
    "FEC_CONTROL" DATE DEFAULT SYSDATE, 
    "COD_COSTE" NUMERIC (10,0), 
    "COD_ARTICULO" NUMERIC (10,0), 
    "COD_SEQ" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_NULCARACTER
--------------------------------------------------------

  CREATE TABLE "RA_NULCARACTER" 
   (    "COD_ASCII" NUMERIC (3,0), 
    "DES_ASCII" VARCHAR(30 )
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table RA_DATOSGENER
--------------------------------------------------------

  CREATE TABLE "RA_DATOSGENER" 
   (    "NUM_BLOQUE" VARCHAR(9 ), 
    "COD_FRANJAGRATUITA" VARCHAR(3 ), 
    "IND_SEPARADOR" VARCHAR(1 ), 
    "COD_CARRIERGEN" NUMERIC (3,0), 
    "COD_PATRONGEN" VARCHAR(3 ), 
    "COD_PROVINCIAG" VARCHAR(3 ), 
    "COD_PAISG" VARCHAR(3 ), 
    "DES_PATHCONV" VARCHAR(60 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_TARIF_PORCENT" NUMERIC (1,0) DEFAULT 1, 
    "NUM_SEGUNDOS_LIBRES" NUMERIC (10,0) DEFAULT 0, 
    "COD_TARIF_PORCENT" NUMERIC (1,0) DEFAULT 1
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table BI_NUMFACTURA
--------------------------------------------------------

  CREATE TABLE "BI_NUMFACTURA" 
   (    "TIP_PROCESO" NUMERIC (2,0), 
    "ANYO" VARCHAR(4 ), 
    "NUM_FACTURA" NUMERIC (10,0), 
    "COD_LOCALIDAD" NUMERIC (10,0), 
    "MES" VARCHAR(2 )
   ) ;

--------------------------------------------------------
--  DDL for Table GE_QUERY
--------------------------------------------------------

  CREATE TABLE "GE_QUERY" 
   (    "COD_QUERY" NUMERIC (10,0), 
    "TXT_NOMBRE" VARCHAR(200 ), 
    "TXT_DESCRIPCION" VARCHAR(500 ), 
    "TXT_QUERY" VARCHAR(2000 ), 
    "TXT_FIELD" VARCHAR(1000 ), 
    "COD_ORDEN" NUMERIC (10,0), 
    "COD_CLASE" NUMERIC (1,0), 
    "COD_TIPO" NUMERIC (10,0), 
    "COD_PROCESO" NUMERIC (10,0) DEFAULT 1, 
    "TXT_PARAM" VARCHAR(1000 )
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_MK_DESTINOS_DESCUENTO
--------------------------------------------------------

  CREATE TABLE "RA_MK_DESTINOS_DESCUENTO" 
   (    "COD_ABONADO" NUMERIC (10,0), 
    "NUM_DESTINO" VARCHAR(18 ), 
    "IMP_PORCENTAJE" NUMERIC (10,2), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE
   ) ;

--------------------------------------------------------
--  DDL for Table BI_ANOMALIA_CLIENTE
--------------------------------------------------------

  CREATE TABLE "BI_ANOMALIA_CLIENTE" 
   (    "COD_PERIODO" NUMERIC (10,0), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "TXT_DESCRIPCION_ERROR" VARCHAR(200 )
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_CLIENTE_ATRIBUTO
--------------------------------------------------------

  CREATE TABLE "CC_CLIENTE_ATRIBUTO" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_ATRIBUTO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "TXT_VALOR" VARCHAR(100 ), 
    "FEC_VALOR" DATE DEFAULT SYSDATE, 
    "NOM_USUARORA" VARCHAR(30 ) DEFAULT USER, 
    "FEC_SISTEMA" DATE DEFAULT SYSDATE
   ) ;

--------------------------------------------------------
--  DDL for Table RE_INFORMES
--------------------------------------------------------

  CREATE TABLE "RE_INFORMES" 
   (    "TXT_FICHERO" VARCHAR(255 ), 
    "TXT_DESCRIPCION" VARCHAR(255 ), 
    "CLB_FICHERO" CLOB, 
    "IND_DESCATALOGADO" NUMERIC (1,0) DEFAULT 0, 
    "COD_TIPO" NUMERIC (10,0) DEFAULT 0, 
    "COD_PERMISO" NUMERIC (10,0), 
    "TXT_PERMISO" VARCHAR(50 )
   ) ;

   
   
   
   
   

--------------------------------------------------------
--  DDL for Table MK_PENALIZACIONES
--------------------------------------------------------

  CREATE TABLE "MK_PENALIZACIONES" 
   (    "COD_PENALIZACION" NUMERIC (10,0), 
    "TXT_PENALIZACION" VARCHAR(100 ), 
    "COD_SERVICIO" NUMERIC (10,0), 
    "COD_CONCEPTO" NUMERIC (10,0), 
    "COD_OPERACION" NUMERIC (10,0), 
    "IND_TIPO_PENALIZACION" VARCHAR(1 ) DEFAULT 'M', 
    "IMP_PENALIZACION" NUMERIC (14,4), 
    "NUM_DIAS" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "IND_SERVICIO" NUMERIC (1,0) DEFAULT 1, 
    "TXT_OBSERVACIONES" VARCHAR(200 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_PRORRATEABLE" NUMERIC (1,0) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_DESFRANHORASOC
--------------------------------------------------------

  CREATE TABLE "RA_DESFRANHORASOC" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_FRANHORASOC" NUMERIC (10,0), 
    "DES_FRANHORASOC" VARCHAR(35 )
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table SP_GPON
--------------------------------------------------------

  CREATE TABLE "SP_GPON" 
   (    "COD_ELEMENTO" NUMERIC (10,0), 
    "COD_TIP_ELEMENTO" NUMERIC (10,0), 
    "NUM_PUERTOS" NUMERIC (10,0), 
    "TXT_DESCRIPCION" VARCHAR(200 )
   ) ;

--------------------------------------------------------
--  DDL for Table RA_MK_TIP_VALOR
--------------------------------------------------------

  CREATE TABLE "RA_MK_TIP_VALOR" 
   (    "COD_TIP_VALOR" NUMERIC (10,0), 
    "TXT_VALUE" VARCHAR(200 ), 
    "TXT_DESCRIPTION" VARCHAR(500 ), 
    "IND_BOLSA" NUMERIC (1,0) DEFAULT 0
   ) ;

--------------------------------------------------------
--  DDL for Table CC_DIRECCION
--------------------------------------------------------

  CREATE TABLE "CC_DIRECCION" 
   (    "COD_DIRECCION" NUMERIC (10,0), 
    "COD_TIPO_DIRECCION" NUMERIC (10,0) DEFAULT 0, 
    "COD_TIPO_CALLE" NUMERIC (10,0), 
    "TXT_CALLE" VARCHAR(200 ), 
    "COD_LOCALIDAD" NUMERIC (10,0), 
    "COD_PROVINCIA" NUMERIC (10,0), 
    "COD_PAIS" NUMERIC (10,0), 
    "COD_POSTAL" VARCHAR(100 ), 
    "TXT_OBSERVACIONES" VARCHAR(200 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_UNIDAD" NUMERIC (10,0), 
    "COD_NODO" NUMERIC (10,0), 
    "TXT_ESCALERA" VARCHAR(10 ), 
    "TXT_PLANTA" VARCHAR(10 ), 
    "TXT_PUERTA" VARCHAR(10 ), 
    "TXT_NUMERO" VARCHAR(10 ), 
    "TXT_BLOQUE" VARCHAR(10 ), 
    "TXT_SOLO_CALLE" VARCHAR(200 ), 
    "TXT_NOM_CALLE" VARCHAR(200 ), 
    "COD_CALLEJERO" VARCHAR(100 ), 
    "TXT_COORDENADAS" VARCHAR(50 ), 
    "TXT_LETRA" VARCHAR(20 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CO_CARTERA
--------------------------------------------------------

  CREATE TABLE "CO_CARTERA" 
   (    "COD_INTRO_CARTERA" NUMERIC (15,0), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "TIP_DOCUM" NUMERIC (2,0), 
    "COD_CENTREMI" NUMERIC (10,0), 
    "COD_CONCEPTO" NUMERIC (10,0), 
    "IMP_DEBE" NUMERIC (14,4), 
    "IMP_HABER" NUMERIC (14,4), 
    "IMP_SALDO" NUMERIC (14,4), 
    "FEC_EFECTIVIDAD" DATE, 
    "FEC_ANTIGUEDAD" DATE, 
    "FEC_VENCIMIENTO" DATE, 
    "NUM_FACTURA" VARCHAR(200 ), 
    "FEC_PAGO" DATE, 
    "COD_EMPRESA" NUMERIC (10,0), 
    "FEC_GENERACION" DATE, 
    "TXT_TITULAR" VARCHAR(200 ), 
    "IND_FORMAPAGO" NUMERIC (2,0), 
    "TXT_NUMFORMATOPAGO" VARCHAR(400 ), 
    "FEC_REQUERIDO" DATE, 
    "TXT_TITULAR_ALT" VARCHAR(200 ), 
    "IND_REMESA_EXPRES" NUMERIC (1,0), 
    "COD_INCIDENCIA" NUMERIC (10,0) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table MK_SERVICIOS
--------------------------------------------------------

  CREATE TABLE "MK_SERVICIOS" 
   (    "COD_CONCEPTO_CARGO" NUMERIC (10,0), 
    "COD_CONCEPTO_DEVOLUCION" NUMERIC (10,0), 
    "COD_CONCEPTO_DESCUENTO" NUMERIC (10,0), 
    "COD_CONCEPTO_DEV_DESCUENTO" NUMERIC (10,0), 
    "IND_FACTURACION" NUMERIC (1,0) DEFAULT 1, 
    "TXT_SERVICIO" VARCHAR(100 ), 
    "COD_PRODUCTO" NUMERIC (10,0), 
    "IND_PROVISONABLE" NUMERIC (1,0) DEFAULT 0, 
    "IND_ACTIVO" NUMERIC (1,0) DEFAULT 0, 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_SERVICIO" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "TXT_CLASE_PROVISION" VARCHAR(255 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_LLAMADANOTASABLE
--------------------------------------------------------

  CREATE TABLE "RA_LLAMADANOTASABLE" 
   (    "NUM_LLAMANTE" VARCHAR(9 ), 
    "NUM_LLAMADO" VARCHAR(18 ), 
    "FEC_INILLAMADA" DATE, 
    "TIE_INILLAMADA" VARCHAR(6 ), 
    "DUR_LLAMADA" VARCHAR(6 ), 
    "COD_PERIODO" NUMERIC (6,0), 
    "COD_PROVINCIAORI" VARCHAR(3 ), 
    "COD_DISTRITORI" VARCHAR(5 ), 
    "COD_ABONADO" NUMERIC (8,0), 
    "COD_CLIENTE" NUMERIC (8,0), 
    "COD_TARIFA" VARCHAR(3 ), 
    "COD_PROVINCIADES" VARCHAR(3 ), 
    "COD_DISTRITODES" VARCHAR(5 ), 
    "DES_DESTINO" VARCHAR(50 ), 
    "IMP_VENTA" NUMERIC (12,4), 
    "IMP_COSTE" NUMERIC (12,4), 
    "IMP_NETO" NUMERIC (12,4), 
    "COD_CARRIER" NUMERIC (3,0), 
    "FEC_TASACION" DATE, 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "NUM_BLOQUE" NUMERIC (9,0), 
    "COD_MONEDA" VARCHAR(3 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table REL_DETALLES
--------------------------------------------------------

  CREATE TABLE "REL_DETALLES" 
   (    "UNIDADID" NUMERIC (10,0), 
    "TIPOID" NUMERIC (10,0), 
    "ALTURA" NUMERIC (10,0), 
    "UNIDADES" NUMERIC (10,0), 
    "OBSERVACIONES" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table RA_PLANTARIF
--------------------------------------------------------

  CREATE TABLE "RA_PLANTARIF" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_PLANTARIF" VARCHAR(3 ), 
    "DES_PLANTARIF" VARCHAR(30 ), 
    "TIP_PLANTARIF" VARCHAR(10 ), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "TIP_UNIDADES" VARCHAR(1 ) DEFAULT 'T', 
    "NUM_UNIDADES" NUMERIC (6,0) DEFAULT 0, 
    "COD_EMPRESA" NUMERIC (10,0), 
    "NUM_SEGUNDOS_LIBRES" NUMERIC (10,0) DEFAULT 0, 
    "IND_TARIFICACION" NUMERIC (1,0) DEFAULT 0, 
    "IMP_CAPACIDAD" NUMERIC (15,5) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_IV_STOCKS_ATRIBUTOS
--------------------------------------------------------

  CREATE TABLE "CC_IV_STOCKS_ATRIBUTOS" 
   (    "COD_ARTICULO" NUMERIC (10,0), 
    "COD_ALMACEN" NUMERIC (10,0), 
    "COD_SEQ" NUMERIC (10,0), 
    "COD_ATRIBUTO" NUMERIC (10,0), 
    "TXT_ATRIBUTO" VARCHAR(255 ), 
    "COD_ABONADO" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table REL_CABLEADO
--------------------------------------------------------

  CREATE TABLE "REL_CABLEADO" 
   (    "CABLEADOID" NUMERIC (10,0), 
    "CABLEADO" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table CC_CLIENTE_FACTURAS
--------------------------------------------------------

  CREATE TABLE "CC_CLIENTE_FACTURAS" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "IND_CONT" NUMERIC (2,0), 
    "TXT_DESCRIPCION" VARCHAR(10 )
   ) ;

--------------------------------------------------------
--  DDL for Table SP_NOTIFICACION
--------------------------------------------------------

  CREATE TABLE "SP_NOTIFICACION" 
   (    "COD_NOTIFICACION" NUMERIC (10,0), 
    "COD_ESTADO" NUMERIC (10,0), 
    "COD_TIPO" NUMERIC (10,0), 
    "COD_TRABAJO" NUMERIC (10,0), 
    "TXT_INFORME" VARCHAR(255 ), 
    "NUM_PAGINA" NUMERIC (10,0)
   ) ;



--------------------------------------------------------
--  DDL for Table CO_ARQUEOS
--------------------------------------------------------

  CREATE TABLE "CO_ARQUEOS" 
   (    "COD_CABECERA_CAJA" NUMERIC (15,0), 
    "COD_MONEDA" NUMERIC (10,0), 
    "NUM_CANTIDAD" NUMERIC (10,0)
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table BI_CUENTACONTABLE
--------------------------------------------------------

  CREATE TABLE "BI_CUENTACONTABLE" 
   (    "COD_CUENTACONTABLE" NUMERIC (10,0), 
    "TXT_CUENTACONTABLE" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table RA_MK_DESCULLAMADA
--------------------------------------------------------

  CREATE TABLE "RA_MK_DESCULLAMADA" 
   (    "COD_PLANTARIF" VARCHAR(3 ), 
    "COD_TIPLLAMADA" NUMERIC (10,0), 
    "COD_PATRON_DESCUENTO" NUMERIC (10,0), 
    "TXT_DESCUENTO" VARCHAR(255 ), 
    "NUM_PREFIJO" VARCHAR(18 ), 
    "TIP_VALOR" NUMERIC (1,0), 
    "IMP_DESCUENTO" NUMERIC (15,5), 
    "COD_FRANHORASOC" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "COD_BOLSA" NUMERIC (10,0), 
    "IMP_ESTABLECIMIENTO" NUMERIC (15,5) DEFAULT 0
   ) ;

   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_IV_ORDENES
--------------------------------------------------------

  CREATE TABLE "CC_IV_ORDENES" 
   (    "COD_ORDEN" NUMERIC (10,0), 
    "TXT_ORDEN" VARCHAR(200 ), 
    "IND_ORDEN" NUMERIC (1,0), 
    "FEC_ORDEN" DATE DEFAULT SYSDATE, 
    "IND_ESTADO" NUMERIC (10,0), 
    "FEC_FIN" DATE, 
    "COD_ORIGEN" NUMERIC (10,0), 
    "COD_SEQ_DESTINO" NUMERIC (10,0), 
    "COD_DESTINO" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_ALARMAS
--------------------------------------------------------

  CREATE TABLE "RA_ALARMAS" 
   (    "COD_ALARMA" NUMERIC (10,0), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_PERIODO" NUMERIC (10,0), 
    "BOOL_EJECUTADO" NUMERIC (1,0), 
    "FEC_EJECUCION" DATE, 
    "NUM_CADUCIDAD" NUMERIC (10,0), 
    "IMP_ALARMA" NUMERIC (15,5), 
    "TXT_DIRMAIL" VARCHAR(200 ), 
    "TXT_SUBJECT" VARCHAR(200 ), 
    "FEC_INTRO" DATE DEFAULT SYSDATE, 
    "BOOL_CORTE_SOFTSITCH" NUMERIC (1,0), 
    "NUM_INTENTOS_SNMP" NUMERIC (10,0) DEFAULT 0, 
    "COD_TIP_ALARMA" NUMERIC (10,0) DEFAULT 0, 
    "COD_PREAVISO24" NUMERIC (1,0), 
    "COD_PREAVISO48" NUMERIC (1,0), 
    "COD_PREAVISO72" NUMERIC (1,0), 
    "FEC_AVISO" DATE, 
    "TXT_TEXTO" VARCHAR(2000 ), 
    "COD_ABONADO" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_MK_PATDESCULLAM
--------------------------------------------------------

  CREATE TABLE "RA_MK_PATDESCULLAM" 
   (    "COD_PLANTARIF" VARCHAR(3 ), 
    "COD_PATRON_DESCUENTO" NUMERIC (10,0), 
    "TXT_PATRON_DESCUENTO" VARCHAR(35 )
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table CC_ATRIBUTOS
--------------------------------------------------------

  CREATE TABLE "CC_ATRIBUTOS" 
   (    "COD_ATRIBUTO" NUMERIC (10,0), 
    "TXT_ATRIBUTO" VARCHAR(100 ), 
    "IND_HISTORICO" NUMERIC (1,0) DEFAULT 0, 
    "IND_TIPO" NUMERIC (1,0) DEFAULT 1
   ) ;

--------------------------------------------------------
--  DDL for Table BI_GRPSERVICIO
--------------------------------------------------------

  CREATE TABLE "BI_GRPSERVICIO" 
   (    "COD_GRPSERVICIO" NUMERIC (10,0), 
    "TXT_GRPSERVICIO" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table SP_INCIDENCIAS_PASOS
--------------------------------------------------------

  CREATE TABLE "SP_INCIDENCIAS_PASOS" 
   (    "COD_INCIDENCIA" NUMERIC (10,0), 
    "COD_SEQ" NUMERIC (10,0), 
    "TXT_DESCRIPCION" VARCHAR(4000 ), 
    "IND_ESTADO" NUMERIC (2,0), 
    "COD_ASIGNACION" NUMERIC (10,0), 
    "COD_TRABAJO" NUMERIC (10,0), 
    "COD_PRIORIDAD" NUMERIC (10,0), 
    "USUARIO" VARCHAR(20 ) DEFAULT USER, 
    "COD_TIPO" NUMERIC (10,0), 
    "FEC_INTRODUCCION" DATE DEFAULT SYSDATE, 
    "FEC_CITA" DATE, 
    "HORA_CITA" VARCHAR(6 ), 
    "TXT_DURCITA" VARCHAR(10 ), 
    "TXT_INICIO_CITA" VARCHAR(30 ), 
    "TXT_FIN_CITA" VARCHAR(30 ), 
    "COD_RESULTADO" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table REL_RELEVADORES
--------------------------------------------------------

  CREATE TABLE "REL_RELEVADORES" 
   (    "RELEVADORID" NUMERIC (10,0), 
    "LETRARELEVADOR" VARCHAR(10 ), 
    "NOMBRERELEVADOR" VARCHAR(50 ), 
    "APELLIDORELEVADOR" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table GE_DATOS_DEFECTO
--------------------------------------------------------

  CREATE TABLE "GE_DATOS_DEFECTO" 
   (    "NUM_DIAS_VENCIMIENTO" NUMERIC (10,0), 
    "COD_CICLO" NUMERIC (10,0), 
    "COD_CATIMPOSITIVA" NUMERIC (10,0), 
    "IND_RELEVAMIENTO" NUMERIC (1,0) DEFAULT 0, 
    "IND_MOSTRAR_MAY" NUMERIC (1,0) DEFAULT 0, 
    "IND_CALLEJERO" NUMERIC (1,0) DEFAULT 0, 
    "IND_PROVISION" NUMERIC (1,0) DEFAULT 0, 
    "NUM_CICLOS_MAS" NUMERIC (10,0) DEFAULT 1
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_NRN
--------------------------------------------------------

  CREATE TABLE "RA_NRN" 
   (    "COD_NRN" VARCHAR(3 ), 
    "TXT_INCIDENCIA" VARCHAR(100 ), 
    "COD_OPERADOR" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table CO_INTRO_CARTERA
--------------------------------------------------------

  CREATE TABLE "CO_INTRO_CARTERA" 
   (    "COD_INTRO_CARTERA" NUMERIC (15,0), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "COD_ORIGEN_INTRO" NUMERIC (2,0), 
    "TIP_DOCUM" NUMERIC (2,0), 
    "IMP_DEBE" NUMERIC (14,4), 
    "IMP_HABER" NUMERIC (14,4), 
    "IND_FORMAPAGO" NUMERIC (2,0), 
    "TXT_NUMFORMATOPAGO" VARCHAR(400 ), 
    "USUARIO" VARCHAR(50 ), 
    "FEC_INTRO" DATE DEFAULT SYSDATE, 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_DESAPLICADO" NUMERIC (2,0) DEFAULT 0, 
    "NUM_FACTURA" VARCHAR(200 ), 
    "IND_REFINANCIACION" NUMERIC (10,0) DEFAULT 0, 
    "FEC_DESAPLICACION" DATE, 
    "TXT_OBSERVACIONES" VARCHAR(300 ), 
    "COD_REMESA" NUMERIC (10,0), 
    "COD_INCIDENCIA" NUMERIC (10,0), 
    "TXT_FICHERO_CONTA" VARCHAR(300 ), 
    "IND_CONTABLE" DATE, 
    "COD_CAB_CAJA" NUMERIC (15,0)
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table REL_ORIENTACION_ZONA
--------------------------------------------------------

  CREATE TABLE "REL_ORIENTACION_ZONA" 
   (    "ID_ORIENTACION_ZONA" NUMERIC (10,0), 
    "LETRA_ORIENTACION" VARCHAR(10 ), 
    "DES_ORIENTACION" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table BI_ABONADOS_OTROS
--------------------------------------------------------

  CREATE TABLE "BI_ABONADOS_OTROS" 
   (    "COD_ABONADO" NUMERIC (10,0) DEFAULT 1, 
    "COD_SEC" NUMERIC (10,0) DEFAULT 1, 
    "COD_CLIENTE" NUMERIC (10,0) DEFAULT 1, 
    "FEC_DESDE" DATE DEFAULT SYSDATE, 
    "FEC_HASTA" DATE, 
    "TXT_TERMINAL" VARCHAR(100 ), 
    "COD_PATRONTASABLE" VARCHAR(10 ), 
    "COD_PAQUETESERVICIO" NUMERIC (10,0), 
    "COD_AGRUPACIONDESCUENTOS" NUMERIC (10,0), 
    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_ACTUACION" NUMERIC (2,0) DEFAULT 0, 
    "COD_PATRONTASABLE_DESCUENTO" NUMERIC (10,0), 
    "COD_CICLO" NUMERIC (10,0) DEFAULT NULL, 
    "COD_PERIODO_FACTURADO" NUMERIC (10,0), 
    "COD_PREPAGO" NUMERIC (1,0) DEFAULT 0, 
    "NUM_MINUTOSLIBRES" NUMERIC (10,0) DEFAULT NULL, 
    "COD_CTAFACTURABLE" NUMERIC (1,0) DEFAULT 1
   ) ;

--------------------------------------------------------
--  DDL for Table REL_TIPOACOMETIDA
--------------------------------------------------------

  CREATE TABLE "REL_TIPOACOMETIDA" 
   (    "ID_ACOMETIDA" NUMERIC (10,0), 
    "DES_ACOMETIDA" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table CO_CABECERAS_CAJA
--------------------------------------------------------

  CREATE TABLE "CO_CABECERAS_CAJA" 
   (    "COD_CABECERA_CAJA" NUMERIC (15,0), 
    "COD_CAJA" NUMERIC (10,0), 
    "FEC_APERTURA" DATE, 
    "FEC_CIERRE" DATE, 
    "IMP_INICIAL" NUMERIC (15,5), 
    "IMP_TOTAL" NUMERIC (15,5), 
    "IMP_SOBRANTE" NUMERIC (15,5), 
    "IMP_FALTANTE" NUMERIC (15,5), 
    "TXT_DESCRIPCION" VARCHAR(1000 ), 
    "TXT_USUARIO" VARCHAR(50 )
   ) ;

   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_ABONADOS
--------------------------------------------------------

  CREATE TABLE "CC_ABONADOS" 
   (    "COD_ABONADO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "TXT_TERMINAL" VARCHAR(100 ), 
    "COD_DIRECCION" NUMERIC (10,0), 
    "FEC_ALTA" DATE, 
    "FEC_BAJA" DATE, 
    "FEC_INSTALACION" DATE, 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "COD_PAQUETE" NUMERIC (10,0), 
    "COD_AGRUPACIONDESCUENTO" NUMERIC (10,0), 
    "COD_PLANTARIFARIO" VARCHAR(10 ), 
    "COD_DESCUENTOTARIFARIO" NUMERIC (10,0), 
    "TXT_OBSERVACIONES" VARCHAR(255 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_PREPAGO" NUMERIC (1,0) DEFAULT 0, 
    "IND_SNMP" NUMERIC (1,0) DEFAULT 0, 
    "TXT_ALIAS" VARCHAR(100 ), 
    "COD_CICLO" NUMERIC (10,0), 
    "COD_CTAFACTURABLE" NUMERIC (1,0) DEFAULT 1, 
    "NUM_MINUTOSLIBRES" NUMERIC (10,0) DEFAULT NULL, 
    "COD_TECNOLOGIA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table MK_CUADRANTES_DESCUENTO
--------------------------------------------------------

  CREATE TABLE "MK_CUADRANTES_DESCUENTO" 
   (    "COD_CUADRANTE" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_SERVICIO" NUMERIC (10,0), 
    "IND_TIPO_UMBRAL" VARCHAR(1 ) DEFAULT 'M', 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "TXT_CUADRANTE" VARCHAR(100 ), 
    "IND_TIPO_REF" VARCHAR(1 ) DEFAULT 'S', 
    "IND_NATURAL" NUMERIC (1,0) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_CLIENTES
--------------------------------------------------------

  CREATE TABLE "CC_CLIENTES" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "COD_CLIENTE_P" NUMERIC (10,0), 
    "FEC_ALTA" DATE, 
    "FEC_BAJA" DATE, 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "IND_ALTA" NUMERIC (2,0), 
    "IND_ACTUACION" NUMERIC (2,0), 
    "IND_IMPRESION" NUMERIC (2,0) DEFAULT 0, 
    "IND_FACTURABLE" NUMERIC (2,0) DEFAULT 1, 
    "COD_CATIMPOSITIVA" NUMERIC (10,0), 
    "COD_CDESCUENTO" NUMERIC (10,0), 
    "NUM_DIASVENC" VARCHAR(10 ) DEFAULT '1', 
    "TXT_NOMBRE" VARCHAR(100 ), 
    "TXT_APELLIDO" VARCHAR(100 ), 
    "TXT_LAST_APELLIDO" VARCHAR(100 ), 
    "IND_FORMAPAGO" NUMERIC (2,0), 
    "TXT_NUMFORMATOPAGO" VARCHAR(400 ), 
    "COD_TIPINDFISCAL" NUMERIC (3,0), 
    "TXT_INDFISCAL" VARCHAR(100 ), 
    "COD_CATCLIENTE" NUMERIC (10,0), 
    "COD_GRPIMPRESION" NUMERIC (10,0), 
    "COD_CICLO" NUMERIC (10,0), 
    "COD_TIPCLIENTE" NUMERIC (10,0) DEFAULT 0, 
    "TXT_NUMTELF1" VARCHAR(30 ), 
    "TXT_NUMTELF2" VARCHAR(30 ), 
    "TXT_NUMFAX" VARCHAR(30 ), 
    "TXT_EMAIL" VARCHAR(100 ), 
    "TXT_OBSERVACIONES" VARCHAR(200 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "TXT_TITULAR" VARCHAR(40 ), 
    "TXT_OBS_FACTURA" VARCHAR(200 ), 
    "TXT_USUARIO_WEB" VARCHAR(100 ), 
    "TXT_PASSWORD_WEB" VARCHAR(100 ), 
    "COD_CICLO2" NUMERIC (10,0), 
    "COD_CICLO3" NUMERIC (10,0), 
    "COD_YECLA" VARCHAR(6 ), 
    "COD_CLIENTE_2" VARCHAR(10 ), 
    "COD_PALOS" VARCHAR(10 ), 
    "COD_PRECIO" VARCHAR(10 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table BI_DATOSGENERALES
--------------------------------------------------------

  CREATE TABLE "BI_DATOSGENERALES" 
   (    "NUM_MONEDA_PRECISION" NUMERIC (2,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "NUM_SEGUNDOS_MINIMOS" NUMERIC (10,0) DEFAULT 0, 
    "NUM_DIAS_VENCIMIENTO_STARTUP" NUMERIC (10,0) DEFAULT 0, 
    "NUM_DIAS_CARENCIA_REG_ABONADO" NUMERIC (10,0) DEFAULT 0, 
    "BOOL_DESCUENTOS_ACUM_ABONADO" NUMERIC (2,0) DEFAULT 0, 
    "NUM_SEG_CAREN_FECHA_EMISION" NUMERIC (10,0) DEFAULT 0, 
    "CONCEPTO_IND_ADELANTADO" NUMERIC (1,0) DEFAULT 0, 
    "BOOL_SEC_COD_CLIENTE" NUMERIC (2,0) DEFAULT 0, 
    "IND_PASOACOBROS_AUTO" NUMERIC (1,0) DEFAULT 0, 
    "IND_COBROMANUAL_AUTO" NUMERIC (1,0) DEFAULT 0, 
    "IND_REHABILITACION_ALTA" NUMERIC (1,0) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_IV_ALMACEN
--------------------------------------------------------

  CREATE TABLE "CC_IV_ALMACEN" 
   (    "COD_ALMACEN" NUMERIC (10,0), 
    "TXT_ALMACEN" VARCHAR(255 ), 
    "TXT_DESCRIPCION" VARCHAR(255 )
   ) ;

--------------------------------------------------------
--  DDL for Table SP_PRIORIDADES
--------------------------------------------------------

  CREATE TABLE "SP_PRIORIDADES" 
   (    "COD_PRIORIDADES" NUMERIC (10,0), 
    "TXT_DESCRIPCION" VARCHAR(255 ), 
    "IND_DEFECTO" NUMERIC (2,0)
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table BI_TIPIMPUESTO
--------------------------------------------------------

  CREATE TABLE "BI_TIPIMPUESTO" 
   (    "COD_TIPIMPUESTO" NUMERIC (10,0), 
    "TXT_TIPIMPUESTO" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table CC_ABONADO_ATRIBUTO
--------------------------------------------------------

  CREATE TABLE "CC_ABONADO_ATRIBUTO" 
   (    "COD_ABONADO" NUMERIC (10,0), 
    "COD_ATRIBUTO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "TXT_VALOR" VARCHAR(100 ), 
    "FEC_VALOR" DATE DEFAULT SYSDATE
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_ALARMAS_READ
--------------------------------------------------------

  CREATE TABLE "RA_ALARMAS_READ" 
   (    "TXT_NUMERO_ORIGEN" VARCHAR(50 ), 
    "TXT_MENSAJE" VARCHAR(500 ), 
    "FEC_LLEGADA" DATE, 
    "FEC_PROCESADO" DATE
   ) ;

--------------------------------------------------------
--  DDL for Table RE_TIPO_INFORME
--------------------------------------------------------

  CREATE TABLE "RE_TIPO_INFORME" 
   (    "COD_TIPO" NUMERIC (10,0), 
    "TXT_TIPO" VARCHAR(100 )
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table RA_CONGELADA
--------------------------------------------------------

  CREATE TABLE "RA_CONGELADA" 
   (    "COD_CARRIER" NUMERIC (3,0), 
    "NUM_MOVIL1" VARCHAR(18 ), 
    "FEC_INICIO" DATE, 
    "NUM_MOVIL2" VARCHAR(18 ), 
    "NUM_BLOQUE" VARCHAR(9 ), 
    "IND_RECUPERO" NUMERIC (1,0), 
    "HOR_INICIO" VARCHAR(6 ), 
    "TIE_DURACION" VARCHAR(6 ), 
    "COD_ORIGEN" VARCHAR(6 ), 
    "COD_TARIFA" VARCHAR(100 ), 
    "COD_DESTINO" VARCHAR(6 ), 
    "DES_MOVIL2" VARCHAR(30 ), 
    "TXT_NRN" VARCHAR(3 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_ACUMTARIF
--------------------------------------------------------

  CREATE TABLE "RA_ACUMTARIF" 
   (    "COD_ABONADO" NUMERIC (10,0), 
    "COD_PERIODO" NUMERIC (10,0), 
    "COD_PLANTARIF" VARCHAR(3 ), 
    "COD_FRANCONS" VARCHAR(4 ), 
    "COD_CLIENTE" NUMERIC (8,0), 
    "SEG_CONSUMIDO" NUMERIC (9,0), 
    "SEG_CONSFRANJA" NUMERIC (9,0), 
    "SEG_PENDIENTE" NUMERIC (9,0), 
    "SEG_GRATUITOS" NUMERIC (9,0), 
    "SEG_CONSNOINC" NUMERIC (9,0), 
    "SEG_PUNTAJE" NUMERIC (9,0), 
    "SEG_CONPUNTAJE" NUMERIC (9,0) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CO_REMESAS
--------------------------------------------------------

  CREATE TABLE "CO_REMESAS" 
   (    "COD_REMESA" NUMERIC (10,0), 
    "FEC_REMESA" DATE DEFAULT SYSDATE, 
    "FEC_EN_REMESA" VARCHAR(6 ), 
    "IND_PACONTABLE" NUMERIC (1,0) DEFAULT 0, 
    "IND_CONTABLE" DATE, 
    "TXT_FICHERO_CONTA" VARCHAR(300 )
   ) ;

--------------------------------------------------------
--  DDL for Table MK_PAQUETE_PENALIZACION
--------------------------------------------------------

  CREATE TABLE "MK_PAQUETE_PENALIZACION" 
   (    "IMP_PENALIZACION" NUMERIC (14,4), 
    "IND_TIPO_PENALIZACION" VARCHAR(1 ) DEFAULT 'M', 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "COD_PENALIZACION" NUMERIC (10,0), 
    "COD_PAQUETE" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "NUM_DIAS" NUMERIC (10,0) DEFAULT 1, 
    "IND_PRORRATEABLE" NUMERIC (1,0) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_LLAMADA_CABLEMOVIL
--------------------------------------------------------

  CREATE TABLE "RA_LLAMADA_CABLEMOVIL" 
   (    "NUM_LLAMANTE" VARCHAR(9 ), 
    "NUM_LLAMADO" VARCHAR(30 ), 
    "FEC_INILLAMADA" DATE, 
    "TIE_INILLAMADA" VARCHAR(6 ), 
    "DUR_LLAMADA" VARCHAR(6 ), 
    "COD_PERIODO" NUMERIC (8,0), 
    "COD_PROVINCIAORI" VARCHAR(3 ), 
    "COD_DISTRITORI" VARCHAR(5 ), 
    "FEC_HASTALLAM" DATE, 
    "COD_ABONADO" NUMERIC (8,0), 
    "COD_CLIENTE" NUMERIC (8,0), 
    "COD_TARIFA" VARCHAR(100 ), 
    "COD_PROVINCIADES" VARCHAR(100 ), 
    "COD_DISTRITODES" VARCHAR(100 ), 
    "DES_DESTINO" VARCHAR(200 ), 
    "IMP_VENTA" NUMERIC (13,5), 
    "IMP_COSTE" NUMERIC (13,5), 
    "IMP_NETO" NUMERIC (13,5), 
    "COD_CARRIER" NUMERIC (3,0), 
    "FEC_TASACION" DATE, 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "NUM_BLOQUE" NUMERIC (9,0), 
    "COD_FRANJAHORARIA" NUMERIC (10,0) DEFAULT NULL, 
    "COD_NRN" VARCHAR(3 ) DEFAULT 'X', 
    "FEC_SISTEMA" DATE DEFAULT SYSDATE, 
    "NOM_USUARORA" VARCHAR(30 ) DEFAULT USER, 
    "IMP_TARIFA" NUMERIC (15,7) DEFAULT 0, 
    "TXT_ERROR" VARCHAR(500 )
   ) ;

--------------------------------------------------------
--  DDL for Table BI_FACTURA_SIMULACION
--------------------------------------------------------

  CREATE TABLE "BI_FACTURA_SIMULACION" 
   (    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "NUM_FACTURA" VARCHAR(200 ), 
    "TIP_DOCUM" NUMERIC (2,0), 
    "TIP_PROCESO" NUMERIC (1,0), 
    "COD_CENTRO_EMISOR" NUMERIC (10,0), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "FEC_EMISION" DATE, 
    "FEC_VENCIMIENTO" DATE, 
    "COD_PERIODO" NUMERIC (10,0), 
    "FEC_INIDATCOBROS" DATE, 
    "TOT_FACTURA" NUMERIC (15,5), 
    "TOT_NETO" NUMERIC (15,5), 
    "TOT_PAGAR" NUMERIC (15,5), 
    "ACUM_DESCUENTO" NUMERIC (15,5), 
    "ACUM_IVA" NUMERIC (15,5), 
    "NUM_FACTREF" NUMERIC (10,0), 
    "NOM_USUARORA" VARCHAR(30 ), 
    "IND_PACOBROS" NUMERIC (1,0) DEFAULT 0, 
    "IND_PACONTABLE" NUMERIC (1,0) DEFAULT 0, 
    "IND_IMPRESION" NUMERIC (1,0) DEFAULT 0, 
    "FEC_DESDEF" DATE, 
    "FEC_HASTAF" DATE, 
    "TXT_INDFISCAL" VARCHAR(100 ), 
    "TXT_NOMBRE" VARCHAR(100 ), 
    "TXT_APELLIDO" VARCHAR(100 ), 
    "TXT_LAST_APELLIDO" VARCHAR(100 ), 
    "TXT_CALLE" VARCHAR(200 ), 
    "COD_LOCALIDAD" NUMERIC (10,0), 
    "TXT_LOCALIDAD" VARCHAR(100 ), 
    "COD_PROVINCIA" NUMERIC (10,0), 
    "TXT_PROVINCIA" VARCHAR(100 ), 
    "COD_PAIS" NUMERIC (10,0), 
    "TXT_PAIS" VARCHAR(100 ), 
    "COD_POSTAL" VARCHAR(100 ), 
    "IND_FORMAPAGO" NUMERIC (2,0), 
    "TXT_NUMFORMATOPAGO" VARCHAR(400 ), 
    "TXT_OBS_FACTURA" VARCHAR(255 ), 
    "COD_GRPIMPRESION" NUMERIC (10,0), 
    "COD_CDESCUENTO" NUMERIC (10,0), 
    "COD_CATIMPOSITIVA" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_TITULAR_PAGO" NUMERIC (2,0), 
    "TXT_FICHERO_CONTA" VARCHAR(300 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_LLAMADA
--------------------------------------------------------

  CREATE TABLE "RA_LLAMADA" 
   (    "NUM_LLAMANTE" VARCHAR(9 ), 
    "NUM_LLAMADO" VARCHAR(18 ), 
    "FEC_INILLAMADA" DATE, 
    "TIE_INILLAMADA" VARCHAR(6 ), 
    "DUR_LLAMADA" VARCHAR(6 ), 
    "COD_PERIODO" NUMERIC (8,0), 
    "COD_PROVINCIAORI" VARCHAR(3 ), 
    "COD_DISTRITORI" VARCHAR(5 ), 
    "FEC_HASTALLAM" DATE, 
    "COD_ABONADO" NUMERIC (8,0), 
    "COD_CLIENTE" NUMERIC (8,0), 
    "COD_TARIFA" VARCHAR(100 ), 
    "COD_PROVINCIADES" VARCHAR(100 ), 
    "COD_DISTRITODES" VARCHAR(100 ), 
    "DES_DESTINO" VARCHAR(200 ), 
    "IMP_VENTA" NUMERIC (13,5), 
    "IMP_COSTE" NUMERIC (13,5), 
    "IMP_NETO" NUMERIC (13,5), 
    "COD_CARRIER" NUMERIC (3,0), 
    "FEC_TASACION" DATE, 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "NUM_BLOQUE" NUMERIC (9,0), 
    "COD_FRANJAHORARIA" NUMERIC (10,0) DEFAULT NULL, 
    "IMP_TARIFA" NUMERIC (15,6), 
    "COD_NRN" VARCHAR(3 ) DEFAULT 'X', 
    "IMP_PRUE" NUMERIC (13,5), 
    "DUR_LLAMADA2" NUMERIC (10,5)
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table SP_INCIDENCIAS_ASIGNACIONES
--------------------------------------------------------

  CREATE TABLE "SP_INCIDENCIAS_ASIGNACIONES" 
   (    "COD_INCIDENCIA" NUMERIC (10,0), 
    "COD_SEQ" NUMERIC (10,0), 
    "COD_ASIGNACION" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_BOLSAS_MINUTOS
--------------------------------------------------------

  CREATE TABLE "RA_BOLSAS_MINUTOS" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "COD_PERIODO" NUMERIC (10,0), 
    "NUM_MINUTOSLIBRES_INICIAL" NUMERIC (10,0), 
    "NUM_MINUTOSLIBERS_ACTUAL" NUMERIC (10,0), 
    "COD_BOLSA" NUMERIC (10,0), 
    "IMP_CONSUMOMINIMO_ACTUAL" NUMERIC (10,5), 
    "IMP_CONSUMOMINIMO_INICIAL" NUMERIC (10,5)
   ) ;

--------------------------------------------------------
--  DDL for Table BI_CONCEPTOS
--------------------------------------------------------

  CREATE TABLE "BI_CONCEPTOS" 
   (    "COD_CONCEPTO" NUMERIC (10,0), 
    "TXT_CONCEPTO" VARCHAR(100 ), 
    "COD_CONCEPTO_ORIG" NUMERIC (10,0), 
    "TIP_CONCEPTO" NUMERIC (10,0), 
    "COD_PRODUCTO" NUMERIC (10,0), 
    "IND_DEBE" NUMERIC (2,0), 
    "COD_CTACONTABLE" NUMERIC (10,0), 
    "COD_MODULO" NUMERIC (10,0), 
    "IND_ACTIVO" NUMERIC (2,0), 
    "IND_ADELANTADO" NUMERIC (2,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_CONCEPTO_COBROS" NUMERIC (10,0), 
    "IND_REDONDEO_FINAL" NUMERIC (1,0) DEFAULT 0, 
    "IND_SINPRORRATEO" NUMERIC (1,0) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CO_CAJAS
--------------------------------------------------------

  CREATE TABLE "CO_CAJAS" 
   (    "COD_CAJA" NUMERIC (10,0), 
    "TXT_NOMBRE" VARCHAR(100 ), 
    "TXT_DESCRIPCION" VARCHAR(500 ), 
    "FEC_CREACION" DATE, 
    "FEC_BAJA" DATE, 
    "IND_DEFECTO" NUMERIC (3,0), 
    "TXT_USUARIO_ALTA" VARCHAR(50 ), 
    "TXT_USUARIO_BAJA" VARCHAR(50 ), 
    "TXT_USUARIO_MODIF" VARCHAR(50 )
   ) ;

   

--------------------------------------------------------
--  DDL for Table RA_FRANHORA
--------------------------------------------------------

  CREATE TABLE "RA_FRANHORA" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_CARRIER" NUMERIC (3,0), 
    "COD_PLANTARIF" VARCHAR(3 ), 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "COD_TIPDIA" VARCHAR(2 ), 
    "COD_VIGENCIA" NUMERIC (2,0), 
    "HOR_DESDE" VARCHAR(6 ), 
    "COD_FRANHORASOC" NUMERIC (3,0), 
    "HOR_HASTA" VARCHAR(6 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_NRN" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_GESTIONDOCUMENTAL
--------------------------------------------------------

  CREATE TABLE "CC_GESTIONDOCUMENTAL" 
   (    "ID" NUMERIC (10,0), 
    "TXT_NOMBRE" VARCHAR(200 ), 
    "FEC_FICHERO" DATE DEFAULT sysdate, 
    "BIN_FICHERO" BLOB, 
    "TXT_DESCRIPCION" VARCHAR(500 ), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "TXT_TIPO" VARCHAR(200 )
   ) ;

--------------------------------------------------------
--  DDL for Table CO_CONCEPTOS_CAJA
--------------------------------------------------------

  CREATE TABLE "CO_CONCEPTOS_CAJA" 
   (    "COD_CONCEPTO" NUMERIC (10,0), 
    "TXT_NOMBRE" VARCHAR(100 ), 
    "TXT_DESCRIPCION" VARCHAR(500 ), 
    "IND_DEFECTO" NUMERIC (3,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_ACUMULADO_DIARIO
--------------------------------------------------------

  CREATE TABLE "RA_ACUMULADO_DIARIO" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_PERIODO" NUMERIC (10,0), 
    "FEC_ACUMULADO" DATE, 
    "IMP_LLAMADA" NUMERIC (15,5), 
    "NUM_SEGUNDOS" NUMERIC (10,0), 
    "NUM_LLAMADAS" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table CC_IV_PROVEEDOR
--------------------------------------------------------

  CREATE TABLE "CC_IV_PROVEEDOR" 
   (    "COD_PROVEEDOR" NUMERIC (10,0), 
    "TXT_NOMBRE" VARCHAR(255 ), 
    "TXT_CONTACTO" VARCHAR(255 ), 
    "TXT_DEPTO" VARCHAR(255 ), 
    "TXT_TELEFONO" VARCHAR(255 ), 
    "TXT_FAX" VARCHAR(255 ), 
    "TXT_EMAIL" VARCHAR(255 ), 
    "TXT_CCC" VARCHAR(15 ), 
    "COD_DIRECCION" NUMERIC (10,0), 
    "TXT_NOTAS" VARCHAR(4000 )
   ) ;

--------------------------------------------------------
--  DDL for Table RA_ESTADFICH
--------------------------------------------------------

  CREATE TABLE "RA_ESTADFICH" 
   (    "NUM_BLOQUE" VARCHAR(9 ), 
    "IND_ORDEN" VARCHAR(1 ), 
    "FEC_TASACION" DATE, 
    "FEC_INILLAM" DATE, 
    "DUR_LLAMADA" VARCHAR(6 )
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table CO_CONCEPTO
--------------------------------------------------------

  CREATE TABLE "CO_CONCEPTO" 
   (    "COD_CONCEPTO" NUMERIC (10,0), 
    "TXT_CONCEPTO" VARCHAR(100 ), 
    "COD_TIPCONCEP" NUMERIC (10,0), 
    "ORD_CANCELACION" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   

--------------------------------------------------------
--  DDL for Table SP_GPON_PUERTOS
--------------------------------------------------------

  CREATE TABLE "SP_GPON_PUERTOS" 
   (    "COD_ELEMENTO" NUMERIC (10,0), 
    "COD_PUERTO" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RE_INFORMES_BKUP
--------------------------------------------------------

  CREATE TABLE "RE_INFORMES_BKUP" 
   (    "TXT_FICHERO" VARCHAR(255 ), 
    "TXT_DESCRIPCION" VARCHAR(255 ), 
    "CLB_FICHERO" CLOB, 
    "IND_DESCATALOGADO" NUMERIC (1,0) DEFAULT 0, 
    "COD_TIPO" NUMERIC (10,0) DEFAULT 0, 
    "COD_PERMISO" NUMERIC (10,0), 
    "FEC_OPERACION" DATE, 
    "TXT_USUARIO" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table RA_DISTRITO
--------------------------------------------------------

  CREATE TABLE "RA_DISTRITO" 
   (    "COD_DISTRITO" NUMERIC (10,0), 
    "COD_PROVINCIA" NUMERIC (10,0), 
    "DES_DISTRITO" VARCHAR(35 ), 
    "COD_PAIS" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table SP_INCIDENCIAS_FIRMAS
--------------------------------------------------------

  CREATE TABLE "SP_INCIDENCIAS_FIRMAS" 
   (    "COD_INCIDENCIA" NUMERIC (10,0), 
    "COD_PASO" NUMERIC (10,0), 
    "TXT_FIRMA" VARCHAR(4000 )
   ) ;

--------------------------------------------------------
--  DDL for Table RA_ACUMULADO_CARRIER
--------------------------------------------------------

  CREATE TABLE "RA_ACUMULADO_CARRIER" 
   (    "COD_CARRIER" NUMERIC (10,0), 
    "COD_PERIODO" NUMERIC (10,0), 
    "IMP_LLAMADA_COSTE" NUMERIC (15,5), 
    "IMP_LLAMADA_VENTA" NUMERIC (15,5), 
    "COD_TARIFA" VARCHAR(100 ), 
    "NUM_LLAMADAS" NUMERIC (10,0), 
    "NUM_SEGUNDOS" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table CC_IV_STOCKS
--------------------------------------------------------

  CREATE TABLE "CC_IV_STOCKS" 
   (    "COD_ARTICULO" NUMERIC (10,0), 
    "COD_ALMACEN" NUMERIC (10,0), 
    "NUM_UNIDADES" NUMERIC (10,0), 
    "TXT_SITUACION" VARCHAR(1000 )
   ) ;

--------------------------------------------------------
--  DDL for Table BI_CATIMPOSITIVA
--------------------------------------------------------

  CREATE TABLE "BI_CATIMPOSITIVA" 
   (    "COD_CATIMPOSITIVA" NUMERIC (10,0), 
    "TXT_CATIMPOSITIVA" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table REL_TIPOS
--------------------------------------------------------

  CREATE TABLE "REL_TIPOS" 
   (    "TIPOID" NUMERIC (10,0), 
    "TIPO" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table REL_LOCALIDADES
--------------------------------------------------------

  CREATE TABLE "REL_LOCALIDADES" 
   (    "LOCALIDADID" NUMERIC (10,0), 
    "NOMBRELOCALIDAD" VARCHAR(50 ), 
    "CODIGOPOSTAL" VARCHAR(20 ), 
    "NOMBREPROVINCIA" VARCHAR(50 ), 
    "SIGLAS" VARCHAR(10 )
   ) ;

--------------------------------------------------------
--  DDL for Table GE_TIPO_QUERY
--------------------------------------------------------

  CREATE TABLE "GE_TIPO_QUERY" 
   (    "COD_TIPO" NUMERIC (10,0), 
    "TXT_TIPO" VARCHAR(200 )
   ) ;

--------------------------------------------------------
--  DDL for Table RA_PLANTARIF_SOBRECOSTE
--------------------------------------------------------

  CREATE TABLE "RA_PLANTARIF_SOBRECOSTE" 
   (    "COD_PLANTARIF" VARCHAR(10 ), 
    "COD_CARRIER" NUMERIC (10,0), 
    "COD_PLANTARIF_DESTINO" VARCHAR(10 )
   ) ;

--------------------------------------------------------
--  DDL for Table SP_GPON_RELACION
--------------------------------------------------------

  CREATE TABLE "SP_GPON_RELACION" 
   (    "COD_ELEMENTO_DESDE" NUMERIC (10,0), 
    "COD_ELEMENTO_HASTA" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table REL_UNIDADES
--------------------------------------------------------

  CREATE TABLE "REL_UNIDADES" 
   (    "UNIDADID" NUMERIC (10,0), 
    "CODIGO" VARCHAR(50 ), 
    "ALTURAS" NUMERIC (10,0), 
    "TIPOID" NUMERIC (10,0), 
    "ESTADOID" NUMERIC (10,0), 
    "NOMBRE" VARCHAR(50 ), 
    "CALLEID" NUMERIC (10,0), 
    "URBANIZACIONID" NUMERIC (10,0), 
    "NUMEROCALLE" VARCHAR(50 ), 
    "CABLEADOID" NUMERIC (10,0), 
    "RELEVADORID" NUMERIC (10,0), 
    "ZONAID" NUMERIC (10,0), 
    "UNIDADES" NUMERIC (10,0), 
    "ID_NODO" NUMERIC (10,0), 
    "VENTANA1" NUMERIC (1,0), 
    "VENTANA2" NUMERIC (1,0), 
    "VENTANA3" NUMERIC (1,0), 
    "VENTANA4" NUMERIC (1,0), 
    "TODASVENTANAS" NUMERIC (1,0), 
    "FECHA_ACTIVACION" DATE, 
    "ID_ACOMETIDA" NUMERIC (10,0), 
    "ID_COLORFACHADA" NUMERIC (10,0), 
    "OBSERVACIONES" VARCHAR(255 ), 
    "PERMISO_CABLEADO" NUMERIC (1,0), 
    "ACTIVADO" NUMERIC (1,0)
   ) ;

--------------------------------------------------------
--  DDL for Table SP_INCIDENCIAS
--------------------------------------------------------

  CREATE TABLE "SP_INCIDENCIAS" 
   (    "COD_INCIDENCIA" NUMERIC (10,0), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "IND_BLOQUEO" NUMERIC (10,0) DEFAULT 0, 
    "IND_VISIBLE_CLIENTE" NUMERIC (1,0) DEFAULT 0, 
    "NUM_FACTINTERNO" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table SP_MENSAJES
--------------------------------------------------------

  CREATE TABLE "SP_MENSAJES" 
   (    "COD_MENSAJE" NUMERIC (10,0), 
    "TXT_MENSAJE" VARCHAR(160 )
   ) ;

--------------------------------------------------------
--  DDL for Table REL_DIVISION_MUNICIPIO
--------------------------------------------------------

  CREATE TABLE "REL_DIVISION_MUNICIPIO" 
   (    "ID_DIVISION_MUNICIPIO" NUMERIC (10,0), 
    "LETRA_DIVISION" VARCHAR(10 ), 
    "DES_DIVISION" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table BI_CLIENTES_DESCUENTOS
--------------------------------------------------------

  CREATE TABLE "BI_CLIENTES_DESCUENTOS" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_AGRUPACION" NUMERIC (10,0), 
    "COD_CONCEPTO" NUMERIC (10,0), 
    "NUM_CONTADOR_DESC" NUMERIC (10,0), 
    "NUM_CONTADOR_ORIG" NUMERIC (10,0), 
    "NUM_CICLOS_APLICAR_SERVICIO" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table BI_GRPSERVICIO_CONCEPTO
--------------------------------------------------------

  CREATE TABLE "BI_GRPSERVICIO_CONCEPTO" 
   (    "COD_CONCEPTO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "COD_GRPSERVICIO" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_CLASES_TARIFA
--------------------------------------------------------

  CREATE TABLE "RA_CLASES_TARIFA" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_CARRIER" NUMERIC (3,0), 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "COD_OPEMOVIL" NUMERIC (3,0), 
    "COD_PAIS" VARCHAR(3 ), 
    "COD_VIGENCIA" NUMERIC (2,0), 
    "COD_TARIFA" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_TIPREGISTRO" NUMERIC (2,0), 
    "COD_NRN" VARCHAR(3 )
   ) ;

   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_LLAMADAS_ENTRANTES
--------------------------------------------------------

  CREATE TABLE "RA_LLAMADAS_ENTRANTES" 
   (    "COD_CARRIER" NUMERIC (3,0), 
    "NUM_BLOQUE" VARCHAR(9 ), 
    "FEC_INITASA" DATE, 
    "COD_ANOMALIA" NUMERIC (3,0), 
    "NUM_INTENTOSTAR" NUMERIC (2,0), 
    "IND_MODOANOMALIA" NUMERIC (1,0), 
    "HOR_INICIO" VARCHAR(6 ), 
    "TIE_DURACION" VARCHAR(6 ) DEFAULT 000000, 
    "IND_NUMEROS" NUMERIC (1,0), 
    "NUM_MOVIL1" VARCHAR(18 ), 
    "NUM_MOVIL2" VARCHAR(18 ), 
    "NUM_CALLTYPE" NUMERIC (2,0) DEFAULT 0, 
    "TXT_NRN" VARCHAR(3 ), 
    "COD_TARIFA" VARCHAR(100 ), 
    "TXT_ORIGEN" VARCHAR(200 )
   ) ;

--------------------------------------------------------
--  DDL for Table GE_MOTIVOS_OPER
--------------------------------------------------------

  CREATE TABLE "GE_MOTIVOS_OPER" 
   (    "COD_MOTIVO" NUMERIC (10,0), 
    "COD_OPERACION" NUMERIC (10,0), 
    "TXT_MOTIVO" VARCHAR(100 )
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table BI_CARGOS
--------------------------------------------------------

  CREATE TABLE "BI_CARGOS" 
   (    "NUM_EJECUCION" NUMERIC (10,0), 
    "NUM_CARGO" NUMERIC (10,0), 
    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_ABONADO" NUMERIC (10,0), 
    "COD_CONCEPTO" NUMERIC (10,0), 
    "COD_MODULO" NUMERIC (10,0), 
    "NUM_UNIDADES" NUMERIC (10,0) DEFAULT 1, 
    "IMP_CARGO" NUMERIC (14,4), 
    "FEC_CARGOS" DATE DEFAULT SYSDATE, 
    "NUM_FACTINTERNO" NUMERIC (10,0) DEFAULT 0, 
    "COD_PERIODO" NUMERIC (10,0), 
    "COD_CTODTO" NUMERIC (10,0), 
    "TIP_DTO" VARCHAR(1 ), 
    "VAL_DTO" NUMERIC (14,4), 
    "NOM_USUARORA" VARCHAR(30 ) DEFAULT USER, 
    "IND_FACTURABLE" NUMERIC (1,0) DEFAULT 1, 
    "COD_CONCEPTOREL" NUMERIC (10,0), 
    "IND_DEBE" NUMERIC (1,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "TXT_CONCEPTO" VARCHAR(100 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_CALL_CALLES
--------------------------------------------------------

  CREATE TABLE "CC_CALL_CALLES" 
   (    "TXT_CALLE" VARCHAR(255 )
   ) ;

--------------------------------------------------------
--  DDL for Table BI_FACTURA_CONCEPTO
--------------------------------------------------------

  CREATE TABLE "BI_FACTURA_CONCEPTO" 
   (    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "IND_ORDEN" NUMERIC (6,0), 
    "COD_CONCEPTO" NUMERIC (4,0), 
    "COD_TIPLLAMADA" NUMERIC (2,0) DEFAULT 0, 
    "TIP_CONCEPTO" NUMERIC (2,0), 
    "DES_CONCEPTO" VARCHAR(150 ), 
    "COD_PRODUCTO" NUMERIC (1,0), 
    "COD_ABONADO" NUMERIC (8,0), 
    "NUM_UNIDADES" NUMERIC (4,0), 
    "IND_FACTURABLE" NUMERIC (1,0), 
    "FEC_VALOR" DATE, 
    "FEC_EFECTIVIDAD" DATE, 
    "IMP_CONCEPTO" NUMERIC (15,5), 
    "IMP_FACTURABLE" NUMERIC (15,5), 
    "COD_PROVINCIA" NUMERIC (10,0), 
    "COD_ZONAIMPOSITIVA" NUMERIC (10,0), 
    "COD_GRPSERVICIO" NUMERIC (10,0), 
    "FLAG_DTO" NUMERIC (1,0), 
    "VAL_DTO" NUMERIC (15,5), 
    "TIP_DTO" NUMERIC (1,0), 
    "FLAG_IMPTO" NUMERIC (1,0), 
    "TIP_IMPUESTO" NUMERIC (2,0), 
    "PRC_IMPUESTO" NUMERIC (5,2), 
    "IND_ORDENREL" NUMERIC (6,0), 
    "IND_FACTURA" NUMERIC (1,0), 
    "IND_COBROS" NUMERIC (1,0), 
    "IND_CONTABLE" NUMERIC (1,0), 
    "COD_CONCEPTOREL" NUMERIC (4,0), 
    "OPT_CARGOS" NUMERIC (1,0), 
    "OPT_SERVICIOS" NUMERIC (1,0), 
    "OPT_ABONOS" NUMERIC (1,0), 
    "OPT_TRAFICO" NUMERIC (1,0), 
    "IND_DEBE" NUMERIC (1,0), 
    "TXT_RELACION" VARCHAR(4000 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_CONCEPTO2" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "TXT_RELACION_2" VARCHAR(4000 )
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table SP_INCIDENCIAS_ATRIBUTOS
--------------------------------------------------------

  CREATE TABLE "SP_INCIDENCIAS_ATRIBUTOS" 
   (    "COD_INCIDENCIA" NUMERIC (10,0), 
    "COD_SEQ" NUMERIC (10,0), 
    "COD_ATRIBUTO_INCIDENCIA" NUMERIC (10,0), 
    "TXT_VALOR" VARCHAR(30 )
   ) ;

--------------------------------------------------------
--  DDL for Table RA_NUMMOVIL
--------------------------------------------------------

  CREATE TABLE "RA_NUMMOVIL" 
   (    "COD_OPEMOVIL" NUMERIC (5,0), 
    "IND_ORDEN" NUMERIC (5,0), 
    "TIP_TERMINAL" VARCHAR(50 ), 
    "NUM_DESDE" VARCHAR(9 ), 
    "NUM_HASTA" VARCHAR(9 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_CONTROL
--------------------------------------------------------

  CREATE TABLE "RA_CONTROL" 
   (    "NUM_BLOQUE" VARCHAR(9 ), 
    "FEC_SISTEMA" DATE, 
    "NOM_FICHERO" VARCHAR(80 ), 
    "TIP_EJECUCION" NUMERIC (1,0), 
    "MOD_EJECUCION" NUMERIC (1,0), 
    "COD_PRODUCTO" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table GE_BANCOS
--------------------------------------------------------

  CREATE TABLE "GE_BANCOS" 
   (    "COD_BANCO" VARCHAR(10 ), 
    "TXT_DESCRIPCION" VARCHAR(100 )
   ) ;

--------------------------------------------------------
--  DDL for Table CC_ARTICULOS
--------------------------------------------------------

  CREATE TABLE "CC_ARTICULOS" 
   (    "COD_ARTICULO" NUMERIC (10,0), 
    "TXT_ARTICULO" VARCHAR(100 ), 
    "TXT_MARCA" VARCHAR(100 ), 
    "TXT_MODELO" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_SNMP" NUMERIC (1,0) DEFAULT 0, 
    "TXT_COMUNIDAD" VARCHAR(100 ), 
    "TXT_VERSION_SNMP" NUMERIC (2,0), 
    "TXT_JS_VALIDA" VARCHAR(100 )
   ) ;

   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_NUMINTERNACIONAL
--------------------------------------------------------

  CREATE TABLE "RA_NUMINTERNACIONAL" 
   (    "COD_PAIS" NUMERIC (10,0), 
    "IND_ORDEN" NUMERIC (5,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_TARIFA" VARCHAR(100 ) DEFAULT 'a', 
    "TXT_PREFIJO" NUMERIC  DEFAULT -1, 
    "TXT_DESTINO" VARCHAR(250 ), 
    "COD_CARRIER" NUMERIC (10,0) DEFAULT -1
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table CC_TIPO_DIRECCION
--------------------------------------------------------

  CREATE TABLE "CC_TIPO_DIRECCION" 
   (    "COD_TIPO_DIRECCION" NUMERIC (10,0), 
    "TXT_TIPO_DIRECCION" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table BI_CICLOS
--------------------------------------------------------

  CREATE TABLE "BI_CICLOS" 
   (    "COD_CICLO" NUMERIC (10,0), 
    "DES_CICLO" VARCHAR(100 ), 
    "IND_PERIODICIDAD" VARCHAR(2 ), 
    "COD_EMPRESA" NUMERIC (10,0) DEFAULT NULL
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table GS_PARAM
--------------------------------------------------------

  CREATE TABLE "GS_PARAM" 
   (    "ID" VARCHAR(50 ), 
    "VALUE" VARCHAR(200 ), 
    "TIPO" NUMERIC (1,0) DEFAULT 1, 
    "TOKEN" VARCHAR(20 ) DEFAULT ',', 
    "DESCRIPCION" VARCHAR(500 )
   ) ;

   

--------------------------------------------------------
--  DDL for Table RA_ACUMULADO
--------------------------------------------------------

  CREATE TABLE "RA_ACUMULADO" 
   (    "COD_ABONADO" NUMERIC (8,0), 
    "COD_PERIODO" NUMERIC (10,0), 
    "COD_OPERADOR" NUMERIC (3,0), 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "COD_FRANCONS" VARCHAR(3 ), 
    "COD_FRANHORASOC" NUMERIC (3,0), 
    "TIP_MINUTO" VARCHAR(1 ), 
    "NUM_FACTINTERNO" NUMERIC (10,0), 
    "COD_CLIENTE" NUMERIC (8,0), 
    "NUM_LLAMADAS" NUMERIC (7,0), 
    "NUM_SEGUNDOS" NUMERIC (9,0), 
    "IMP_LLAMADA" NUMERIC (13,5), 
    "DUR_LLAMADA2" NUMERIC (10,5)
   ) ;

   
   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_CLASES_TARIFA_VENTA
--------------------------------------------------------

  CREATE TABLE "RA_CLASES_TARIFA_VENTA" 
   (    "COD_PLANTARIF" VARCHAR(3 ), 
    "COD_TARIFA_VENTA" VARCHAR(101 ), 
    "COD_TARIFA_COSTE" VARCHAR(101 ), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE
   ) ;

--------------------------------------------------------
--  DDL for Table RA_CONCEPFACT
--------------------------------------------------------

  CREATE TABLE "RA_CONCEPFACT" 
   (    "COD_CARRIER" NUMERIC (3,0), 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "COD_FRANCONS" VARCHAR(3 ), 
    "COD_FRANHORASOC" NUMERIC (3,0), 
    "TIP_MINUTO" VARCHAR(1 ), 
    "COD_CONCEPTO" NUMERIC (10,0), 
    "COD_PRODUCTO" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_FORMATO
--------------------------------------------------------

  CREATE TABLE "RA_FORMATO" 
   (    "COD_FORMATO" VARCHAR(3 ), 
    "DES_FORMATO" VARCHAR(35 ), 
    "IND_SEPARADOR" VARCHAR(1 ), 
    "NUM_LONGITUD" NUMERIC (3,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "TXT_TSM" VARCHAR(50 ), 
    "TXT_AMENA" VARCHAR(50 ), 
    "TXT_AIRTEL" VARCHAR(50 ), 
    "COD_TSM" NUMERIC (10,0), 
    "COD_AMENA" NUMERIC (10,0), 
    "COD_AIRTEL" NUMERIC (10,0), 
    "NUM_REGISTROS" NUMERIC (10,0)
   ) ;

   
   
   
   
   

--------------------------------------------------------
--  DDL for Table MK_AGRUPACIONES_DESCUENTOS
--------------------------------------------------------

  CREATE TABLE "MK_AGRUPACIONES_DESCUENTOS" 
   (    "COD_AGRUPACION" NUMERIC (10,0), 
    "COD_CUADRANTE" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "NUM_CICLOS_DESC" NUMERIC (10,0) DEFAULT 1, 
    "NUM_CICLOS_APLICAR" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_FORMATOFICH
--------------------------------------------------------

  CREATE TABLE "RA_FORMATOFICH" 
   (    "COD_FORMATO" VARCHAR(3 ), 
    "IND_ORDEN" NUMERIC (2,0), 
    "DES_CAMPO" VARCHAR(50 ), 
    "NUM_LONGITUD" NUMERIC (2,0), 
    "IND_ORDENUNI" NUMERIC (2,0), 
    "DES_FORMATO" VARCHAR(25 ), 
    "IND_REDONDEO" NUMERIC (1,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table GE_LOCALIDAD
--------------------------------------------------------

  CREATE TABLE "GE_LOCALIDAD" 
   (    "COD_PAIS" NUMERIC (10,0), 
    "COD_PROVINCIA" NUMERIC (10,0), 
    "COD_LOCALIDAD" NUMERIC (10,0), 
    "TXT_LOCALIDAD" VARCHAR(100 ), 
    "COD_POSTAL" VARCHAR(100 ) DEFAULT '0'
   ) ;

--------------------------------------------------------
--  DDL for Table BI_ZONAIMPOSITIVA_PROVINCIA
--------------------------------------------------------

  CREATE TABLE "BI_ZONAIMPOSITIVA_PROVINCIA" 
   (    "COD_PROVINCIA" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "COD_ZONAIMPOSITIVA" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_IV_DATOSGENERALES
--------------------------------------------------------

  CREATE TABLE "CC_IV_DATOSGENERALES" 
   (    "COD_ALMACEN_DEFECTO" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_OPERADOR
--------------------------------------------------------

  CREATE TABLE "RA_OPERADOR" 
   (    "COD_OPERADOR" NUMERIC (10,0), 
    "TXT_OPERADOR" VARCHAR(255 )
   ) ;

--------------------------------------------------------
--  DDL for Table GE_PRODUCTO
--------------------------------------------------------

  CREATE TABLE "GE_PRODUCTO" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "DES_PRODUCTO" VARCHAR(100 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table CC_GRP_IMPRESION
--------------------------------------------------------

  CREATE TABLE "CC_GRP_IMPRESION" 
   (    "COD_GRP_IMPRESION" NUMERIC (10,0), 
    "TXT_GRP_IMPRESION" VARCHAR(100 ), 
    "IND_DEFECTO" NUMERIC (3,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table BI_ANOMALIA
--------------------------------------------------------

  CREATE TABLE "BI_ANOMALIA" 
   (    "COD_ANOMALIA" NUMERIC (10,0), 
    "DES_ANOMALIA" VARCHAR(100 )
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table SP_ASIGNACIONES
--------------------------------------------------------

  CREATE TABLE "SP_ASIGNACIONES" 
   (    "COD_ASIGNACION" NUMERIC (10,0), 
    "TXT_NOMBRE" VARCHAR(100 ), 
    "TXT_EMAIL_AVISO" VARCHAR(100 ), 
    "COD_RESPONSABLE" NUMERIC (10,0)
   ) ;

   
   
   
   
   

--------------------------------------------------------
--  DDL for Table REL_CALLES
--------------------------------------------------------

  CREATE TABLE "REL_CALLES" 
   (    "CALLEID" NUMERIC (10,0), 
    "LETRA" VARCHAR(10 ), 
    "NUMERO" NUMERIC (10,0), 
    "NOMBRECALLE" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table CC_CAT_CLIENTE
--------------------------------------------------------

  CREATE TABLE "CC_CAT_CLIENTE" 
   (    "COD_CAT_CLIENTE" NUMERIC (10,0), 
    "TXT_CAT_CLIENTE" VARCHAR(100 ), 
    "IND_DEFECTO" NUMERIC (3,0), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "TXT_FICHERO" VARCHAR(500 )
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table RA_MK_BOLSAS
--------------------------------------------------------

  CREATE TABLE "RA_MK_BOLSAS" 
   (    "COD_BOLSA" NUMERIC (10,0), 
    "NUM_MINUTOS" NUMERIC (10,0), 
    "IMP_CONSUMOMINIMO" NUMERIC (10,5)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_TIPDIA
--------------------------------------------------------

  CREATE TABLE "RA_TIPDIA" 
   (    "COD_TIPDIA" VARCHAR(2 ), 
    "DES_TIPDIA" VARCHAR(35 ), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table CC_CLIENTE_BLOQUEO
--------------------------------------------------------

  CREATE TABLE "CC_CLIENTE_BLOQUEO" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "COD_TIPO_BLOQUEO" NUMERIC (10,0), 
    "FEC_ALTA" DATE DEFAULT SYSDATE, 
    "USUARIO" VARCHAR(200 )
   ) ;

   

--------------------------------------------------------
--  DDL for Table REL_PLANTABLOQUE
--------------------------------------------------------

  CREATE TABLE "REL_PLANTABLOQUE" 
   (    "NUM_PLANTA" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table GE_QUERY_CONTROL
--------------------------------------------------------

  CREATE TABLE "GE_QUERY_CONTROL" 
   (    "TXT_TABLA" VARCHAR(200 )
   ) ;

   

--------------------------------------------------------
--  DDL for Table BI_CLIENTES_DELEGADOS
--------------------------------------------------------

  CREATE TABLE "BI_CLIENTES_DELEGADOS" 
   (    "COD_CLIENTE" NUMERIC (10,0), 
    "FEC_DESDE" DATE, 
    "FEC_HASTA" DATE, 
    "IMP_CARGO" NUMERIC (15,5), 
    "TXT_DESCRIPCION" VARCHAR(100 )
   ) ;

--------------------------------------------------------
--  DDL for Table RA_ASIG_IMPORTES
--------------------------------------------------------

  CREATE TABLE "RA_ASIG_IMPORTES" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_PLANTARIF" VARCHAR(3 ), 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "COD_FRANHORASOC" NUMERIC (3,0), 
    "COD_TARIFA" VARCHAR(100 ), 
    "COD_FRANCONS" VARCHAR(3 ), 
    "COD_VIGENCIA" NUMERIC (2,0), 
    "IMP_FRACCION" NUMERIC (15,5), 
    "IMP_FRACCION2" NUMERIC (15,5), 
    "COD_EMPRESA" NUMERIC (10,0), 
    "COD_TIP_IMPORTE" NUMERIC (10,0), 
    "COD_FRACCION_TARIFA" NUMERIC (10,0) DEFAULT 1, 
    "NUM_PORCENT_VENTA" NUMERIC (15,5) DEFAULT 0
   ) ;

   
   
   
   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table RA_VIGENCIAIMPORTES
--------------------------------------------------------

  CREATE TABLE "RA_VIGENCIAIMPORTES" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "COD_PLANTARIF" VARCHAR(3 ), 
    "COD_TIPLLAMADA" NUMERIC (2,0), 
    "COD_VIGENCIA" NUMERIC (2,0), 
    "FEC_VIGENCIA" DATE, 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table CC_CALLEJERO
--------------------------------------------------------

  CREATE TABLE "CC_CALLEJERO" 
   (    "COD_CALLEJERO" VARCHAR(30 ), 
    "COD_VIA" VARCHAR(5 ), 
    "TXT_NOMBREVIA" VARCHAR(25 ), 
    "TXT_PRIMERNUMEROPOLICIA" VARCHAR(4 ), 
    "TXT_PRIMERALETRA" VARCHAR(1 ), 
    "TXT_SEGUNDONUMEROPOLICIA" VARCHAR(4 ), 
    "TXT_SEGUNDALETRA" VARCHAR(1 ), 
    "NUM_KILOMETRO" VARCHAR(6 ), 
    "TXT_BLOQUE" VARCHAR(4 ), 
    "TXT_ESCALERA" VARCHAR(2 ), 
    "TXT_PLANTA" VARCHAR(3 ), 
    "TXT_PUERTA" VARCHAR(3 ), 
    "TXT_CODPOSTAL" VARCHAR(5 ), 
    "TXT_TIPO" VARCHAR(1 ), 
    "TXT_X" VARCHAR(10 ), 
    "TXT_Y" VARCHAR(10 ), 
    "TXT_COOR" VARCHAR(10 ), 
    "TXT_X2" VARCHAR(15 ), 
    "TXT_Y2" VARCHAR(15 ), 
    "COD_LOCALIDAD" NUMERIC (10,0)
   ) ;

--------------------------------------------------------
--  DDL for Table RA_TIPREDONDEO
--------------------------------------------------------

  CREATE TABLE "RA_TIPREDONDEO" 
   (    "COD_PRODUCTO" NUMERIC (10,0), 
    "TIP_REDONDEO" VARCHAR(5 ), 
    "DES_TIPREDONDEO" VARCHAR(30 ), 
    "SEG_GRATUITOS" NUMERIC (4,0), 
    "SEG_MINIMOS" NUMERIC (4,0), 
    "IND_REDONDEO" NUMERIC (1,0), 
    "SEG_IMPORTE" NUMERIC (15,5), 
    "NUM_FRACCION" NUMERIC (2,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table CO_DATOSGENERALES
--------------------------------------------------------

  CREATE TABLE "CO_DATOSGENERALES" 
   (    "COD_CONCEPTO_PAGO" NUMERIC (10,0), 
    "COD_CONCEPTO_NOTA_CREDITO" NUMERIC (10,0) DEFAULT 1, 
    "NUM_DIAS_GENERACION_BANCO" NUMERIC (2,0) DEFAULT 0, 
    "IMP_UMBRAL_MINIMO_CANCELACION" NUMERIC (14,4) DEFAULT 0, 
    "COD_EMPRESA" NUMERIC (10,0), 
    "IND_SUFIJO_ENVIO" VARCHAR(3 ), 
    "TXT_PRESENTADOR" VARCHAR(40 ), 
    "COD_OFICINA_N19" NUMERIC (4,0) DEFAULT 0, 
    "COD_BANCO_N19" NUMERIC (4,0) DEFAULT 0, 
    "IND_CREACION_N19_VARIOS" NUMERIC (10,0) DEFAULT 0, 
    "IND_FISCAL" VARCHAR(20 ), 
    "IND_PAGOMANUAL_COBRADO" NUMERIC (1,0) DEFAULT 0, 
    "COD_CONCEPTO_TRAFICO" NUMERIC (10,0), 
    "COD_CONCEPTO_TRAFICO_IMP" NUMERIC (10,0), 
    "FEC_RECURSIVIDAD" DATE DEFAULT SYSDATE, 
    "IND_REMESAR_DEVN19" NUMERIC (1,0) DEFAULT 0, 
    "IND_ANULAR_PAGOS_SUP" NUMERIC (1,0) DEFAULT 0, 
    "IND_ACOBRADOR_DEVOLUCION" NUMERIC (1,0) DEFAULT 0
   ) ;

   
   
   
   
   
   

--------------------------------------------------------
--  DDL for Table GE_TIPO_OPERACIONES_ABONADO
--------------------------------------------------------

  CREATE TABLE "GE_TIPO_OPERACIONES_ABONADO" 
   (    "COD_TIPO_OP_ABONADO" NUMERIC (10,0), 
    "DES_TIPO_OP_ABONADO" VARCHAR(100 )
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table MK_PAQUETE_AGRUPACIONES
--------------------------------------------------------

  CREATE TABLE "MK_PAQUETE_AGRUPACIONES" 
   (    "COD_PAQUETE" NUMERIC (10,0), 
    "COD_AGRUPACION" NUMERIC (10,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table REL_ESTADOS
--------------------------------------------------------

  CREATE TABLE "REL_ESTADOS" 
   (    "ESTADOID" NUMERIC (10,0), 
    "ESTADO" VARCHAR(50 )
   ) ;

--------------------------------------------------------
--  DDL for Table GE_PAIS
--------------------------------------------------------

  CREATE TABLE "GE_PAIS" 
   (    "COD_PAIS" NUMERIC (10,0), 
    "TXT_PAIS" VARCHAR(100 ), 
    "IND_DEFECTO" NUMERIC (3,0), 
    "COD_EMPRESA" NUMERIC (10,0)
   ) ;

   
   
   

--------------------------------------------------------
--  DDL for Table SP_RESULTADO_FINAL
--------------------------------------------------------

  CREATE TABLE "SP_RESULTADO_FINAL" 
   (    "COD_RESULTADO" NUMERIC (10,0), 
    "TXT_DESCRIPCION" VARCHAR(250 )
   ) ;

--------------------------------------------------------
--  DDL for Table SP_SNMP_ARTICULOS
--------------------------------------------------------

  CREATE TABLE "SP_SNMP_ARTICULOS" 
   (    "COD_ARTICULO" NUMERIC (10,0), 
    "TXT_OID" VARCHAR(250 ), 
    "TXT_DESCRIPCION" VARCHAR(250 ), 
    "TXT_DESCRIPCION_EXTENDIDA" VARCHAR(4000 ), 
    "IND_DEFECTO" NUMERIC (1,0) DEFAULT 0, 
    "IND_ORDEN" NUMERIC (10,0) DEFAULT 0, 
    "COD_ATRIBUTO" NUMERIC (10,0) DEFAULT 0, 
    "NUM_DIVIDE_RESULTADO" NUMERIC (10,5) DEFAULT 0, 
    "TXT_UNIDADES" VARCHAR(100 ), 
    "NUM_UMBRAL_MINIMO" NUMERIC (38,0) DEFAULT 0, 
    "NUM_UMBRAL_MAXIMO" NUMERIC (38,0) DEFAULT 0
   ) ;

   
   

--------------------------------------------------------
--  DDL for Table SP_SNMP_ARTICULOS_UMBRALES
--------------------------------------------------------

  CREATE TABLE "SP_SNMP_ARTICULOS_UMBRALES" 
   (    "COD_ARTICULO" NUMERIC (10,0), 
    "TXT_OID" VARCHAR(250 ), 
    "TXT_AGRUPACION" VARCHAR(250 ), 
    "NUM_UMBRAL_MINIMO" NUMERIC (38,0), 
    "NUM_UMBRAL_MAXIMO" NUMERIC (38,0), 
    "COD_SEQ" NUMERIC (10,0), 
    "COD_TIP_ALARMA" NUMERIC (10,0) DEFAULT 0
   ) ;

--------------------------------------------------------
--  DDL for Table SP_SNMP_HISTORICO_NET
--------------------------------------------------------

  CREATE TABLE "SP_SNMP_HISTORICO_NET" 
   (    "COD_ABONADO" NUMERIC (10,0), 
    "COD_ARTICULO" NUMERIC (10,0), 
    "COD_SEC" NUMERIC (10,0), 
    "COD_ATRIBUTO" NUMERIC (10,0), 
    "NUM_EJECUCION" NUMERIC (10,0), 
    "NUM_RESULTADO" NUMERIC (20,5), 
    "COD_ALARMA" NUMERIC (10,0), 
    "FEC_REALIZACION" DATE DEFAULT SYSDATE, 
    "TXT_OID" VARCHAR(500 )
   ) ;

--------------------------------------------------------
--  DDL for Table SP_TIPOS
--------------------------------------------------------

  CREATE TABLE "SP_TIPOS" 
   (    "COD_TIPO" NUMERIC (10,0), 
    "TXT_DESCRIPCION" VARCHAR(4000 ), 
    "TXT_POSIBILIDADES" VARCHAR(4000 )
   ) ;

   
   
   
   

--------------------------------------------------------
--  DDL for Table SP_TRABAJOS
--------------------------------------------------------

  CREATE TABLE "SP_TRABAJOS" 
   (    "COD_TRABAJOS" NUMERIC (10,0), 
    "TXT_DESCRIPCION" VARCHAR(255 ), 
    "IND_DEFECTO" NUMERIC (2,0), 
    "NUM_TIEMPO_PREDEFINIDO" NUMERIC (10,0) DEFAULT 30
   ) ;

