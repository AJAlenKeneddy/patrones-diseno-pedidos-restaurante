"""Mini generador de WordprocessingML (solo biblioteca estándar).

Toma la plantilla de carátula UTP (.dotx), la convierte en .docx cambiando el content type,
rellena los campos y agrega el cuerpo del informe al final.
"""
import re
import struct
import zipfile
from pathlib import Path
from xml.sax.saxutils import escape

W_NS = 'xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"'
EMU_POR_CM = 360000
ANCHO_UTIL_CM = 16.0
ALTO_MAX_CM = 20.5

ROJO_UTP = "C10230"
AZUL = "1F3864"


def esc(texto):
    return escape(texto, {'"': "&quot;"})


# ----------------------------------------------------------------------------- estilos
ESTILOS = f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles {W_NS}>
<w:docDefaults>
 <w:rPrDefault><w:rPr><w:rFonts w:ascii="Calibri" w:hAnsi="Calibri" w:eastAsia="Calibri" w:cs="Calibri"/><w:sz w:val="22"/><w:szCs w:val="22"/><w:lang w:val="es-PE"/></w:rPr></w:rPrDefault>
 <w:pPrDefault><w:pPr><w:spacing w:after="120" w:line="276" w:lineRule="auto"/></w:pPr></w:pPrDefault>
