from pathlib import Path
from datetime import date
import re

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.style import WD_STYLE_TYPE
from docx.enum.table import WD_ALIGN_VERTICAL, WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor


ROOT = Path(__file__).resolve().parent
SOURCE = ROOT / "REPORT.md"
OUTPUT = ROOT / "Kingdom_Pinball_Report.docx"


def set_cell_shading(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    tc_pr.append(shd)


def set_cell_margins(cell, top=80, start=120, bottom=80, end=120):
    tc_pr = cell._tc.get_or_add_tcPr()
    tc_mar = tc_pr.first_child_found_in("w:tcMar")
    if tc_mar is None:
        tc_mar = OxmlElement("w:tcMar")
        tc_pr.append(tc_mar)
    for key, value in {"top": top, "start": start, "bottom": bottom, "end": end}.items():
        node = tc_mar.find(qn(f"w:{key}"))
        if node is None:
            node = OxmlElement(f"w:{key}")
            tc_mar.append(node)
        node.set(qn("w:w"), str(value))
        node.set(qn("w:type"), "dxa")


def set_repeat_table_header(row):
    tr_pr = row._tr.get_or_add_trPr()
    tbl_header = OxmlElement("w:tblHeader")
    tbl_header.set(qn("w:val"), "true")
    tr_pr.append(tbl_header)


def set_paragraph_border(paragraph):
    p_pr = paragraph._p.get_or_add_pPr()
    p_bdr = p_pr.find(qn("w:pBdr"))
    if p_bdr is None:
        p_bdr = OxmlElement("w:pBdr")
        p_pr.append(p_bdr)
    bottom = OxmlElement("w:bottom")
    bottom.set(qn("w:val"), "single")
    bottom.set(qn("w:sz"), "6")
    bottom.set(qn("w:space"), "1")
    bottom.set(qn("w:color"), "D9DEE8")
    p_bdr.append(bottom)


def set_page_number(paragraph):
    run = paragraph.add_run()
    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = " PAGE "
    fld_sep = OxmlElement("w:fldChar")
    fld_sep.set(qn("w:fldCharType"), "separate")
    text = OxmlElement("w:t")
    text.text = "1"
    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    run._r.append(fld_begin)
    run._r.append(instr)
    run._r.append(fld_sep)
    run._r.append(text)
    run._r.append(fld_end)


def set_style_font(style, name, size, bold=False, color=None):
    style.font.name = name
    style.font.size = Pt(size)
    style.font.bold = bold
    if color:
        style.font.color.rgb = RGBColor.from_string(color)
    rpr = style.element.get_or_add_rPr()
    rfonts = rpr.rFonts
    rfonts.set(qn("w:ascii"), name)
    rfonts.set(qn("w:hAnsi"), name)


def ensure_styles(doc):
    normal = doc.styles["Normal"]
    set_style_font(normal, "Arial", 12, False, "1F2937")
    normal.paragraph_format.line_spacing = 1.08
    normal.paragraph_format.space_after = Pt(6)

    if "Subtitle" not in doc.styles:
        subtitle = doc.styles.add_style("Subtitle", WD_STYLE_TYPE.PARAGRAPH)
    else:
        subtitle = doc.styles["Subtitle"]
    set_style_font(doc.styles["Title"], "Arial", 22, True, "16324F")
    set_style_font(subtitle, "Arial", 11, False, "5B6573")
    set_style_font(doc.styles["Heading 1"], "Arial", 16, True, "16324F")
    set_style_font(doc.styles["Heading 2"], "Arial", 14, True, "234E70")
    set_style_font(doc.styles["Heading 3"], "Arial", 12, True, "234E70")

    for style_name in ["Title", "Subtitle", "Heading 1", "Heading 2", "Heading 3"]:
        style = doc.styles[style_name]
        pf = style.paragraph_format
        if style_name == "Title":
            pf.space_after = Pt(10)
        elif style_name == "Subtitle":
            pf.space_after = Pt(16)
        elif style_name == "Heading 1":
            pf.space_before = Pt(12)
            pf.space_after = Pt(6)
        elif style_name == "Heading 2":
            pf.space_before = Pt(10)
            pf.space_after = Pt(4)
        else:
            pf.space_before = Pt(8)
            pf.space_after = Pt(3)


def configure_section(section):
    section.page_width = Inches(8.5)
    section.page_height = Inches(11)
    section.top_margin = Inches(1)
    section.bottom_margin = Inches(1)
    section.left_margin = Inches(1)
    section.right_margin = Inches(1)
    section.header_distance = Inches(0.45)
    section.footer_distance = Inches(0.45)

    header = section.header
    p = header.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.style = "Normal"
    p.paragraph_format.space_after = Pt(3)
    run = p.add_run("Kingdom Pinball: Lesotho Legends Report")
    run.font.size = Pt(9)
    run.font.color.rgb = RGBColor.from_string("6B7280")
    run.font.name = "Arial"
    run._element.rPr.rFonts.set(qn("w:ascii"), "Arial")
    run._element.rPr.rFonts.set(qn("w:hAnsi"), "Arial")
    set_paragraph_border(p)

    footer = section.footer
    fp = footer.paragraphs[0]
    fp.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    fp.paragraph_format.space_before = Pt(2)
    fr = fp.add_run("Page ")
    fr.font.size = Pt(9)
    fr.font.color.rgb = RGBColor.from_string("6B7280")
    fr.font.name = "Arial"
    fr._element.rPr.rFonts.set(qn("w:ascii"), "Arial")
    fr._element.rPr.rFonts.set(qn("w:hAnsi"), "Arial")
    set_page_number(fp)


def add_metadata_table(doc):
    table = doc.add_table(rows=4, cols=2)
    table.style = "Table Grid"
    table.alignment = WD_TABLE_ALIGNMENT.LEFT
    table.autofit = False
    widths = (Inches(2.0), Inches(4.5))
    labels = [
        ("Project", "Kingdom Pinball: Lesotho Legends"),
        ("Platform", "Java 17 desktop application using JavaFX 21 and Maven"),
        ("Report Type", "Technical project report aligned to the provided assessment rubric"),
        ("Prepared On", date.today().isoformat()),
    ]
    for row, (label, value) in zip(table.rows, labels):
        row.cells[0].width = widths[0]
        row.cells[1].width = widths[1]
        for cell in row.cells:
            set_cell_margins(cell)
            cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
        set_cell_shading(row.cells[0], "EAF1F8")
        row.cells[0].paragraphs[0].add_run(label).bold = True
        row.cells[1].paragraphs[0].add_run(value)
    doc.add_paragraph()


def iter_markdown_blocks(text):
    lines = text.splitlines()
    i = 0
    while i < len(lines):
        line = lines[i]
        stripped = line.strip()
        if not stripped:
            i += 1
            continue
        if stripped.startswith("```"):
            block = []
            i += 1
            while i < len(lines) and not lines[i].strip().startswith("```"):
                block.append(lines[i])
                i += 1
            i += 1
            yield ("code", "\n".join(block).rstrip())
            continue
        if stripped.startswith("- "):
            items = []
            while i < len(lines) and lines[i].strip().startswith("- "):
                items.append(lines[i].strip()[2:])
                i += 1
            yield ("list", items)
            continue
        if stripped.startswith("### "):
            yield ("h3", stripped[4:].strip())
            i += 1
            continue
        if stripped.startswith("## "):
            yield ("h2", stripped[3:].strip())
            i += 1
            continue
        if stripped.startswith("# "):
            yield ("h1", stripped[2:].strip())
            i += 1
            continue
        para = [stripped]
        i += 1
        while i < len(lines):
            nxt = lines[i].strip()
            if not nxt or nxt.startswith(("#", "- ", "```")):
                break
            para.append(nxt)
            i += 1
        yield ("p", " ".join(para))


def add_inline_markdown(paragraph, text):
    parts = re.split(r"(`[^`]+`|\*\*[^*]+\*\*)", text)
    for part in parts:
        if not part:
            continue
        if part.startswith("`") and part.endswith("`"):
            run = paragraph.add_run(part[1:-1])
            run.font.name = "Courier New"
            run.font.size = Pt(10.5)
            run._element.rPr.rFonts.set(qn("w:ascii"), "Courier New")
            run._element.rPr.rFonts.set(qn("w:hAnsi"), "Courier New")
        elif part.startswith("**") and part.endswith("**"):
            run = paragraph.add_run(part[2:-2])
            run.bold = True
        else:
            paragraph.add_run(part)


def add_bullet(doc, text):
    p = doc.add_paragraph(style="Normal")
    p.style = doc.styles["Normal"]
    p.paragraph_format.left_indent = Inches(0.5)
    p.paragraph_format.first_line_indent = Inches(-0.25)
    p.paragraph_format.space_after = Pt(8)
    run = p.add_run(u"\u2022 ")
    run.bold = True
    add_inline_markdown(p, text)


def build_docx():
    source_text = SOURCE.read_text(encoding="utf-8")
    doc = Document()
    ensure_styles(doc)
    configure_section(doc.sections[0])

    title = doc.add_paragraph(style="Title")
    title.alignment = WD_ALIGN_PARAGRAPH.LEFT
    title.add_run("Kingdom Pinball: Lesotho Legends")

    subtitle = doc.add_paragraph(style="Subtitle")
    subtitle.add_run("Technical project report generated from the project source and assessment rubric.")

    add_metadata_table(doc)

    skip_headings = {"Kingdom Pinball: Lesotho Legends", "Project Report"}
    for kind, value in iter_markdown_blocks(source_text):
        if kind in {"h1", "h2", "h3"} and value in skip_headings:
            continue
        if kind == "h1":
            p = doc.add_paragraph(value, style="Heading 1")
        elif kind == "h2":
            p = doc.add_paragraph(value, style="Heading 2")
        elif kind == "h3":
            p = doc.add_paragraph(value, style="Heading 3")
        elif kind == "p":
            p = doc.add_paragraph(style="Normal")
            add_inline_markdown(p, value)
        elif kind == "list":
            for item in value:
                add_bullet(doc, item)
        elif kind == "code":
            p = doc.add_paragraph(style="Normal")
            p.paragraph_format.left_indent = Inches(0.3)
            p.paragraph_format.right_indent = Inches(0.3)
            p.paragraph_format.space_before = Pt(4)
            p.paragraph_format.space_after = Pt(8)
            run = p.add_run(value)
            run.font.name = "Courier New"
            run.font.size = Pt(10)
            run._element.rPr.rFonts.set(qn("w:ascii"), "Courier New")
            run._element.rPr.rFonts.set(qn("w:hAnsi"), "Courier New")
        else:
            continue

    doc.save(OUTPUT)


if __name__ == "__main__":
    build_docx()
