from uml import *

B = []
# ---------------- entities
B.append(cls("User", [
    "- id : String",
    "- fullName : Optional<String>",
    "- email : Optional<Email>",
    "- phone : Optional<PhoneNumber>",
    "- passwordHash : String",
    "- role : UserRole",
    "- createdAt : LocalDateTime",
    "- defaultAddressId : Optional<String>",
], [
    "+ updateProfile(name, email, phone) : void",
    "+ changePasswordHash(hash : String) : void",
    "+ addAddress(a : SavedAddress, makeDefault) : void",
    "+ updateAddress(id, details, title, makeDefault) : void",
    "+ removeAddress(id : String) : void",
    "+ addresses() : Map<String, SavedAddress>",
]))
B.append(cls("SavedAddress", [
    "- id : String",
    "- details : AddressDetails",
    "- title : Optional<String>",
], ["+ update(details, title) : void"]))
B.append(cls("AddressDetails", [
    "- recipientName : String",
    "- phone : PhoneNumber",
    "- country : String",
    "- city : String",
    "- addressLine : String",
    "- postalCode : String  {10 digits}",
], None))
B.append(cls("Category", ["- id : String", "- name : String", "- active : boolean"],
             ["+ isActive() : boolean"]))
B.append(cls("Product", [
    "- id : String",
    "- name : String",
    "- description : String",
    "- price : Money",
    "- stock : int  {>= 0}",
    "- brand : String",
    "- images : List<String>",
    "- categoryId : String",
    "- active : boolean",
    "- createdAt : LocalDateTime",
], [
    "+ updateDetails(name, description, price, brand, images, categoryId) : void",
    "+ changeStock(change : StockChange) : void",
    "+ deactivate() : void",
    "+ canFulfill(q : Quantity) : boolean",
    "+ addReview(r : Review) : void",
    "+ rate(customerId : String, r : Rating) : void",
    "+ averageRating() : OptionalDouble",
]))
B.append(cls("Review", ["- id : String", "- authorId : String", "- text : String  {<= 1000 chars}",
                        "- createdAt : LocalDateTime"], None))
B.append(cls("StockChange", ["- id : String", "- productId : String", "- type : StockChangeType",
                             "- amount : int", "- before : int", "- after : int",
                             "- actorId : String", "- changedAt : LocalDateTime"], None))
B.append(cls("Cart", ["- id : String", "- ownerId : String"], [
    "+ add(productId, amount : Quantity) : void",
    "+ changeQuantity(productId, q : Quantity) : void",
    "+ remove(productId : String) : void",
    "+ clear() : void",
    "+ quantityOf(productId) : int",
    "+ isEmpty() : boolean",
]))
B.append(cls("CartItem", ["- productId : String", "- quantity : Quantity"],
             ["+ withQuantity(q : Quantity) : CartItem"]))
B.append(cls("Order", [
    "- id : String",
    "- customerId : String",
    "- total : Money",
    "- shippingAddress : Optional<AddressDetails>",
    "- status : OrderStatus",
    "- createdAt : LocalDateTime",
    "- paidAt : Optional<LocalDateTime>",
    "- confirmedPaymentId : Optional<String>",
], [
    "+ assignAddress(a : AddressDetails) : void",
    "+ markPaid(paymentId, amount : Money, now) : void",
    "+ isPayable() : boolean",
    "+ containsProduct(productId) : boolean",
]))
B.append(cls("OrderItem", ["- productId : String", "- productName : String",
                           "- unitPrice : Money", "- quantity : Quantity"],
             ["+ subtotal() : Money"]))
B.append(cls("PaymentAttempt", [
    "- id : String",
    "- orderId : String",
    "- amount : Money",
    "- status : PaymentStatus",
    "- createdAt : LocalDateTime",
    "- completedAt : Optional<LocalDateTime>",
], ["+ recordResult(r : PaymentResult, verified : boolean, now) : void"]))
B.append(cls("PaymentResult", ["- paymentId : String", "- transactionId : Optional<String>",
                               "- paidAmount : Money", "- successful : boolean",
                               "- message : String"], None))
B.append(cls("Rating", ["+ MIN_SCORE : int = 1  {static}", "+ MAX_SCORE : int = 5  {static}",
                        "- score : int"], None, kind="value"))

# ---------------- value objects & enums
B.append(cls("Money", ["- amount : BigDecimal  {>= 0}"],
             ["+ add(m : Money) : Money", "+ multiply(q : int) : Money",
              "+ compareTo(m : Money) : int"], kind="value"))
B.append(cls("Quantity", ["- value : int  {>= 1}"], ["+ plus(q : Quantity) : Quantity"],
             kind="value"))
B.append(cls("Email", ["- value : String"], None, kind="value"))
B.append(cls("PhoneNumber", ["- value : String"], None, kind="value"))
B.append(cls("UserRole", ["CUSTOMER", "ADMIN"], None, kind="enum", stereo="enumeration"))
B.append(cls("OrderStatus", ["DRAFT", "AWAITING_PAYMENT", "PAID"], None, kind="enum",
             stereo="enumeration"))
B.append(cls("PaymentStatus", ["INITIATED", "FAILED", "NOT_CONFIRMED", "CONFIRMED"], None,
             kind="enum", stereo="enumeration"))
B.append(cls("StockChangeType", ["INCREASE", "DECREASE", "SALE"], None, kind="enum",
             stereo="enumeration"))

E = [
    comp("User", "SavedAddress", "addresses", "1", "0..*"),
    assoc("SavedAddress", "AddressDetails", "details", None, "1"),
    assoc("Order", "AddressDetails", "shippingAddress", None, "0..1"),
    comp("Cart", "CartItem", "items", "1", "0..*"),
    comp("Order", "OrderItem", "items", "1", "1..*"),
    comp("Product", "Review", "reviews", "1", "0..*"),
    comp("Product", "StockChange", "stockHistory", "1", "0..*"),
    comp("Product", "Rating", "ratings {key = customerId}", "1", "0..*"),
    assoc("PaymentAttempt", "PaymentResult", "result", None, "0..1"),
]

legend = """
  legend [shape=note, fontsize=9, style=filled, fillcolor="#FFFFF0", label="References between aggregates are kept as ids (as in the code):\\lProduct.categoryId -> Category,  Cart.ownerId / Order.customerId -> User,\\lCartItem.productId / OrderItem.productId -> Product,  PaymentAttempt.orderId -> Order.\\lMoney, Quantity, Email, PhoneNumber and the enums are shown as attribute types.\\lAll classes are final; value objects are immutable.\\l"];
"""

body = "\n    ".join(B)
src = header("domain", rankdir="TB", nodesep=0.35, ranksep=0.55)
src += cluster("model", "package org.example.model", body + "\n    " + "\n    ".join(E) + legend,
               color="#B08A2E", fill="#FFFDF8")
src += """
  { rank=same; Money; Quantity; Email; PhoneNumber; }
  { rank=same; UserRole; OrderStatus; PaymentStatus; StockChangeType; legend; }
  Money -> UserRole [style=invis]; Quantity -> OrderStatus [style=invis];
  AddressDetails -> Money [style=invis]; StockChange -> Email [style=invis]; Category -> Quantity [style=invis]; Rating -> PhoneNumber [style=invis];
  { rank=same; Product; User; }
  { rank=same; Order; Cart; PaymentAttempt; }
  User -> Order [style=invis]; Product -> Cart [style=invis];
"""
src += "}\n"
render(src, "/home/claude/diagrams/out/class_domain", 2.2)