</w:docDefaults>
<w:style w:type="paragraph" w:default="1" w:styleId="Normal"><w:name w:val="Normal"/><w:qFormat/><w:pPr><w:jc w:val="both"/></w:pPr></w:style>
<w:style w:type="character" w:default="1" w:styleId="DefaultParagraphFont"><w:name w:val="Default Paragraph Font"/><w:uiPriority w:val="1"/><w:semiHidden/></w:style>
<w:style w:type="table" w:default="1" w:styleId="TableNormal"><w:name w:val="Normal Table"/><w:semiHidden/><w:tblPr><w:tblInd w:w="0" w:type="dxa"/><w:tblCellMar><w:top w:w="0" w:type="dxa"/><w:left w:w="108" w:type="dxa"/><w:bottom w:w="0" w:type="dxa"/><w:right w:w="108" w:type="dxa"/></w:tblCellMar></w:tblPr></w:style>
<w:style w:type="numbering" w:default="1" w:styleId="NoList"><w:name w:val="No List"/><w:semiHidden/></w:style>
<w:style w:type="paragraph" w:styleId="Title"><w:name w:val="Title"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:qFormat/><w:pPr><w:jc w:val="center"/><w:spacing w:before="0" w:after="240"/></w:pPr><w:rPr><w:b/><w:color w:val="{AZUL}"/><w:sz w:val="36"/><w:szCs w:val="36"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="Heading1"><w:name w:val="heading 1"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:qFormat/><w:pPr><w:keepNext/><w:keepLines/><w:pBdr><w:bottom w:val="single" w:sz="8" w:space="4" w:color="{ROJO_UTP}"/></w:pBdr><w:spacing w:before="360" w:after="200"/><w:jc w:val="left"/><w:outlineLvl w:val="0"/></w:pPr><w:rPr><w:b/><w:color w:val="{AZUL}"/><w:sz w:val="30"/><w:szCs w:val="30"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="Heading2"><w:name w:val="heading 2"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:qFormat/><w:pPr><w:keepNext/><w:keepLines/><w:spacing w:before="280" w:after="120"/><w:jc w:val="left"/><w:outlineLvl w:val="1"/></w:pPr><w:rPr><w:b/><w:color w:val="{ROJO_UTP}"/><w:sz w:val="26"/><w:szCs w:val="26"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="Heading3"><w:name w:val="heading 3"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:qFormat/><w:pPr><w:keepNext/><w:keepLines/><w:spacing w:before="220" w:after="80"/><w:jc w:val="left"/><w:outlineLvl w:val="2"/></w:pPr><w:rPr><w:b/><w:color w:val="{AZUL}"/><w:sz w:val="23"/><w:szCs w:val="23"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="Etiqueta"><w:name w:val="Etiqueta"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:qFormat/><w:pPr><w:keepNext/><w:spacing w:before="120" w:after="40"/></w:pPr><w:rPr><w:b/><w:color w:val="404040"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="TOCHeading"><w:name w:val="TOC Heading"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:pPr><w:pBdr><w:bottom w:val="single" w:sz="8" w:space="4" w:color="{ROJO_UTP}"/></w:pBdr><w:spacing w:before="0" w:after="240"/></w:pPr><w:rPr><w:b/><w:color w:val="{AZUL}"/><w:sz w:val="30"/><w:szCs w:val="30"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="TOC1"><w:name w:val="toc 1"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:uiPriority w:val="39"/><w:pPr><w:tabs><w:tab w:val="right" w:leader="dot" w:pos="9350"/></w:tabs><w:spacing w:before="80" w:after="0"/><w:jc w:val="left"/></w:pPr><w:rPr><w:b/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="TOC2"><w:name w:val="toc 2"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:uiPriority w:val="39"/><w:pPr><w:tabs><w:tab w:val="right" w:leader="dot" w:pos="9350"/></w:tabs><w:spacing w:after="0"/><w:ind w:left="240"/><w:jc w:val="left"/></w:pPr></w:style>
<w:style w:type="paragraph" w:styleId="TOC3"><w:name w:val="toc 3"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:uiPriority w:val="39"/><w:pPr><w:tabs><w:tab w:val="right" w:leader="dot" w:pos="9350"/></w:tabs><w:spacing w:after="0" w:line="252" w:lineRule="auto"/><w:ind w:left="480"/><w:jc w:val="left"/></w:pPr><w:rPr><w:sz w:val="20"/><w:szCs w:val="20"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="Caption"><w:name w:val="caption"/><w:basedOn w:val="Normal"/><w:next w:val="Normal"/><w:qFormat/><w:pPr><w:jc w:val="center"/><w:spacing w:before="60" w:after="200"/></w:pPr><w:rPr><w:i/><w:color w:val="595959"/><w:sz w:val="19"/><w:szCs w:val="19"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="Codigo"><w:name w:val="Codigo"/><w:basedOn w:val="Normal"/><w:qFormat/><w:pPr><w:keepLines/><w:pBdr><w:top w:val="single" w:sz="4" w:space="4" w:color="D0D7DE"/><w:left w:val="single" w:sz="18" w:space="6" w:color="{ROJO_UTP}"/><w:bottom w:val="single" w:sz="4" w:space="4" w:color="D0D7DE"/><w:right w:val="single" w:sz="4" w:space="4" w:color="D0D7DE"/></w:pBdr><w:shd w:val="clear" w:color="auto" w:fill="F6F8FA"/><w:spacing w:before="0" w:after="0" w:line="240" w:lineRule="auto"/><w:ind w:left="200" w:right="120"/><w:jc w:val="left"/></w:pPr><w:rPr><w:rFonts w:ascii="Consolas" w:hAnsi="Consolas" w:cs="Consolas"/><w:sz w:val="17"/><w:szCs w:val="17"/></w:rPr></w:style>
<w:style w:type="character" w:styleId="CodigoLinea"><w:name w:val="Codigo en linea"/><w:rPr><w:rFonts w:ascii="Consolas" w:hAnsi="Consolas" w:cs="Consolas"/><w:color w:val="9C1F3A"/><w:sz w:val="20"/><w:szCs w:val="20"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="ListParagraph"><w:name w:val="List Paragraph"/><w:basedOn w:val="Normal"/><w:qFormat/><w:pPr><w:spacing w:after="60"/><w:ind w:left="720"/></w:pPr></w:style>
<w:style w:type="paragraph" w:styleId="Referencia"><w:name w:val="Referencia"/><w:basedOn w:val="Normal"/><w:pPr><w:ind w:left="720" w:hanging="720"/><w:jc w:val="left"/></w:pPr></w:style>
<w:style w:type="paragraph" w:styleId="Tabla"><w:name w:val="Texto tabla"/><w:basedOn w:val="Normal"/><w:pPr><w:spacing w:before="20" w:after="20" w:line="240" w:lineRule="auto"/><w:jc w:val="left"/></w:pPr><w:rPr><w:sz w:val="19"/><w:szCs w:val="19"/></w:rPr></w:style>
<w:style w:type="character" w:styleId="Hyperlink"><w:name w:val="Hyperlink"/><w:uiPriority w:val="99"/><w:unhideWhenUsed/><w:rPr><w:color w:val="0563C1"/><w:u w:val="single"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="FootnoteText"><w:name w:val="footnote text"/><w:basedOn w:val="Normal"/><w:pPr><w:spacing w:after="0" w:line="240" w:lineRule="auto"/></w:pPr><w:rPr><w:sz w:val="20"/><w:szCs w:val="20"/></w:rPr></w:style>
<w:style w:type="character" w:styleId="FootnoteReference"><w:name w:val="footnote reference"/><w:rPr><w:vertAlign w:val="superscript"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="EndnoteText"><w:name w:val="endnote text"/><w:basedOn w:val="Normal"/><w:pPr><w:spacing w:after="0" w:line="240" w:lineRule="auto"/></w:pPr><w:rPr><w:sz w:val="20"/><w:szCs w:val="20"/></w:rPr></w:style>
<w:style w:type="character" w:styleId="EndnoteReference"><w:name w:val="endnote reference"/><w:rPr><w:vertAlign w:val="superscript"/></w:rPr></w:style>
</w:styles>"""

NUMERACION = f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:numbering {W_NS}>
<w:abstractNum w:abstractNumId="0"><w:multiLevelType w:val="hybridMultilevel"/>
 <w:lvl w:ilvl="0"><w:start w:val="1"/><w:numFmt w:val="bullet"/><w:lvlText w:val="&#8226;"/><w:lvlJc w:val="left"/><w:pPr><w:ind w:left="720" w:hanging="360"/></w:pPr><w:rPr><w:rFonts w:ascii="Calibri" w:hAnsi="Calibri"/><w:color w:val="{ROJO_UTP}"/></w:rPr></w:lvl>
 <w:lvl w:ilvl="1"><w:start w:val="1"/><w:numFmt w:val="bullet"/><w:lvlText w:val="&#8211;"/><w:lvlJc w:val="left"/><w:pPr><w:ind w:left="1440" w:hanging="360"/></w:pPr></w:lvl>
</w:abstractNum>
<w:abstractNum w:abstractNumId="1"><w:multiLevelType w:val="hybridMultilevel"/>
 <w:lvl w:ilvl="0"><w:start w:val="1"/><w:numFmt w:val="decimal"/><w:lvlText w:val="%1."/><w:lvlJc w:val="left"/><w:pPr><w:ind w:left="720" w:hanging="360"/></w:pPr><w:rPr><w:b/><w:color w:val="{AZUL}"/></w:rPr></w:lvl>
</w:abstractNum>
<w:num w:numId="1"><w:abstractNumId w:val="0"/></w:num>
<w:num w:numId="2"><w:abstractNumId w:val="1"/></w:num>
</w:numbering>"""


