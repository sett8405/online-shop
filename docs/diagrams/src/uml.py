"""Small helpers that emit Graphviz DOT for UML class / object boxes."""
import html
import subprocess

FONT = "DejaVu Sans"

FILL = {
    "model": "#FFF8E7",
    "enum": "#F3F0FF",
    "value": "#F2F8EE",
    "service": "#EAF2FB",
    "port": "#FFFFFF",
    "catalog": "#EEF7F6",
    "infra": "#F6F6F6",
    "cli": "#FDF0F0",
    "root": "#F4F4F4",
    "object": "#FFFDF5",
}
HEAD = {
    "model": "#F6E3B4",
    "enum": "#DCD3FA",
    "value": "#D5EBC9",
    "service": "#C9DDF3",
    "port": "#E8E8E8",
    "catalog": "#CDE9E5",
    "infra": "#DDDDDD",
    "cli": "#F4CFCF",
    "root": "#DDDDDD",
    "object": "#F6E3B4",
}


def esc(t):
    return html.escape(t, quote=False)


def cls(name, attrs=(), ops=(), kind="model", stereo=None, italic=False, nid=None):
    nid = nid or name
    head = ""
    if stereo:
        head += f'<FONT POINT-SIZE="9">«{esc(stereo)}»</FONT><BR/>'
    nm = esc(name)
    head += f"<I><B>{nm}</B></I>" if italic else f"<B>{nm}</B>"
    rows = [f'<TR><TD BGCOLOR="{HEAD[kind]}" CELLPADDING="5">{head}</TD></TR>']
    if attrs is not None:
        a = "".join(f"{esc(x)}<BR ALIGN=\"LEFT\"/>" for x in attrs) or " "
        rows.append(f'<TR><TD ALIGN="LEFT" BALIGN="LEFT" BGCOLOR="{FILL[kind]}">{a}</TD></TR>')
    if ops is not None:
        o = "".join(f"{esc(x)}<BR ALIGN=\"LEFT\"/>" for x in ops) or " "
        rows.append(f'<TR><TD ALIGN="LEFT" BALIGN="LEFT" BGCOLOR="{FILL[kind]}">{o}</TD></TR>')
    table = ('<<TABLE BORDER="1" CELLBORDER="1" CELLSPACING="0" CELLPADDING="4" COLOR="#333333">'
             + "".join(rows) + "</TABLE>>")
    return f'"{nid}" [shape=plain, label={table}];'


def obj(title, attrs, nid):
    t = f"<U><B>{esc(title)}</B></U>"
    a = "".join(f"{esc(x)}<BR ALIGN=\"LEFT\"/>" for x in attrs)
    rows = [f'<TR><TD BGCOLOR="{HEAD["object"]}" CELLPADDING="5">{t}</TD></TR>']
    if attrs:
        rows.append(f'<TR><TD ALIGN="LEFT" BALIGN="LEFT" BGCOLOR="{FILL["object"]}">{a}</TD></TR>')
    table = ('<<TABLE BORDER="1" CELLBORDER="1" CELLSPACING="0" CELLPADDING="4" COLOR="#333333">'
             + "".join(rows) + "</TABLE>>")
    return f'"{nid}" [shape=plain, label={table}];'


# --- edges -------------------------------------------------------------------------------
def gen(a, b):          # generalization a -> b (b is parent)
    return f'"{a}" -> "{b}" [arrowhead=onormal, arrowsize=1.1];'


def real(a, b, **kw):   # realization a implements b
    extra = "".join(f", {k}={v}" for k, v in kw.items())
    return f'"{a}" -> "{b}" [arrowhead=onormal, style=dashed, arrowsize=1.1{extra}];'


def dep(a, b, label=None, **kw):
    lab = f', label="{label}", fontsize=9' if label else ""
    extra = "".join(f", {k}={v}" for k, v in kw.items())
    return f'"{a}" -> "{b}" [arrowhead=vee, style=dashed{lab}{extra}];'


def assoc(a, b, label=None, mult_a=None, mult_b=None, **kw):
    parts = ["arrowhead=vee"]
    if label:
        parts.append(f'label="{label}"')
    if mult_a:
        parts.append(f'taillabel="{mult_a}"')
    if mult_b:
        parts.append(f'headlabel="{mult_b}"')
    parts += [f"{k}={v}" for k, v in kw.items()]
    return f'"{a}" -> "{b}" [{", ".join(parts)}, fontsize=9, labeldistance=1.6];'


def comp(whole, part, label=None, mult_whole="1", mult_part=None, **kw):
    parts = ["dir=both", "arrowtail=diamond", "arrowhead=vee"]
    if label:
        parts.append(f'label="{label}"')
    if mult_whole:
        parts.append(f'taillabel="{mult_whole}"')
    if mult_part:
        parts.append(f'headlabel="{mult_part}"')
    parts += [f"{k}={v}" for k, v in kw.items()]
    return f'"{whole}" -> "{part}" [{", ".join(parts)}, fontsize=9, labeldistance=1.6];'


def link(a, b, label=None, **kw):
    lab = f', label="{label}", fontsize=9' if label else ""
    extra = "".join(f", {k}={v}" for k, v in kw.items())
    return f'"{a}" -> "{b}" [arrowhead=none{lab}{extra}];'


def header(name, rankdir="TB", nodesep=0.5, ranksep=0.7, extra=""):
    return f"""digraph "{name}" {{
  graph [rankdir={rankdir}, fontname="{FONT}", fontsize=12, nodesep={nodesep}, ranksep={ranksep},
         splines=true, pad=0.3, newrank=true, bgcolor="white" {extra}];
  node  [fontname="{FONT}", fontsize=10];
  edge  [fontname="{FONT}", fontsize=9, color="#333333"];
"""


def cluster(cid, label, body, color="#888888", fill="#FCFCFC"):
    return f"""  subgraph "cluster_{cid}" {{
    label=<<B>{esc(label)}</B>>; labeljust=l; fontsize=12; style="rounded,dashed"; color="{color}"; bgcolor="{fill}";
    {body}
  }}
"""


def render(dot_src, out_base, scale=2.0):
    with open(out_base + ".dot", "w") as f:
        f.write(dot_src)
    dpi = int(96 * scale)
    subprocess.run(["dot", "-Tpng:cairo", f"-Gdpi={dpi}", out_base + ".dot", "-o",
                    out_base + ".png"], check=True)
