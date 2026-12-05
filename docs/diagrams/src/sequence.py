from svg import Svg, INK

P = [  # (title line 1, title line 2)
    ("", "Customer"),
    (":PaymentMenu", ""),
    ("payments :", "PaymentService"),
    ("currentUser :", "CurrentUserProvider"),
    ("orders :", "OrderPaymentHandler"),
    ("attempts :", "PaymentAttemptRepository"),
    ("attempt :", "PaymentAttempt"),
    ("gateway :", "PaymentGateway"),
    ("verifier :", "PaymentResultVerifier"),
    ("stock :", "StockRecorder"),
    (":ConsoleViews", ""),
]
X0, DX = 70, 160
X = [X0 + i * DX for i in range(len(P))]
W = X[-1] + 110
H = 1310
s = Svg(W, H)
TOPY, HEAD_H = 30, 46
LIFE_END = H - 50
CREATE_Y = 470

# heads + lifelines ------------------------------------------------------------------------
for i, (a, b) in enumerate(P):
    x = X[i]
    if i == 0:  # actor
        y = TOPY
        s.add(f'<circle cx="{x}" cy="{y + 8}" r="7" fill="white" stroke="{INK}" stroke-width="1.4"/>')
        s.line([(x, y + 15), (x, y + 32)], head=None)
        s.line([(x - 11, y + 21), (x + 11, y + 21)], head=None)
        s.line([(x - 9, y + 44), (x, y + 32), (x + 9, y + 44)], head=None)
        s.text(x, y + 58, b, size=10.5, weight="bold")
        s.line([(x, y + 64), (x, LIFE_END)], dash="5,4", head=None, color="#777777")
        continue
    y = CREATE_Y - HEAD_H / 2 if i == 6 else TOPY
    s.rect(x - 76, y, 152, HEAD_H, fill="#EAF2FB" if i not in (1, 10) else "#FDF0F0", sw=1.3)
    if b:
        s.text(x, y + 18, a, size=10, underline=True)
        s.text(x, y + 34, b, size=9.5, weight="bold", underline=True)
    else:
        s.text(x, y + 28, a, size=10.5, weight="bold", underline=True)
    s.line([(x, y + HEAD_H), (x, LIFE_END)], dash="5,4", head=None, color="#777777")


def act(i, y1, y2, off=0):
    s.rect(X[i] - 6 + off, y1, 12, y2 - y1, fill="#FFFFFF", sw=1.2)


def msg(a, b, y, text, ret=False, anchor=None, offa=6, offb=6):
    xa, xb = X[a], X[b]
    if xb > xa:
        xa, xb = xa + offa, xb - offb
    else:
        xa, xb = xa - offa, xb + offb
    if ret:
        s.line([(xa, y), (xb, y)], dash="6,4", head="open")
    else:
        s.line([(xa, y), (xb, y)], head="filled")
    s.label((xa + xb) / 2, y - 5, text, size=9.5)


def self_msg(i, y, text, h=18, off=6):
    x = X[i] + off
    s.line([(x, y), (x + 30, y), (x + 30, y + h), (x + 6, y + h)], head="filled")
    s.label(x + 36, y + h / 2 + 3, text, size=9.5, anchor="start")


def frame(x1, y1, x2, y2, kind, guard=None, ops=()):
    s.rect(x1, y1, x2 - x1, y2 - y1, fill="none", sw=1.2)
    s.add(f'<path d="M{x1},{y1 + 18} h{len(kind) * 8 + 14} l8,-8 v-10" fill="#F4F4F4" stroke="{INK}" stroke-width="1.2"/>')
    s.text(x1 + 6, y1 + 13, kind, size=10, weight="bold", anchor="start")
    if guard:
        s.text(x1 + len(kind) * 8 + 32, y1 + 14, guard, size=9.5, anchor="start")
    for yy, g in ops:
        s.line([(x1, yy), (x2, yy)], dash="7,4", head=None)
        s.text(x1 + 8, yy + 14, g, size=9.5, anchor="start")


