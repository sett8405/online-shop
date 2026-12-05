from svg import Svg, INK

s = Svg(1250, 790)


def component(x, y, w, h, name, sub=None, items=(), fill="#EAF2FB", stereo="component"):
    s.rect(x, y, w, h, fill=fill, sw=1.4)
    # component icon
    ix, iy = x + w - 26, y + 8
    s.rect(ix, iy, 16, 20, fill="white", sw=1)
    s.rect(ix - 4, iy + 4, 8, 4, fill="white", sw=1)
    s.rect(ix - 4, iy + 12, 8, 4, fill="white", sw=1)
    s.text(x + w / 2, y + 18, f"«{stereo}»", size=9.5)
    s.text(x + w / 2 - (8 if w < 210 else 0), y + 34, name, size=12 if w >= 210 else 11, weight="bold")
    yy = y + 49
    if sub:
        s.text(x + w / 2, yy, sub, size=9, italic=True)
        yy += 16
    for it in items:
        s.text(x + w / 2, yy, it, size=9.5)
        yy += 13.5


def ball(x, y, name, lx=None, ly=None, anchor="middle"):
    s.add(f'<circle cx="{x}" cy="{y}" r="7" fill="white" stroke="{INK}" stroke-width="1.4"/>')
    s.label(lx if lx is not None else x, ly if ly is not None else y - 12, name, size=9.5,
            anchor=anchor)


def socket(x, y, direction):
    """Half circle around a ball at (x, y), opening toward `direction` (side of the ball)."""
    r = 11
    if direction == "up":      # requirer is above: arc covers the top half
        d = f"M{x - r},{y} A{r},{r} 0 0 1 {x + r},{y}"
    elif direction == "down":
        d = f"M{x - r},{y} A{r},{r} 0 0 0 {x + r},{y}"
    elif direction == "left":
        d = f"M{x},{y - r} A{r},{r} 0 0 0 {x},{y + r}"
    else:
        d = f"M{x},{y - r} A{r},{r} 0 0 1 {x},{y + r}"
    s.add(f'<path d="{d}" fill="none" stroke="{INK}" stroke-width="1.4"/>')


def wire(pts):
    s.line(pts, head=None)


# ---------------------------------------------------------------- top row
component(40, 30, 250, 80, "Composition Root", "org.example", ["Main, DemoData"], fill="#F1F1F1")
component(470, 30, 330, 80, "Console UI", "org.example.cli, org.example.cli.menu",
          ["ShopCli, Menu, ConsoleIO, ConsoleViews, *Menu"], fill="#FDF0F0")
component(960, 30, 250, 80, "Domain Model", "org.example.model",
          ["User, Product, Cart, Order, PaymentAttempt, …"], fill="#FFF8E7")

# ---------------------------------------------------------------- application services
s.rect(40, 170, 1170, 320, fill="#F7FAFE", sw=1.6)
s.text(625, 190, "«subsystem»", size=9.5)
s.text(625, 207, "Application Services  (org.example.service, .service.catalog, .service.port)",
       size=12.5, weight="bold")

SY, SH = 290, 165
subs = [
    (60, "Identity & Access", ["AuthenticationService", "AccountService",
                                "PasswordRecoveryService", "AddressService"]),
    (360, "Catalog & Inventory", ["CategoryService", "CatalogService", "InventoryService",
                                  "ProductManagementService", "ProductFilter / ProductSortStrategy"]),
    (660, "Shopping & Orders", ["CartService", "OrderService", "OrderManagementService",
                                "ReviewService"]),
    (960, "Payment", ["PaymentService", "PaymentResultVerifier"]),
]
SW = 230
for x, n, items in subs:
    component(x, SY, SW, SH, n, None, items, fill="#EAF2FB")

# internal provided / required interfaces -------------------------------------------------
# CurrentUserProvider: Identity provides (top, x=110); Catalog, Shopping, Payment require
cupx, cupy = 110, 238
wire([(cupx, SY), (cupx, cupy + 7)])
ball(cupx, cupy, "CurrentUserProvider", lx=cupx + 12, ly=cupy - 10, anchor="start")
socket(cupx, cupy, "right")
for rx in (400, 700, 1000):
    wire([(rx, SY), (rx, cupy), (cupx + 11, cupy)])