# ----------------------------------------------------------------------------- documento
class Documento:
    def __init__(self):
        self.partes = []
        self.imagenes = []          # (rId, nombre_en_media, bytes)
        self.enlaces = []           # (rId, url)
        self._id_dibujo = 100
        self.n_figura = 0
        self.n_codigo = 0
        self.n_tabla = 0
        self._num_lista = 2          # numId para listas numeradas (cada lista reinicia)
        self.listas_numeradas = []

    # ------------------------------------------------------------- texto en línea
    def _runs(self, texto, extra_rpr=""):
        """Convierte **negrita**, *cursiva*, `código` y [texto](url) en runs."""
        salida = []
        patron = re.compile(r"(\*\*.+?\*\*|\*[^*]+?\*|`.+?`|\[[^\]]+\]\([^)]+\))")
        for trozo in patron.split(texto):
            if not trozo:
                continue
            if trozo.startswith("**") and trozo.endswith("**"):
                salida.append(self._run(trozo[2:-2], "<w:b/>" + extra_rpr))
            elif trozo.startswith("*") and trozo.endswith("*") and len(trozo) > 2:
                salida.append(self._run(trozo[1:-1], "<w:i/>" + extra_rpr))
            elif trozo.startswith("`") and trozo.endswith("`"):
                salida.append(self._run(trozo[1:-1], '<w:rStyle w:val="CodigoLinea"/>' + extra_rpr))
            elif trozo.startswith("["):
                m = re.match(r"\[([^\]]+)\]\(([^)]+)\)", trozo)
                salida.append(self.enlace(m.group(1), m.group(2)))
            else:
                salida.append(self._run(trozo, extra_rpr))
        return "".join(salida)

    @staticmethod
    def _run(texto, rpr=""):
        rpr_xml = f"<w:rPr>{rpr}</w:rPr>" if rpr else ""
        return f'<w:r>{rpr_xml}<w:t xml:space="preserve">{esc(texto)}</w:t></w:r>'

    def enlace(self, texto, url):
        rid = f"rIdLink{len(self.enlaces) + 1}"
        self.enlaces.append((rid, url))
        return (f'<w:hyperlink r:id="{rid}" w:history="1"><w:r><w:rPr><w:rStyle w:val="Hyperlink"/></w:rPr>'
                f'<w:t xml:space="preserve">{esc(texto)}</w:t></w:r></w:hyperlink>')

    # ------------------------------------------------------------- bloques
    def p(self, texto, estilo=None, alinear=None, extra_ppr=""):
        ppr = ""
        if estilo:
            ppr += f'<w:pStyle w:val="{estilo}"/>'
        ppr += extra_ppr
        if alinear:
            ppr += f'<w:jc w:val="{alinear}"/>'
        self.partes.append(f"<w:p><w:pPr>{ppr}</w:pPr>{self._runs(texto)}</w:p>")

    def h1(self, texto, nueva_pagina=False):
        self.p(texto, "Heading1", extra_ppr="<w:pageBreakBefore/>" if nueva_pagina else "")

    def h2(self, texto):
        self.p(texto, "Heading2")

    def h3(self, texto):
        self.p(texto, "Heading3")

    def etiqueta(self, texto):
        self.p(texto, "Etiqueta")

    def vinetas(self, items):
        for item in items:
            self.partes.append(
                '<w:p><w:pPr><w:pStyle w:val="ListParagraph"/><w:numPr><w:ilvl w:val="0"/>'
                f'<w:numId w:val="1"/></w:numPr><w:jc w:val="left"/></w:pPr>{self._runs(item)}</w:p>')

    def numerada(self, items):
        self._num_lista += 1
        self.listas_numeradas.append(self._num_lista)
        for item in items:
            self.partes.append(
                '<w:p><w:pPr><w:pStyle w:val="ListParagraph"/><w:numPr><w:ilvl w:val="0"/>'
                f'<w:numId w:val="{self._num_lista}"/></w:numPr><w:jc w:val="left"/></w:pPr>{self._runs(item)}</w:p>')

    def codigo(self, texto, titulo):
        self.n_codigo += 1
        lineas = texto.strip("\n").split("\n")
        for i, linea in enumerate(lineas):
            keep = "<w:keepNext/>"
            self.partes.append(
                f'<w:p><w:pPr><w:pStyle w:val="Codigo"/>{keep}</w:pPr>'
                f'<w:r><w:t xml:space="preserve">{esc(linea) if linea else " "}</w:t></w:r></w:p>')
        self.p(f"Fragmento {self.n_codigo}. {titulo}", "Caption")

    def imagen(self, ruta, titulo, ancho_cm=ANCHO_UTIL_CM):
        datos = Path(ruta).read_bytes()
        ancho_px, alto_px = struct.unpack(">II", datos[16:24])
        ancho = min(ancho_cm, ANCHO_UTIL_CM)
        alto = ancho * alto_px / ancho_px
        if alto > ALTO_MAX_CM:
            alto = ALTO_MAX_CM
            ancho = alto * ancho_px / alto_px
        cx, cy = int(ancho * EMU_POR_CM), int(alto * EMU_POR_CM)
        rid = f"rIdImg{len(self.imagenes) + 1}"
        nombre = f"fig_{len(self.imagenes) + 1:02d}_{Path(ruta).name}"
        self.imagenes.append((rid, nombre, datos))
        self._id_dibujo += 1
        did = self._id_dibujo
        dibujo = (
            f'<w:r><w:drawing><wp:inline distT="0" distB="0" distL="0" distR="0"><wp:extent cx="{cx}" cy="{cy}"/>'
            f'<wp:effectExtent l="0" t="0" r="0" b="0"/><wp:docPr id="{did}" name="Figura {did}" descr="{esc(titulo)}"/>'
            '<wp:cNvGraphicFramePr><a:graphicFrameLocks xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" noChangeAspect="1"/></wp:cNvGraphicFramePr>'
            '<a:graphic xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"><a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">'
            f'<pic:pic xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture"><pic:nvPicPr><pic:cNvPr id="{did}" name="{nombre}"/><pic:cNvPicPr/></pic:nvPicPr>'
            f'<pic:blipFill><a:blip r:embed="{rid}"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill>'
            f'<pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="{cx}" cy="{cy}"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr>'
            '</pic:pic></a:graphicData></a:graphic></wp:inline></w:drawing></w:r>')
        self.partes.append(f'<w:p><w:pPr><w:keepNext/><w:spacing w:before="120" w:after="0"/><w:jc w:val="center"/></w:pPr>{dibujo}</w:p>')
        self.n_figura += 1
        self.p(f"Figura {self.n_figura}. {titulo}", "Caption")

    def tabla(self, encabezados, filas, anchos, titulo=None):
        total = sum(anchos)
        if titulo:
            self.n_tabla += 1
            self.p(f"Tabla {self.n_tabla}. {titulo}", "Caption", extra_ppr="<w:keepNext/>")
        grid = "".join(f'<w:gridCol w:w="{a}"/>' for a in anchos)
        xml = [f'<w:tbl><w:tblPr><w:tblW w:w="{total}" w:type="dxa"/><w:jc w:val="center"/>'
               '<w:tblBorders><w:top w:val="single" w:sz="4" w:color="BFBFBF"/><w:left w:val="single" w:sz="4" w:color="BFBFBF"/>'
               '<w:bottom w:val="single" w:sz="4" w:color="BFBFBF"/><w:right w:val="single" w:sz="4" w:color="BFBFBF"/>'
               '<w:insideH w:val="single" w:sz="4" w:color="BFBFBF"/><w:insideV w:val="single" w:sz="4" w:color="BFBFBF"/></w:tblBorders>'
               '<w:tblLayout w:type="fixed"/><w:tblCellMar><w:top w:w="40" w:type="dxa"/><w:left w:w="90" w:type="dxa"/>'
               '<w:bottom w:w="40" w:type="dxa"/><w:right w:w="90" w:type="dxa"/></w:tblCellMar></w:tblPr>'
               f'<w:tblGrid>{grid}</w:tblGrid>']

        def celda(texto, ancho, cabecera, par):
            fondo = ROJO_UTP if cabecera else ("F2F2F2" if par else "FFFFFF")
            rpr = '<w:b/><w:color w:val="FFFFFF"/>' if cabecera else ""
            parrafos = "".join(
                f'<w:p><w:pPr><w:pStyle w:val="Tabla"/></w:pPr>{self._runs(t, rpr)}</w:p>' for t in str(texto).split("\n"))
            return (f'<w:tc><w:tcPr><w:tcW w:w="{ancho}" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="{fondo}"/>'
                    f'<w:vAlign w:val="center"/></w:tcPr>{parrafos}</w:tc>')

        xml.append('<w:tr><w:trPr><w:tblHeader/><w:cantSplit/></w:trPr>'
                   + "".join(celda(t, a, True, False) for t, a in zip(encabezados, anchos)) + "</w:tr>")
        for i, fila in enumerate(filas):
            xml.append('<w:tr><w:trPr><w:cantSplit/></w:trPr>'
                       + "".join(celda(t, a, False, i % 2 == 1) for t, a in zip(fila, anchos)) + "</w:tr>")
        xml.append("</w:tbl>")
        self.partes.append("".join(xml))
        self.partes.append('<w:p><w:pPr><w:spacing w:after="60"/></w:pPr></w:p>')

    def indice(self):
        self.partes.append('<w:p><w:pPr><w:pStyle w:val="TOCHeading"/><w:pageBreakBefore/></w:pPr>'
                           + self._run("Índice") + "</w:p>")
        self.partes.append(
            '<w:p><w:r><w:fldChar w:fldCharType="begin" w:dirty="true"/></w:r>'
            '<w:r><w:instrText xml:space="preserve"> TOC \\o "1-3" \\h \\z \\u </w:instrText></w:r>'
            '<w:r><w:fldChar w:fldCharType="separate"/></w:r>'
            '<w:r><w:t>Actualice el índice (clic derecho → Actualizar campo).</w:t></w:r>'
            '<w:r><w:fldChar w:fldCharType="end"/></w:r></w:p>')

    def salto_pagina(self):
        self.partes.append('<w:p><w:r><w:br w:type="page"/></w:r></w:p>')

    def xml(self):
        return "".join(self.partes)