def note(x, y, w, lines):
    h = 10 + 13 * len(lines)
    s.add(f'<path d="M{x},{y} h{w - 10} l10,10 v{h - 10} h{-w} z" fill="#FFFFF0" stroke="{INK}" stroke-width="1"/>')
    for k, t in enumerate(lines):
        s.text(x + 6, y + 15 + 13 * k, t, size=9, anchor="start")


# messages -----------------------------------------------------------------------------------
y = 120
msg(0, 1, y, "choose “Pay an order”, enter orderId")
y += 36
act(1, y - 6, 1236)
msg(1, 2, y, "payOrder(orderId)")
act(2, y, 1192)
y += 34
msg(2, 3, y, "requireCustomerId()"); act(3, y, y + 22)
y += 22; msg(3, 2, y, "customerId", ret=True)
y += 32
msg(2, 4, y, "getOrderDetails(orderId)"); act(4, y, y + 22)
y += 22; msg(4, 2, y, "order (copy)", ret=True)
y += 14
note(X[2] + 12, y, 300, ["[order.status() == PAID] or [!order.isPayable()]",
                         " → IllegalStateException (not shown)"])
y += 52
msg(2, 5, y, "findByOrderId(orderId)"); act(5, y, y + 22)
y += 22; msg(5, 2, y, "[ ]  (no earlier attempt)", ret=True)
y += 32
msg(2, 5, y, "count()"); act(5, y, y + 22)
y += 22; msg(5, 2, y, "n", ret=True)
# create
y = CREATE_Y
s.line([(X[2] + 6, y), (X[6] - 76, y)], dash="6,4", head="open")
s.label((X[2] + X[6] - 60) / 2, y - 5, "«create» (\"PAY-\" + (n + 1), orderId, order.total(), now)", size=9.5)
y += 40
msg(2, 5, y, "save(attempt)"); act(5, y, y + 18)
y += 38
msg(2, 7, y, "process(paymentId, amount)"); act(7, y, y + 22)
y += 22; msg(7, 2, y, "result : PaymentResult", ret=True)

# alt ----------------------------------------------------------------------------------------
y += 26
alt_top = y
frame(X[1] + 40, alt_top, X[10] + 70, 1158, "alt", "[!result.successful()]",
      ops=[(alt_top + 62, "[else]")])
y = alt_top + 38
msg(2, 6, y, "recordResult(result, false, now)   → status = FAILED"); act(6, y, y + 16)
y = alt_top + 96
msg(2, 8, y, "verify(paymentId, result)")
act(8, y, y + 120)
y += 30; msg(8, 5, y, "findById(paymentId)", offb=6)
y += 28; msg(8, 7, y, "verify(result)"); act(7, y, y + 18)
y += 18; msg(7, 8, y, "true", ret=True)
y += 28; msg(8, 5, y, "findAll()   (transaction not used yet)")
y += 16; note(X[8] + 12, y, 250, ["also checks paymentId, transactionId", "and paidAmount == attempt.amount()"])
y = alt_top + 252
msg(2, 4, y, "completePayment(orderId, paymentId, paidAmount)")
act(4, y, y + 170)
y += 28; self_msg(4, y, "re-check stock of every item")
y += 34; self_msg(4, y, "order.markPaid(paymentId, amount, now)")
y += 40
frame(X[4] - 40, y, X[9] + 75, y + 62, "loop", "[for each OrderItem]")
y += 36; msg(4, 9, y, "recordSale(productId, quantity, customerId)"); act(9, y, y + 16)
y += 60
msg(2, 6, y, "recordResult(result, true, now)   → status = CONFIRMED"); act(6, y, y + 16)
y += 26
note(X[3] - 50, y, 560, ["If verify(...) or completePayment(...) throws: recordResult(result, false, now)",
                         "→ status = NOT_CONFIRMED, then IllegalStateException(\"Payment was not confirmed: …\")",
                         "is thrown; ConsoleIO.runAction(...) prints it as an error."])
# return --------------------------------------------------------------------------------------
y = 1182
msg(2, 1, y, "copy of attempt", ret=True)
y += 26
msg(1, 10, y, "printAttempt(attempt)"); act(10, y, y + 22)
y += 22
msg(10, 0, y, "“Payment PAY-n for order O-n: CONFIRMED / FAILED …”", ret=True)
s.save("/home/claude/diagrams/out/sequence", 2.4)
