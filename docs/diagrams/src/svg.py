"""Minimal SVG drawing helpers for hand-laid-out UML diagrams."""
import html
import subprocess

FONT = "DejaVu Sans"
INK = "#2B2B2B"


def esc(t):
    return html.escape(t, quote=False)


class Svg:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.parts = []
        self.nodes = {}

    # ------------------------------------------------------------ primitives
    def add(self, s):
        self.parts.append(s)

    def text(self, x, y, s, size=11, anchor="middle", weight="normal", italic=False,
             color=INK, underline=False):
        st = ' font-style="italic"' if italic else ""
        ud = ' text-decoration="underline"' if underline else ""
        self.add(f'<text x="{x}" y="{y}" font-family="{FONT}" font-size="{size}" '
                 f'text-anchor="{anchor}" font-weight="{weight}" fill="{color}"{st}{ud}>{esc(s)}</text>')

    def lines(self, cx, cy, lines, size=11, lh=None, anchor="middle", weight="normal", x=None,
              italic=False):
        lh = lh or size * 1.3
        n = len(lines)
        y0 = cy - (n - 1) * lh / 2 + size * 0.35
        for i, s in enumerate(lines):
            w = weight
            it = italic
            if s.startswith("**"):
                s, w = s[2:], "bold"
            if s.startswith("//"):
                s, it = s[2:], True
            self.text(x if x is not None else cx, y0 + i * lh, s, size, anchor, w, it)

    def rect(self, x, y, w, h, fill="#FFFFFF", stroke=INK, rx=0, dash=None, sw=1.3):
        d = f' stroke-dasharray="{dash}"' if dash else ""
        self.add(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{rx}" fill="{fill}" '
                 f'stroke="{stroke}" stroke-width="{sw}"{d}/>')

    def line(self, pts, dash=None, head="open", color=INK, sw=1.3, tail=None):
        d = f' stroke-dasharray="{dash}"' if dash else ""
        p = " ".join(f"{x},{y}" for x, y in pts)
        mh = f' marker-end="url(#{head})"' if head else ""
        mt = f' marker-start="url(#{tail})"' if tail else ""
        self.add(f'<polyline points="{p}" fill="none" stroke="{color}" stroke-width="{sw}"{d}{mh}{mt}/>')

    def label(self, x, y, s, size=10, anchor="middle", bg=True):
        if bg:
            w = len(s) * size * 0.58 + 6
            ax = {"middle": x - w / 2, "start": x - 3, "end": x - w + 3}[anchor]
            self.add(f'<rect x="{ax}" y="{y - size}" width="{w}" height="{size * 1.35}" '
                     f'fill="white" opacity="0.92"/>')
        self.text(x, y, s, size, anchor)

    # ------------------------------------------------------------ nodes
    def action(self, key, cx, cy, lines, w=220, h=None, fill="#EAF2FB", size=10.5):
        h = h or 18 + 14 * len(lines)
        self.rect(cx - w / 2, cy - h / 2, w, h, fill=fill, rx=12)
        self.lines(cx, cy, lines, size=size)
        self.nodes[key] = (cx, cy, w, h)

    def decision(self, key, cx, cy, size=18, fill="#FFF8E7"):
        s = size
        self.add(f'<polygon points="{cx},{cy - s} {cx + s},{cy} {cx},{cy + s} {cx - s},{cy}" '
                 f'fill="{fill}" stroke="{INK}" stroke-width="1.3"/>')
        self.nodes[key] = (cx, cy, 2 * s, 2 * s)

    def start(self, key, cx, cy, r=10):
        self.add(f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="{INK}"/>')
        self.nodes[key] = (cx, cy, 2 * r, 2 * r)

    def final(self, key, cx, cy, r=11):
        self.add(f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="white" stroke="{INK}" stroke-width="1.5"/>')
        self.add(f'<circle cx="{cx}" cy="{cy}" r="{r - 4.5}" fill="{INK}"/>')
        self.nodes[key] = (cx, cy, 2 * r, 2 * r)

    # anchors
    def top(self, k):
        x, y, w, h = self.nodes[k]
        return (x, y - h / 2)

    def bottom(self, k):
        x, y, w, h = self.nodes[k]
        return (x, y + h / 2)

    def left(self, k):
        x, y, w, h = self.nodes[k]
        return (x - w / 2, y)

    def right(self, k):
        x, y, w, h = self.nodes[k]
        return (x + w / 2, y)

    def flow(self, a, b, via=None, label=None, lpos=None, la="middle", **kw):
        """Arrow from anchor point a to anchor point b, optionally through points."""
        pts = [a] + (via or []) + [b]
        self.line(pts, **kw)
        if label:
            lx, ly = lpos if lpos else ((pts[0][0] + pts[1][0]) / 2, (pts[0][1] + pts[1][1]) / 2 - 4)
            self.label(lx, ly, label, anchor=la)

    # ------------------------------------------------------------ output
    def save(self, base, scale=2.5):
        defs = f'''<defs>
<marker id="open" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="11" markerHeight="11" orient="auto-start-reverse" markerUnits="userSpaceOnUse">
  <path d="M1,1 L11,6 L1,11" fill="none" stroke="{INK}" stroke-width="1.4"/></marker>
<marker id="filled" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="10" markerHeight="10" orient="auto-start-reverse" markerUnits="userSpaceOnUse">
  <path d="M0,1 L11,6 L0,11 z" fill="{INK}"/></marker>
<marker id="hollow" viewBox="0 0 14 14" refX="13" refY="7" markerWidth="14" markerHeight="14" orient="auto-start-reverse" markerUnits="userSpaceOnUse">
  <path d="M1,1 L13,7 L1,13 z" fill="white" stroke="{INK}" stroke-width="1.2"/></marker>
</defs>'''
        svg = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{self.w}" height="{self.h}" '
               f'viewBox="0 0 {self.w} {self.h}"><rect width="100%" height="100%" fill="white"/>'
               + defs + "\n".join(self.parts) + "</svg>")
        with open(base + ".svg", "w") as f:
            f.write(svg)
        subprocess.run(["rsvg-convert", "-z", str(scale), "-b", "white", base + ".svg", "-o",
                        base + ".png"], check=True)
