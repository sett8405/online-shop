from svg import Svg

W, H = 1300, 1760
s = Svg(W, H)
LANES = [("Customer / Console UI", "OrderMenu, ConsoleViews", 20, 380),
         ("OrderService", "orders, cart, address book", 380, 680),
         ("PaymentService", "payment attempts", 680, 980),
         ("Gateway / Verifier / Inventory", "gateway, result verifier, inventory", 980, 1280)]
TOP = 70
for i, (t, sub, x0, x1) in enumerate(LANES):
    s.rect(x0, 20, x1 - x0, H - 40, fill="#FCFCFC" if i % 2 == 0 else "#F7F9FC", sw=1.1)
    s.rect(x0, 20, x1 - x0, 46, fill="#E9EEF5", sw=1.1)
    s.text((x0 + x1) / 2, 40, t, size=12.5, weight="bold")
    s.text((x0 + x1) / 2, 57, sub, size=9, italic=True)

A, AS, B, C, D = 130, 300, 530, 830, 1130
ERR = "#FDECEC"
UI = "#FFF8E7"
y = TOP + 30
step = 58

s.start("start", A, y); y += step - 10
s.action("choose", A, y, ["Choose “Checkout cart”"], w=210, fill=UI); y += step
s.action("getcart", B, y, ["Get a copy of the customer’s cart", "//CartReader.getCart()"], w=250); y += step
s.decision("d_empty", B, y); y_empty = y; y += step
s.action("items", B, y, ["Build order items with current", "prices; check stock of each item"], w=250); y += step
s.decision("d_stock", B, y); y_stock = y; y += step
s.action("draft", B, y, ["Create and save order O-n", "(status = DRAFT)"], w=250); y += step
s.action("showitems", A, y, ["Show order items and total"], w=210, fill=UI); y += step
s.decision("d_addr", A, y); y_addr = y; y += step
s.action("enteraddr", A, y, ["Customer enters an address id"], w=210, fill=UI); y += step
s.action("findaddr", B, y, ["selectShippingAddress:", "find the id in the address book"], w=250); y += step
s.decision("d_found", B, y); y_found = y; y += step
s.action("assign", B, y, ["Assign address to the order", "(status = AWAITING_PAYMENT)"], w=250); y += step
s.action("amount", A, y, ["Show final amount to pay"], w=210, fill=UI); y += step
s.decision("d_pay", A, y); y_pay = y; y += step + 40
s.action("check", C, y, ["payOrder: order is payable and", "has no earlier payment attempt"], w=250); y += step
s.action("attempt", C, y, ["Create and save attempt PAY-n", "(status = INITIATED)"], w=250); y += step
s.action("process", D, y, ["Gateway processes the payment", "//(simulated, declines 30%)"], w=250, fill="#EEF7F6"); y += step
s.decision("d_ok", D, y); y_ok = y; y += step
s.action("verify", D, y, ["Verify result: right attempt, issued", "by gateway, new transaction, amount"], w=250, fill="#EEF7F6"); y += step
s.decision("d_valid", D, y); y_valid = y; y += step
s.action("restock", B, y, ["completePayment: re-check", "stock of every order item"], w=250); y += step
s.decision("d_stock2", B, y); y_stock2 = y; y += step + 22
s.action("paid", B, y, ["Mark order PAID", "(paidAt, confirmedPaymentId)"], w=250); y += step
s.action("sale", D, y, ["Record a SALE stock change", "for each item (StockRecorder)"], w=250, fill="#EEF7F6"); y += step
s.action("confirm", C, y, ["Record result on the attempt", "(status = CONFIRMED)"], w=250); y += step
s.action("thanks", A, y, ["Show “Your order is paid.", "Thank you!”"], w=210, fill=UI); y += step - 10
s.final("end", A, y)

# side outcomes ---------------------------------------------------------------------------
s.action("e_empty", AS, y_empty, ["Error: “Your cart", "is empty.”"], w=140, fill=ERR, size=9.5)
s.action("e_stock", AS, y_stock, ["Error: product not", "available in quantity"], w=140, fill=ERR, size=9.5)
s.action("e_addr", AS, y_addr, ["“You have no saved", "address …” (stays DRAFT)"], w=150, fill=ERR, size=9.5)
s.action("e_found", AS, y_found, ["Error: “Address", "not found”"], w=140, fill=ERR, size=9.5)
s.action("e_later", AS, y_pay, ["“You can pay later", "from the Payments menu.”"], w=150, fill=ERR, size=9.5)
s.action("failed", C, y_ok, ["Record result", "(status = FAILED)"], w=170, fill=ERR, size=9.5)
s.action("notconf", C, y_stock2, ["Record result", "(status = NOT_CONFIRMED)"], w=190, fill=ERR, size=9.5)
s.action("e_fail", AS, y_ok, ["Show FAILED attempt;", "“…you can retry”"], w=150, fill=ERR, size=9.5)
s.action("e_notconf", AS, y_stock2 + 30, ["Error: “Payment was", "not confirmed: …”"], w=150, fill=ERR, size=9.5)
for k in ["e_empty", "e_stock", "e_addr", "e_found", "e_later", "e_fail", "e_notconf"]:
    x, yy, w, h = s.nodes[k]
    s.final("f_" + k, x, yy + h / 2 + 20, r=9)
    s.flow(s.bottom(k), s.top("f_" + k))