# ----------------------------------------------------------------------------- ensamblado
def rellenar_caratula(doc_xml, campos, integrantes, enlace_xml):
    """Pone el valor en el run vacío que sigue a cada etiqueta de la carátula."""
    for etiqueta, valor in campos.items():
        patron = re.compile(
            r'(<w:t xml:space="preserve">' + re.escape(etiqueta) + r'</w:t></w:r><w:r><w:rPr>.*?</w:rPr><w:t xml:space="preserve">)(</w:t>)')
        doc_xml, n = patron.subn(lambda m: m.group(1) + esc(valor) + m.group(2), doc_xml, count=1)
        if n != 1:
            raise ValueError(f"No se encontró el campo de carátula '{etiqueta}'")

    # "Tarea:" tiene su valor en el párrafo siguiente
    patron_tarea = re.compile(r'(Tarea:</w:t></w:r></w:p><w:p>.*?<w:t xml:space="preserve">)(</w:t>)')
    doc_xml, n = patron_tarea.subn(lambda m: m.group(1) + esc(campos_tarea[0]) + m.group(2), doc_xml, count=1)
    if n != 1:
        raise ValueError("No se encontró el campo Tarea")

    # "Enlace:" como hipervínculo
    patron_enlace = re.compile(
        r'(<w:t xml:space="preserve">Enlace: </w:t></w:r>)<w:r><w:rPr>.*?</w:rPr><w:t xml:space="preserve"></w:t></w:r>')
    doc_xml, n = patron_enlace.subn(lambda m: m.group(1) + enlace_xml, doc_xml, count=1)
    if n != 1:
        raise ValueError("No se encontró el campo Enlace")

    # Línea de integrantes, con el mismo formato, antes de "Estudiante:"
    rpr_b = ('<w:rPr><w:rFonts w:ascii="Calibri" w:cs="Calibri" w:eastAsia="Calibri" w:hAnsi="Calibri"/>'
             '<w:b/><w:bCs/><w:sz w:val="24"/><w:szCs w:val="24"/></w:rPr>')
    rpr_n = ('<w:rPr><w:rFonts w:ascii="Calibri" w:cs="Calibri" w:eastAsia="Calibri" w:hAnsi="Calibri"/>'
             '<w:sz w:val="24"/><w:szCs w:val="24"/></w:rPr>')
    linea = (f'<w:p><w:pPr><w:spacing w:after="120"/></w:pPr><w:r>{rpr_b}<w:t xml:space="preserve">Integrantes del grupo: </w:t></w:r>'
             f'<w:r>{rpr_n}<w:t xml:space="preserve">{esc(integrantes)}</w:t></w:r></w:p>')
    marcador = '<w:p><w:pPr><w:spacing w:after="120"/></w:pPr><w:r><w:rPr><w:rFonts w:ascii="Calibri" w:cs="Calibri" w:eastAsia="Calibri" w:hAnsi="Calibri"/><w:b/><w:bCs/><w:sz w:val="24"/><w:szCs w:val="24"/></w:rPr><w:t xml:space="preserve">Estudiante: </w:t>'
    if marcador not in doc_xml:
        raise ValueError("No se encontró la línea Estudiante")
    return doc_xml.replace(marcador, linea + marcador, 1)