# CustomerAddressBook: Identity provides (top, x=240) ; Shopping requires
cabx, caby = 240, 268
wire([(cabx, SY), (cabx, caby + 7)])
ball(cabx, caby, "", )
s.label(cabx - 12, caby + 4, "CustomerAddressBook", size=9.5, anchor="end")
socket(cabx, caby, "right")
wire([(860, SY), (860, caby), (cabx + 11, caby)])
# StockRecorder: Catalog -> Shopping (side by side)
srx, sry = 625, 405
wire([(360 + SW, sry), (srx - 7, sry)])
ball(srx, sry, "StockRecorder", ly=sry - 14)
socket(srx, sry, "right")
wire([(srx + 11, sry), (660, sry)])
# OrderPaymentHandler: Shopping -> Payment
ohx, ohy = 925, 405
wire([(660 + SW, ohy), (ohx - 7, ohy)])
ball(ohx, ohy, "OrderPaymentHandler", ly=ohy - 14)
socket(ohx, ohy, "right")
wire([(ohx + 11, ohy), (960, ohy)])
# note on internal-only interfaces
s.text(625, 770, "Inside Shopping & Orders: CartService provides CartReader to OrderService;"
       " OrderService provides PurchaseHistory to ReviewService.", size=9.5, italic=True)

# ---------------------------------------------------------------- bottom row (details)
BY = 610
component(40, BY, 190, 110, "Password Hashing", "org.example.infrastructure",
          ["Sha256PasswordHasher"], fill="#F1F1F1")
component(250, BY, 760, 110, "In-Memory Persistence", "org.example.infrastructure",
          ["InMemoryUserRepository, InMemoryCategoryRepository, InMemoryProductRepository,",
           "InMemoryCartRepository, InMemoryOrderRepository, InMemoryPaymentAttemptRepository"],
          fill="#F1F1F1")
component(1030, BY, 180, 110, "Payment Gateway", "org.example.infrastructure",
          ["SimulatedPaymentGateway"], fill="#F1F1F1")

BALLY = 545
SUBB = SY + SH  # bottom of sub-components


def provided_required(px, consumers, name, lab_dx=10, anchor="start", row=0):
    wire([(px, BY), (px, BALLY + 7)])
    ball(px, BALLY, "", )
    s.label(px + lab_dx, BALLY + 28 + 22 * row, name, size=9.5, anchor=anchor)
    socket(px, BALLY, "up")
    for cx in consumers:
        if cx == px:
            wire([(cx, SUBB), (cx, BALLY - 11)])
        else:
            wire([(cx, SUBB), (cx, BALLY - 28), (px, BALLY - 28), (px, BALLY - 11)])


provided_required(135, [135], "PasswordHasher", lab_dx=-10, anchor="end")
# Identity also needs PasswordHasher+UserRepository; AuthenticationService etc.
provided_required(280, [250], "UserRepository")
provided_required(430, [430], "CategoryRepository")
provided_required(560, [560, 690], "ProductRepository", row=1)
provided_required(760, [760], "CartRepository", row=1)
provided_required(860, [860], "OrderRepository")
provided_required(985, [985], "PaymentAttemptRepository", row=1)
provided_required(1120, [1120], "PaymentGateway")

# ---------------------------------------------------------------- dependencies
s.flow((635, 110), (635, 170), dash="6,4", label="«use» service classes", lpos=(645, 145), la="start")
s.flow((800, 70), (960, 70), dash="6,4", label="«use»", lpos=(880, 64))
s.flow((1085, 170), (1085, 110), dash="6,4", label="«use»", lpos=(1095, 145), la="start")
s.flow((165, 110), (165, 170), dash="6,4", label="«create» all objects", lpos=(175, 145), la="start")
s.text(625, 752, "Ball = provided interface, socket = required interface (assembly connector)."
       " In-Memory Persistence, Password Hashing and Payment Gateway also «use» the Domain Model.",
       size=9.5, italic=True)

s.save("/home/claude/diagrams/out/component", 2.6)