# main flow -------------------------------------------------------------------------------
def down(a, b, **kw):
    s.flow(s.bottom(a), s.top(b), **kw)

def cross(a, b, **kw):
    """From bottom of a, go down to b's row level then sideways into b's top."""
    (x1, y1), (x2, y2) = s.bottom(a), s.top(b)
    mid = y2 - 14
    s.flow((x1, y1), (x2, y2), via=[(x1, mid), (x2, mid)], **kw)

down("start", "choose")
cross("choose", "getcart")
down("getcart", "d_empty")
down("d_empty", "items", label="[else]", lpos=(B + 26, s.bottom("d_empty")[1] + 14), la="start")
down("items", "d_stock")
down("d_stock", "draft", label="[all available]", lpos=(B + 26, s.bottom("d_stock")[1] + 14), la="start")
cross("draft", "showitems")
down("showitems", "d_addr")
down("d_addr", "enteraddr", label="[has addresses]", lpos=(A + 24, s.bottom("d_addr")[1] + 14), la="start")
cross("enteraddr", "findaddr")
down("findaddr", "d_found")
down("d_found", "assign", label="[found]", lpos=(B + 26, s.bottom("d_found")[1] + 14), la="start")
cross("assign", "amount")
down("amount", "d_pay")
cross("d_pay", "check", label="[Pay now = y]", lpos=(A + 24, s.bottom("d_pay")[1] + 14), la="start")
down("check", "attempt")
cross("attempt", "process")
down("process", "d_ok")
down("d_ok", "verify", label="[successful]", lpos=(D + 26, s.bottom("d_ok")[1] + 14), la="start")
down("verify", "d_valid")
cross("d_valid", "restock", label="[valid]", lpos=(D + 26, s.bottom("d_valid")[1] + 14), la="start")
down("restock", "d_stock2")
down("d_stock2", "paid", label="[enough stock]", lpos=(B + 10, s.bottom("d_stock2")[1] + 28), la="start")
cross("paid", "sale")
cross("sale", "confirm")
cross("confirm", "thanks")
down("thanks", "end")

# branches to the left ------------------------------------------------------------------
def leftto(dec, target, lab):
    s.flow(s.left(dec), s.right(target), label=lab,
           lpos=(s.left(dec)[0] - 8, s.left(dec)[1] - 6), la="end")

leftto("d_empty", "e_empty", "[cart is empty]")
leftto("d_stock", "e_stock", "[a product lacks stock]")
leftto("d_found", "e_found", "[not found]")
leftto("d_ok", "failed", "[declined]")
s.flow(s.left("failed"), s.right("e_fail"))
s.flow(s.right("d_addr"), s.left("e_addr"), label="[no saved address]", lpos=(s.right("d_addr")[0] + 6, y_addr - 24), la="start")
s.flow(s.right("d_pay"), s.left("e_later"), label="[n]", lpos=(s.right("d_pay")[0] + 8, y_pay - 6), la="start")
# invalid result -> NOT_CONFIRMED  (route down the right edge of lane C)
xv, yv = s.right("d_valid")
nx, ny, nw, nh = s.nodes["notconf"]
s.flow((xv, yv), (nx + nw / 2, ny), via=[(xv + 0, yv), (1265, yv), (1265, ny - 0), ],
       head=None)
s.flow((1265, ny), (nx + nw / 2, ny))
s.label(1255, yv - 6, "[invalid]", anchor="end")
s.flow(s.right("d_stock2"), s.left("notconf"), label="[not enough]",
       lpos=(s.right("d_stock2")[0] + 6, y_stock2 - 6), la="start")
nb = s.bottom("notconf")
s.flow(nb, s.right("e_notconf"), via=[(nb[0], y_stock2 + 30)])

s.save("/home/claude/diagrams/out/activity", 2.6)