campos_tarea = ["Trabajo Final"]


def construir(plantilla, salida, campos, tarea, integrantes, url_repo, cuerpo: Documento):
    campos_tarea[0] = tarea
    with zipfile.ZipFile(plantilla) as z:
        archivos = {n: z.read(n) for n in z.namelist() if not n.endswith("/")}

    # 1) .dotx -> .docx: cambiar el content type del documento principal
    ct = archivos["[Content_Types].xml"].decode("utf-8")
    ct = ct.replace("wordprocessingml.template.main+xml", "wordprocessingml.document.main+xml")
    archivos["[Content_Types].xml"] = ct.encode("utf-8")

    # 2) carátula
    doc_xml = archivos["word/document.xml"].decode("utf-8")
    enlace_xml = cuerpo.enlace(url_repo, url_repo)
    doc_xml = rellenar_caratula(doc_xml, campos, integrantes, enlace_xml)

    # 3) cuerpo antes de sectPr; la carátula no lleva encabezado/pie (titlePg)
    doc_xml = doc_xml.replace("<w:sectPr>", cuerpo.xml() + "<w:sectPr>", 1)
    doc_xml = doc_xml.replace("<w:pgNumType/>", '<w:pgNumType/><w:titlePg/>', 1)
    archivos["word/document.xml"] = doc_xml.encode("utf-8")

    # 4) estilos y numeración propios
    archivos["word/styles.xml"] = ESTILOS.encode("utf-8")
    numeracion = NUMERACION
    extra = "".join(
        f'<w:num w:numId="{n}"><w:abstractNumId w:val="1"/><w:lvlOverride w:ilvl="0"><w:startOverride w:val="1"/></w:lvlOverride></w:num>'
        for n in cuerpo.listas_numeradas)
    archivos["word/numbering.xml"] = numeracion.replace("</w:numbering>", extra + "</w:numbering>").encode("utf-8")

    # 5) relaciones: imágenes e hipervínculos
    rels = archivos["word/_rels/document.xml.rels"].decode("utf-8")
    nuevas = []
    for rid, nombre, datos in cuerpo.imagenes:
        archivos[f"word/media/{nombre}"] = datos
        nuevas.append(f'<Relationship Id="{rid}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/{nombre}"/>')
    for rid, url in cuerpo.enlaces:
        nuevas.append(f'<Relationship Id="{rid}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/hyperlink" Target="{esc(url)}" TargetMode="External"/>')
    archivos["word/_rels/document.xml.rels"] = rels.replace("</Relationships>", "".join(nuevas) + "</Relationships>").encode("utf-8")

    # El índice (campo TOC) se rellena después con Word: ver exportar_pdf.ps1

    Path(salida).parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(salida, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("[Content_Types].xml", archivos.pop("[Content_Types].xml"))
        for nombre, datos in archivos.items():
            z.writestr(nombre, datos)
