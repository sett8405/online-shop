from uml import *
O = [
 obj("userRepository : InMemoryUserRepository", [], "ur"),
 obj("productRepository : InMemoryProductRepository", [], "pr"),
 obj("cartRepository : InMemoryCartRepository", [], "cr"),
 obj("orderRepository : InMemoryOrderRepository", [], "or"),
 obj("attemptRepository : InMemoryPaymentAttemptRepository", [], "ar"),
 obj("categoryRepository : InMemoryCategoryRepository", [], "catr"),
 obj("customer : User", ['id = "U-2"', 'email = customer@shop.com', 'phone = 09121111111',
     'role = CUSTOMER', 'defaultAddressId = "A-1"'], "u2"),
 obj("home : SavedAddress", ['id = "A-1"', 'title = "Home"'], "a1"),
 obj("address : AddressDetails", ['recipientName = "Ali"', 'phone = 09123334444', 'country = "Iran"',
     'city = "Tehran"', 'addressLine = "Valiasr St"', 'postalCode = "1234567890"'], "ad"),
 obj("cart : Cart", ['id = "C-1"', 'ownerId = "U-2"'], "c1"),
 obj("cartLine : CartItem", ['productId = "P-3"', 'quantity = 2'], "ci"),
 obj("galaxy : Product", ['id = "P-3"', 'name = "Galaxy A55"', 'price = 21000000', 'stock = 8',
     'brand = "Samsung"', 'categoryId = "CAT-2"', 'active = true'], "p3"),
 obj("phones : Category", ['id = "CAT-2"', 'name = "Mobile phones"', 'active = true'], "cat2"),
 obj("sale : StockChange", ['id = "P-3-S1"', 'type = SALE', 'amount = 2', 'before = 10', 'after = 8',
     'actorId = "U-2"'], "sc"),
 obj("order : Order", ['id = "O-1"', 'customerId = "U-2"', 'total = 42000000', 'status = PAID',
     'confirmedPaymentId = "PAY-1"'], "o1"),
 obj("orderLine : OrderItem", ['productId = "P-3"', 'productName = "Galaxy A55"',
     'unitPrice = 21000000', 'quantity = 2'], "oi"),
 obj("payment : PaymentAttempt", ['id = "PAY-1"', 'orderId = "O-1"', 'amount = 42000000',
     'status = CONFIRMED'], "pa"),
 obj("gatewayResult : PaymentResult", ['paymentId = "PAY-1"', 'transactionId = "TX-…"',
     'paidAmount = 42000000', 'successful = true', 'message = "Payment completed (simulated)."'], "res"),
]
L = [
 link("ur", "u2", "users"), link("u2", "a1", "addresses"), link("a1", "ad", "details"),
 link("cr", "c1", "cartsByOwner"), link("c1", "ci", "items"),
 link("pr", "p3", "products"), link("p3", "sc", "stockHistory"),
 link("catr", "cat2", "categories"),
 link("or", "o1", "orders"), link("o1", "oi", "items"), link("o1", "ad", "shippingAddress"),
 link("ar", "pa", "attempts"), link("pa", "res", "result"),
]
note = '''  note [shape=note, fontsize=9, style=filled, fillcolor="#FFFFF0", label="Snapshot after: customer U-2 adds 2 x Galaxy A55 to the cart, checks out,\\lchooses address A-1 and pays; the simulated gateway confirms PAY-1.\\lThe cart is not cleared by checkout (as in the code). The order and the saved\\laddress share the same immutable AddressDetails object.\\lIds such as categoryId / productId / orderId are plain values, not links.\\lOther demo objects (admin U-1, products P-1..P-6 except P-3, ...) are omitted.\\l"];'''
src = header("objects", rankdir="LR", nodesep=0.25, ranksep=0.7)
src += "  " + "\n  ".join(O + L) + "\n" + note + """
  { rank=same; ur; cr; pr; catr; or; ar; }
  { rank=same; note; ad; }
}
"""
render(src, "/home/claude/diagrams/out/object", 2.0)
