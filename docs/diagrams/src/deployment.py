from svg import Svg, INK

s = Svg(1260, 720)


def node3d(x, y, w, h, stereo, name, fill="#F4F6FA", d=16, sub=None):
    s.add(f'<polygon points="{x},{y} {x + d},{y - d} {x + w + d},{y - d} {x + w},{y}" '
          f'fill="#E3E8F0" stroke="{INK}" stroke-width="1.4"/>')
    s.add(f'<polygon points="{x + w},{y} {x + w + d},{y - d} {x + w + d},{y + h - d} {x + w},{y + h}" '
          f'fill="#D5DCE7" stroke="{INK}" stroke-width="1.4"/>')
    s.rect(x, y, w, h, fill=fill, sw=1.4)
    s.text(x + 14, y + 20, f"«{stereo}»", size=10, anchor="start")
    s.text(x + 14, y + 38, name, size=13, weight="bold", anchor="start")
    if sub:
        s.text(x + 14, y + 54, sub, size=9.5, anchor="start", italic=True)


def env(x, y, w, h, name, sub=None, fill="#FFFFFF"):
    s.rect(x, y, w, h, fill=fill, sw=1.3)
    s.text(x + 12, y + 18, "«executionEnvironment»", size=9.5, anchor="start")
    s.text(x + 12, y + 35, name, size=12, weight="bold", anchor="start")
    if sub:
        s.text(x + 12, y + 51, sub, size=9.5, anchor="start", italic=True)


def artifact(x, y, w, h, stereo, name, lines=(), fill="#FFF8E7"):
    s.rect(x, y, w, h, fill=fill, sw=1.3)
    # document icon
    ix, iy = x + w - 24, y + 8
    s.add(f'<path d="M{ix},{iy} h10 l5,5 v15 h-15 z M{ix + 10},{iy} v5 h5" fill="white" '
          f'stroke="{INK}" stroke-width="1"/>')
    s.text(x + w / 2, y + 18, f"«{stereo}»", size=9.5)
    s.text(x + w / 2, y + 35, name, size=12, weight="bold")
    for i, t in enumerate(lines):
        s.text(x + w / 2, y + 52 + 14 * i, t, size=9.5)


node3d(40, 60, 760, 600, "device", "User's Computer",
       sub="any PC that can run Java 17 or newer")
env(70, 150, 230, 130, "Terminal / Console", "used by the customer or the admin")
s.lines(185, 235, ["text menus and prompts", "keyboard input (UTF-8)"], size=9.5)

env(380, 120, 390, 515, "Java Runtime Environment", "JVM, Java SE 17+ (maven.compiler.release = 17)",
    fill="#FBFCFE")
artifact(405, 190, 340, 100, "artifact", "online-shop-1.0-SNAPSHOT.jar",
         ["built by Maven (packaging = jar)", "started with:  java -jar online-shop-1.0-SNAPSHOT.jar"])
# deployment spec
s.rect(405, 320, 340, 70, fill="#FFFFFF", sw=1.2)
s.text(575, 338, "«deployment spec»", size=9.5)
s.text(575, 355, "META-INF/MANIFEST.MF", size=11.5, weight="bold")
s.text(575, 372, "Main-Class: org.example.Main", size=9.5)
s.flow((575, 320), (575, 290), dash="5,4", head=None)
# runtime memory
s.rect(405, 420, 340, 195, fill="#F1F1F1", sw=1.2, dash="5,4")
s.text(575, 440, "JVM heap (one process, no database)", size=11, weight="bold")
s.lines(575, 525, [
    "In-memory repositories (LinkedHashMap):",
    "users, categories, products, carts,",
    "orders, payment attempts",
    "",
    "SimulatedPaymentGateway runs in the same process;",
    "no network connection to a real bank.",
    "",
    "All data is lost when the program exits.",
], size=9.5)

# communication path terminal <-> JVM
s.line([(300, 215), (380, 215)], head=None, sw=1.6)
s.label(340, 205, "stdin / stdout", size=9.5)

# manifested components ----------------------------------------------------------------
comps = ["Composition Root", "Console UI", "Application Services", "Domain Model",
         "In-Memory Persistence", "Password Hashing", "Payment Gateway"]
cx, cw, ch = 950, 250, 40
y0 = 95
for i, n in enumerate(comps):
    yy = y0 + i * 75
    s.rect(cx, yy, cw, ch, fill="#EAF2FB", sw=1.2)
    s.text(cx + cw / 2, yy + 16, "«component»", size=9)
    s.text(cx + cw / 2, yy + 31, n, size=11, weight="bold")
    s.line([(745, 240), (860, 240), (860, yy + ch / 2), (cx, yy + ch / 2)], dash="6,4")
s.label(800, 232, "«manifest»", size=9.5)
s.text(630, 700, "The jar is deployed on (runs inside) the JRE of the user's computer. "
       "Components are those of the component diagram.", size=9.5, italic=True)
s.save("/home/claude/diagrams/out/deployment", 2.6)
